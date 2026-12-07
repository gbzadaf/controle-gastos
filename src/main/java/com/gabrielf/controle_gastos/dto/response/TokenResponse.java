package com.gabrielf.controle_gastos.dto.response;

public record TokenResponse(
        String token,
        String tipo,
        long expiraEmSegundos
) {
}
