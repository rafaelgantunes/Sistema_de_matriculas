package br.pucminas.matriculas.integration;

import java.util.List;

import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.ItemCobranca;

/**
 * Porta de integração com o Sistema de Cobranças (sistema externo à universidade).
 * O Sistema de Matrículas o notifica sempre que a inscrição de um aluno em um semestre
 * muda, para que o aluno seja cobrado pelas disciplinas daquele semestre.
 */
public interface SistemaCobrancas {

    /**
     * Notifica as disciplinas pelas quais o aluno deve ser cobrado no semestre.
     * Cada notificação substitui a anterior do mesmo aluno/semestre (lista vazia = nada a cobrar).
     */
    void notificarInscricao(Aluno aluno, Curriculo curriculo, List<ItemCobranca> disciplinas);
}
