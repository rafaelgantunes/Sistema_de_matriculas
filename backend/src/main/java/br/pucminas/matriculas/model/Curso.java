package br.pucminas.matriculas.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Curso: possui um nome, um número de créditos e é constituído por diversas disciplinas. */
@Document(collection = "cursos")
public class Curso {

    @Id
    private String id;

    @Indexed(unique = true)
    private String nome;

    private int creditos;

    /** Disciplinas que constituem o curso (referências para a coleção "disciplinas"). */
    private List<String> disciplinaIds = new ArrayList<>();

    public Curso() {
    }

    public Curso(String nome, int creditos, List<String> disciplinaIds) {
        this.nome = nome;
        this.creditos = creditos;
        setDisciplinaIds(disciplinaIds);
    }

    public void adicionarDisciplina(String disciplinaId) {
        if (!disciplinaIds.contains(disciplinaId)) {
            disciplinaIds.add(disciplinaId);
        }
    }

    public void removerDisciplina(String disciplinaId) {
        disciplinaIds.remove(disciplinaId);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public int getCreditos() { return creditos; }
    public void setCreditos(int creditos) { this.creditos = creditos; }
    public List<String> getDisciplinaIds() { return disciplinaIds; }
    public void setDisciplinaIds(List<String> disciplinaIds) {
        this.disciplinaIds = disciplinaIds == null ? new ArrayList<>() : new ArrayList<>(disciplinaIds);
    }
}
