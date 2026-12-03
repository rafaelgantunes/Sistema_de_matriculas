package br.pucminas.matriculas.dto;

import java.time.LocalDateTime;

import br.pucminas.matriculas.model.TipoMatricula;

/** Aluno matriculado em uma oferta (visão do professor). */
public record AlunoMatriculadoResponse(
        String matriculaId,
        String alunoId,
        String nome,
        String matricula,
        String email,
        TipoMatricula tipo,
        LocalDateTime dataMatricula) {
}
