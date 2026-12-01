package com.safareyes.cafeteria.dtos.response;


import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class VentasDiaDTO {

    // Cantidad de pedidos
    private Long numPedidos;
    // Importe total vendido
    private BigDecimal total;
    // Base antes de IVA
    private BigDecimal base;
    // IVA total
    private BigDecimal iva;

}
