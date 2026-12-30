package br.com.sobrou.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Lancamento(long id, Tipo tipo, String descricao, BigDecimal valor, LocalDate data,
                         long contaId, String conta, long categoriaId, String categoria,
                         String icone, String cor, boolean fixa) {}
