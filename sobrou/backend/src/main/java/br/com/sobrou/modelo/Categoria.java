package br.com.sobrou.modelo;

import java.math.BigDecimal;

public record Categoria(long id, String nome, Tipo tipo, String icone, String cor, String palavras,
                        BigDecimal limiteMensal) {}
