package br.pucminas.matriculas.model;

import java.time.LocalDate;

import br.pucminas.matriculas.exception.RegraNegocioException;

/** Intervalo de datas durante o qual os alunos podem se matricular e cancelar matrículas. */
public class PeriodoMatricula {

    private LocalDate dataInicio;
    private LocalDate dataFim;

    public PeriodoMatricula() {
    }

    public PeriodoMatricula(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio == null || dataFim == null) {
            throw new RegraNegocioException("As datas de início e fim do período de matrículas são obrigatórias.");
        }
        if (dataFim.isBefore(dataInicio)) {
            throw new RegraNegocioException("A data de fim do período de matrículas não pode ser anterior à data de início.");
        }
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
    }

    /** Indica se a data informada está dentro do período (inclusive nas extremidades). */
    public boolean contem(LocalDate data) {
        return !data.isBefore(dataInicio) && !data.isAfter(dataFim);
    }

    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }
}
