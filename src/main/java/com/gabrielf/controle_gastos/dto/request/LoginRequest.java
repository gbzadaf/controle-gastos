package com.gabrielf.controle_gastos.dto.request;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank
        String usuario,

        @NotBlank
        String senha
) {
}
