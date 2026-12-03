package br.pucminas.matriculas.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import br.pucminas.matriculas.exception.RegraNegocioException;

class CurriculoTest {

    private final LocalDate inicio = LocalDate.of(2027, 1, 10);
    private final LocalDate fim = LocalDate.of(2027, 1, 31);

    @Test
    void soPermiteMatriculaComPeriodoAbertoEDentroDasDatas() {
        Curriculo curriculo = new Curriculo("2027/1", new PeriodoMatricula(inicio, fim));
        assertFalse(curriculo.permiteMatricula(inicio), "em elaboração não permite");

        curriculo.abrirMatriculas();
        assertTrue(curriculo.permiteMatricula(inicio));
        assertTrue(curriculo.permiteMatricula(fim));
        assertFalse(curriculo.permiteMatricula(inicio.minusDays(1)));
        assertFalse(curriculo.permiteMatricula(fim.plusDays(1)));

        curriculo.encerrarMatriculas();
        assertEquals(StatusCurriculo.MATRICULAS_ENCERRADAS, curriculo.getStatus());
        assertFalse(curriculo.permiteMatricula(inicio));
    }

    @Test
    void periodoExpiraDepoisDaDataDeFim() {
        Curriculo curriculo = new Curriculo("2027/1", new PeriodoMatricula(inicio, fim));
        curriculo.abrirMatriculas();
        assertFalse(curriculo.periodoExpirado(fim), "no último dia ainda está aberto");
        assertTrue(curriculo.periodoExpirado(fim.plusDays(1)));

        curriculo.encerrarMatriculas();
        assertFalse(curriculo.periodoExpirado(fim.plusDays(1)), "já encerrado não expira de novo");
    }

    @Test
    void naoEncerraCurriculoQueNaoFoiAberto() {
        Curriculo curriculo = new Curriculo("2027/1", new PeriodoMatricula(inicio, fim));
        assertThrows(RegraNegocioException.class, curriculo::encerrarMatriculas);
    }

    @Test
    void periodoComFimAntesDoInicioEhInvalido() {
        assertThrows(RegraNegocioException.class, () -> new PeriodoMatricula(fim, inicio));
    }
}
