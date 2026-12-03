package br.pucminas.matriculas.service;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.CurriculoRequest;
import br.pucminas.matriculas.dto.EncerramentoResponse;
import br.pucminas.matriculas.dto.OfertaRequest;
import br.pucminas.matriculas.dto.OfertaResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.Oferta;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.StatusCurriculo;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.StatusOferta;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CurriculoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.OfertaRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;

/**
 * Geração do currículo semestral pela secretaria: cadastro do semestre e do período de matrículas,
 * inclusão das ofertas de disciplinas (com professor), abertura e encerramento das matrículas.
 */
@Service
public class CurriculoService {

    private final CurriculoRepository curriculoRepository;
    private final OfertaRepository ofertaRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final ProfessorRepository professorRepository;
    private final MatriculaRepository matriculaRepository;
    private final AlunoRepository alunoRepository;
    private final OfertaAssembler ofertaAssembler;
    private final MatriculaService matriculaService;

    public CurriculoService(CurriculoRepository curriculoRepository, OfertaRepository ofertaRepository,
            DisciplinaRepository disciplinaRepository, ProfessorRepository professorRepository,
            MatriculaRepository matriculaRepository, AlunoRepository alunoRepository,
            OfertaAssembler ofertaAssembler, MatriculaService matriculaService) {
        this.curriculoRepository = curriculoRepository;
        this.ofertaRepository = ofertaRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.professorRepository = professorRepository;
        this.matriculaRepository = matriculaRepository;
        this.alunoRepository = alunoRepository;
        this.ofertaAssembler = ofertaAssembler;
        this.matriculaService = matriculaService;
    }

    public List<Curriculo> listar() {
        return curriculoRepository.findAllByOrderBySemestreDesc();
    }

    public Curriculo buscar(String id) {
        return curriculoRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Currículo", id));
    }

    public Optional<Curriculo> buscarAberto() {
        return curriculoRepository.findFirstByStatusOrderBySemestreDesc(StatusCurriculo.MATRICULAS_ABERTAS);
    }

    public Curriculo criar(CurriculoRequest request) {
        if (curriculoRepository.existsBySemestre(request.semestre())) {
            throw new RegraNegocioException("Já existe um currículo para o semestre " + request.semestre() + ".");
        }
        return curriculoRepository.save(new Curriculo(request.semestre(),
                new PeriodoMatricula(request.dataInicio(), request.dataFim())));
    }

    public Curriculo atualizar(String id, CurriculoRequest request) {
        Curriculo curriculo = buscar(id);
        if (curriculo.getStatus() == StatusCurriculo.MATRICULAS_ENCERRADAS) {
            throw new RegraNegocioException("O currículo já foi encerrado e não pode ser alterado.");
        }
        if (!curriculo.getSemestre().equals(request.semestre())) {
            if (curriculo.getStatus() != StatusCurriculo.EM_ELABORACAO) {
                throw new RegraNegocioException("O semestre só pode ser alterado enquanto o currículo está em elaboração.");
            }
            if (curriculoRepository.existsBySemestre(request.semestre())) {
                throw new RegraNegocioException("Já existe um currículo para o semestre " + request.semestre() + ".");
            }
        }
        curriculo.setSemestre(request.semestre());
        curriculo.setPeriodoMatricula(new PeriodoMatricula(request.dataInicio(), request.dataFim()));
        return curriculoRepository.save(curriculo);
    }

    public void excluir(String id) {
        Curriculo curriculo = buscar(id);
        if (curriculo.getStatus() != StatusCurriculo.EM_ELABORACAO) {
            throw new RegraNegocioException("Só é possível excluir currículos em elaboração.");
        }
        ofertaRepository.deleteAll(ofertaRepository.findByCurriculoId(id));
        curriculoRepository.delete(curriculo);
    }

