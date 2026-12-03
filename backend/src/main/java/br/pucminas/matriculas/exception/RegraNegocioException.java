package br.pucminas.matriculas.exception;

/** Violação de uma regra de negócio (ex.: limite de disciplinas, período fechado, disciplina lotada). */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
