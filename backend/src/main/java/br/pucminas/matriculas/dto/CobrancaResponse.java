package br.pucminas.matriculas.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import br.pucminas.matriculas.model.ItemCobranca;

public record CobrancaResponse(
        String id,
        String alunoId,
        String alunoNome,
        String alunoMatricula,
        String semestre,
        List<ItemCobranca> itens,
        BigDecimal valorTotal,
        LocalDateTime dataAtualizacao) {
}
