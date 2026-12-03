package br.pucminas.matriculas.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.AlunoMatriculadoResponse;
import br.pucminas.matriculas.dto.OfertaResponse;
import br.pucminas.matriculas.dto.ProfessorRequest;
import br.pucminas.matriculas.dto.ProfessorResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Oferta;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.repository.OfertaRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;

/** Manutenção de professores (secretaria) e consultas do próprio professor. */
@Service
public class ProfessorService {

    private final ProfessorRepository professorRepository;
    private final OfertaRepository ofertaRepository;
    private final UsuarioService usuarioService;
    private final OfertaAssembler ofertaAssembler;
    private final MatriculaService matriculaService;

    public ProfessorService(ProfessorRepository professorRepository, OfertaRepository ofertaRepository,
            UsuarioService usuarioService, OfertaAssembler ofertaAssembler, MatriculaService matriculaService) {
        this.professorRepository = professorRepository;
        this.ofertaRepository = ofertaRepository;
        this.usuarioService = usuarioService;
        this.ofertaAssembler = ofertaAssembler;
        this.matriculaService = matriculaService;
    }

    public List<ProfessorResponse> listar() {
        return professorRepository.findAll().stream().map(ProfessorResponse::from).toList();
    }

    public Professor buscarEntidade(String id) {
        return professorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor", id));
    }

    public ProfessorResponse buscar(String id) {
        return ProfessorResponse.from(buscarEntidade(id));
    }

    public ProfessorResponse criar(ProfessorRequest request) {
        usuarioService.validarLoginDisponivel(request.login(), null);
        Professor professor = new Professor(request.nome(), request.email(), request.login(), null,
                request.departamento());
        usuarioService.definirSenha(professor, request.senha());
        return ProfessorResponse.from(professorRepository.save(professor));
    }

    public ProfessorResponse atualizar(String id, ProfessorRequest request) {
        Professor professor = buscarEntidade(id);
        usuarioService.validarLoginDisponivel(request.login(), id);
        professor.setNome(request.nome());
        professor.setEmail(request.email());
        professor.setLogin(request.login());
        professor.setDepartamento(request.departamento());
        if (request.senha() != null && !request.senha().isBlank()) {
            usuarioService.definirSenha(professor, request.senha());
        }
        return ProfessorResponse.from(professorRepository.save(professor));
    }

    public void excluir(String id) {
        Professor professor = buscarEntidade(id);
        if (ofertaRepository.existsByProfessorId(id)) {
            throw new RegraNegocioException("Não é possível excluir um professor vinculado a ofertas de disciplinas.");
        }
        professorRepository.delete(professor);
    }

    /** Ofertas (disciplinas por semestre) lecionadas pelo professor, mais recentes primeiro. */
    public List<OfertaResponse> listarOfertas(String professorId) {
        return ofertaAssembler.toResponses(ofertaRepository.findByProfessorId(professorId)).stream()
                .sorted(Comparator.comparing(OfertaResponse::semestre, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(OfertaResponse::disciplinaNome))
                .toList();
    }

    /** Alunos matriculados em uma oferta. O professor só pode consultar as suas próprias ofertas. */
    public List<AlunoMatriculadoResponse> listarAlunosDaOferta(String professorId, String ofertaId) {
        Oferta oferta = ofertaRepository.findById(ofertaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Oferta", ofertaId));
        if (!oferta.getProfessorId().equals(professorId)) {
            throw new AccessDeniedException("Esta disciplina não é lecionada por você.");
        }
        return matriculaService.listarAlunosDaOferta(ofertaId);
    }
}
