package br.pucminas.matriculas.dto;

public record AlunoResponse(
        String id,
        String nome,
        String email,
        String login,
        String matricula,
        String cursoId,
        String cursoNome) {
}
