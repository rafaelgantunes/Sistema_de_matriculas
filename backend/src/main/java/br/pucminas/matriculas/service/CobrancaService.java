package br.pucminas.matriculas.service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.CobrancaResponse;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CobrancaRepository;

/** Consulta das cobranças registradas no Sistema de Cobranças. */
@Service
public class CobrancaService {

    private final CobrancaRepository cobrancaRepository;
    private final AlunoRepository alunoRepository;

    public CobrancaService(CobrancaRepository cobrancaRepository, AlunoRepository alunoRepository) {
        this.cobrancaRepository = cobrancaRepository;
        this.alunoRepository = alunoRepository;
    }

    public List<CobrancaResponse> listarTodas() {
        return toResponses(cobrancaRepository.findAllByOrderBySemestreDesc());
    }

    public List<CobrancaResponse> listarDoAluno(String alunoId) {
        return toResponses(cobrancaRepository.findByAlunoIdOrderBySemestreDesc(alunoId));
    }

    private List<CobrancaResponse> toResponses(List<Cobranca> cobrancas) {
        Map<String, Aluno> alunos = alunoRepository.findAllById(
                        cobrancas.stream().map(Cobranca::getAlunoId).distinct().toList()).stream()
                .collect(Collectors.toMap(Aluno::getId, Function.identity()));
        return cobrancas.stream().map(c -> {
            Aluno a = alunos.get(c.getAlunoId());
            return new CobrancaResponse(c.getId(), c.getAlunoId(),
                    a == null ? null : a.getNome(), a == null ? null : a.getMatricula(),
                    c.getSemestre(), c.getItens(), c.getValorTotal(), c.getDataAtualizacao());
        }).toList();
    }
}
