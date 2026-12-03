package br.pucminas.matriculas.model;

public enum StatusMatricula {
    /** Matrícula válida. */
    ATIVA,
    /** Cancelada pelo próprio aluno durante o período de matrículas. */
    CANCELADA,
    /** A disciplina não atingiu o mínimo de alunos e foi cancelada no encerramento do período. */
    DISCIPLINA_CANCELADA
}
