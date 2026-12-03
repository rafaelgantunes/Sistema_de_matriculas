package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Dados para cadastrar/editar um usuário da secretaria. Na edição, a senha é opcional. */
public record SecretarioRequest(
        @NotBlank(message = "Informe o nome.") String nome,
        @Email(message = "E-mail inválido.") String email,
        @NotBlank(message = "Informe o login.") @Size(min = 3, message = "O login deve ter ao menos 3 caracteres.") String login,
        String senha) {
}
