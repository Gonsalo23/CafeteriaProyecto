package com.safareyes.cafeteria.dtos.response;

public record UsuarioResponse(
        Integer id,
        String nombre,
        String email,
        String rol
) {
}
