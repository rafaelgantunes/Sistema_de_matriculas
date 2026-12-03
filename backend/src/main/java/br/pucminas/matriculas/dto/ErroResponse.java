package br.pucminas.matriculas.dto;

import java.time.Instant;
import java.util.Map;

/** Formato padrão das respostas de erro da API. */
public record ErroResponse(int status, String mensagem, Map<String, String> campos, Instant timestamp) {

    public static ErroResponse of(int status, String mensagem, Map<String, String> campos) {
        return new ErroResponse(status, mensagem, campos, Instant.now());
    }
}
