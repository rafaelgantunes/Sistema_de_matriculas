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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.dto.MatriculaResponse;
import br.pucminas.matriculas.service.MatriculaService;
import jakarta.validation.Valid;

/** Matrículas do aluno autenticado. */
@RestController
@RequestMapping("/api/matriculas")
@PreAuthorize("hasRole('ALUNO')")
public class MatriculaController {

    private final MatriculaService matriculaService;

    public MatriculaController(MatriculaService matriculaService) {
        this.matriculaService = matriculaService;
    }

    @GetMapping("/minhas")
    public List<MatriculaResponse> minhas(@AuthenticationPrincipal Jwt jwt) {
        return matriculaService.listarDoAluno(jwt.getSubject());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MatriculaResponse matricular(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody MatriculaRequest request) {
        return matriculaService.matricular(jwt.getSubject(), request);
    }

    /** Cancela a matrícula (ela permanece no histórico com status CANCELADA). */
    @DeleteMapping("/{id}")
    public MatriculaResponse cancelar(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        return matriculaService.cancelar(jwt.getSubject(), id);
    }
}
