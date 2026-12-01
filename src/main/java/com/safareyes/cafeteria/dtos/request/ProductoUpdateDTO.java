package com.safareyes.cafeteria.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

public record ProductoUpdateDTO(
  // Nuevo nombre
  @NotBlank(message = "El nombre es obligatorio")
  String nombre,
  // Nueva descripción
  String descripcion,

  // Nuevo precio
  @NotNull(message = "El precio es obligatorio")
  @Positive(message = "El precio debe ser mayor que 0")
  BigDecimal precio,

  // Nueva categoría
  @NotNull(message = "El ID de la categoria es obligatorio")
  Integer idCategoria,

  // Lista completa de alérgenos
  @NotNull(message = "La lista de alérgenos es obligatoria; usa [] si no tiene")
  List<@NotNull @Positive Integer> idsAlergenos

) {}
