package br.pucminas.matriculas.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import br.pucminas.matriculas.exception.RegraNegocioException;

class OfertaTest {

    @Test
    void encerraInscricoesAoAtingir60Alunos() {
        Oferta oferta = new Oferta("c1", "d1", "p1");
        for (int i = 0; i < 59; i++) {
            oferta.registrarMatricula();
        }
        assertEquals(StatusOferta.ABERTA, oferta.getStatus());
        assertEquals(1, oferta.getVagasRestantes());

        oferta.registrarMatricula();

        assertEquals(60, oferta.getTotalMatriculados());
        assertEquals(StatusOferta.LOTADA, oferta.getStatus());
        assertFalse(oferta.aceitaMatriculas());
        assertThrows(RegraNegocioException.class, oferta::registrarMatricula);
    }

    @Test
    void cancelamentoReabreOfertaLotada() {
        Oferta oferta = new Oferta("c1", "d1", "p1");
        for (int i = 0; i < Oferta.MAX_ALUNOS; i++) {
            oferta.registrarMatricula();
        }
        oferta.removerMatricula();
        assertEquals(StatusOferta.ABERTA, oferta.getStatus());
        assertTrue(oferta.aceitaMatriculas());
    }

    @Test
    void consolidarComPeloMenos3AlunosDeixaAtiva() {
        Oferta oferta = new Oferta("c1", "d1", "p1");
        oferta.registrarMatricula();
        oferta.registrarMatricula();
        oferta.registrarMatricula();
        oferta.consolidar();
        assertEquals(StatusOferta.ATIVA, oferta.getStatus());
    }

    @Test
    void alternativaSoPodeSerAlocadaEmOfertaAtivaComVaga() {
        Oferta oferta = new Oferta("c1", "d1", "p1");
        assertFalse(oferta.possuiVagaParaAlternativa(), "antes do encerramento não aloca");
        for (int i = 0; i < Oferta.MAX_ALUNOS; i++) {
            oferta.registrarMatricula();
        }
        assertTrue(oferta.aceitaAlternativas(), "lotada ainda aceita alternativas em reserva");
        oferta.consolidar();
        assertFalse(oferta.possuiVagaParaAlternativa(), "ativa mas sem vaga");
        assertThrows(RegraNegocioException.class, oferta::alocarAlternativa);
    }

    @Test
    void consolidarComMenosDe3AlunosCancela() {
        Oferta oferta = new Oferta("c1", "d1", "p1");
        oferta.registrarMatricula();
        oferta.registrarMatricula();
        oferta.consolidar();
        assertEquals(StatusOferta.CANCELADA, oferta.getStatus());
    }
}
