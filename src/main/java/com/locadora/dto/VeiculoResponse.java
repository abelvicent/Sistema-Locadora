package com.locadora.dto;

import com.locadora.model.Veiculo;

import java.util.Comparator;
import java.util.List;

/** Dados de Veículo devolvidos pela API (com categoria e acessórios resumidos). */
public record VeiculoResponse(
        Long id,
        String placa,
        String modelo,
        String marca,
        Integer ano,
        String cor,
        boolean disponivel,
        Long categoriaId,
        String categoriaNome,
        List<AcessorioResponse> acessorios
) {
    public static VeiculoResponse from(Veiculo v) {
        List<AcessorioResponse> acessorios = v.getAcessorios().stream()
                .map(AcessorioResponse::from)
                .sorted(Comparator.comparing(AcessorioResponse::nome))
                .toList();
        return new VeiculoResponse(
                v.getId(), v.getPlaca(), v.getModelo(), v.getMarca(), v.getAno(), v.getCor(),
                v.isDisponivel(), v.getCategoria().getId(), v.getCategoria().getNome(), acessorios);
    }
}
