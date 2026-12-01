package com.safareyes.cafeteria.seguridad;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

@Service
public class JwtService {

    private final JwtEncoder codificador;
    private final JwtDecoder decodificador;
    private final long minutos;
    private final String emisor;

    public JwtService(
            JwtEncoder codificador,
            JwtDecoder decodificador,
            @Value("${jwt.minutes:120}") long minutos,
            @Value("${jwt.issuer:cafeteria}") String emisor
    ) {
        this.codificador = codificador;
        this.decodificador = decodificador;
        this.minutos = minutos;
        this.emisor = emisor;
    }

    public String generar(UsuarioDetails detalles) {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(emisor)
                .issuedAt(ahora)
                .expiresAt(ahora.plus(minutos, ChronoUnit.MINUTES))
                .subject(detalles.getUsername())
                .claim("rol", detalles.usuario().getRol().toUpperCase(Locale.ROOT))
                .claim("nombre", detalles.usuario().getNombre())
                .build();
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        return codificador.encode(JwtEncoderParameters.from(cabecera, claims)).getTokenValue();
    }

    public Jwt validar(String token) {
        return decodificador.decode(token);
    }

    public long getSegundosDeVida() {
        return minutos * 60;
    }
}
