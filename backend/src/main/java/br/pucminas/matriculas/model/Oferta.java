package br.pucminas.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import br.pucminas.matriculas.exception.RegraNegocioException;

/**
 * Oferta de uma disciplina em um currículo semestral, lecionada por um professor.
 * Concentra as regras de capacidade: no máximo 60 alunos e, ao final do período,
 * no mínimo 3 alunos para que a disciplina fique ativa.
 */
@Document(collection = "ofertas")
@CompoundIndex(name = "curriculo_disciplina", def = "{'curriculoId': 1, 'disciplinaId': 1}", unique = true)
public class Oferta {

    public static final int MAX_ALUNOS = 60;
    public static final int MIN_ALUNOS = 3;

    @Id
    private String id;

    private String curriculoId;
    private String disciplinaId;
    private String professorId;
    private StatusOferta status = StatusOferta.ABERTA;
    private int totalMatriculados;

    /** Controle de concorrência otimista: evita ultrapassar 60 alunos com matrículas simultâneas. */
    @Version
    private Long versao;

    public Oferta() {
    }

    public Oferta(String curriculoId, String disciplinaId, String professorId) {
        this.curriculoId = curriculoId;
        this.disciplinaId = disciplinaId;
        this.professorId = professorId;
    }

    public boolean aceitaMatriculas() {
        return status == StatusOferta.ABERTA && totalMatriculados < MAX_ALUNOS;
    }

    public int getVagasRestantes() {
        return Math.max(0, MAX_ALUNOS - totalMatriculados);
    }

    /** Registra um novo aluno. Ao atingir 60, as inscrições são encerradas (LOTADA). */
    public void registrarMatricula() {
        if (!aceitaMatriculas()) {
            throw new RegraNegocioException("As inscrições para esta disciplina estão encerradas.");
        }
        totalMatriculados++;
        if (totalMatriculados >= MAX_ALUNOS) {
            status = StatusOferta.LOTADA;
        }
    }

    /** Remove um aluno (cancelamento). Uma oferta lotada volta a aceitar inscrições. */
    public void removerMatricula() {
        if (totalMatriculados > 0) {
            totalMatriculados--;
        }
        if (status == StatusOferta.LOTADA && totalMatriculados < MAX_ALUNOS) {
            status = StatusOferta.ABERTA;
        }
    }

    /** Ao final do período: ativa com pelo menos 3 alunos, senão cancelada. */
    public void consolidar() {
        status = totalMatriculados >= MIN_ALUNOS ? StatusOferta.ATIVA : StatusOferta.CANCELADA;
    }

    /** Durante o período, a disciplina pode ser escolhida como alternativa mesmo se estiver lotada. */
    public boolean aceitaAlternativas() {
        return status == StatusOferta.ABERTA || status == StatusOferta.LOTADA;
    }

    /** No encerramento: uma alternativa só pode ser usada em disciplina ativa e com vaga. */
    public boolean possuiVagaParaAlternativa() {
        return status == StatusOferta.ATIVA && totalMatriculados < MAX_ALUNOS;
    }

    /** Ocupa uma vaga com uma alternativa efetivada no encerramento. */
    public void alocarAlternativa() {
        if (!possuiVagaParaAlternativa()) {
            throw new RegraNegocioException("A disciplina não possui vaga para a alternativa.");
        }
        totalMatriculados++;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCurriculoId() { return curriculoId; }
    public void setCurriculoId(String curriculoId) { this.curriculoId = curriculoId; }
    public String getDisciplinaId() { return disciplinaId; }
    public void setDisciplinaId(String disciplinaId) { this.disciplinaId = disciplinaId; }
    public String getProfessorId() { return professorId; }
    public void setProfessorId(String professorId) { this.professorId = professorId; }
    public StatusOferta getStatus() { return status; }
    public void setStatus(StatusOferta status) { this.status = status; }
    public int getTotalMatriculados() { return totalMatriculados; }
    public void setTotalMatriculados(int totalMatriculados) { this.totalMatriculados = totalMatriculados; }
    public Long getVersao() { return versao; }
    public void setVersao(Long versao) { this.versao = versao; }
}
