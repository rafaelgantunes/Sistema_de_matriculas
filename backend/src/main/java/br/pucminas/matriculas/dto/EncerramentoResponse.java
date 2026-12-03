package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Curriculo;

/** Resultado do encerramento do período de matrículas de um currículo. */
public record EncerramentoResponse(
        Curriculo curriculo,
        int ofertasAtivas,
        int ofertasCanceladas,
        int matriculasCanceladas,
        int alternativasUtilizadas,
        int alternativasNaoUtilizadas) {
}
