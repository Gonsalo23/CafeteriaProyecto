package com.safareyes.cafeteria.controladores;

import com.safareyes.cafeteria.dtos.request.ProductoCreateDTO;
import com.safareyes.cafeteria.dtos.request.ProductoDisponibilidadDTO;
import com.safareyes.cafeteria.dtos.request.ProductoUpdateDTO;
import com.safareyes.cafeteria.dtos.response.ProductoResponseDTO;
import com.safareyes.cafeteria.servicios.IProductoServicio;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final IProductoServicio productoServicio;

    // Lista productos con filtros y paginación
    @GetMapping
    public Page<ProductoResponseDTO> listar(
            @RequestParam(required = false) Integer categoriaId,
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) BigDecimal precioMaximo,
            @RequestParam(required = false) Boolean disponible,
            @RequestParam(required = false) Integer excluirAlergenoId,
            @PageableDefault(size = 10, sort = "nombre") Pageable pageable
    ) {
        return productoServicio.listarProductos(
                categoriaId, nombre, precioMaximo, disponible, excluirAlergenoId, pageable
        );
    }

    // Busca un producto por su ID
    @GetMapping("/{id}")
    public ProductoResponseDTO buscarPorId(@PathVariable Integer id) {
        return productoServicio.buscarProductoPorId(id);
    }

    // Crea un producto
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductoResponseDTO> crear(@Valid @RequestBody ProductoCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoServicio.crearProducto(dto));
    }

    // Actualiza un producto
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductoResponseDTO> actualizar(@PathVariable Integer id, @Valid @RequestBody ProductoUpdateDTO dto) {
        return ResponseEntity.ok(productoServicio.actualizarProducto(id, dto));
    }

    // Cambia la disponibilidad del producto
    @PatchMapping("/{id}/disponibilidad")
    @PreAuthorize("hasAnyRole('ADMIN', 'BARISTA')")
    public ResponseEntity<Void> cambiarDisponibilidad(@PathVariable Integer id, @Valid @RequestBody ProductoDisponibilidadDTO dto) {
        if (dto.disponible() == null || !dto.disponible().isBoolean()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El campo disponible debe ser true o false."
            );
        }
        productoServicio.cambiarDisponibilidad(id, dto.disponible().booleanValue());
        return ResponseEntity.noContent().build();
    }

    // Da de baja un producto
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        productoServicio.bajaLogica(id);
        return ResponseEntity.noContent().build();
    }

    // Ruta de compatibilidad; la ruta REST canónica es DELETE /{id}.
    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> darDeBaja(@PathVariable Integer id) {
        productoServicio.bajaLogica(id);
        return ResponseEntity.noContent().build();
    }

}
