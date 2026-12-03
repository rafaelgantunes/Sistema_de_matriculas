package br.pucminas.matriculas.model;

/** Ciclo de vida do currículo semestral. */
public enum StatusCurriculo {
    /** Secretaria ainda está montando as ofertas; alunos não podem se matricular. */
    EM_ELABORACAO,
    /** Período de matrículas aberto: alunos podem se matricular e cancelar matrículas. */
    MATRICULAS_ABERTAS,
    /** Período encerrado: ofertas consolidadas como ativas ou canceladas. */
    MATRICULAS_ENCERRADAS
}
