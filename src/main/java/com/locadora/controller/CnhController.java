package com.locadora.controller;

import com.locadora.dto.CnhRequest;
import com.locadora.dto.CnhResponse;
import com.locadora.service.CnhService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Endpoints REST de CNH em /cnhs. */
@RestController
@RequestMapping("/cnhs")
public class CnhController {

    private final CnhService service;

    public CnhController(CnhService service) {
        this.service = service;
    }

    /** GET /cnhs → 200 com a lista. */
    @GetMapping
    public List<CnhResponse> listar() {
        return service.listar();
    }

    /** GET /cnhs/{id} → 200 ou 404. */
    @GetMapping("/{id}")
    public CnhResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    /** POST /cnhs → 201 Created (ou 400 se inválido). */
    @PostMapping
    public ResponseEntity<CnhResponse> criar(@RequestBody @Valid CnhRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dto));
    }

    /** PUT /cnhs/{id} → 200, 400 ou 404. */
    @PutMapping("/{id}")
    public CnhResponse atualizar(@PathVariable Long id, @RequestBody @Valid CnhRequest dto) {
        return service.atualizar(id, dto);
    }

    /** DELETE /cnhs/{id} → 204 No Content (ou 404). */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
