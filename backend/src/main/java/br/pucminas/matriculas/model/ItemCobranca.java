package br.pucminas.matriculas.model;

import java.math.BigDecimal;

import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

/** Uma disciplina cobrada do aluno no semestre. */
public record ItemCobranca(
        String disciplinaId,
        String codigo,
        String nome,
        int creditos,
        @Field(targetType = FieldType.DECIMAL128) BigDecimal valor) {
}
