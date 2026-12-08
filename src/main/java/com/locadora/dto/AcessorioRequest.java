package com.locadora.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Dados recebidos para criar/atualizar um Acessório. */
public record AcessorioRequest(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 50, message = "O nome deve ter no máximo 50 caracteres")
        String nome,

        @NotNull(message = "O valor adicional é obrigatório")
        @DecimalMin(value = "0.00", message = "O valor adicional não pode ser negativo")
        BigDecimal valorAdicional
) {
}
