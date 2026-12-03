package br.pucminas.matriculas.dto;

import java.time.LocalDateTime;

import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;

public record MatriculaResponse(
        String id,
        TipoMatricula tipo,
        StatusMatricula status,
        LocalDateTime dataMatricula,
        LocalDateTime dataCancelamento,
        OfertaResponse oferta) {
}
