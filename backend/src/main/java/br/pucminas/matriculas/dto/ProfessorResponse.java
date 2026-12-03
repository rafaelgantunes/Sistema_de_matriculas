package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Professor;

public record ProfessorResponse(String id, String nome, String email, String login, String departamento) {

    public static ProfessorResponse from(Professor p) {
        return new ProfessorResponse(p.getId(), p.getNome(), p.getEmail(), p.getLogin(), p.getDepartamento());
    }
}
