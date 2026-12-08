package com.locadora.dto;

import com.locadora.model.Cnh;

import java.time.LocalDate;

/** Dados de CNH devolvidos pela API. */
public record CnhResponse(
        Long id,
        String numero,
        String categoria,
        LocalDate dataValidade,
        Long clienteId,
        String clienteNome
) {
    public static CnhResponse from(Cnh cnh) {
        return new CnhResponse(
                cnh.getId(), cnh.getNumero(), cnh.getCategoria(), cnh.getDataValidade(),
                cnh.getCliente().getId(), cnh.getCliente().getNome());
    }
}
