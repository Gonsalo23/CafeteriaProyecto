package com.safareyes.cafeteria.servicios;

import com.safareyes.cafeteria.repositorios.ICategoriaRepositorio;

import java.util.List;

public interface ICategoriaServicio {
    // Lista categorías aplicando filtros
    List<ICategoriaRepositorio.CategoriaResumen> listarCategorias(Integer id, Boolean disponibilidad);

    // Actualiza la disponibilidad de una categoría
    void cambiarDisponibilidadCategoria(Integer id, Boolean disponibilidad);
}
