package br.pucminas.matriculas.model;

import org.springframework.data.mongodb.core.mapping.Document;

/** Professor. Leciona ofertas de disciplinas e consulta os alunos matriculados nelas. */
@Document(collection = "professores")
public class Professor extends Usuario {

    private String departamento;

    public Professor() {
    }

    public Professor(String nome, String email, String login, String senhaHash, String departamento) {
        super(nome, email, login, senhaHash);
        this.departamento = departamento;
    }

    @Override
    public Perfil getPerfil() {
        return Perfil.PROFESSOR;
    }

    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }
}
