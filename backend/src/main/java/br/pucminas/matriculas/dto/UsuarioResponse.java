package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.model.Usuario;

public record UsuarioResponse(String id, String nome, String email, String login, Perfil perfil) {

    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail(),
                usuario.getLogin(), usuario.getPerfil());
    }
}
