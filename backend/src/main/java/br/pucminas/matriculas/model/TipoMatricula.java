package br.pucminas.matriculas.model;

/** Tipo da matrícula e o limite de disciplinas por aluno em cada semestre. */
public enum TipoMatricula {
    /** 1ª opção: até 4 disciplinas. Ocupa vaga imediatamente. */
    OBRIGATORIA(4),
    /**
     * Alternativa (optativa): até 2 disciplinas. Fica em reserva e só é usada, no encerramento
     * do período, para substituir uma 1ª opção cuja disciplina foi cancelada.
     */
    OPTATIVA(2);

    private final int limitePorSemestre;

    TipoMatricula(int limitePorSemestre) {
        this.limitePorSemestre = limitePorSemestre;
    }

    public int getLimitePorSemestre() {
        return limitePorSemestre;
    }

    /** Situação inicial de uma matrícula deste tipo. */
    public StatusMatricula statusInicial() {
        return this == OBRIGATORIA ? StatusMatricula.ATIVA : StatusMatricula.RESERVA;
    }
}
