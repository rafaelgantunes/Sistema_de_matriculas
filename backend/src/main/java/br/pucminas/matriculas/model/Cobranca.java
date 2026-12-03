package br.pucminas.matriculas.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

/**
 * Registro mantido pelo Sistema de Cobranças: o que o aluno deve pagar
 * pelas disciplinas em que está inscrito em um semestre.
 */
@Document(collection = "cobrancas")
@CompoundIndex(name = "aluno_curriculo", def = "{'alunoId': 1, 'curriculoId': 1}", unique = true)
public class Cobranca {

    @Id
    private String id;

    private String alunoId;
    private String curriculoId;
    private String semestre;
    private List<ItemCobranca> itens = new ArrayList<>();

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal valorTotal = BigDecimal.ZERO;

    private LocalDateTime dataAtualizacao;

    public Cobranca() {
    }

    public Cobranca(String alunoId, String curriculoId, String semestre) {
        this.alunoId = alunoId;
        this.curriculoId = curriculoId;
        this.semestre = semestre;
    }

    /** Substitui os itens cobrados e recalcula o valor total. */
    public void atualizarItens(List<ItemCobranca> novosItens) {
        this.itens = new ArrayList<>(novosItens);
        this.valorTotal = itens.stream()
                .map(ItemCobranca::valor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.dataAtualizacao = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getAlunoId() { return alunoId; }
    public void setAlunoId(String alunoId) { this.alunoId = alunoId; }
    public String getCurriculoId() { return curriculoId; }
    public void setCurriculoId(String curriculoId) { this.curriculoId = curriculoId; }
    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }
    public List<ItemCobranca> getItens() { return itens; }
    public void setItens(List<ItemCobranca> itens) { this.itens = itens; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }
    public LocalDateTime getDataAtualizacao() { return dataAtualizacao; }
    public void setDataAtualizacao(LocalDateTime dataAtualizacao) { this.dataAtualizacao = dataAtualizacao; }
}
