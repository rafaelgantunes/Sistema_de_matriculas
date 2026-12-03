package br.pucminas.matriculas.model;

/** Situação de uma oferta de disciplina no semestre. */
public enum StatusOferta {
    /** Aceitando matrículas (menos de 60 alunos). */
    ABERTA,
    /** Atingiu 60 alunos: inscrições encerradas (reabre se alguém cancelar durante o período). */
    LOTADA,
    /** Período encerrado com pelo menos 3 alunos: a disciplina vai ocorrer. */
    ATIVA,
    /** Período encerrado com menos de 3 alunos: a disciplina não vai ocorrer. */
    CANCELADA
}
