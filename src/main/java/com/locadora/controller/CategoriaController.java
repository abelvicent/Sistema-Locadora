package com.locadora.controller;

import com.locadora.dto.CategoriaRequest;
import com.locadora.dto.CategoriaResponse;
import com.locadora.service.CategoriaService;
import com.locadora.dto.VeiculoResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Endpoints REST de Categoria em /categorias. */
@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService service;

    public CategoriaController(CategoriaService service) {
        this.service = service;
    }

    /** GET /categorias → 200 com a lista. */
    @GetMapping
    public List<CategoriaResponse> listar() {
        return service.listar();
    }

    /** GET /categorias/{id} → 200 ou 404. */
    @GetMapping("/{id}")
    public CategoriaResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    /** POST /categorias → 201 Created (ou 400 se inválido). */
    @PostMapping
    public ResponseEntity<CategoriaResponse> criar(@RequestBody @Valid CategoriaRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dto));
    }

    /** PUT /categorias/{id} → 200, 400 ou 404. */
    @PutMapping("/{id}")
    public CategoriaResponse atualizar(@PathVariable Long id, @RequestBody @Valid CategoriaRequest dto) {
        return service.atualizar(id, dto);
    }

    /** DELETE /categorias/{id} → 204 No Content (ou 404). */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    /** GET /categorias/{id}/veiculos → veículos da categoria (relacionamento 1:N). */
    @GetMapping("/{id}/veiculos")
    public List<VeiculoResponse> listarVeiculos(@PathVariable Long id) {
        return service.listarVeiculos(id);
    }
}
