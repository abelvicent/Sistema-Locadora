package com.locadora.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Dados recebidos para criar/atualizar uma Categoria. */
public record CategoriaRequest(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 50, message = "O nome deve ter no máximo 50 caracteres")
        String nome,

        @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres")
        String descricao,

        @NotNull(message = "O valor da diária é obrigatório")
        @DecimalMin(value = "0.01", message = "O valor da diária deve ser maior que zero")
        BigDecimal valorDiaria
) {
}