    /** Abre as matrículas. Apenas um currículo pode estar com matrículas abertas por vez. */
    public Curriculo abrirMatriculas(String id) {
        Curriculo curriculo = buscar(id);
        curriculoRepository.findFirstByStatusOrderBySemestreDesc(StatusCurriculo.MATRICULAS_ABERTAS)
                .filter(outro -> !outro.getId().equals(id))
                .ifPresent(outro -> {
                    throw new RegraNegocioException("As matrículas do semestre " + outro.getSemestre()
                            + " ainda estão abertas. Encerre-as antes de abrir outro semestre.");
                });
        if (ofertaRepository.findByCurriculoId(id).isEmpty()) {
            throw new RegraNegocioException("Inclua ao menos uma disciplina no currículo antes de abrir as matrículas.");
        }
        curriculo.abrirMatriculas();
        return curriculoRepository.save(curriculo);
    }

    /**
     * Encerra o período de matrículas: cada oferta com pelo menos 3 alunos fica ATIVA (vai ocorrer);
     * as demais são CANCELADAS, suas matrículas são canceladas e o Sistema de Cobranças é notificado
     * novamente para os alunos afetados.
     */
    public EncerramentoResponse encerrarMatriculas(String id) {
        Curriculo curriculo = buscar(id);
        curriculo.encerrarMatriculas();

        List<Oferta> ofertas = ofertaRepository.findByCurriculoId(id);
        Set<String> alunosAfetados = new HashSet<>();
        int ativas = 0;
        int canceladas = 0;
        int matriculasCanceladas = 0;

        for (Oferta oferta : ofertas) {
            oferta.consolidar();
            if (oferta.getStatus() == StatusOferta.ATIVA) {
                ativas++;
                continue;
            }
            canceladas++;
            List<Matricula> matriculas = matriculaRepository.findByOfertaIdAndStatus(oferta.getId(), StatusMatricula.ATIVA);
            for (Matricula m : matriculas) {
                m.cancelarPorDisciplinaCancelada();
                alunosAfetados.add(m.getAlunoId());
            }
            matriculasCanceladas += matriculas.size();
            matriculaRepository.saveAll(matriculas);
        }
        ofertaRepository.saveAll(ofertas);
        Curriculo salvo = curriculoRepository.save(curriculo);

        alunoRepository.findAllById(alunosAfetados)
                .forEach(aluno -> matriculaService.notificarSistemaCobrancas(aluno, salvo));

        return new EncerramentoResponse(salvo, ativas, canceladas, matriculasCanceladas);
    }

    public List<OfertaResponse> listarOfertas(String curriculoId) {
        buscar(curriculoId);
        return ofertaAssembler.toResponses(ofertaRepository.findByCurriculoId(curriculoId)).stream()
                .sorted(Comparator.comparing(OfertaResponse::disciplinaNome))
                .toList();
    }

    public OfertaResponse adicionarOferta(String curriculoId, OfertaRequest request) {
        Curriculo curriculo = buscar(curriculoId);
        if (!curriculo.permiteAlterarOfertas()) {
            throw new RegraNegocioException("O currículo já foi encerrado e não aceita novas disciplinas.");
        }
        if (!disciplinaRepository.existsById(request.disciplinaId())) {
            throw new RecursoNaoEncontradoException("Disciplina", request.disciplinaId());
        }
        if (!professorRepository.existsById(request.professorId())) {
            throw new RecursoNaoEncontradoException("Professor", request.professorId());
        }
        if (ofertaRepository.existsByCurriculoIdAndDisciplinaId(curriculoId, request.disciplinaId())) {
            throw new RegraNegocioException("Esta disciplina já está no currículo do semestre.");
        }
        Oferta oferta = ofertaRepository.save(new Oferta(curriculoId, request.disciplinaId(), request.professorId()));
        return ofertaAssembler.toResponse(oferta);
    }

    public void removerOferta(String ofertaId) {
        Oferta oferta = ofertaRepository.findById(ofertaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Oferta", ofertaId));
        Curriculo curriculo = buscar(oferta.getCurriculoId());
        if (!curriculo.permiteAlterarOfertas()) {
            throw new RegraNegocioException("O currículo já foi encerrado.");
        }
        if (oferta.getTotalMatriculados() > 0) {
            throw new RegraNegocioException("Não é possível remover uma disciplina que já possui alunos matriculados.");
        }
        ofertaRepository.delete(oferta);
    }
}
