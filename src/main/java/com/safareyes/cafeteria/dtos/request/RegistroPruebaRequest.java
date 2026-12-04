package com.safareyes.cafeteria.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import com.safareyes.cafeteria.validaciones.DniEspanol;

public record RegistroPruebaRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre,
        @NotBlank(message = "El email es obligatorio")
        @jakarta.validation.constraints.Email(message = "El email no tiene un formato válido")
        @Size(max = 150, message = "El email no puede superar los 150 caracteres")
        String email,
        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
        String password,
        @NotBlank(message = "El rol es obligatorio")
        @Pattern(regexp = "(?i)cliente|admin|barista",
                message = "El rol debe ser cliente, admin o barista")
        String rol,
        @DniEspanol
        String dni
) {
}
