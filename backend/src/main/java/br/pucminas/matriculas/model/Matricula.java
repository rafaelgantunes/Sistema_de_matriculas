package br.pucminas.matriculas.model;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import br.pucminas.matriculas.exception.RegraNegocioException;

/**
 * Inscrição de um aluno em uma oferta de disciplina.
 * Uma 1ª opção (obrigatória) nasce ATIVA e ocupa vaga; uma alternativa (optativa) nasce em RESERVA
 * e só é efetivada no encerramento do período, se substituir uma 1ª opção cancelada.
 */
@Document(collection = "matriculas")
@CompoundIndexes({
        @CompoundIndex(name = "aluno_curriculo", def = "{'alunoId': 1, 'curriculoId': 1}"),
        @CompoundIndex(name = "oferta_status", def = "{'ofertaId': 1, 'status': 1}"),
        @CompoundIndex(name = "curriculo_status", def = "{'curriculoId': 1, 'status': 1}")
})
public class Matricula {

    /** Situações em que a matrícula ainda vale no semestre (conta para limites e duplicidade). */
    public static final List<StatusMatricula> VIGENTES = List.of(StatusMatricula.ATIVA, StatusMatricula.RESERVA);

    @Id
    private String id;

    private String alunoId;
    private String ofertaId;
    private String curriculoId;
    private TipoMatricula tipo;
    private StatusMatricula status;
    private LocalDateTime dataMatricula;
    private LocalDateTime dataCancelamento;

    public Matricula() {
    }

    public Matricula(String alunoId, String ofertaId, String curriculoId, TipoMatricula tipo) {
        this.alunoId = alunoId;
        this.ofertaId = ofertaId;
        this.curriculoId = curriculoId;
        this.tipo = tipo;
        this.status = tipo.statusInicial();
        this.dataMatricula = LocalDateTime.now();
    }

    /** Matrícula efetiva (ocupa vaga e é cobrada). */
    public boolean isAtiva() {
        return status == StatusMatricula.ATIVA;
    }

    /** Ativa ou em reserva. */
    public boolean isVigente() {
        return VIGENTES.contains(status);
    }

    /** Cancelamento feito pelo aluno durante o período. */
    public void cancelar() {
        if (!isVigente()) {
            throw new RegraNegocioException("Esta matrícula já não está ativa.");
        }
        status = StatusMatricula.CANCELADA;
        dataCancelamento = LocalDateTime.now();
    }

    /** Cancelamento automático porque a disciplina não atingiu o mínimo de alunos. */
    public void cancelarPorDisciplinaCancelada() {
        status = StatusMatricula.DISCIPLINA_CANCELADA;
        dataCancelamento = LocalDateTime.now();
    }

    /** A alternativa passa a valer no lugar de uma 1ª opção cancelada. */
    public void efetivarAlternativa() {
        if (status != StatusMatricula.RESERVA) {
            throw new RegraNegocioException("Apenas alternativas em reserva podem ser efetivadas.");
        }
        status = StatusMatricula.ATIVA;
    }

    /** A alternativa não foi necessária (ou a disciplina não tinha vaga/foi cancelada). */
    public void descartarAlternativa() {
        if (status != StatusMatricula.RESERVA) {
            throw new RegraNegocioException("Apenas alternativas em reserva podem ser descartadas.");
        }
        status = StatusMatricula.ALTERNATIVA_NAO_UTILIZADA;
        dataCancelamento = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getAlunoId() { return alunoId; }
    public void setAlunoId(String alunoId) { this.alunoId = alunoId; }
    public String getOfertaId() { return ofertaId; }
    public void setOfertaId(String ofertaId) { this.ofertaId = ofertaId; }
    public String getCurriculoId() { return curriculoId; }
    public void setCurriculoId(String curriculoId) { this.curriculoId = curriculoId; }
    public TipoMatricula getTipo() { return tipo; }
    public void setTipo(TipoMatricula tipo) { this.tipo = tipo; }
    public StatusMatricula getStatus() { return status; }
    public void setStatus(StatusMatricula status) { this.status = status; }
    public LocalDateTime getDataMatricula() { return dataMatricula; }
    public void setDataMatricula(LocalDateTime dataMatricula) { this.dataMatricula = dataMatricula; }
    public LocalDateTime getDataCancelamento() { return dataCancelamento; }
    public void setDataCancelamento(LocalDateTime dataCancelamento) { this.dataCancelamento = dataCancelamento; }
}
