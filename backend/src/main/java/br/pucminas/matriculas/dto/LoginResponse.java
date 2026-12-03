package br.pucminas.matriculas.dto;

/** Resposta do login: token JWT a ser enviado no cabeçalho Authorization (Bearer) e dados do usuário. */
public record LoginResponse(String token, long expiraEmSegundos, UsuarioResponse usuario) {
}
