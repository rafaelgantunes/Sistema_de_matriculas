package br.pucminas.matriculas.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.AlunoMatriculadoResponse;
import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.dto.MatriculaResponse;
import br.pucminas.matriculas.dto.OfertaResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.integration.SistemaCobrancas;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.ItemCobranca;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.Oferta;
import br.pucminas.matriculas.model.StatusCurriculo;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CurriculoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.OfertaRepository;

/**
 * Regras de matrícula do aluno:
 * <ul>
 *   <li>só é possível matricular/cancelar durante o período de matrículas;</li>
 *   <li>até 4 disciplinas obrigatórias (1ª opção) e 2 optativas (alternativas) por semestre;</li>
 *   <li>no máximo 60 alunos por disciplina (ao atingir, as inscrições são encerradas);</li>
 *   <li>após cada inscrição/cancelamento o Sistema de Cobranças é notificado.</li>
 * </ul>
 */
@Service
public class MatriculaService {

    private final MatriculaRepository matriculaRepository;
    private final OfertaRepository ofertaRepository;
    private final CurriculoRepository curriculoRepository;
    private final AlunoRepository alunoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final OfertaAssembler ofertaAssembler;
    private final SistemaCobrancas sistemaCobrancas;
    private final Clock clock;

    public MatriculaService(MatriculaRepository matriculaRepository, OfertaRepository ofertaRepository,
            CurriculoRepository curriculoRepository, AlunoRepository alunoRepository,
            DisciplinaRepository disciplinaRepository, OfertaAssembler ofertaAssembler,
            SistemaCobrancas sistemaCobrancas, Clock clock) {
        this.matriculaRepository = matriculaRepository;
        this.ofertaRepository = ofertaRepository;
        this.curriculoRepository = curriculoRepository;
        this.alunoRepository = alunoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.ofertaAssembler = ofertaAssembler;
        this.sistemaCobrancas = sistemaCobrancas;
        this.clock = clock;
    }

    /** Ofertas do currículo com matrículas abertas (vazio se não há período aberto). */
    public List<OfertaResponse> listarOfertasDisponiveis() {
        return curriculoRepository.findFirstByStatusOrderBySemestreDesc(StatusCurriculo.MATRICULAS_ABERTAS)
                .map(c -> ofertaAssembler.toResponses(ofertaRepository.findByCurriculoId(c.getId())).stream()
                        .sorted(Comparator.comparing(OfertaResponse::disciplinaNome))
                        .toList())
                .orElse(List.of());
    }

