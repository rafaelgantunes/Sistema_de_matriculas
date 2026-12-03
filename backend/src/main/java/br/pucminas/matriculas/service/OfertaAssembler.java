package br.pucminas.matriculas.service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.stereotype.Component;

import br.pucminas.matriculas.dto.OfertaResponse;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Oferta;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.repository.CurriculoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;

/** Monta {@link OfertaResponse} buscando disciplina, professor e currículo em lote. */
@Component
public class OfertaAssembler {

    private final DisciplinaRepository disciplinaRepository;
    private final ProfessorRepository professorRepository;
    private final CurriculoRepository curriculoRepository;

    public OfertaAssembler(DisciplinaRepository disciplinaRepository, ProfessorRepository professorRepository,
            CurriculoRepository curriculoRepository) {
        this.disciplinaRepository = disciplinaRepository;
        this.professorRepository = professorRepository;
        this.curriculoRepository = curriculoRepository;
    }

    public OfertaResponse toResponse(Oferta oferta) {
        return toResponses(List.of(oferta)).getFirst();
    }

    public List<OfertaResponse> toResponses(Collection<Oferta> ofertas) {
        if (ofertas.isEmpty()) {
            return List.of();
        }
        Map<String, Disciplina> disciplinas = porId(
                disciplinaRepository.findAllById(ids(ofertas, Oferta::getDisciplinaId)), Disciplina::getId);
        Map<String, Professor> professores = porId(
                professorRepository.findAllById(ids(ofertas, Oferta::getProfessorId)), Professor::getId);
        Map<String, Curriculo> curriculos = porId(
                curriculoRepository.findAllById(ids(ofertas, Oferta::getCurriculoId)), Curriculo::getId);

        return ofertas.stream().map(o -> {
            Disciplina d = disciplinas.get(o.getDisciplinaId());
            Professor p = professores.get(o.getProfessorId());
            Curriculo c = curriculos.get(o.getCurriculoId());
            return new OfertaResponse(
                    o.getId(),
                    o.getCurriculoId(),
                    c == null ? null : c.getSemestre(),
                    o.getDisciplinaId(),
                    d == null ? null : d.getCodigo(),
                    d == null ? "(disciplina removida)" : d.getNome(),
                    d == null ? 0 : d.getCreditos(),
                    d == null ? null : d.getValor(),
                    o.getProfessorId(),
                    p == null ? "(professor removido)" : p.getNome(),
                    o.getStatus(),
                    o.getTotalMatriculados(),
                    o.getVagasRestantes(),
                    Oferta.MAX_ALUNOS,
                    Oferta.MIN_ALUNOS);
        }).toList();
    }

    private static Set<String> ids(Collection<Oferta> ofertas, Function<Oferta, String> campo) {
        return ofertas.stream().map(campo).collect(Collectors.toSet());
    }

    private static <T> Map<String, T> porId(Iterable<T> itens, Function<T, String> id) {
        return StreamSupport.stream(itens.spliterator(), false)
                .collect(Collectors.toMap(id, Function.identity()));
    }
}
