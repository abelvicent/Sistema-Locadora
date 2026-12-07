package com.locadora.dto;

import com.locadora.model.Categoria;

import java.math.BigDecimal;

/** Dados de Categoria devolvidos pela API (com a quantidade de veículos). */
public record CategoriaResponse(
        Long id,
        String nome,
        String descricao,
        BigDecimal valorDiaria,
        int quantidadeVeiculos
) {
    public static CategoriaResponse from(Categoria c) {
        return new CategoriaResponse(
                c.getId(), c.getNome(), c.getDescricao(), c.getValorDiaria(), c.getVeiculos().size());
    }
}
