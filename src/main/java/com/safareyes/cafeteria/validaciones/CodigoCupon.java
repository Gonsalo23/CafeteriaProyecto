package com.safareyes.cafeteria.validaciones;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = CodigoCuponValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
// Valida que el código del cupón tenga caracteres permitidos
public @interface CodigoCupon {
    // Mensaje cuando el código no es válido
    String message() default "El código del cupón solo puede contener letras, números y guiones";

    // Grupos de validación
    Class<?>[] groups() default {};

    // Datos adicionales de la restricción
    Class<? extends Payload>[] payload() default {};
}
