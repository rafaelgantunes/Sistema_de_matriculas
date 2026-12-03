package br.pucminas.matriculas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.dto.CurriculoRequest;
import br.pucminas.matriculas.dto.EncerramentoResponse;
import br.pucminas.matriculas.dto.OfertaRequest;
import br.pucminas.matriculas.dto.OfertaResponse;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.service.CurriculoService;
import jakarta.validation.Valid;

/** Geração do currículo semestral e controle do período de matrículas — exclusivo da secretaria. */
@RestController
@RequestMapping("/api/curriculos")
@PreAuthorize("hasRole('SECRETARIA')")
public class CurriculoController {

    private final CurriculoService curriculoService;

    public CurriculoController(CurriculoService curriculoService) {
        this.curriculoService = curriculoService;
    }

    @GetMapping
    public List<Curriculo> listar() {
        return curriculoService.listar();
    }

    /** Currículo com matrículas abertas (qualquer usuário autenticado). 204 se não houver. */
    @GetMapping("/aberto")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Curriculo> aberto() {
        return curriculoService.buscarAberto()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/{id}")
    public Curriculo buscar(@PathVariable String id) {
        return curriculoService.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Curriculo criar(@Valid @RequestBody CurriculoRequest request) {
        return curriculoService.criar(request);
    }

    @PutMapping("/{id}")
    public Curriculo atualizar(@PathVariable String id, @Valid @RequestBody CurriculoRequest request) {
        return curriculoService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id) {
        curriculoService.excluir(id);
    }

    @PostMapping("/{id}/abrir-matriculas")
    public Curriculo abrirMatriculas(@PathVariable String id) {
        return curriculoService.abrirMatriculas(id);
    }

    @PostMapping("/{id}/encerrar-matriculas")
    public EncerramentoResponse encerrarMatriculas(@PathVariable String id) {
        return curriculoService.encerrarMatriculas(id);
    }

    @GetMapping("/{id}/ofertas")
    public List<OfertaResponse> listarOfertas(@PathVariable String id) {
        return curriculoService.listarOfertas(id);
    }

    @PostMapping("/{id}/ofertas")
    @ResponseStatus(HttpStatus.CREATED)
    public OfertaResponse adicionarOferta(@PathVariable String id, @Valid @RequestBody OfertaRequest request) {
        return curriculoService.adicionarOferta(id, request);
    }
}
