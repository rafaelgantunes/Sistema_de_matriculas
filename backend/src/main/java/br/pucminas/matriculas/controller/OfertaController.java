package br.pucminas.matriculas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.dto.AlunoMatriculadoResponse;
import br.pucminas.matriculas.dto.OfertaResponse;
import br.pucminas.matriculas.service.CurriculoService;
import br.pucminas.matriculas.service.MatriculaService;

@RestController
@RequestMapping("/api/ofertas")
public class OfertaController {

    private final MatriculaService matriculaService;
    private final CurriculoService curriculoService;

    public OfertaController(MatriculaService matriculaService, CurriculoService curriculoService) {
        this.matriculaService = matriculaService;
        this.curriculoService = curriculoService;
    }

    /** Disciplinas do curso do aluno ofertadas no semestre com matrículas abertas. */
    @GetMapping("/disponiveis")
    @PreAuthorize("hasRole('ALUNO')")
    public List<OfertaResponse> disponiveis(@AuthenticationPrincipal Jwt jwt) {
        return matriculaService.listarOfertasDisponiveis(jwt.getSubject());
    }

    /** Alunos matriculados em uma oferta (visão da secretaria). */
    @GetMapping("/{id}/alunos")
    @PreAuthorize("hasRole('SECRETARIA')")
    public List<AlunoMatriculadoResponse> alunos(@PathVariable String id) {
        return matriculaService.listarAlunosDaOferta(id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable String id) {
        curriculoService.removerOferta(id);
    }
}
