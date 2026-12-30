package br.com.sobrou.web;

import br.com.sobrou.modelo.Tipo;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Formato do que a tela envia. As anotações recusam dados errados. */
public final class Pedidos {

    public record NovoLancamento(
            @NotNull(message = "Informe se é gasto ou entrada.") Tipo tipo,
            @NotBlank(message = "Escreva uma descrição.") @Size(max = 80, message = "Descrição muito longa.") String descricao,
            @NotNull(message = "Informe o valor.") @DecimalMin(value = "0.01", message = "O valor precisa ser maior que zero.")
            @Digits(integer = 10, fraction = 2, message = "Valor inválido.") BigDecimal valor,
            @NotNull(message = "Informe a data.") LocalDate data,
            @NotNull(message = "Escolha uma conta.") Long contaId,
            @NotNull(message = "Escolha uma categoria.") Long categoriaId) {}

    public record Frase(@NotBlank(message = "Escreva o que aconteceu.") @Size(max = 200, message = "Frase muito longa.") String frase) {}

    public record NovaContaFixa(
            @NotBlank(message = "Dê um nome.") @Size(max = 40, message = "Nome muito longo.") String nome,
            @NotNull(message = "Informe o valor.") @DecimalMin(value = "0.01", message = "O valor precisa ser maior que zero.")
            @Digits(integer = 10, fraction = 2, message = "Valor inválido.") BigDecimal valor,
            @Min(value = 1, message = "O dia vai de 1 a 31.") @Max(value = 31, message = "O dia vai de 1 a 31.") int diaVencimento,
            @NotNull(message = "Escolha uma conta.") Long contaId,
            @NotNull(message = "Escolha uma categoria.") Long categoriaId) {}

    public record DadosConta(
            @NotBlank(message = "Dê um nome.") @Size(max = 40, message = "Nome muito longo.") String nome,
            @NotNull(message = "Informe o saldo.") @Digits(integer = 10, fraction = 2, message = "Valor inválido.") BigDecimal saldoInicial) {}

    public record Limite(
            @DecimalMin(value = "0.01", message = "O limite precisa ser maior que zero.")
            @Digits(integer = 10, fraction = 2, message = "Valor inválido.") BigDecimal limite) {}

    public record Meta(
            @NotNull(message = "Informe o valor.") @DecimalMin(value = "0", message = "A meta não pode ser negativa.")
            @Digits(integer = 10, fraction = 2, message = "Valor inválido.") BigDecimal valor) {}

    private Pedidos() {}
}
