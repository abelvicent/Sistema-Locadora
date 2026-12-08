package com.locadora.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

/** Dados recebidos para criar/atualizar uma CNH. */
public record CnhRequest(
        @NotBlank(message = "O número da CNH é obrigatório")
        @Pattern(regexp = "\\d{11}", message = "O número da CNH deve ter 11 dígitos")
        String numero,

        @NotBlank(message = "A categoria da CNH é obrigatória")
        @Pattern(regexp = "(?i)A|B|AB|C|D|E|AC|AD|AE",
                message = "Categoria da CNH inválida (A, B, AB, C, D, E, AC, AD ou AE)")
        String categoria,

        @NotNull(message = "A data de validade é obrigatória")
        LocalDate dataValidade,

        @NotNull(message = "O ID do cliente é obrigatório")
        Long clienteId
) {
}
