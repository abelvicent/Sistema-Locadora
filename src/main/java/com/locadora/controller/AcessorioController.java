package com.locadora.controller;

import com.locadora.dto.AcessorioRequest;
import com.locadora.dto.AcessorioResponse;
import com.locadora.service.AcessorioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Endpoints REST de Acessório em /acessorios. */
@RestController
@RequestMapping("/acessorios")
public class AcessorioController {

    private final AcessorioService service;

    public AcessorioController(AcessorioService service) {
        this.service = service;
    }

    /** GET /acessorios → 200 com a lista. */
    @GetMapping
    public List<AcessorioResponse> listar() {
        return service.listar();
    }

    /** GET /acessorios/{id} → 200 ou 404. */
    @GetMapping("/{id}")
    public AcessorioResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    /** POST /acessorios → 201 Created (ou 400 se inválido). */
    @PostMapping
    public ResponseEntity<AcessorioResponse> criar(@RequestBody @Valid AcessorioRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dto));
    }

    /** PUT /acessorios/{id} → 200, 400 ou 404. */
    @PutMapping("/{id}")
    public AcessorioResponse atualizar(@PathVariable Long id, @RequestBody @Valid AcessorioRequest dto) {
        return service.atualizar(id, dto);
    }

    /** DELETE /acessorios/{id} → 204 No Content (ou 404). */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
