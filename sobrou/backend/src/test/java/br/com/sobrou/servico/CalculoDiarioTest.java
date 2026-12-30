package br.com.sobrou.servico;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CalculoDiarioTest {

    private static BigDecimal d(String v) {
        return new BigDecimal(v);
    }

    @Test
    void separaContasFixasEMetaAntesDeDividirPelosDias() {
        var folga = CalculoDiario.calcular(d("1000.00"), d("300.00"), d("200.00"), d("0"), 10);
        assertEquals(d("500.00"), folga.livre());
        assertEquals(d("50.00"), folga.cotaDoDia());
        assertEquals(d("50.00"), folga.restaHoje());
    }

    @Test
    void oQueFoiGastoHojeSaiDaCotaDeHojeSemMudarACota() {
        // já gastou 20, então o saldo caiu de 1000 para 980
        var folga = CalculoDiario.calcular(d("980.00"), d("300.00"), d("200.00"), d("20.00"), 10);
        assertEquals(d("50.00"), folga.cotaDoDia());
        assertEquals(d("30.00"), folga.restaHoje());
    }

    @Test
    void semDinheiroLivreACotaEZeroENaoNegativa() {
        var folga = CalculoDiario.calcular(d("100.00"), d("300.00"), d("0"), d("0"), 10);
        assertEquals(d("0.00"), folga.cotaDoDia());
        assertEquals(d("-200.00"), folga.livre());
    }

    @Test
    void simulaOsTresResultados() {
        var folga = CalculoDiario.calcular(d("500.00"), d("0"), d("0"), d("0"), 10);
        assertEquals(CalculoDiario.Veredito.CABE_HOJE, CalculoDiario.simular(folga, d("50.00")).veredito());

        var aperta = CalculoDiario.simular(folga, d("230.00"));
        assertEquals(CalculoDiario.Veredito.APERTA, aperta.veredito());
        assertEquals(d("30.00"), aperta.depoisPorDia());

        var naoCabe = CalculoDiario.simular(folga, d("620.00"));
        assertEquals(CalculoDiario.Veredito.NAO_CABE, naoCabe.veredito());
        assertEquals(d("120.00"), naoCabe.falta());
    }

    @Test
    void ultimoDiaDoMes() {
        var folga = CalculoDiario.calcular(d("80.00"), d("0"), d("0"), d("0"), 1);
        assertEquals(d("80.00"), folga.restaHoje());
        assertEquals(CalculoDiario.Veredito.CABE_HOJE, CalculoDiario.simular(folga, d("80.00")).veredito());
    }
}
