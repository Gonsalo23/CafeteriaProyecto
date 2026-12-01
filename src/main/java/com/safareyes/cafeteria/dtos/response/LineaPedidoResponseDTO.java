package com.safareyes.cafeteria.dtos.response;

import java.math.BigDecimal;

public record LineaPedidoResponseDTO(
        // ID del producto
        Integer productoId,
        // Nombre del producto
        String productoNombre,
        // Unidades pedidas
        Integer cantidad,
        // Precio por unidad
        BigDecimal precioUnitario,
        // Importe de la línea
        BigDecimal subtotal
) {
}
