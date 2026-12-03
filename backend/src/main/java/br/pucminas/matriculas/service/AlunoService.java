package br.pucminas.matriculas.service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.AlunoRequest;
import br.pucminas.matriculas.dto.AlunoResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;

/** Manutenção dos alunos (realizada pela secretaria). */
@Service
public class AlunoService {

    private final AlunoRepository alunoRepository;
    private final CursoRepository cursoRepository;
    private final MatriculaRepository matriculaRepository;
    private final UsuarioService usuarioService;

    public AlunoService(AlunoRepository alunoRepository, CursoRepository cursoRepository,
            MatriculaRepository matriculaRepository, UsuarioService usuarioService) {
        this.alunoRepository = alunoRepository;
        this.cursoRepository = cursoRepository;
        this.matriculaRepository = matriculaRepository;
        this.usuarioService = usuarioService;
    }

    public List<AlunoResponse> listar() {
        Map<String, Curso> cursos = cursoRepository.findAll().stream()
                .collect(Collectors.toMap(Curso::getId, Function.identity()));
        return alunoRepository.findAll().stream()
                .map(a -> toResponse(a, cursos.get(a.getCursoId())))
                .toList();
    }

    public Aluno buscarEntidade(String id) {
        return alunoRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Aluno", id));
    }

    public AlunoResponse buscar(String id) {
        Aluno aluno = buscarEntidade(id);
        return toResponse(aluno, cursoRepository.findById(aluno.getCursoId()).orElse(null));
    }

    public AlunoResponse criar(AlunoRequest request) {
        usuarioService.validarLoginDisponivel(request.login(), null);
        if (alunoRepository.existsByMatricula(request.matricula())) {
            throw new RegraNegocioException("Já existe um aluno com a matrícula " + request.matricula() + ".");
        }
        Curso curso = buscarCurso(request.cursoId());
        Aluno aluno = new Aluno(request.nome(), request.email(), request.login(), null,
                request.matricula(), curso.getId());
        usuarioService.definirSenha(aluno, request.senha());
        return toResponse(alunoRepository.save(aluno), curso);
    }

    public AlunoResponse atualizar(String id, AlunoRequest request) {
        Aluno aluno = buscarEntidade(id);
        usuarioService.validarLoginDisponivel(request.login(), id);
        if (!request.matricula().equals(aluno.getMatricula()) && alunoRepository.existsByMatricula(request.matricula())) {
            throw new RegraNegocioException("Já existe um aluno com a matrícula " + request.matricula() + ".");
        }
        Curso curso = buscarCurso(request.cursoId());
        aluno.setNome(request.nome());
        aluno.setEmail(request.email());
        aluno.setLogin(request.login());
        aluno.setMatricula(request.matricula());
        aluno.setCursoId(curso.getId());
        if (request.senha() != null && !request.senha().isBlank()) {
            usuarioService.definirSenha(aluno, request.senha());
        }
        return toResponse(alunoRepository.save(aluno), curso);
    }

    public void excluir(String id) {
        Aluno aluno = buscarEntidade(id);
        if (matriculaRepository.existsByAlunoId(id)) {
            throw new RegraNegocioException("Não é possível excluir um aluno que possui histórico de matrículas.");
        }
        alunoRepository.delete(aluno);
    }

    private Curso buscarCurso(String cursoId) {
        return cursoRepository.findById(cursoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Curso", cursoId));
    }

    private AlunoResponse toResponse(Aluno a, Curso curso) {
        return new AlunoResponse(a.getId(), a.getNome(), a.getEmail(), a.getLogin(), a.getMatricula(),
                a.getCursoId(), curso == null ? null : curso.getNome());
    }
}
