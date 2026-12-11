package com.safareyes.cafeteria.dtos.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import com.safareyes.cafeteria.validaciones.DniEspanol;

public record RegistroRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre,
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato vÃ¡lido")
        @Size(max = 150, message = "El email no puede superar los 150 caracteres")
        String email,
        @NotBlank(message = "La contraseÃ±a es obligatoria")
        @Size(min = 8, max = 72, message = "La contraseÃ±a debe tener entre 8 y 72 caracteres")
        String password,
        @NotBlank(message = "El DNI es obligatorio")
        @DniEspanol
        String dni
) {
}
