package br.pucminas.matriculas.model;

/** Tipo da matrícula e o limite de disciplinas por aluno em cada semestre. */
public enum TipoMatricula {
    /** 1ª opção: até 4 disciplinas. */
    OBRIGATORIA(4),
    /** Alternativas: até 2 disciplinas. */
    OPTATIVA(2);

    private final int limitePorSemestre;

    TipoMatricula(int limitePorSemestre) {
        this.limitePorSemestre = limitePorSemestre;
    }

    public int getLimitePorSemestre() {
        return limitePorSemestre;
    }
}
