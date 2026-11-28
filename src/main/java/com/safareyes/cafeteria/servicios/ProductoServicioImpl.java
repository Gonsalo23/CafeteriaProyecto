package com.safareyes.cafeteria.servicios;

import com.safareyes.cafeteria.dtos.request.ProductoCreateDTO;
import com.safareyes.cafeteria.dtos.request.ProductoUpdateDTO;
import com.safareyes.cafeteria.dtos.response.ProductoResponseDTO;
import com.safareyes.cafeteria.excepciones.RecursoNoEncontradoException;
import com.safareyes.cafeteria.mappers.IProductoMapper;
import com.safareyes.cafeteria.modelos.Alergeno;
import com.safareyes.cafeteria.modelos.Categoria;
import com.safareyes.cafeteria.modelos.Producto;
import com.safareyes.cafeteria.repositorios.IAlergenoRepositorio;
import com.safareyes.cafeteria.repositorios.ICategoriaRepositorio;
import com.safareyes.cafeteria.repositorios.IProductoRepositorio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
@Service
public class ProductoServicioImpl implements IProductoServicio, ICategoriaServicio {

    private final IProductoRepositorio productoRepo;
    private final ICategoriaRepositorio categoriaRepo;
    private final IAlergenoRepositorio alergenoRepo;
    private final IProductoMapper productoMapper;

    // Inicializa los repositorios y el mapper
    public ProductoServicioImpl(IProductoRepositorio productoRepo,
                                ICategoriaRepositorio categoriaRepo,
                                IAlergenoRepositorio alergenoRepo,
                                IProductoMapper productoMapper) {
        this.productoRepo = productoRepo;
        this.categoriaRepo = categoriaRepo;
        this.alergenoRepo = alergenoRepo;
        this.productoMapper = productoMapper;
    }

    // Busca un producto activo por ID
    @Override
    @Transactional(readOnly = true)
    public ProductoResponseDTO buscarProductoPorId(Integer id) {
        Producto producto = productoRepo.findById(id)
                .filter(Producto::getActivo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con ID: " + id));
        return productoMapper.toResponseDTO(producto);
    }

    // Lista productos con filtros y paginación
    @Override
    @Transactional(readOnly = true)
    public Page<ProductoResponseDTO> listarProductos(
            Integer categoriaId,
            String nombre,
            BigDecimal precioMaximo,
            Boolean disponible,
            Integer excluirAlergenoId,
            Pageable pageable
    ) {
        return productoRepo.findAll(
                IProductoRepositorio.filtros(categoriaId, nombre, precioMaximo, disponible, excluirAlergenoId),
                pageable
        ).map(productoMapper::toResponseDTO);
    }

    // Lista categorías aplicando filtros
    @Override
    @Transactional(readOnly = true)
    public List<ICategoriaRepositorio.CategoriaResumen> listarCategorias(Integer id, Boolean disponibilidad) {
        return categoriaRepo.listarConCantidadProductosActivos(id, disponibilidad);
    }

    // Actualiza la disponibilidad de una categoría
    @Override
    @Transactional
    public void cambiarDisponibilidadCategoria(Integer id, Boolean disponibilidad) {
        Categoria categoria = categoriaRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada con ID: " + id));
        categoria.setDisponibilidad(disponibilidad);
        categoriaRepo.save(categoria);
    }

    // Crea un producto y asocia sus alérgenos
    @Override
    @Transactional
    public ProductoResponseDTO crearProducto(ProductoCreateDTO dto) {
        Categoria cat = categoriaRepo.findById(dto.idCategoria())
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada con ID: " + dto.idCategoria()));

        Producto producto = productoMapper.toEntity(dto);
        producto.setCategoria(cat);

        if (dto.idAlergenos() != null) {
            if (dto.idAlergenos().isEmpty()) {
                throw new RecursoNoEncontradoException(
                        "No se encontró ningún alérgeno: la lista de alérgenos no puede estar vacía."
                );
            }

            Set<Integer> idsAlergenos = new HashSet<>(dto.idAlergenos());
            List<Alergeno> alergenos = alergenoRepo.findAllById(idsAlergenos);
            if (alergenos.size() != idsAlergenos.size()) {
                Set<Integer> idsEncontrados = alergenos.stream()
                        .map(Alergeno::getId)
                        .collect(Collectors.toSet());
                idsAlergenos.removeAll(idsEncontrados);
                throw new RecursoNoEncontradoException("Alérgenos no encontrados con IDs: " + idsAlergenos);
            }
            producto.setAlergenos(alergenos);
        }

        return productoMapper.toResponseDTO(productoRepo.save(producto));
    }

    // Actualiza un producto y sus alérgenos
    @Override
    @Transactional
    public ProductoResponseDTO actualizarProducto(Integer id, ProductoUpdateDTO dto) {
        Producto producto = productoRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con ID: " + id));

        Categoria cat = categoriaRepo.findById(dto.idCategoria())
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada con ID: " + dto.idCategoria()));

        productoMapper.updateEntityFromDTO(dto, producto);
        producto.setCategoria(cat);

        Set<Integer> idsAlergenos = new HashSet<>(dto.idsAlergenos());
        List<Alergeno> alergenos = alergenoRepo.findAllById(idsAlergenos);
        if (alergenos.size() != idsAlergenos.size()) {
            Set<Integer> idsEncontrados = alergenos.stream()
                    .map(Alergeno::getId)
                    .collect(Collectors.toSet());
            idsAlergenos.removeAll(idsEncontrados);
            throw new RecursoNoEncontradoException("Alérgenos no encontrados con IDs: " + idsAlergenos);
        }
        producto.setAlergenos(alergenos);

        return productoMapper.toResponseDTO(productoRepo.save(producto));
    }

    // Cambia la disponibilidad del producto
    @Override
    @Transactional
    public void cambiarDisponibilidad(Integer id, Boolean disponible) {
        Producto producto = productoRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con ID: " + id));
        producto.setDisponible(disponible);
        productoRepo.save(producto);
    }

    // Da de baja lógica al producto
    @Override
    @Transactional
    public void bajaLogica(Integer id) {
        Producto producto = productoRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con ID: " + id));
        producto.setActivo(false);
        productoRepo.save(producto);
    }

}
