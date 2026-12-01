package com.safareyes.cafeteria.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ProductoRankingDTO {

    // Nombre del producto
    private String nombre;
    // Unidades vendidas
    private Long totalVendido;
}
