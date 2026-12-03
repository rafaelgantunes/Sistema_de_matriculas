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

import br.pucminas.matriculas.dto.SecretarioRequest;
import br.pucminas.matriculas.dto.SecretarioResponse;
import br.pucminas.matriculas.service.SecretarioService;
import jakarta.validation.Valid;

/** Manutenção dos usuários da secretaria — exclusiva da secretaria. */
@RestController
@RequestMapping("/api/secretarios")
@PreAuthorize("hasRole('SECRETARIA')")
public class SecretarioController {

    private final SecretarioService secretarioService;

    public SecretarioController(SecretarioService secretarioService) {
        this.secretarioService = secretarioService;
    }

    @GetMapping
    public List<SecretarioResponse> listar() {
        return secretarioService.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SecretarioResponse criar(@Valid @RequestBody SecretarioRequest request) {
        return secretarioService.criar(request);
    }

    @PutMapping("/{id}")
    public SecretarioResponse atualizar(@PathVariable String id, @Valid @RequestBody SecretarioRequest request) {
        return secretarioService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id, @AuthenticationPrincipal Jwt jwt) {
        secretarioService.excluir(id, jwt.getSubject());
    }
}
