package br.com.sobrou.modelo;

import java.math.BigDecimal;

public record Conta(long id, String nome, BigDecimal saldoInicial, BigDecimal saldo) {}
