package com.safareyes.cafeteria.servicios;

import com.safareyes.cafeteria.dtos.request.RegistroRequest;
import com.safareyes.cafeteria.dtos.response.UsuarioResponse;
import com.safareyes.cafeteria.excepciones.ConflictoException;
import com.safareyes.cafeteria.excepciones.ReglaNegocioException;
import com.safareyes.cafeteria.modelos.Cliente;
import com.safareyes.cafeteria.modelos.Usuario;
import com.safareyes.cafeteria.repositorios.IClienteRepositorio;
import com.safareyes.cafeteria.repositorios.IUsuarioRepositorio;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthServicio {

    private static final Set<String> ROLES_PERMITIDOS =
            Set.of("cliente", "admin", "barista");


    private final IUsuarioRepositorio usuarioRepositorio;
    private final IClienteRepositorio clienteRepositorio;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UsuarioResponse registrar(RegistroRequest peticion, String rolSolicitado) {
        String email = peticion.email().trim().toLowerCase(Locale.ROOT);
        if (usuarioRepositorio.existsByEmailIgnoreCase(email)) {
            throw new ConflictoException("Ya existe una cuenta con ese email.");
        }

        String rol = rolSolicitado.trim().toLowerCase(Locale.ROOT);
        if (!ROLES_PERMITIDOS.contains(rol)) {
            throw new IllegalArgumentException("El rol indicado no está permitido.");
        }

        Usuario usuario = usuarioRepositorio.save(Usuario.builder()
                .nombre(peticion.nombre().trim())
                .email(email)
                .contrasenia(passwordEncoder.encode(peticion.password()))
                .rol(rol)
                .activo(true)
                .build());

        if ("cliente".equals(rol)) {
            if (peticion.dni() == null || peticion.dni().isBlank()) {
                throw new ReglaNegocioException("El DNI es obligatorio para registrar un cliente.");
            }
            clienteRepositorio.save(Cliente.builder()
                    .nombre(usuario.getNombre())
                    .email(email)
                    .dni(peticion.dni().trim().toUpperCase(Locale.ROOT))
                    .usuario(usuario)
                    .build());
        }

        return new UsuarioResponse(usuario.getId(), usuario.getNombre(), usuario.getEmail(), usuario.getRol());
    }
}
