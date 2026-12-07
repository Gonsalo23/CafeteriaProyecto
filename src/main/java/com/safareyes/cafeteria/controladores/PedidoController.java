package com.safareyes.cafeteria.controladores;

import com.safareyes.cafeteria.dtos.request.PedidoCreateDTO;
import com.safareyes.cafeteria.dtos.request.PedidoEstadoDTO;
import com.safareyes.cafeteria.dtos.response.PedidoResponseDTO;
import com.safareyes.cafeteria.dtos.response.ProductoRankingDTO;
import com.safareyes.cafeteria.dtos.response.VentasDiaDTO;
import com.safareyes.cafeteria.servicios.IPedidoServicio;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@Validated
public class PedidoController {

    private final IPedidoServicio pedidoServicio;

    // Crea un pedido
    @PostMapping("/pedidos")
    @PreAuthorize("hasAnyRole('CLIENTE', 'BARISTA')")
    public ResponseEntity<PedidoResponseDTO> crear(
            @Valid @RequestBody PedidoCreateDTO peticion,
            Authentication autenticacion
    ) {
        boolean esBarista = autenticacion.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_BARISTA"));
        PedidoResponseDTO creado = pedidoServicio.crearPedido(
                peticion, autenticacion.getName(), esBarista);
        var ubicacion = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(creado.id())
                .toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    // Lista pedidos con filtros y paginación
    @GetMapping("/pedidos")
    @PreAuthorize("hasAnyRole('CLIENTE', 'BARISTA', 'ADMIN')")
    public Page<PedidoResponseDTO> listar(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @PageableDefault(size = 10, sort = "fecha", direction = Sort.Direction.DESC) Pageable pageable,
            Authentication autenticacion
    ) {
        boolean accesoGlobal = autenticacion.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")
                        || authority.getAuthority().equals("ROLE_BARISTA"));
        return pedidoServicio.listarPedidos(
                estado, desde, hasta, pageable, autenticacion.getName(), accesoGlobal);
    }

    // Busca un pedido por su ID
    @GetMapping("/pedidos/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'BARISTA', 'ADMIN')")
    public PedidoResponseDTO buscarPorId(@PathVariable Integer id, Authentication autenticacion) {
        boolean accesoGlobal = autenticacion.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")
                        || authority.getAuthority().equals("ROLE_BARISTA"));
        return pedidoServicio.buscarPedidoPorId(id, autenticacion.getName(), accesoGlobal);
    }

    // Cambia el estado de un pedido.
    @PatchMapping("/pedidos/{id}/estado")
    @PreAuthorize("hasAnyRole('ADMIN', 'BARISTA')")
    public PedidoResponseDTO cambiarEstado(
            @PathVariable Integer id,
            @Valid @RequestBody PedidoEstadoDTO peticion
    ) {
        return pedidoServicio.cambiarEstado(id, peticion);
    }

    // Consulta las ventas de un día
    @GetMapping({"/informes/ventas-dia", "/api/v1/informes/ventas-dia"})
    @PreAuthorize("hasRole('ADMIN')")
    public VentasDiaDTO ventasDia(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha
    ) {
        return pedidoServicio.consultarVentasDia(fecha);
    }

    // Lista los productos más vendidos
    @GetMapping({
            "/informes/productos-ranking",
            "/api/v1/informes/productos-top"
    })
    @PreAuthorize("hasRole('ADMIN')")
    public List<ProductoRankingDTO> productosMasVendidos(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam @Min(1) int limite
    ) {
        return pedidoServicio.consultarProductosMasVendidos(desde, hasta, limite);
    }
}
