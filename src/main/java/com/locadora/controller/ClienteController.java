package com.locadora.controller;

import com.locadora.dto.ClienteRequest;
import com.locadora.dto.ClienteResponse;
import com.locadora.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Endpoints REST de Cliente em /clientes. */
@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    /** GET /clientes → 200 com a lista. */
    @GetMapping
    public List<ClienteResponse> listar() {
        return service.listar();
    }

    /** GET /clientes/{id} → 200 ou 404. */
    @GetMapping("/{id}")
    public ClienteResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    /** POST /clientes → 201 Created (ou 400 se inválido). */
    @PostMapping
    public ResponseEntity<ClienteResponse> criar(@RequestBody @Valid ClienteRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dto));
    }

    /** PUT /clientes/{id} → 200, 400 ou 404. */
    @PutMapping("/{id}")
    public ClienteResponse atualizar(@PathVariable Long id, @RequestBody @Valid ClienteRequest dto) {
        return service.atualizar(id, dto);
    }

    /** DELETE /clientes/{id} → 204 No Content (ou 404). */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
