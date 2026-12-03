package com.safareyes.cafeteria.controladores;

import com.safareyes.cafeteria.dtos.request.CuponCreateDTO;
import com.safareyes.cafeteria.dtos.request.CuponValidarDTO;
import com.safareyes.cafeteria.dtos.response.CuponResponseDTO;
import com.safareyes.cafeteria.dtos.response.CuponValidacionResponseDTO;
import com.safareyes.cafeteria.servicios.ICuponServicio;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequiredArgsConstructor
public class CuponController {
    private final ICuponServicio cuponServicio;

    // Crea un cupón
    @PostMapping("/cupones")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CuponResponseDTO> crear(@Valid @RequestBody CuponCreateDTO peticion) {
        CuponResponseDTO creado = cuponServicio.crearCupon(peticion);
        var ubicacion = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(creado.id())
                .toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    // Valida un cupón
    @PostMapping("/cupones/validar")
    @PreAuthorize("hasAnyRole('CLIENTE', 'ADMIN', 'BARISTA')")
    public CuponValidacionResponseDTO validar(@Valid @RequestBody CuponValidarDTO peticion) {
        return cuponServicio.validarCupon(peticion);
    }
}
