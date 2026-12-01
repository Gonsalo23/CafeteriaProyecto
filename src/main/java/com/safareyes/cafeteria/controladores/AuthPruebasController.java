package com.safareyes.cafeteria.controladores;

import com.safareyes.cafeteria.dtos.request.RegistroPruebaRequest;
import com.safareyes.cafeteria.dtos.request.RegistroRequest;
import com.safareyes.cafeteria.dtos.response.UsuarioResponse;
import com.safareyes.cafeteria.servicios.AuthServicio;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("dev")
public class AuthPruebasController {

    private final AuthServicio authServicio;

    public AuthPruebasController(AuthServicio authServicio) {
        this.authServicio = authServicio;
    }

    @PostMapping({"/api/v1/auth/registro-test", "/auth/registro-test"})
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registroPruebas(@Valid @RequestBody RegistroPruebaRequest peticion) {
        RegistroRequest registro = new RegistroRequest(
                peticion.nombre(), peticion.email(), peticion.password());
        return authServicio.registrar(registro, peticion.rol());
    }
}
