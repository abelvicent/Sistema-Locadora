package com.locadora.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Dados recebidos para criar/atualizar um Veículo. */
public record VeiculoRequest(
        @NotBlank(message = "A placa é obrigatória")
        @Pattern(regexp = "(?i)[A-Z]{3}-?\\d[A-Z0-9]\\d{2}",
                message = "Placa inválida (ex.: ABC-1234 ou ABC1D23)")
        String placa,

        @NotBlank(message = "O modelo é obrigatório")
        @Size(max = 50, message = "O modelo deve ter no máximo 50 caracteres")
        String modelo,

        @NotBlank(message = "A marca é obrigatória")
        @Size(max = 50, message = "A marca deve ter no máximo 50 caracteres")
        String marca,

        @NotNull(message = "O ano é obrigatório")
        @Min(value = 1950, message = "O ano deve ser maior ou igual a 1950")
        @Max(value = 2100, message = "O ano deve ser menor ou igual a 2100")
        Integer ano,

        @Size(max = 30, message = "A cor deve ter no máximo 30 caracteres")
        String cor,

        /** Se não for informado, o veículo é cadastrado como disponível. */
        Boolean disponivel,

        @NotNull(message = "O ID da categoria é obrigatório")
        Long categoriaId,

        /** Opcional: IDs dos acessórios do veículo. */
        List<Long> acessorioIds
) {
}
