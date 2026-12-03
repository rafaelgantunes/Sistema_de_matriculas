package br.pucminas.matriculas.integration;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.ItemCobranca;
import br.pucminas.matriculas.repository.CobrancaRepository;

/**
 * Implementação simulada do Sistema de Cobranças: em vez de chamar um serviço externo,
 * registra a cobrança na coleção "cobrancas" do MongoDB e escreve a notificação no log.
 * Para integrar com um sistema real, basta criar outra implementação de {@link SistemaCobrancas}
 * (ex.: cliente REST ou fila de mensagens) sem alterar o restante do código.
 */
@Component
public class SistemaCobrancasSimulado implements SistemaCobrancas {

    private static final Logger log = LoggerFactory.getLogger(SistemaCobrancasSimulado.class);

    private final CobrancaRepository cobrancaRepository;

    public SistemaCobrancasSimulado(CobrancaRepository cobrancaRepository) {
        this.cobrancaRepository = cobrancaRepository;
    }

    @Override
    public void notificarInscricao(Aluno aluno, Curriculo curriculo, List<ItemCobranca> disciplinas) {
        Cobranca cobranca = cobrancaRepository.findByAlunoIdAndCurriculoId(aluno.getId(), curriculo.getId())
                .orElseGet(() -> new Cobranca(aluno.getId(), curriculo.getId(), curriculo.getSemestre()));
        cobranca.atualizarItens(disciplinas);
        cobrancaRepository.save(cobranca);
        log.info("[SISTEMA DE COBRANÇAS] Aluno {} ({}) - semestre {}: {} disciplina(s), total R$ {}",
                aluno.getNome(), aluno.getMatricula(), curriculo.getSemestre(),
                disciplinas.size(), cobranca.getValorTotal());
    }
}
