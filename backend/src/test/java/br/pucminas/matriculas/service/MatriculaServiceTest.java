package br.pucminas.matriculas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.access.AccessDeniedException;

import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.integration.SistemaCobrancas;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.Oferta;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CurriculoRepository;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.OfertaRepository;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MatriculaServiceTest {

    private static final LocalDate HOJE = LocalDate.of(2027, 1, 15);

    @Mock MatriculaRepository matriculaRepository;
    @Mock OfertaRepository ofertaRepository;
    @Mock CurriculoRepository curriculoRepository;
    @Mock AlunoRepository alunoRepository;
    @Mock DisciplinaRepository disciplinaRepository;
    @Mock CursoRepository cursoRepository;
    @Mock OfertaAssembler ofertaAssembler;
    @Mock SistemaCobrancas sistemaCobrancas;

    private MatriculaService service;
    private Aluno aluno;
    private Curriculo curriculo;
    private Oferta oferta;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(HOJE.atStartOfDay(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
        service = new MatriculaService(matriculaRepository, ofertaRepository, curriculoRepository, alunoRepository,
                disciplinaRepository, cursoRepository, ofertaAssembler, sistemaCobrancas, clock);

        aluno = new Aluno("Aluno Teste", "a@a.com", "aluno", "hash", "2026001", "curso1");
        aluno.setId("aluno1");
        Curso curso = new Curso("Engenharia de Software", 240, List.of("disc1"));
        curso.setId("curso1");
        curriculo = new Curriculo("2027/1", new PeriodoMatricula(HOJE.minusDays(5), HOJE.plusDays(5)));
        curriculo.setId("cur1");
        curriculo.abrirMatriculas();
        oferta = new Oferta("cur1", "disc1", "prof1");
        oferta.setId("of1");

        when(alunoRepository.findById("aluno1")).thenReturn(Optional.of(aluno));
        when(cursoRepository.findById("curso1")).thenReturn(Optional.of(curso));
        when(ofertaRepository.findById("of1")).thenReturn(Optional.of(oferta));
        when(curriculoRepository.findById("cur1")).thenReturn(Optional.of(curriculo));
        when(matriculaRepository.save(any(Matricula.class))).thenAnswer(inv -> inv.getArgument(0));
        when(disciplinaRepository.findAllById(anyList())).thenReturn(List.of(disciplina()));
    }

    @Test
    void primeiraOpcaoOcupaVagaENotificaCobrancas() {
        var resposta = service.matricular("aluno1", new MatriculaRequest("of1", TipoMatricula.OBRIGATORIA));

        assertEquals(StatusMatricula.ATIVA, resposta.status());
        assertEquals(1, oferta.getTotalMatriculados());
        verify(ofertaRepository).save(oferta);
        verify(sistemaCobrancas).notificarInscricao(eq(aluno), eq(curriculo), anyList());
    }

    @Test
    void alternativaFicaEmReservaSemOcuparVaga() {
        var resposta = service.matricular("aluno1", new MatriculaRequest("of1", TipoMatricula.OPTATIVA));

        assertEquals(StatusMatricula.RESERVA, resposta.status());
        assertEquals(0, oferta.getTotalMatriculados());
        verify(ofertaRepository, never()).save(any());
    }

    @Test
    void alternativaPodeSerEscolhidaEmDisciplinaLotada() {
        for (int i = 0; i < Oferta.MAX_ALUNOS; i++) {
            oferta.registrarMatricula();
        }
        var resposta = service.matricular("aluno1", new MatriculaRequest("of1", TipoMatricula.OPTATIVA));
        assertEquals(StatusMatricula.RESERVA, resposta.status());
    }

    @Test
    void naoPermiteDisciplinaForaDoCursoDoAluno() {
        oferta.setDisciplinaId("discDeOutroCurso");

        assertThrows(RegraNegocioException.class,
                () -> service.matricular("aluno1", new MatriculaRequest("of1", TipoMatricula.OBRIGATORIA)));
        verify(matriculaRepository, never()).save(any());
    }

    @Test
    void naoPermiteQuintaPrimeiraOpcao() {
        when(matriculaRepository.countByAlunoIdAndCurriculoIdAndTipoAndStatusIn(
                "aluno1", "cur1", TipoMatricula.OBRIGATORIA, Matricula.VIGENTES)).thenReturn(4L);

        assertThrows(RegraNegocioException.class,
                () -> service.matricular("aluno1", new MatriculaRequest("of1", TipoMatricula.OBRIGATORIA)));
        verify(ofertaRepository, never()).save(any());
    }

    @Test
    void naoPermiteTerceiraAlternativa() {
        when(matriculaRepository.countByAlunoIdAndCurriculoIdAndTipoAndStatusIn(
                "aluno1", "cur1", TipoMatricula.OPTATIVA, Matricula.VIGENTES)).thenReturn(2L);

        assertThrows(RegraNegocioException.class,
                () -> service.matricular("aluno1", new MatriculaRequest("of1", TipoMatricula.OPTATIVA)));
    }

    @Test
    void naoPermiteMatriculaDuplicada() {
        when(matriculaRepository.existsByAlunoIdAndOfertaIdAndStatusIn("aluno1", "of1", Matricula.VIGENTES))
                .thenReturn(true);

        assertThrows(RegraNegocioException.class,
                () -> service.matricular("aluno1", new MatriculaRequest("of1", TipoMatricula.OBRIGATORIA)));
    }

    @Test
    void naoPermitePrimeiraOpcaoEmDisciplinaLotada() {
        for (int i = 0; i < Oferta.MAX_ALUNOS; i++) {
            oferta.registrarMatricula();
        }
        assertThrows(RegraNegocioException.class,
                () -> service.matricular("aluno1", new MatriculaRequest("of1", TipoMatricula.OBRIGATORIA)));
    }

    @Test
    void naoPermiteMatriculaForaDoPeriodo() {
        curriculo.setPeriodoMatricula(new PeriodoMatricula(HOJE.plusDays(1), HOJE.plusDays(10)));

        assertThrows(RegraNegocioException.class,
                () -> service.matricular("aluno1", new MatriculaRequest("of1", TipoMatricula.OBRIGATORIA)));
    }

    @Test
    void cancelamentoDePrimeiraOpcaoLiberaVagaENotificaCobrancas() {
        oferta.registrarMatricula();
        Matricula matricula = new Matricula("aluno1", "of1", "cur1", TipoMatricula.OBRIGATORIA);
        matricula.setId("m1");
        when(matriculaRepository.findById("m1")).thenReturn(Optional.of(matricula));

        service.cancelar("aluno1", "m1");

        assertEquals(StatusMatricula.CANCELADA, matricula.getStatus());
        assertEquals(0, oferta.getTotalMatriculados());
        verify(sistemaCobrancas).notificarInscricao(eq(aluno), eq(curriculo), anyList());
    }

    @Test
    void cancelamentoDeAlternativaNaoAlteraVagas() {
        oferta.registrarMatricula();
        Matricula alternativa = new Matricula("aluno1", "of1", "cur1", TipoMatricula.OPTATIVA);
        alternativa.setId("m2");
        when(matriculaRepository.findById("m2")).thenReturn(Optional.of(alternativa));

        service.cancelar("aluno1", "m2");

        assertEquals(StatusMatricula.CANCELADA, alternativa.getStatus());
        assertEquals(1, oferta.getTotalMatriculados());
        verify(ofertaRepository, never()).save(any());
    }

    @Test
    void alunoNaoCancelaMatriculaDeOutroAluno() {
        Matricula matricula = new Matricula("outroAluno", "of1", "cur1", TipoMatricula.OBRIGATORIA);
        when(matriculaRepository.findById("m1")).thenReturn(Optional.of(matricula));

        assertThrows(AccessDeniedException.class, () -> service.cancelar("aluno1", "m1"));
    }

    private Disciplina disciplina() {
        Disciplina d = new Disciplina("ES101", "Algoritmos", 4, new BigDecimal("850.00"));
        d.setId("disc1");
        return d;
    }
}
