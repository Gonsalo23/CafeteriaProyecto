package com.safareyes.cafeteria.dtos.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.List;

public record ProductoResponseDTO(
        // Identificador del producto
        Integer id,
        // Nombre del producto
        String nombre,
        // Descripción del producto
        String descripcion,
        // Precio actual
        BigDecimal precio,
        // Disponibilidad para pedidos
        Boolean disponible,
        // Estado de actividad
        Boolean activo,
        // Nombre de la categoría
        String categoriaNombre,
        // Alérgenos del producto
        List<String> alergenos
) {}
