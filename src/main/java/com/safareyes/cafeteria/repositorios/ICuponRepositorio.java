package com.safareyes.cafeteria.repositorios;

import com.safareyes.cafeteria.modelos.Cupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository

// Consulta y gestiona los cupones
public interface ICuponRepositorio extends JpaRepository<Cupon, Integer> {
    // Busca un cupón ignorando mayúsculas
    Optional<Cupon> findByCodigoIgnoreCase(String codigo);

    // Comprueba si el código ya existe
    boolean existsByCodigoIgnoreCase(String codigo);
}
