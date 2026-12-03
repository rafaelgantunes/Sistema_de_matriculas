package br.pucminas.matriculas.model;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Aluno da universidade. Pode se matricular em disciplinas durante o período de matrículas. */
@Document(collection = "alunos")
public class Aluno extends Usuario {

    /** Número de matrícula (registro acadêmico) do aluno. */
    @Indexed(unique = true)
    private String matricula;

    /** Curso ao qual o aluno pertence. */
    private String cursoId;

    public Aluno() {
    }

    public Aluno(String nome, String email, String login, String senhaHash, String matricula, String cursoId) {
        super(nome, email, login, senhaHash);
        this.matricula = matricula;
        this.cursoId = cursoId;
    }

    @Override
    public Perfil getPerfil() {
        return Perfil.ALUNO;
    }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }
    public String getCursoId() { return cursoId; }
    public void setCursoId(String cursoId) { this.cursoId = cursoId; }
}
