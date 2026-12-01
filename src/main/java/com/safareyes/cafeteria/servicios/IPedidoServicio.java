package com.safareyes.cafeteria.servicios;

import com.safareyes.cafeteria.dtos.request.PedidoCreateDTO;
import com.safareyes.cafeteria.dtos.request.PedidoEstadoDTO;
import com.safareyes.cafeteria.dtos.response.PedidoResponseDTO;
import com.safareyes.cafeteria.dtos.response.ProductoRankingDTO;
import com.safareyes.cafeteria.dtos.response.VentasDiaDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface IPedidoServicio {
    // Lista pedidos con filtros y paginación
    Page<PedidoResponseDTO> listarPedidos(String estado, LocalDate desde, LocalDate hasta, Pageable pageable);

    // Busca un pedido por ID
    PedidoResponseDTO buscarPedidoPorId(Integer id);

    // Crea un pedido
    PedidoResponseDTO crearPedido(PedidoCreateDTO peticion);

    // Actualiza el estado de un pedido
    PedidoResponseDTO cambiarEstado(Integer id, PedidoEstadoDTO peticion);

    // Resume las ventas de un día
    VentasDiaDTO consultarVentasDia(LocalDate fecha);

    // Clasifica los productos más vendidos en un periodo
    java.util.List<ProductoRankingDTO> consultarProductosMasVendidos(LocalDate desde, LocalDate hasta, int limite);
}
