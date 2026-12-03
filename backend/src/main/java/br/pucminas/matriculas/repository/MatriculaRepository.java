package br.pucminas.matriculas.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;

public interface MatriculaRepository extends MongoRepository<Matricula, String> {

    List<Matricula> findByAlunoIdOrderByDataMatriculaDesc(String alunoId);

    List<Matricula> findByAlunoIdAndCurriculoIdAndStatus(String alunoId, String curriculoId, StatusMatricula status);

    List<Matricula> findByOfertaIdAndStatus(String ofertaId, StatusMatricula status);

    List<Matricula> findByCurriculoIdAndStatusOrderByDataMatriculaAsc(String curriculoId, StatusMatricula status);

    long countByAlunoIdAndCurriculoIdAndTipoAndStatusIn(String alunoId, String curriculoId,
            TipoMatricula tipo, Collection<StatusMatricula> status);

    boolean existsByAlunoIdAndOfertaIdAndStatusIn(String alunoId, String ofertaId, Collection<StatusMatricula> status);

    boolean existsByAlunoId(String alunoId);
}
