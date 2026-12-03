package br.pucminas.matriculas.model;

import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Funcionário da secretaria. Gera o currículo de cada semestre e mantém
 * as informações de cursos, disciplinas, professores e alunos.
 */
@Document(collection = "secretarios")
public class Secretario extends Usuario {

    public Secretario() {
    }

    public Secretario(String nome, String email, String login, String senhaHash) {
        super(nome, email, login, senhaHash);
    }

    @Override
    public Perfil getPerfil() {
        return Perfil.SECRETARIA;
    }
}
