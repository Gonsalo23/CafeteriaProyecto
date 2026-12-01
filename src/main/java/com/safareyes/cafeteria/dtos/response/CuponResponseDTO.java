package com.safareyes.cafeteria.dtos.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CuponResponseDTO(
        // Identificador del cupón
        Integer id,
        // Código promocional
        String codigo,
        // Tipo de descuento
        String tipo,
        // Valor del descuento
        BigDecimal valor,
        // Inicio de vigencia
        LocalDateTime fechaInicio,
        // Fin de vigencia
        LocalDateTime fechaFin,
        // Usos máximos permitidos
        Integer maxUsos,
        // Importe mínimo requerido
        BigDecimal importeMinimo,
        // Cliente autorizado, si aplica
        String emailCliente,
        // Indica si está activo
        Boolean activo
) {
}
