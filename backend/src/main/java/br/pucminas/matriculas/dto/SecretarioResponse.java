package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Secretario;

public record SecretarioResponse(String id, String nome, String email, String login) {

    public static SecretarioResponse from(Secretario s) {
        return new SecretarioResponse(s.getId(), s.getNome(), s.getEmail(), s.getLogin());
    }
}