    public MatriculaResponse matricular(String alunoId, MatriculaRequest request) {
        Aluno aluno = alunoRepository.findById(alunoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno", alunoId));
        Oferta oferta = buscarOferta(request.ofertaId());
        Curriculo curriculo = buscarCurriculo(oferta.getCurriculoId());

        validarPeriodoAberto(curriculo);
        if (matriculaRepository.existsByAlunoIdAndOfertaIdAndStatus(alunoId, oferta.getId(), StatusMatricula.ATIVA)) {
            throw new RegraNegocioException("Você já está matriculado nesta disciplina.");
        }
        TipoMatricula tipo = request.tipo();
        long jaMatriculadas = matriculaRepository.countByAlunoIdAndCurriculoIdAndTipoAndStatus(
                alunoId, curriculo.getId(), tipo, StatusMatricula.ATIVA);
        if (jaMatriculadas >= tipo.getLimitePorSemestre()) {
            throw new RegraNegocioException(tipo == TipoMatricula.OBRIGATORIA
                    ? "Você já possui 4 disciplinas obrigatórias (1ª opção) neste semestre."
                    : "Você já possui 2 disciplinas optativas (alternativas) neste semestre.");
        }

        // Regra das 60 vagas fica na própria Oferta; @Version impede estouro com acessos simultâneos.
        oferta.registrarMatricula();
        ofertaRepository.save(oferta);

        Matricula matricula = matriculaRepository.save(
                new Matricula(alunoId, oferta.getId(), curriculo.getId(), tipo));
        notificarSistemaCobrancas(aluno, curriculo);
        return toResponse(matricula, ofertaAssembler.toResponse(oferta));
    }

    public MatriculaResponse cancelar(String alunoId, String matriculaId) {
        Matricula matricula = matriculaRepository.findById(matriculaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matrícula", matriculaId));
        if (!matricula.getAlunoId().equals(alunoId)) {
            throw new AccessDeniedException("Esta matrícula pertence a outro aluno.");
        }
        Curriculo curriculo = buscarCurriculo(matricula.getCurriculoId());
        validarPeriodoAberto(curriculo);

        matricula.cancelar();
        Oferta oferta = buscarOferta(matricula.getOfertaId());
        oferta.removerMatricula();
        ofertaRepository.save(oferta);
        matriculaRepository.save(matricula);

        Aluno aluno = alunoRepository.findById(alunoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno", alunoId));
        notificarSistemaCobrancas(aluno, curriculo);
        return toResponse(matricula, ofertaAssembler.toResponse(oferta));
    }

    /** Histórico de matrículas do aluno (todas as situações), mais recentes primeiro. */
    public List<MatriculaResponse> listarDoAluno(String alunoId) {
        List<Matricula> matriculas = matriculaRepository.findByAlunoIdOrderByDataMatriculaDesc(alunoId);
        List<Oferta> ofertas = ofertaRepository.findAllById(
                matriculas.stream().map(Matricula::getOfertaId).distinct().toList());
        Map<String, OfertaResponse> ofertasPorId = ofertaAssembler.toResponses(ofertas).stream()
                .collect(Collectors.toMap(OfertaResponse::id, Function.identity()));
        return matriculas.stream()
                .map(m -> toResponse(m, ofertasPorId.get(m.getOfertaId())))
                .toList();
    }

    /** Alunos com matrícula ativa em uma oferta, em ordem alfabética. */
    public List<AlunoMatriculadoResponse> listarAlunosDaOferta(String ofertaId) {
        List<Matricula> matriculas = matriculaRepository.findByOfertaIdAndStatus(ofertaId, StatusMatricula.ATIVA);
        Map<String, Aluno> alunos = alunoRepository.findAllById(
                        matriculas.stream().map(Matricula::getAlunoId).toList()).stream()
                .collect(Collectors.toMap(Aluno::getId, Function.identity()));
        return matriculas.stream()
                .filter(m -> alunos.containsKey(m.getAlunoId()))
                .map(m -> {
                    Aluno a = alunos.get(m.getAlunoId());
                    return new AlunoMatriculadoResponse(m.getId(), a.getId(), a.getNome(), a.getMatricula(),
                            a.getEmail(), m.getTipo(), m.getDataMatricula());
                })
                .sorted(Comparator.comparing(AlunoMatriculadoResponse::nome))
                .toList();
    }

    /** Envia ao Sistema de Cobranças as disciplinas com matrícula ativa do aluno no semestre. */
    public void notificarSistemaCobrancas(Aluno aluno, Curriculo curriculo) {
        List<Matricula> ativas = matriculaRepository.findByAlunoIdAndCurriculoIdAndStatus(
                aluno.getId(), curriculo.getId(), StatusMatricula.ATIVA);
        List<Oferta> ofertas = ofertaRepository.findAllById(ativas.stream().map(Matricula::getOfertaId).toList());
        Map<String, Disciplina> disciplinas = disciplinaRepository.findAllById(
                        ofertas.stream().map(Oferta::getDisciplinaId).toList()).stream()
                .collect(Collectors.toMap(Disciplina::getId, Function.identity()));
        List<ItemCobranca> itens = ofertas.stream()
                .map(o -> disciplinas.get(o.getDisciplinaId()))
                .filter(d -> d != null)
                .map(d -> new ItemCobranca(d.getId(), d.getCodigo(), d.getNome(), d.getCreditos(), d.getValor()))
                .sorted(Comparator.comparing(ItemCobranca::nome))
                .toList();
        sistemaCobrancas.notificarInscricao(aluno, curriculo, itens);
    }

    private void validarPeriodoAberto(Curriculo curriculo) {
        if (!curriculo.permiteMatricula(LocalDate.now(clock))) {
            throw new RegraNegocioException("O período de matrículas do semestre " + curriculo.getSemestre()
                    + " não está aberto.");
        }
    }

    private Oferta buscarOferta(String ofertaId) {
        return ofertaRepository.findById(ofertaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Oferta", ofertaId));
    }

    private Curriculo buscarCurriculo(String curriculoId) {
        return curriculoRepository.findById(curriculoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Currículo", curriculoId));
    }

    private MatriculaResponse toResponse(Matricula m, OfertaResponse oferta) {
        return new MatriculaResponse(m.getId(), m.getTipo(), m.getStatus(), m.getDataMatricula(),
                m.getDataCancelamento(), oferta);
    }
}
