package com.safareyes.cafeteria.modelos;

import jakarta.persistence.*;
import lombok.*;

import java.util.Locale;

@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Builder
@ToString(exclude = "contrasenia")

public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String nombre;

    @Column(unique = true, length = 150)
    private String email;

    @Column(name = "contraseña")
    private String contrasenia;

    private String rol;

    @Builder.Default
    @Column(nullable = false)
    private Boolean activo = true;

    @PrePersist
    @PreUpdate
    private void normalizarEmailYRol() {
        if (email != null) {
            email = email.trim().toLowerCase(Locale.ROOT);
        }
        if (rol != null) {
            rol = rol.trim().toLowerCase(Locale.ROOT);
        }
        if (activo == null) {
            activo = true;
        }
    }
}

