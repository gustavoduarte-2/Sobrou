package br.com.sobrou.servico;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * A conta principal do app, sem banco nem tela, para ser fácil de testar.
 *
 * livre = saldo - contas fixas em aberto - meta de guardar
 * cota do dia = (livre + o que já gastou hoje) / dias que faltam no mês
 * resta hoje = cota do dia - o que já gastou hoje
 */
public final class CalculoDiario {

    public enum Veredito { CABE_HOJE, APERTA, NAO_CABE }

    public record Folga(BigDecimal saldo, BigDecimal fixasEmAberto, BigDecimal meta, BigDecimal livre,
                        int diasRestantes, BigDecimal cotaDoDia, BigDecimal gastoHoje, BigDecimal restaHoje) {}

    public record Simulacao(Veredito veredito, BigDecimal antesPorDia, BigDecimal depoisPorDia,
                            BigDecimal falta, String frase) {}

    private CalculoDiario() {}

    public static Folga calcular(BigDecimal saldo, BigDecimal fixasEmAberto, BigDecimal meta,
                                 BigDecimal gastoHoje, int diasRestantes) {
        BigDecimal livre = saldo.subtract(fixasEmAberto).subtract(meta);
        BigDecimal cota = dividir(livre.add(gastoHoje), diasRestantes);
        return new Folga(saldo, fixasEmAberto, meta, livre, diasRestantes, cota, gastoHoje,
                cota.subtract(gastoHoje));
    }

    public static Simulacao simular(Folga folga, BigDecimal valor) {
        int proximos = folga.diasRestantes() - 1;
        BigDecimal antes = dividir(folga.livre(), proximos);
        BigDecimal depois = dividir(folga.livre().subtract(valor), proximos);

        if (valor.compareTo(folga.livre()) > 0) {
            BigDecimal falta = valor.subtract(folga.livre().max(BigDecimal.ZERO));
            return new Simulacao(Veredito.NAO_CABE, antes, depois, falta,
                    "Não cabe neste mês. Faltam " + reais(falta) + ".");
        }
        if (valor.compareTo(folga.restaHoje()) <= 0) {
            return new Simulacao(Veredito.CABE_HOJE, antes, antes, BigDecimal.ZERO,
                    "Pode comprar: cabe no que sobrou para hoje.");
        }
        return new Simulacao(Veredito.APERTA, antes, depois, BigDecimal.ZERO,
                "Cabe no mês, mas aperta: nos próximos dias você teria " + reais(depois) + " por dia.");
    }

    /** Divide arredondando para baixo; nunca devolve cota negativa. */
    private static BigDecimal dividir(BigDecimal valor, int dias) {
        if (dias <= 0 || valor.signum() <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return valor.divide(BigDecimal.valueOf(dias), 2, RoundingMode.DOWN);
    }

    static String reais(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(new Locale("pt", "BR")).format(valor).replace('\u00a0', ' ');
    }
}
