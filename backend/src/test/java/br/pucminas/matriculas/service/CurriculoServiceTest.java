package br.pucminas.matriculas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import br.pucminas.matriculas.dto.EncerramentoResponse;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.Oferta;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.StatusOferta;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CurriculoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.OfertaRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;

/** Encerramento do período: consolidação das ofertas e uso das alternativas. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CurriculoServiceTest {

    @Mock CurriculoRepository curriculoRepository;
    @Mock OfertaRepository ofertaRepository;
    @Mock DisciplinaRepository disciplinaRepository;
    @Mock ProfessorRepository professorRepository;
    @Mock MatriculaRepository matriculaRepository;
    @Mock AlunoRepository alunoRepository;
    @Mock OfertaAssembler ofertaAssembler;
    @Mock MatriculaService matriculaService;

    private CurriculoService service;
    private Curriculo curriculo;
    private Oferta ofertaCheia;      // 3 alunos -> ATIVA
    private Oferta ofertaVazia;      // 1 aluno  -> CANCELADA
    private Oferta ofertaAlternativa; // 3 alunos -> ATIVA, recebe alternativa
    private final List<Matricula> todas = new ArrayList<>();

    @BeforeEach
    void setUp() {
        service = new CurriculoService(curriculoRepository, ofertaRepository, disciplinaRepository,
                professorRepository, matriculaRepository, alunoRepository, ofertaAssembler, matriculaService);

        curriculo = new Curriculo("2027/1", new PeriodoMatricula(LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31)));
        curriculo.setId("cur1");
        curriculo.abrirMatriculas();

        ofertaCheia = oferta("ofCheia", 3);
        ofertaVazia = oferta("ofVazia", 1);
        ofertaAlternativa = oferta("ofAlt", 3);

        when(curriculoRepository.findById("cur1")).thenReturn(Optional.of(curriculo));
        when(curriculoRepository.save(any(Curriculo.class))).thenAnswer(inv -> inv.getArgument(0));
        when(ofertaRepository.findByCurriculoId("cur1")).thenReturn(List.of(ofertaCheia, ofertaVazia, ofertaAlternativa));
        Aluno aluno = new Aluno("Aluno", "a@a", "a", "h", "1", "c");
        aluno.setId("aluno1");
        when(alunoRepository.findAllById(anyIterable())).thenReturn(List.of(aluno));
    }

    @Test
    void ofertaComMenosDe3AlunosEhCanceladaEAlternativaSubstituiAPrimeiraOpcao() {
        Matricula primeiraOpcao = new Matricula("aluno1", "ofVazia", "cur1", TipoMatricula.OBRIGATORIA);
        Matricula alternativa = new Matricula("aluno1", "ofAlt", "cur1", TipoMatricula.OPTATIVA);
        when(matriculaRepository.findByOfertaIdAndStatus("ofVazia", StatusMatricula.ATIVA)).thenReturn(List.of(primeiraOpcao));
        when(matriculaRepository.findByCurriculoIdAndStatusOrderByDataMatriculaAsc("cur1", StatusMatricula.RESERVA))
                .thenReturn(List.of(alternativa));

        EncerramentoResponse r = service.encerrarMatriculas("cur1");

        assertEquals(StatusOferta.ATIVA, ofertaCheia.getStatus());
        assertEquals(StatusOferta.CANCELADA, ofertaVazia.getStatus());
        assertEquals(StatusMatricula.DISCIPLINA_CANCELADA, primeiraOpcao.getStatus());
        assertEquals(StatusMatricula.ATIVA, alternativa.getStatus());
        assertEquals(4, ofertaAlternativa.getTotalMatriculados());
        assertEquals(2, r.ofertasAtivas());
        assertEquals(1, r.ofertasCanceladas());
        assertEquals(1, r.alternativasUtilizadas());
        assertEquals(0, r.alternativasNaoUtilizadas());
        verify(matriculaService, times(1)).notificarSistemaCobrancas(any(Aluno.class), eq(curriculo));
    }

    @Test
    void alternativaNaoEhUsadaSeNenhumaPrimeiraOpcaoFoiCancelada() {
        Matricula alternativa = new Matricula("aluno1", "ofAlt", "cur1", TipoMatricula.OPTATIVA);
        when(matriculaRepository.findByCurriculoIdAndStatusOrderByDataMatriculaAsc("cur1", StatusMatricula.RESERVA))
                .thenReturn(List.of(alternativa));

        EncerramentoResponse r = service.encerrarMatriculas("cur1");

        assertEquals(StatusMatricula.ALTERNATIVA_NAO_UTILIZADA, alternativa.getStatus());
        assertEquals(3, ofertaAlternativa.getTotalMatriculados());
        assertEquals(0, r.alternativasUtilizadas());
        assertEquals(1, r.alternativasNaoUtilizadas());
    }

    @Test
    void alternativaEmDisciplinaCanceladaNaoEhUsada() {
        Matricula primeiraOpcao = new Matricula("aluno1", "ofVazia", "cur1", TipoMatricula.OBRIGATORIA);
        Matricula alternativaNaVazia = new Matricula("aluno2", "ofVazia", "cur1", TipoMatricula.OPTATIVA);
        alternativaNaVazia.setDataMatricula(LocalDateTime.now());
        when(matriculaRepository.findByOfertaIdAndStatus("ofVazia", StatusMatricula.ATIVA)).thenReturn(List.of(primeiraOpcao));
        when(matriculaRepository.findByCurriculoIdAndStatusOrderByDataMatriculaAsc("cur1", StatusMatricula.RESERVA))
                .thenReturn(List.of(alternativaNaVazia));

        service.encerrarMatriculas("cur1");

        assertEquals(StatusMatricula.ALTERNATIVA_NAO_UTILIZADA, alternativaNaVazia.getStatus());
    }

    private Oferta oferta(String id, int alunos) {
        Oferta o = new Oferta("cur1", "disc-" + id, "prof1");
        o.setId(id);
        for (int i = 0; i < alunos; i++) {
            o.registrarMatricula();
        }
        return o;
    }
}
