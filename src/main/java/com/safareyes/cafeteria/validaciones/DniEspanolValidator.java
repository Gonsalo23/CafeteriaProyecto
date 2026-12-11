package com.safareyes.cafeteria.validaciones;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Locale;

public class DniEspanolValidator implements ConstraintValidator<DniEspanol, String> {

    private static final String
            LETRAS_CONTROL = "TRWAGMYFPDXBNJZSQVHLCKE";

    @Override
    public boolean isValid(String dni, ConstraintValidatorContext context) {
        if (dni == null || dni.isBlank()) {
            return true;
        }

        String normalizado = dni.trim().toUpperCase(Locale.ROOT);
        if (!normalizado.matches("\\d{8}[A-Z]")) {
            return false;
        }

        int numero = Integer.parseInt(normalizado.substring(0, 8));
        char letraEsperada = LETRAS_CONTROL.charAt(numero % LETRAS_CONTROL.length());
        return normalizado.charAt(8) == letraEsperada;
    }
}
