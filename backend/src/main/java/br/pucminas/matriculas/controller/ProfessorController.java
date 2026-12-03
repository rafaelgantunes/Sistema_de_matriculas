package br.pucminas.matriculas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.dto.AlunoMatriculadoResponse;
import br.pucminas.matriculas.dto.OfertaResponse;
import br.pucminas.matriculas.dto.ProfessorRequest;
import br.pucminas.matriculas.dto.ProfessorResponse;
import br.pucminas.matriculas.service.ProfessorService;
import jakarta.validation.Valid;

/** Manutenção de professores (secretaria) e consultas do professor autenticado ("/me"). */
@RestController
@RequestMapping("/api/professores")
public class ProfessorController {

    private final ProfessorService professorService;

    public ProfessorController(ProfessorService professorService) {
        this.professorService = professorService;
    }

    @GetMapping
    @PreAuthorize("hasRole('SECRETARIA')")
    public List<ProfessorResponse> listar() {
        return professorService.listar();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    public ProfessorResponse buscar(@PathVariable String id) {
        return professorService.buscar(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('SECRETARIA')")
    @ResponseStatus(HttpStatus.CREATED)
    public ProfessorResponse criar(@Valid @RequestBody ProfessorRequest request) {
        return professorService.criar(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    public ProfessorResponse atualizar(@PathVariable String id, @Valid @RequestBody ProfessorRequest request) {
        return professorService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id) {
        professorService.excluir(id);
    }

    /** Disciplinas (ofertas) lecionadas pelo professor autenticado. */
    @GetMapping("/me/ofertas")
    @PreAuthorize("hasRole('PROFESSOR')")
    public List<OfertaResponse> minhasOfertas(@AuthenticationPrincipal Jwt jwt) {
        return professorService.listarOfertas(jwt.getSubject());
    }

    /** Alunos matriculados em uma disciplina do professor autenticado. */
    @GetMapping("/me/ofertas/{ofertaId}/alunos")
    @PreAuthorize("hasRole('PROFESSOR')")
    public List<AlunoMatriculadoResponse> alunosDaOferta(@AuthenticationPrincipal Jwt jwt,
            @PathVariable String ofertaId) {
        return professorService.listarAlunosDaOferta(jwt.getSubject(), ofertaId);
    }
}
