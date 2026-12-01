package com.safareyes.cafeteria.dtos.response;

import java.math.BigDecimal;

public record CuponValidacionResponseDTO(
        // Código comprobado
        String codigo,
        // Resultado de la validación
        boolean valido,
        // Descuento calculado
        BigDecimal descuentoAplicado,
        // Total tras el descuento
        BigDecimal totalConDescuento,
        // Motivo o resultado
        String mensaje
) {
}
