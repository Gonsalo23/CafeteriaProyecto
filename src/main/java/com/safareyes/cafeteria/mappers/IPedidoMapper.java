package com.safareyes.cafeteria.mappers;

import com.safareyes.cafeteria.dtos.response.LineaPedidoResponseDTO;
import com.safareyes.cafeteria.dtos.response.PedidoResponseDTO;
import com.safareyes.cafeteria.modelos.Pedido;
import com.safareyes.cafeteria.repositorios.IPedidoRepositorio;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IPedidoMapper {

    // Convierte un pedido a su respuesta
    @Mapping(target = "clienteId", source = "cliente.id")
    @Mapping(target = "lineas", ignore = true)
    PedidoResponseDTO toResponseDTO(Pedido pedido);

    // Convierte una lista de pedidos
    List<PedidoResponseDTO> toResponseDTO(List<Pedido> pedidos);

    // Convierte una línea consultada a su respuesta
    LineaPedidoResponseDTO toResponseDTO(IPedidoRepositorio.LineaPedidoProjection linea);

    // Convierte una lista de líneas
    List<LineaPedidoResponseDTO> toLineaResponseDTO(List<IPedidoRepositorio.LineaPedidoProjection> lineas);

    // Convierte el pedido incluyendo sus líneas
    @Mapping(target = "clienteId", source = "pedido.cliente.id")
    @Mapping(target = "lineas", source = "lineas")
    PedidoResponseDTO toResponseDTO(
            Pedido pedido,
            List<LineaPedidoResponseDTO> lineas
    );
}
