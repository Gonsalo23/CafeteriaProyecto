package com.safareyes.cafeteria.dtos.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PedidoResponseDTO(
        // Identificador del pedido
        Integer id,
        // Turno asignado
        Integer numeroTurno,
        // Fecha de creación
        LocalDateTime fecha,
        // Estado actual
        String estado,
        // Cliente asociado
        Integer clienteId,
        // Líneas incluidas
        List<LineaPedidoResponseDTO> lineas,
        
        // --- Campos Financieros ---
        BigDecimal subtotal,
        BigDecimal importeDescuento,
        BigDecimal baseImponible,
        BigDecimal cuotaIva,
        BigDecimal total
) {
}
