package com.locadora.controller;

import com.locadora.dto.VeiculoRequest;
import com.locadora.dto.VeiculoResponse;
import com.locadora.service.VeiculoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Endpoints REST de Veículo em /veiculos. */
@RestController
@RequestMapping("/veiculos")
public class VeiculoController {

    private final VeiculoService service;

    public VeiculoController(VeiculoService service) {
        this.service = service;
    }

    /** GET /veiculos → 200 com a lista. */
    @GetMapping
    public List<VeiculoResponse> listar() {
        return service.listar();
    }

    /** GET /veiculos/{id} → 200 ou 404. */
    @GetMapping("/{id}")
    public VeiculoResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    /** POST /veiculos → 201 Created (ou 400 se inválido). */
    @PostMapping
    public ResponseEntity<VeiculoResponse> criar(@RequestBody @Valid VeiculoRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dto));
    }

    /** PUT /veiculos/{id} → 200, 400 ou 404. */
    @PutMapping("/{id}")
    public VeiculoResponse atualizar(@PathVariable Long id, @RequestBody @Valid VeiculoRequest dto) {
        return service.atualizar(id, dto);
    }

    /** DELETE /veiculos/{id} → 204 No Content (ou 404). */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    /** POST /veiculos/{id}/acessorios/{acessorioId} → vincula acessório (relacionamento N:N). */
    @PostMapping("/{id}/acessorios/{acessorioId}")
    public VeiculoResponse vincularAcessorio(@PathVariable Long id, @PathVariable Long acessorioId) {
        return service.vincularAcessorio(id, acessorioId);
    }

    /** DELETE /veiculos/{id}/acessorios/{acessorioId} → desvincula acessório → 204. */
    @DeleteMapping("/{id}/acessorios/{acessorioId}")
    public ResponseEntity<Void> desvincularAcessorio(@PathVariable Long id, @PathVariable Long acessorioId) {
        service.desvincularAcessorio(id, acessorioId);
        return ResponseEntity.noContent().build();
    }
}
