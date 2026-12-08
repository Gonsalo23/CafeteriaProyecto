package com.safareyes.cafeteria.mappers;

import com.safareyes.cafeteria.dtos.response.LineaPedidoResponseDTO;
import com.safareyes.cafeteria.dtos.response.PedidoResponseDTO;
import com.safareyes.cafeteria.modelos.Pedido;
import com.safareyes.cafeteria.repositorios.IPedidoRepositorio;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Mapper(componentModel = "spring")
public interface IPedidoMapper {

    // Convierte un pedido a su respuesta
    @Mapping(target = "clienteId", source = "cliente.id")
    @Mapping(target = "lineas", expression = "java(toDetalleResponseDTO(pedido.getDetalles()))")
    @Mapping(target = "importeDescuento", source = "descuento.importe")
    @Mapping(target = "subtotal", expression = "java(calcularSubtotalDesdeDetalles(pedido.getDetalles()))")
    @Mapping(target = "total", expression = "java(calcularTotalDesdePedido(pedido))")
    @Mapping(target = "baseImponible", expression = "java(calcularBaseDesdeDetalles(pedido.getDetalles()))")
    @Mapping(target = "cuotaIva", expression = "java(calcularIvaDesdeDetalles(pedido.getDetalles()))")
    PedidoResponseDTO toResponseDTO(Pedido pedido);

    default List<LineaPedidoResponseDTO> toDetalleResponseDTO(List<com.safareyes.cafeteria.modelos.DetallePedido> detalles) {
        if (detalles == null) return List.of();
        return detalles.stream()
                .map(d -> new LineaPedidoResponseDTO(
                        d.getProducto().getId(),
                        d.getProducto().getNombre(),
                        d.getCantidad(),
                        d.getPrecio(),
                        d.getPrecio().multiply(BigDecimal.valueOf(d.getCantidad())).setScale(2, RoundingMode.HALF_UP)
                ))
                .toList();
    }

    default BigDecimal calcularSubtotalDesdeDetalles(List<com.safareyes.cafeteria.modelos.DetallePedido> detalles) {
        if (detalles == null) return BigDecimal.ZERO;
        return detalles.stream()
                .map(d -> d.getPrecio().multiply(BigDecimal.valueOf(d.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    default BigDecimal calcularTotalDesdePedido(Pedido pedido) {
        BigDecimal subtotal = calcularSubtotalDesdeDetalles(pedido.getDetalles());
        BigDecimal descuento = (pedido.getDescuento() != null && pedido.getDescuento().getImporte() != null)
                ? pedido.getDescuento().getImporte()
                : BigDecimal.ZERO;
        return subtotal.subtract(descuento).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }

    default BigDecimal calcularBaseDesdeDetalles(List<com.safareyes.cafeteria.modelos.DetallePedido> detalles) {
        return calcularSubtotalDesdeDetalles(detalles)
                .divide(new BigDecimal("1.10"), 2, RoundingMode.HALF_UP);
    }

    default BigDecimal calcularIvaDesdeDetalles(List<com.safareyes.cafeteria.modelos.DetallePedido> detalles) {
        BigDecimal sub = calcularSubtotalDesdeDetalles(detalles);
        BigDecimal base = calcularBaseDesdeDetalles(detalles);
        return sub.subtract(base).setScale(2, RoundingMode.HALF_UP);
    }

    // Convierte una lista de pedidos
    List<PedidoResponseDTO> toResponseDTO(List<Pedido> pedidos);

    // Convierte una línea consultada a su respuesta
    LineaPedidoResponseDTO toResponseDTO(IPedidoRepositorio.LineaPedidoProjection linea);

    // Convierte una lista de líneas
    List<LineaPedidoResponseDTO> toLineaResponseDTO(List<IPedidoRepositorio.LineaPedidoProjection> lineas);

    // Convierte el pedido incluyendo sus líneas y cálculos financieros
    @Mapping(target = "clienteId", source = "pedido.cliente.id")
    @Mapping(target = "lineas", source = "lineas")
    @Mapping(target = "importeDescuento", source = "pedido.descuento.importe")
    @Mapping(target = "subtotal", expression = "java(calcularSubtotal(lineas))")
    @Mapping(target = "total", expression = "java(calcularTotal(pedido, lineas))")
    @Mapping(target = "baseImponible", expression = "java(calcularBase(lineas))")
    @Mapping(target = "cuotaIva", expression = "java(calcularIva(lineas))")
    PedidoResponseDTO toResponseDTO(
            Pedido pedido,
            List<LineaPedidoResponseDTO> lineas
    );

    default BigDecimal calcularSubtotal(List<LineaPedidoResponseDTO> lineas) {
        if (lineas == null) return BigDecimal.ZERO;
        return lineas.stream()
                .map(LineaPedidoResponseDTO::subtotal)
                .filter(s -> s != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    default BigDecimal calcularTotal(Pedido pedido, List<LineaPedidoResponseDTO> lineas) {
        BigDecimal subtotal = calcularSubtotal(lineas);
        BigDecimal descuento = (pedido.getDescuento() != null && pedido.getDescuento().getImporte() != null)
                ? pedido.getDescuento().getImporte()
                : BigDecimal.ZERO;
        return subtotal.subtract(descuento).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }

    default BigDecimal calcularBase(List<LineaPedidoResponseDTO> lineas) {
        return calcularSubtotal(lineas)
                .divide(new BigDecimal("1.10"), 2, RoundingMode.HALF_UP);
    }

    default BigDecimal calcularIva(List<LineaPedidoResponseDTO> lineas) {
        BigDecimal sub = calcularSubtotal(lineas);
        BigDecimal base = calcularBase(lineas);
        return sub.subtract(base).setScale(2, RoundingMode.HALF_UP);
    }
}
