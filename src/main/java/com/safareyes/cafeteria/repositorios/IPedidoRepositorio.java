package com.safareyes.cafeteria.repositorios;

import com.safareyes.cafeteria.dtos.response.VentasDiaDTO;
import com.safareyes.cafeteria.dtos.response.VentasHoraDTO;
import com.safareyes.cafeteria.modelos.Pedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Repository

// Consulta y gestiona pedidos e informes
public interface IPedidoRepositorio extends JpaRepository<Pedido, Integer>, JpaSpecificationExecutor<Pedido> {

    // Calcula el siguiente turno del día
    @Query(value = """
            select coalesce(max(numero_turno), 0) + 1
            from cafeteria.pedido
            where fecha >= :inicio and fecha < :fin
            """, nativeQuery = true)
    Integer siguienteNumeroTurno(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin
    );

    // Cuenta usos no cancelados de un cupón
    @Query("""
            select count(p)
            from Pedido p
            where p.cupon.id = :cuponId
              and lower(p.estado) <> 'cancelado'
            """)
    long countUsosActivosDeCupon(@Param("cuponId") Integer cuponId);

            // Filtra pedidos por estado y fechas
    static Specification<Pedido> filtros(
            String estado,
            LocalDateTime desde,
            LocalDateTime hastaExclusivo,
            Integer clienteId
    ) {
        Specification<Pedido> specification =
                (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();

        if (estado != null && !estado.isBlank()) {
            String estadoNormalizado = estado.trim().toLowerCase(Locale.ROOT);
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(criteriaBuilder.lower(root.get("estado")), estadoNormalizado));
        }

        if (desde != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.greaterThanOrEqualTo(root.get("fecha"), desde));
        }

        if (hastaExclusivo != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.lessThan(root.get("fecha"), hastaExclusivo));
        }

        if (clienteId != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("cliente").get("id"), clienteId));
        }

        return specification;
    }

    // Resume ventas por hora
    @Query(nativeQuery = true, value = "select extract(hour from pe.fecha) as hora, sum(dp.cantidad * dp.precio) as ventas from cafeteria.pedido pe join cafeteria.detalle_pedido dp on dp.id_pedido = pe.id where pe.estado = 'entregado' group by hora order by hora")

    List<VentasHoraDTO> ventasPorHora();

    // Resume ventas y desglose de IVA de un día
    @Query(nativeQuery = true, value = """
            select count(distinct pe.id) as num_pedidos,
                   coalesce(sum(dp.cantidad * dp.precio), 0) as total,
                   coalesce(round(sum(dp.cantidad * dp.precio) / 1.10, 2), 0) as base,
                   coalesce(round(
                       sum(dp.cantidad * dp.precio)
                           - sum(dp.cantidad * dp.precio) / 1.10,
                       2
                   ), 0) as iva
            from cafeteria.pedido pe
            join cafeteria.detalle_pedido dp on dp.id_pedido = pe.id
            where pe.estado = 'entregado'
              and pe.fecha >= :inicio
              and pe.fecha < :fin
            """)
    VentasDiaDTO ventasDia(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin

            );

    Optional<Pedido> findById(Integer id);

    // Obtiene las líneas de un pedido
    @Query(value = """
            select dp.id_producto as "productoId",
                   p.nombre as "productoNombre",
                   dp.cantidad as cantidad,
                   dp.precio as "precioUnitario",
                   (dp.cantidad * dp.precio) as subtotal
            from cafeteria.detalle_pedido dp
            join cafeteria.producto p on p.id = dp.id_producto
            where dp.id_pedido = :pedidoId
            order by dp.id
            """, nativeQuery = true)
    List<LineaPedidoProjection> buscarLineasPorPedidoId(@Param("pedidoId") Integer pedidoId);

    interface LineaPedidoProjection {
        Integer getProductoId();
        String getProductoNombre();
        Integer getCantidad();
        java.math.BigDecimal getPrecioUnitario();
        java.math.BigDecimal getSubtotal();
    }

}
