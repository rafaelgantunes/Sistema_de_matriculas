package br.pucminas.matriculas.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.CursoRequest;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;

/** Manutenção de cursos (secretaria). */
@Service
public class CursoService {

    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final AlunoRepository alunoRepository;

    public CursoService(CursoRepository cursoRepository, DisciplinaRepository disciplinaRepository,
            AlunoRepository alunoRepository) {
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.alunoRepository = alunoRepository;
    }

    public List<Curso> listar() {
        return cursoRepository.findAll();
    }

    public Curso buscar(String id) {
        return cursoRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Curso", id));
    }

    public Curso criar(CursoRequest request) {
        if (cursoRepository.existsByNomeIgnoreCase(request.nome())) {
            throw new RegraNegocioException("Já existe um curso com o nome " + request.nome() + ".");
        }
        validarDisciplinas(request.disciplinaIds());
        return cursoRepository.save(new Curso(request.nome(), request.creditos(), request.disciplinaIds()));
    }

    public Curso atualizar(String id, CursoRequest request) {
        Curso curso = buscar(id);
        if (!curso.getNome().equalsIgnoreCase(request.nome()) && cursoRepository.existsByNomeIgnoreCase(request.nome())) {
            throw new RegraNegocioException("Já existe um curso com o nome " + request.nome() + ".");
        }
        validarDisciplinas(request.disciplinaIds());
        curso.setNome(request.nome());
        curso.setCreditos(request.creditos());
        curso.setDisciplinaIds(request.disciplinaIds());
        return cursoRepository.save(curso);
    }

    public void excluir(String id) {
        Curso curso = buscar(id);
        if (alunoRepository.existsByCursoId(id)) {
            throw new RegraNegocioException("Não é possível excluir um curso que possui alunos.");
        }
        cursoRepository.delete(curso);
    }

    private void validarDisciplinas(List<String> disciplinaIds) {
        if (disciplinaIds == null) {
            return;
        }
        for (String disciplinaId : disciplinaIds) {
            if (!disciplinaRepository.existsById(disciplinaId)) {
                throw new RecursoNaoEncontradoException("Disciplina", disciplinaId);
            }
        }
    }
}
