package br.com.sobrou.servico;

import br.com.sobrou.config.Relogio;
import br.com.sobrou.dados.CategoriaDados;
import br.com.sobrou.dados.ConfigDados;
import br.com.sobrou.dados.ContaDados;
import br.com.sobrou.dados.ContaFixaDados;
import br.com.sobrou.dados.LancamentoDados;
import br.com.sobrou.modelo.Categoria;
import br.com.sobrou.modelo.Tipo;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Na primeira execução cria uma conta e, se sobrou.demo=true, um mês de exemplo. */
@Component
public class DadosIniciais implements ApplicationRunner {
    private final ContaDados contas;
    private final CategoriaDados categorias;
    private final LancamentoDados lancamentos;
    private final ContaFixaDados fixas;
    private final ConfigDados config;
    private final Relogio relogio;
    private final boolean demo;

    public DadosIniciais(ContaDados contas, CategoriaDados categorias, LancamentoDados lancamentos,
                         ContaFixaDados fixas, ConfigDados config, Relogio relogio,
                         @Value("${sobrou.demo:false}") boolean demo) {
        this.contas = contas;
        this.categorias = categorias;
        this.lancamentos = lancamentos;
        this.fixas = fixas;
        this.config = config;
        this.relogio = relogio;
        this.demo = demo;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!contas.listar().isEmpty()) {
            return;
        }
        if (demo) {
            criarExemplo();
        } else {
            contas.criar("Carteira", BigDecimal.ZERO);
        }
    }

    @Transactional
    public void comecarDoZero() {
        config.apagarTudo();
        contas.criar("Carteira", BigDecimal.ZERO);
    }

    private void criarExemplo() {
        long banco = contas.criar("Banco", new BigDecimal("150.00"));
        long carteira = contas.criar("Carteira", new BigDecimal("40.00"));
        config.gravar("demo", "1");
        config.gravar("meta", "250.00");

        LocalDate hoje = relogio.hoje();
        YearMonth mes = YearMonth.from(hoje);

        // mês passado completo e mês atual até hoje
        for (YearMonth m : new YearMonth[] {mes.minusMonths(1), mes}) {
            gasto(m, 5, "Internet", "99.90", "Contas", banco, null);
            entrada(m, 5, "Bolsa do estágio", "1600.00", "Salário", banco);
            entrada(m, 9, "Site para a loja do bairro", "350.00", "Freela", banco);
            gasto(m, 2, "Compra do mês", "212.40", "Mercado", banco, null);
            gasto(m, 3, "Recarga do transporte", "80.00", "Transporte", carteira, null);
            gasto(m, 4, "Lanche na faculdade", "18.50", "Comida", carteira, null);
            gasto(m, 6, "Cinema", "32.00", "Lazer", banco, null);
            gasto(m, 7, "Farmácia", "27.80", "Saúde", banco, null);
            gasto(m, 9, "Padaria", "14.75", "Mercado", carteira, null);
            gasto(m, 11, "Pizza com amigos", "46.00", "Comida", banco, null);
            gasto(m, 12, "Uber", "19.90", "Transporte", banco, null);
            gasto(m, 14, "Camiseta", "59.90", "Compras", banco, null);
            gasto(m, 16, "Feira", "38.00", "Mercado", carteira, null);
            gasto(m, 18, "Livro de banco de dados", "74.90", "Estudos", banco, null);
            gasto(m, 21, "Açaí", "22.00", "Comida", carteira, null);
            gasto(m, 24, "Show", "65.00", "Lazer", banco, null);
        }

        // contas fixas do mês passado já pagas, como lançamentos comuns
        YearMonth anterior = mes.minusMonths(1);
        gasto(anterior, 7, "Faculdade", "389.00", "Estudos", banco, null);
        gasto(anterior, 8, "Academia", "89.90", "Saúde", banco, null);
        gasto(anterior, 10, "Ajuda em casa", "400.00", "Casa", banco, null);
        gasto(anterior, 20, "Celular", "49.90", "Contas", banco, null);
        gasto(anterior, 22, "Streaming", "27.90", "Contas", banco, null);
        // um gasto de hoje, para a cota do dia já aparecer em uso
        gasto(mes, hoje.getDayOfMonth(), "Café da tarde", "9.50", "Comida", carteira, null);

        fixa(mes, "Faculdade", "389.00", 7, "Estudos", banco);
        fixa(mes, "Ajuda em casa", "400.00", 10, "Casa", banco);
        fixa(mes, "Academia", "89.90", 8, "Saúde", banco);
        fixa(mes, "Celular", "49.90", 20, "Contas", banco);
        fixa(mes, "Streaming", "27.90", 22, "Contas", banco);

        categorias.definirLimite(categoria("Comida").id(), new BigDecimal("150.00"));
        categorias.definirLimite(categoria("Lazer").id(), new BigDecimal("120.00"));
        categorias.definirLimite(categoria("Mercado").id(), new BigDecimal("350.00"));
    }

    /** Cria a conta fixa e já paga as que venceram antes de hoje. */
    private void fixa(YearMonth mes, String nome, String valor, int dia, String categoria, long conta) {
        fixas.criar(nome, new BigDecimal(valor), dia, conta, categoria(categoria).id());
        var criadas = fixas.doMes(mes);
        long id = criadas.stream().filter(f -> f.nome().equals(nome)).findFirst().orElseThrow().id();
        gasto(mes, dia, nome, valor, categoria, conta, id);
    }

    private void gasto(YearMonth mes, int dia, String descricao, String valor, String categoria, long conta,
                       Long contaFixaId) {
        LocalDate data = mes.atDay(Math.min(dia, mes.lengthOfMonth()));
        if (data.isAfter(relogio.hoje())) {
            return;
        }
        long id = lancamentos.criar(Tipo.GASTO, descricao, new BigDecimal(valor), data, conta,
                categoria(categoria).id());
        if (contaFixaId != null) {
            fixas.registrarPagamento(contaFixaId, mes, id);
        }
    }

    private void entrada(YearMonth mes, int dia, String descricao, String valor, String categoria, long conta) {
        LocalDate data = mes.atDay(Math.min(dia, mes.lengthOfMonth()));
        if (!data.isAfter(relogio.hoje())) {
            lancamentos.criar(Tipo.ENTRADA, descricao, new BigDecimal(valor), data, conta, categoria(categoria).id());
        }
    }

    private Categoria categoria(String nome) {
        return categorias.listar().stream().filter(c -> c.nome().equals(nome)).findFirst().orElseThrow();
    }
}
