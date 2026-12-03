package br.pucminas.matriculas.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CurriculoRequest(
        @NotBlank(message = "Informe o semestre.")
        @Pattern(regexp = "\\d{4}/[12]", message = "Use o formato AAAA/1 ou AAAA/2.") String semestre,
        @NotNull(message = "Informe a data de início das matrículas.") LocalDate dataInicio,
        @NotNull(message = "Informe a data de fim das matrículas.") LocalDate dataFim) {
}
