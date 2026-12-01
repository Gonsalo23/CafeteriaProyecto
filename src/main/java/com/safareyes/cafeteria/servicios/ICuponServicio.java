package com.safareyes.cafeteria.servicios;

import com.safareyes.cafeteria.dtos.request.CuponCreateDTO;
import com.safareyes.cafeteria.dtos.request.CuponValidarDTO;
import com.safareyes.cafeteria.dtos.response.CuponResponseDTO;
import com.safareyes.cafeteria.dtos.response.CuponValidacionResponseDTO;

public interface ICuponServicio {
    // Crea un cupón
    CuponResponseDTO crearCupon(CuponCreateDTO peticion);

    // Valida un cupón y calcula su descuento
    CuponValidacionResponseDTO validarCupon(CuponValidarDTO peticion);
}
