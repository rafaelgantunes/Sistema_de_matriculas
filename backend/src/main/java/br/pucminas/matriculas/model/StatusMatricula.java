package br.pucminas.matriculas.model;

public enum StatusMatricula {
    /** Matrícula efetiva: ocupa uma vaga na disciplina e é cobrada. */
    ATIVA,
    /** Alternativa (optativa) aguardando o encerramento do período: não ocupa vaga nem é cobrada. */
    RESERVA,
    /** Cancelada pelo próprio aluno durante o período de matrículas. */
    CANCELADA,
    /** A disciplina não atingiu o mínimo de alunos e foi cancelada no encerramento do período. */
    DISCIPLINA_CANCELADA,
    /** Alternativa que não precisou ser usada (ou não havia vaga) no encerramento do período. */
    ALTERNATIVA_NAO_UTILIZADA
}
