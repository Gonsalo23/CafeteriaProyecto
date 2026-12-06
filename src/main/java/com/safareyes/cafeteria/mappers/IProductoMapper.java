package com.safareyes.cafeteria.mappers;

import com.safareyes.cafeteria.dtos.request.ProductoCreateDTO;
import com.safareyes.cafeteria.dtos.request.ProductoUpdateDTO;
import com.safareyes.cafeteria.dtos.response.ProductoResponseDTO;
import com.safareyes.cafeteria.modelos.Alergeno;
import com.safareyes.cafeteria.modelos.Producto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface IProductoMapper {

    // Convierte la solicitud en entidad
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "disponible", constant = "true")
    @Mapping(target = "activo", constant = "true")
    @Mapping(target = "iva", ignore = true)
    @Mapping(target = "precio_iva", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    @Mapping(target = "alergenos", ignore = true)
    Producto toEntity(ProductoCreateDTO dto);

    // Convierte el producto a su respuesta
    @Mapping(target = "categoriaNombre", source = "categoria.nombre")
    @Mapping(target = "alergenos", expression = "java(mapAlergenos(producto.getAlergenos()))")
    ProductoResponseDTO toResponseDTO(Producto producto);

    // Actualiza la entidad con los datos recibidos
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "disponible", ignore = true)
    @Mapping(target = "activo", ignore = true)
    @Mapping(target = "iva", ignore = true)
    @Mapping(target = "precio_iva", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    @Mapping(target = "alergenos", ignore = true)
    void updateEntityFromDTO(ProductoUpdateDTO dto, @MappingTarget Producto producto);

    // Extrae los nombres de los alérgenos
    default List<String> mapAlergenos(List<Alergeno> alergenos) {
        if (alergenos == null) return List.of();
        return alergenos.stream().map(Alergeno::getNombre).collect(Collectors.toList());
    }

}
