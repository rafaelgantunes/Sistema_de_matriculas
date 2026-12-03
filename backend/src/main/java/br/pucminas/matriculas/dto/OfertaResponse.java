package br.pucminas.matriculas.dto;

import java.math.BigDecimal;

import br.pucminas.matriculas.model.StatusOferta;

/** Oferta de disciplina com os dados da disciplina, do professor e do semestre já resolvidos. */
public record OfertaResponse(
        String id,
        String curriculoId,
        String semestre,
        String disciplinaId,
        String disciplinaCodigo,
        String disciplinaNome,
        int creditos,
        BigDecimal valor,
        String professorId,
        String professorNome,
        StatusOferta status,
        int totalMatriculados,
        int vagasRestantes,
        int maxAlunos,
        int minAlunos) {
}
