package com.safareyes.cafeteria.controladores;

import com.safareyes.cafeteria.dtos.request.LoginRequest;
import com.safareyes.cafeteria.dtos.request.RegistroRequest;
import com.safareyes.cafeteria.dtos.response.TokenResponse;
import com.safareyes.cafeteria.dtos.response.UsuarioResponse;
import com.safareyes.cafeteria.seguridad.JwtService;
import com.safareyes.cafeteria.seguridad.UsuarioDetails;
import com.safareyes.cafeteria.servicios.AuthServicio;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/v1/auth", "/auth"})
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AuthServicio authServicio;

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest peticion) {
        Authentication autenticacion = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        peticion.email().trim(), peticion.password()
                )
        );
        UsuarioDetails detalles = (UsuarioDetails) autenticacion.getPrincipal();
        return new TokenResponse(
                jwtService.generar(detalles),
                "Bearer",
                jwtService.getSegundosDeVida(),
                detalles.usuario().getNombre(),
                detalles.usuario().getRol().toUpperCase()
        );
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registro(@Valid @RequestBody RegistroRequest peticion) {
        return authServicio.registrar(peticion, "cliente");
    }
}
