package br.com.sobrou.servico;

import br.com.sobrou.config.Relogio;
import br.com.sobrou.dados.CategoriaDados;
import br.com.sobrou.dados.ContaDados;
import br.com.sobrou.dados.ContaFixaDados;
import br.com.sobrou.dados.LancamentoDados;
import br.com.sobrou.modelo.Categoria;
import br.com.sobrou.modelo.ContaFixa;
import br.com.sobrou.modelo.Tipo;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LancamentoService {
    private final LancamentoDados lancamentos;
    private final CategoriaDados categorias;
    private final ContaDados contas;
    private final ContaFixaDados fixas;
    private final Relogio relogio;

    public LancamentoService(LancamentoDados lancamentos, CategoriaDados categorias, ContaDados contas,
                             ContaFixaDados fixas, Relogio relogio) {
        this.lancamentos = lancamentos;
        this.categorias = categorias;
        this.contas = contas;
        this.fixas = fixas;
        this.relogio = relogio;
    }

    public long criar(Tipo tipo, String descricao, BigDecimal valor, LocalDate data, long contaId, long categoriaId) {
        validar(tipo, data, contaId, categoriaId);
        return lancamentos.criar(tipo, descricao.strip(), valor, data, contaId, categoriaId);
    }

    public void atualizar(long id, Tipo tipo, String descricao, BigDecimal valor, LocalDate data,
                          long contaId, long categoriaId) {
        validar(tipo, data, contaId, categoriaId);
        if (!lancamentos.atualizar(id, tipo, descricao.strip(), valor, data, contaId, categoriaId)) {
            throw new RegraException("Esse lançamento não existe mais.");
        }
    }

    /** Pagar uma conta fixa cria o gasto e marca o mês como pago, tudo ou nada. */
    @Transactional
    public void pagar(long contaFixaId) {
        LocalDate hoje = relogio.hoje();
        YearMonth mes = YearMonth.from(hoje);
        ContaFixa fixa = fixas.doMes(mes).stream()
                .filter(f -> f.id() == contaFixaId)
                .findFirst()
                .orElseThrow(() -> new RegraException("Essa conta fixa não existe mais."));
        if (fixa.paga()) {
            throw new RegraException("Essa conta já foi paga neste mês.");
        }
        long id = lancamentos.criar(Tipo.GASTO, fixa.nome(), fixa.valor(), hoje, fixa.contaId(), fixa.categoriaId());
        fixas.registrarPagamento(contaFixaId, mes, id);
    }

    public void validarCategoria(long categoriaId, Tipo tipo) {
        Categoria categoria = categorias.buscar(categoriaId)
                .orElseThrow(() -> new RegraException("Escolha uma categoria."));
        if (categoria.tipo() != tipo) {
            throw new RegraException("A categoria não combina com o tipo (gasto ou entrada).");
        }
    }

    public void validarConta(long contaId) {
        if (contas.listar().stream().noneMatch(c -> c.id() == contaId)) {
            throw new RegraException("Escolha uma conta.");
        }
    }

    private void validar(Tipo tipo, LocalDate data, long contaId, long categoriaId) {
        if (data.isAfter(relogio.hoje())) {
            throw new RegraException("A data não pode ser no futuro.");
        }
        validarCategoria(categoriaId, tipo);
        validarConta(contaId);
    }
}
