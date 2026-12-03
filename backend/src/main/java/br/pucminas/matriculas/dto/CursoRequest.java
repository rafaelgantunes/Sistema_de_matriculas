package br.pucminas.matriculas.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CursoRequest(
        @NotBlank(message = "Informe o nome do curso.") String nome,
        @Positive(message = "O número de créditos deve ser positivo.") int creditos,
        List<String> disciplinaIds) {
}
