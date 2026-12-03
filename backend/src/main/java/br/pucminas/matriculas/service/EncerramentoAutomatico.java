package br.pucminas.matriculas.service;

import java.time.Clock;
import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import br.pucminas.matriculas.dto.EncerramentoResponse;
import br.pucminas.matriculas.model.Curriculo;

/**
 * Encerra automaticamente o período de matrículas quando a data de fim passa
 * ("no final do período de matrículas"), mesmo que a secretaria não o faça manualmente.
 * Executa ao iniciar a aplicação e periodicamente (padrão: a cada hora).
 */
@Component
public class EncerramentoAutomatico {

    private static final Logger log = LoggerFactory.getLogger(EncerramentoAutomatico.class);

    private final CurriculoService curriculoService;
    private final Clock clock;

    public EncerramentoAutomatico(CurriculoService curriculoService, Clock clock) {
        this.curriculoService = curriculoService;
        this.clock = clock;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void aoIniciar() {
        encerrarPeriodosExpirados();
    }

    @Scheduled(cron = "${app.encerramento.cron:0 0 * * * *}")
    public void encerrarPeriodosExpirados() {
        for (Curriculo curriculo : curriculoService.listarComPeriodoExpirado(LocalDate.now(clock))) {
            try {
                EncerramentoResponse r = curriculoService.encerrarMatriculas(curriculo.getId());
                log.info("Período de matrículas de {} encerrado automaticamente: {} ativa(s), {} cancelada(s), "
                                + "{} alternativa(s) utilizada(s).",
                        curriculo.getSemestre(), r.ofertasAtivas(), r.ofertasCanceladas(), r.alternativasUtilizadas());
            } catch (RuntimeException e) {
                log.error("Falha ao encerrar automaticamente o currículo {}", curriculo.getSemestre(), e);
            }
        }
    }
}
