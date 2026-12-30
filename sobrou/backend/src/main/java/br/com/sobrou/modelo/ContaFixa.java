package br.com.sobrou.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Conta fixa vista dentro de um mês: já com a data de vencimento e se foi paga. */
public record ContaFixa(long id, String nome, BigDecimal valor, int diaVencimento, long contaId,
                        long categoriaId, String icone, String cor, LocalDate vencimento, boolean paga) {}
