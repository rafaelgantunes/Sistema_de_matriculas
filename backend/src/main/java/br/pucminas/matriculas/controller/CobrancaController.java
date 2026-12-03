package br.pucminas.matriculas.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.dto.CobrancaResponse;
import br.pucminas.matriculas.service.CobrancaService;

/** Consulta das cobranças enviadas ao Sistema de Cobranças. */
@RestController
@RequestMapping("/api/cobrancas")
public class CobrancaController {

    private final CobrancaService cobrancaService;

    public CobrancaController(CobrancaService cobrancaService) {
        this.cobrancaService = cobrancaService;
    }

    @GetMapping
    @PreAuthorize("hasRole('SECRETARIA')")
    public List<CobrancaResponse> listar() {
        return cobrancaService.listarTodas();
    }

    @GetMapping("/minhas")
    @PreAuthorize("hasRole('ALUNO')")
    public List<CobrancaResponse> minhas(@AuthenticationPrincipal Jwt jwt) {
        return cobrancaService.listarDoAluno(jwt.getSubject());
    }
}
