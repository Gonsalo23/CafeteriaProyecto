package com.safareyes.cafeteria.seguridad;

import com.safareyes.cafeteria.repositorios.IUsuarioRepositorio;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioDetailsService implements UserDetailsService {

    private final IUsuarioRepositorio usuarioRepositorio;

    @Override
    public UserDetails loadUserByUsername(String email) {
        return usuarioRepositorio.findByEmailIgnoreCase(email.trim())
                .map(UsuarioDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales no válidas."));
    }
}
