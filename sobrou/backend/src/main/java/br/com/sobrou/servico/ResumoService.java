package br.com.sobrou.servico;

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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ResumoService {

    public record GastoCategoria(long id, String nome, String icone, String cor, BigDecimal total,
                                 BigDecimal limite) {}

    public record SaldoDia(LocalDate data, BigDecimal saldo) {}

    public record Resumo(LocalDate hoje, String mes, boolean mesAtual, BigDecimal saldo, BigDecimal entradas,
                         BigDecimal gastos, CalculoDiario.Folga folga, List<GastoCategoria> categorias,
                         List<SaldoDia> historico, List<Lancamento> recentes, List<ContaFixa> fixas,
                         boolean demo) {}

    private final LancamentoDados lancamentos;
    private final ContaDados contas;
    private final ContaFixaDados fixas;
    private final CategoriaDados categorias;
    private final ConfigDados config;
    private final Relogio relogio;

    public ResumoService(LancamentoDados lancamentos, ContaDados contas, ContaFixaDados fixas,
                         CategoriaDados categorias, ConfigDados config, Relogio relogio) {
        this.lancamentos = lancamentos;
        this.contas = contas;
        this.fixas = fixas;
        this.categorias = categorias;
        this.config = config;
        this.relogio = relogio;
    }

    public Resumo resumo(YearMonth mes) {
        LocalDate hoje = relogio.hoje();
        YearMonth atual = YearMonth.from(hoje);
        List<Lancamento> doMes = lancamentos.entre(mes.atDay(1), mes.atEndOfMonth());

        return new Resumo(hoje, mes.toString(), mes.equals(atual), saldoEm(hoje),
                somar(doMes, Tipo.ENTRADA), somar(doMes, Tipo.GASTO),
                folga(), porCategoria(doMes), historico(mes, hoje, doMes),
                doMes.stream().limit(6).toList(), fixas.doMes(atual),
                config.ler("demo").isPresent());
    }

    public CalculoDiario.Folga folga() {
        LocalDate hoje = relogio.hoje();
        YearMonth mes = YearMonth.from(hoje);
        BigDecimal emAberto = fixas.doMes(mes).stream()
                .filter(f -> !f.paga())
                .map(ContaFixa::valor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        // conta fixa paga hoje não conta como gasto do dia: ela já estava separada
        BigDecimal gastoHoje = lancamentos.entre(hoje, hoje).stream()
                .filter(l -> l.tipo() == Tipo.GASTO && !l.fixa())
                .map(Lancamento::valor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int dias = mes.lengthOfMonth() - hoje.getDayOfMonth() + 1;
        return CalculoDiario.calcular(saldoEm(hoje), emAberto, config.meta(), gastoHoje, dias);
    }

    private BigDecimal saldoEm(LocalDate data) {
        BigDecimal inicial = contas.listar().stream()
                .map(Conta::saldoInicial)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return inicial.add(lancamentos.resultadoAte(data));
    }

    private List<GastoCategoria> porCategoria(List<Lancamento> doMes) {
        List<GastoCategoria> lista = new ArrayList<>();
        for (Categoria c : categorias.listar()) {
            if (c.tipo() != Tipo.GASTO) {
                continue;
            }
            BigDecimal total = doMes.stream()
                    .filter(l -> l.categoriaId() == c.id())
                    .map(Lancamento::valor)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (total.signum() > 0 || c.limiteMensal() != null) {
                lista.add(new GastoCategoria(c.id(), c.nome(), c.icone(), c.cor(), total, c.limiteMensal()));
            }
        }
        lista.sort(Comparator.comparing(GastoCategoria::total).reversed());
        return lista;
    }

    /** Saldo no fim de cada dia do mês, até hoje. */
    private List<SaldoDia> historico(YearMonth mes, LocalDate hoje, List<Lancamento> doMes) {
        List<SaldoDia> dias = new ArrayList<>();
        if (mes.atDay(1).isAfter(hoje)) {
            return dias;
        }
        BigDecimal saldo = saldoEm(mes.atDay(1).minusDays(1));
        LocalDate fim = mes.atEndOfMonth().isAfter(hoje) ? hoje : mes.atEndOfMonth();
        for (LocalDate dia = mes.atDay(1); !dia.isAfter(fim); dia = dia.plusDays(1)) {
            for (Lancamento l : doMes) {
                if (l.data().equals(dia)) {
                    saldo = l.tipo() == Tipo.ENTRADA ? saldo.add(l.valor()) : saldo.subtract(l.valor());
                }
            }
            dias.add(new SaldoDia(dia, saldo));
        }
        return dias;
    }

    private static BigDecimal somar(List<Lancamento> lista, Tipo tipo) {
        return lista.stream()
                .filter(l -> l.tipo() == tipo)
                .map(Lancamento::valor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
