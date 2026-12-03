package br.pucminas.matriculas.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.DisciplinaRequest;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.OfertaRepository;

/** Manutenção do catálogo de disciplinas (secretaria). */
@Service
public class DisciplinaService {

    private final DisciplinaRepository disciplinaRepository;
    private final OfertaRepository ofertaRepository;
    private final CursoRepository cursoRepository;

    public DisciplinaService(DisciplinaRepository disciplinaRepository, OfertaRepository ofertaRepository,
            CursoRepository cursoRepository) {
        this.disciplinaRepository = disciplinaRepository;
        this.ofertaRepository = ofertaRepository;
        this.cursoRepository = cursoRepository;
    }

    public List<Disciplina> listar() {
        return disciplinaRepository.findAll().stream()
                .sorted(Comparator.comparing(Disciplina::getCodigo))
                .toList();
    }

    public Disciplina buscar(String id) {
        return disciplinaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina", id));
    }

    public Disciplina criar(DisciplinaRequest request) {
        if (disciplinaRepository.existsByCodigo(request.codigo())) {
            throw new RegraNegocioException("Já existe uma disciplina com o código " + request.codigo() + ".");
        }
        return disciplinaRepository.save(
                new Disciplina(request.codigo(), request.nome(), request.creditos(), request.valor()));
    }

    public Disciplina atualizar(String id, DisciplinaRequest request) {
        Disciplina disciplina = buscar(id);
        if (!disciplina.getCodigo().equals(request.codigo()) && disciplinaRepository.existsByCodigo(request.codigo())) {
            throw new RegraNegocioException("Já existe uma disciplina com o código " + request.codigo() + ".");
        }
        disciplina.setCodigo(request.codigo());
        disciplina.setNome(request.nome());
        disciplina.setCreditos(request.creditos());
        disciplina.setValor(request.valor());
        return disciplinaRepository.save(disciplina);
    }

    public void excluir(String id) {
        Disciplina disciplina = buscar(id);
        if (ofertaRepository.existsByDisciplinaId(id)) {
            throw new RegraNegocioException("Não é possível excluir uma disciplina que já foi ofertada em um currículo.");
        }
        List<Curso> cursos = cursoRepository.findByDisciplinaIdsContaining(id);
        cursos.forEach(c -> c.removerDisciplina(id));
        cursoRepository.saveAll(cursos);
        disciplinaRepository.delete(disciplina);
    }
}
