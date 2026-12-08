package com.locadora.dto;

import com.locadora.model.Acessorio;

import java.math.BigDecimal;

/** Dados de Acessório devolvidos pela API. */
public record AcessorioResponse(
        Long id,
        String nome,
        BigDecimal valorAdicional
) {
    public static AcessorioResponse from(Acessorio a) {
        return new AcessorioResponse(a.getId(), a.getNome(), a.getValorAdicional());
    }
}
