package com.safareyes.cafeteria.servicios;

import com.safareyes.cafeteria.dtos.request.ProductoCreateDTO;
import com.safareyes.cafeteria.dtos.request.ProductoUpdateDTO;
import com.safareyes.cafeteria.dtos.response.ProductoResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface IProductoServicio {
    // Busca un producto por ID
    ProductoResponseDTO buscarProductoPorId(Integer id);

    // Lista productos con filtros y paginación
    Page<ProductoResponseDTO> listarProductos(
            Integer categoriaId,
            String nombre,
            BigDecimal precioMaximo,
            Boolean disponible,
            Integer excluirAlergenoId,
            Pageable pageable
    );

    // Crea un producto
    ProductoResponseDTO crearProducto(ProductoCreateDTO dto); // Recibe CreateDTO, devuelve ResponseDTO

    // Actualiza un producto
    ProductoResponseDTO actualizarProducto(Integer id, ProductoUpdateDTO dto);

    // Cambia la disponibilidad del producto
    void cambiarDisponibilidad(Integer id, Boolean disponible);

    // Da de baja lógica al producto
    void bajaLogica(Integer id);
}