package com.locadora.dto;

import com.locadora.model.Veiculo;

/** Dados de Veículo devolvidos pela API (com a categoria resumida). */
public record VeiculoResponse(
        Long id,
        String placa,
        String modelo,
        String marca,
        Integer ano,
        String cor,
        boolean disponivel,
        Long categoriaId,
        String categoriaNome
) {
    public static VeiculoResponse from(Veiculo v) {
        return new VeiculoResponse(
                v.getId(), v.getPlaca(), v.getModelo(), v.getMarca(), v.getAno(), v.getCor(),
                v.isDisponivel(), v.getCategoria().getId(), v.getCategoria().getNome());
    }
}
