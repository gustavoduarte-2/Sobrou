package br.com.sobrou.web;

import br.com.sobrou.config.Relogio;
import br.com.sobrou.dados.CategoriaDados;
import br.com.sobrou.dados.ConfigDados;
import br.com.sobrou.dados.ContaDados;
import br.com.sobrou.dados.ContaFixaDados;
import br.com.sobrou.dados.LancamentoDados;
import br.com.sobrou.modelo.Categoria;
import br.com.sobrou.modelo.Conta;
import br.com.sobrou.modelo.ContaFixa;
import br.com.sobrou.modelo.Lancamento;
import br.com.sobrou.modelo.Tipo;
import br.com.sobrou.servico.CalculoDiario;
import br.com.sobrou.servico.DadosIniciais;
import br.com.sobrou.servico.InterpretadorFrase;
import br.com.sobrou.servico.LancamentoService;
import br.com.sobrou.servico.RegraException;
import br.com.sobrou.servico.ResumoService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final ResumoService resumos;
    private final LancamentoService servico;
    private final DadosIniciais dadosIniciais;
    private final LancamentoDados lancamentos;
    private final CategoriaDados categorias;
    private final ContaDados contas;
    private final ContaFixaDados fixas;
    private final ConfigDados config;
    private final Relogio relogio;

    public ApiController(ResumoService resumos, LancamentoService servico, DadosIniciais dadosIniciais,
                         LancamentoDados lancamentos, CategoriaDados categorias, ContaDados contas,
                         ContaFixaDados fixas, ConfigDados config, Relogio relogio) {
        this.resumos = resumos;
        this.servico = servico;
        this.dadosIniciais = dadosIniciais;
        this.lancamentos = lancamentos;
        this.categorias = categorias;
        this.contas = contas;
        this.fixas = fixas;
        this.config = config;
        this.relogio = relogio;
    }

    @GetMapping("/resumo")
    public ResumoService.Resumo resumo(@RequestParam(required = false) YearMonth mes) {
        return resumos.resumo(mes != null ? mes : YearMonth.from(relogio.hoje()));
    }

    @GetMapping("/simular")
    public CalculoDiario.Simulacao simular(@RequestParam BigDecimal valor) {
        if (valor.signum() <= 0 || valor.precision() - valor.scale() > 10) {
            throw new RegraException("Informe um valor maior que zero.");
        }
        return CalculoDiario.simular(resumos.folga(), valor);
    }

    @GetMapping("/lancamentos")
    public List<Lancamento> listar(@RequestParam(required = false) YearMonth mes) {
        YearMonth m = mes != null ? mes : YearMonth.from(relogio.hoje());
        return lancamentos.entre(m.atDay(1), m.atEndOfMonth());
    }

    @PostMapping("/lancamentos/interpretar")
    public InterpretadorFrase.Rascunho interpretar(@Valid @RequestBody Pedidos.Frase pedido) {
        return InterpretadorFrase.interpretar(pedido.frase(), relogio.hoje(), categorias.listar(), contas.listar());
    }

    @PostMapping("/lancamentos")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Long> criar(@Valid @RequestBody Pedidos.NovoLancamento p) {
        long id = servico.criar(p.tipo(), p.descricao(), p.valor(), p.data(), p.contaId(), p.categoriaId());
        return Map.of("id", id);
    }

    @PutMapping("/lancamentos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void atualizar(@PathVariable long id, @Valid @RequestBody Pedidos.NovoLancamento p) {
        servico.atualizar(id, p.tipo(), p.descricao(), p.valor(), p.data(), p.contaId(), p.categoriaId());
    }

    @DeleteMapping("/lancamentos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(@PathVariable long id) {
        if (!lancamentos.apagar(id)) {
            throw new RegraException("Esse lançamento não existe mais.");
        }
    }

    @GetMapping(value = "/lancamentos.csv", produces = "text/csv;charset=UTF-8")
    public ResponseEntity<byte[]> exportar(@RequestParam(required = false) YearMonth mes) {
        StringBuilder csv = new StringBuilder("\uFEFFdata;tipo;descricao;categoria;conta;valor\n");
        for (Lancamento l : listar(mes)) {
            csv.append(l.data()).append(';').append(l.tipo()).append(';')
                    .append(celula(l.descricao())).append(';').append(celula(l.categoria())).append(';')
                    .append(celula(l.conta())).append(';')
                    .append(l.valor().toPlainString().replace('.', ',')).append('\n');
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=sobrou.csv")
                .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    @GetMapping("/categorias")
    public List<Categoria> categorias() {
        return categorias.listar();
    }

    @PutMapping("/categorias/{id}/limite")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void limite(@PathVariable long id, @Valid @RequestBody Pedidos.Limite p) {
        if (!categorias.definirLimite(id, p.limite())) {
            throw new RegraException("Só categorias de gasto têm limite.");
        }
    }

    @GetMapping("/contas")
    public List<Conta> contas() {
        return contas.listar();
    }

    @PostMapping("/contas")
    @ResponseStatus(HttpStatus.CREATED)
    public void criarConta(@Valid @RequestBody Pedidos.DadosConta p) {
        contas.criar(p.nome().strip(), p.saldoInicial());
    }

    @PutMapping("/contas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void atualizarConta(@PathVariable long id, @Valid @RequestBody Pedidos.DadosConta p) {
        if (!contas.atualizar(id, p.nome().strip(), p.saldoInicial())) {
            throw new RegraException("Essa conta não existe.");
        }
    }

    @GetMapping("/fixas")
    public List<ContaFixa> fixas() {
        return fixas.doMes(YearMonth.from(relogio.hoje()));
    }

    @PostMapping("/fixas")
    @ResponseStatus(HttpStatus.CREATED)
    public void criarFixa(@Valid @RequestBody Pedidos.NovaContaFixa p) {
        servico.validarCategoria(p.categoriaId(), Tipo.GASTO);
        servico.validarConta(p.contaId());
        fixas.criar(p.nome().strip(), p.valor(), p.diaVencimento(), p.contaId(), p.categoriaId());
    }

    @PostMapping("/fixas/{id}/pagar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void pagar(@PathVariable long id) {
        servico.pagar(id);
    }

    @DeleteMapping("/fixas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagarFixa(@PathVariable long id) {
        if (!fixas.apagar(id)) {
            throw new RegraException("Essa conta fixa não existe mais.");
        }
    }

    @GetMapping("/meta")
    public Map<String, BigDecimal> meta() {
        return Map.of("valor", config.meta());
    }

    @PutMapping("/meta")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void definirMeta(@Valid @RequestBody Pedidos.Meta p) {
        config.gravar("meta", p.valor().toPlainString());
    }

    @DeleteMapping("/dados")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void comecarDoZero() {
        dadosIniciais.comecarDoZero();
    }

    /** Evita que um texto começando com = vire fórmula ao abrir no Excel. */
    static String celula(String texto) {
        String limpo = texto.replace("\"", "\"\"").replaceAll("[\\r\\n]+", " ");
        if (!limpo.isEmpty() && "=+-@\t".indexOf(limpo.charAt(0)) >= 0) {
            limpo = "'" + limpo;
        }
        return "\"" + limpo + "\"";
    }
}
