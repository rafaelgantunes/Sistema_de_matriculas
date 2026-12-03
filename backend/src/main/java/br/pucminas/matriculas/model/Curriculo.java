package br.pucminas.matriculas.model;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import br.pucminas.matriculas.exception.RegraNegocioException;

/**
 * Currículo de um semestre, gerado pela secretaria. Agrupa as ofertas de disciplinas
 * do semestre e define o período de matrículas.
 */
@Document(collection = "curriculos")
public class Curriculo {

    @Id
    private String id;

    /** Identificação do semestre, ex.: "2027/1". */
    @Indexed(unique = true)
    private String semestre;

    private PeriodoMatricula periodoMatricula;

    private StatusCurriculo status = StatusCurriculo.EM_ELABORACAO;

    public Curriculo() {
    }

    public Curriculo(String semestre, PeriodoMatricula periodoMatricula) {
        this.semestre = semestre;
        this.periodoMatricula = periodoMatricula;
    }

    /** Abre o período de matrículas para os alunos. */
    public void abrirMatriculas() {
        if (status != StatusCurriculo.EM_ELABORACAO) {
            throw new RegraNegocioException("Só é possível abrir as matrículas de um currículo em elaboração.");
        }
        status = StatusCurriculo.MATRICULAS_ABERTAS;
    }

    /** Encerra o período de matrículas. A consolidação das ofertas é feita pelo serviço. */
    public void encerrarMatriculas() {
        if (status != StatusCurriculo.MATRICULAS_ABERTAS) {
            throw new RegraNegocioException("Só é possível encerrar um currículo com matrículas abertas.");
        }
        status = StatusCurriculo.MATRICULAS_ENCERRADAS;
    }

    /** Alunos podem se matricular/cancelar se as matrículas estão abertas e a data está no período. */
    public boolean permiteMatricula(LocalDate hoje) {
        return status == StatusCurriculo.MATRICULAS_ABERTAS
                && periodoMatricula != null
                && periodoMatricula.contem(hoje);
    }

    /** Matrículas ainda abertas, mas a data de fim do período já passou: deve ser encerrado. */
    public boolean periodoExpirado(LocalDate hoje) {
        return status == StatusCurriculo.MATRICULAS_ABERTAS
                && periodoMatricula != null
                && hoje.isAfter(periodoMatricula.getDataFim());
    }

    /** Ofertas podem ser incluídas ou removidas enquanto o período não foi encerrado. */
    public boolean permiteAlterarOfertas() {
        return status != StatusCurriculo.MATRICULAS_ENCERRADAS;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }
    public PeriodoMatricula getPeriodoMatricula() { return periodoMatricula; }
    public void setPeriodoMatricula(PeriodoMatricula periodoMatricula) { this.periodoMatricula = periodoMatricula; }
    public StatusCurriculo getStatus() { return status; }
    public void setStatus(StatusCurriculo status) { this.status = status; }
}
