package com.safareyes.cafeteria.dtos.response;

public record TokenResponse(
        String token,
        String tipo,
        long expiraEnSegundos,
        String nombre,
        String rol
) {
}
