package br.pucminas.matriculas.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.Disciplina;

public interface DisciplinaRepository extends MongoRepository<Disciplina, String> {

    Optional<Disciplina> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);
}
