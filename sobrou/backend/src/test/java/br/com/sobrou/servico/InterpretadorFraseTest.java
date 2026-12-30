package br.com.sobrou.servico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import br.com.sobrou.modelo.Categoria;
import br.com.sobrou.modelo.Conta;
import br.com.sobrou.modelo.Tipo;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class InterpretadorFraseTest {
    private static final LocalDate HOJE = LocalDate.of(2027, 1, 12);
    private static final List<Categoria> CATEGORIAS = List.of(
            categoria(1, "Mercado", Tipo.GASTO, "mercado,padaria"),
            categoria(2, "Comida", Tipo.GASTO, "pizza,lanche"),
            categoria(3, "Outros", Tipo.GASTO, ""),
            categoria(4, "Salário", Tipo.ENTRADA, "salário,bolsa"),
            categoria(5, "Outras entradas", Tipo.ENTRADA, "pix"));
    private static final List<Conta> CONTAS = List.of(
            new Conta(10, "Banco", BigDecimal.ZERO, BigDecimal.ZERO),
            new Conta(20, "Carteira", BigDecimal.ZERO, BigDecimal.ZERO));

    private static Categoria categoria(long id, String nome, Tipo tipo, String palavras) {
        return new Categoria(id, nome, tipo, "outros", "#000000", palavras, null);
    }

    private static InterpretadorFrase.Rascunho ler(String frase) {
        return InterpretadorFrase.interpretar(frase, HOJE, CATEGORIAS, CONTAS);
    }

    @Test
    void gastoSimplesComData() {
        var r = ler("gastei 25,90 no mercado ontem");
        assertEquals(Tipo.GASTO, r.tipo());
        assertEquals(new BigDecimal("25.90"), r.valor());
        assertEquals(HOJE.minusDays(1), r.data());
        assertEquals(1L, r.categoriaId());
        assertEquals("Mercado", r.descricao());
    }

    @Test
    void entradaComDiaDoMesEMilhar() {
        var r = ler("recebi 1.600 de bolsa dia 5");
        assertEquals(Tipo.ENTRADA, r.tipo());
        assertEquals(new BigDecimal("1600.00"), r.valor());
        assertEquals(LocalDate.of(2027, 1, 5), r.data());
        assertEquals(4L, r.categoriaId());
    }

    @Test
    void diaMaiorQueHojeEDoMesPassado() {
        assertEquals(LocalDate.of(2026, 12, 20), ler("paguei 10 dia 20").data());
        assertEquals(LocalDate.of(2026, 12, 31), ler("paguei 10 em 31/12").data());
    }

    @Test
    void escolheOValorEmReaisENaoAQuantidade() {
        var r = ler("comprei 2 pizzas por 60 reais na carteira");
        assertEquals(new BigDecimal("60.00"), r.valor());
        assertEquals(20L, r.contaId());
        assertEquals(2L, r.categoriaId());
        assertEquals("2 pizzas", r.descricao());
    }

    @Test
    void entendeMil() {
        assertEquals(new BigDecimal("2000.00"), ler("recebi 2 mil de pix").valor());
    }

    @Test
    void semValorOuCategoriaAvisaEmVezDeInventar() {
        var r = ler("comprei um negócio");
        assertNull(r.valor());
        assertEquals(3L, r.categoriaId());
        assertEquals(2, r.avisos().size());
    }

    @Test
    void dataImpossivelAvisa() {
        var r = ler("gastei 10 em 31/02");
        assertEquals(HOJE, r.data());
        assertFalse(r.avisos().isEmpty());
    }
}
