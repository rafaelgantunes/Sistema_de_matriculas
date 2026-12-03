package br.pucminas.matriculas.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.Secretario;

public interface SecretarioRepository extends MongoRepository<Secretario, String> {

    Optional<Secretario> findByLogin(String login);

    boolean existsByLogin(String login);
}
