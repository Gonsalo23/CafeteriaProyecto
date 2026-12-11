package com.safareyes.cafeteria.controladores;

import com.safareyes.cafeteria.modelos.Alergeno;
import com.safareyes.cafeteria.repositorios.IAlergenoRepositorio;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class AlergenoController {

    private final IAlergenoRepositorio alergenoRepositorio;

    @GetMapping({"/alergenos", "/api/v1/alergenos"})
    public List<Alergeno> listar() {
        return alergenoRepositorio.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
    }
}
