package com.safareyes.cafeteria.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;


@Data
@AllArgsConstructor
public class VentasHoraDTO {

    // Hora del registro
    private BigDecimal hora;
    // Ventas de esa hora
    private BigDecimal ventas;
}
