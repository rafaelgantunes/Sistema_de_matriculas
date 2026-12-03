package br.pucminas.matriculas.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record DisciplinaRequest(
        @NotBlank(message = "Informe o código.") String codigo,
        @NotBlank(message = "Informe o nome.") String nome,
        @Positive(message = "O número de créditos deve ser positivo.") int creditos,
        @NotNull(message = "Informe o valor.") @PositiveOrZero(message = "O valor não pode ser negativo.") BigDecimal valor) {
}
