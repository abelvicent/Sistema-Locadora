package com.locadora.dto;

import com.locadora.model.Cliente;

/** Dados de Cliente devolvidos pela API (inclui um resumo da CNH, se existir). */
public record ClienteResponse(
        Long id,
        String nome,
        String cpf,
        String email,
        String telefone,
        Long cnhId,
        String cnhNumero
) {
    /** Converte a entidade em DTO (evita recursão infinita no JSON). */
    public static ClienteResponse from(Cliente c) {
        return new ClienteResponse(
                c.getId(), c.getNome(), c.getCpf(), c.getEmail(), c.getTelefone(),
                c.getCnh() != null ? c.getCnh().getId() : null,
                c.getCnh() != null ? c.getCnh().getNumero() : null);
    }
}
