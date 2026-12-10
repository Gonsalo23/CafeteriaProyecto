package com.safareyes.cafeteria.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import com.safareyes.cafeteria.seguridad.JwtService;
import jakarta.servlet.DispatcherType;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
@EnableMethodSecurity
public class SeguridadConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider proveedor = new DaoAuthenticationProvider(userDetailsService);
        proveedor.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(proveedor);
    }

    @Bean
    public JwtEncoder jwtEncoder(@Value("${jwt.secret}") String secreto) {
        return NimbusJwtEncoder.withSecretKey(crearClave(secreto))
                .algorithm(MacAlgorithm.HS256)
                .build();
    }

    @Bean
    public JwtDecoder jwtDecoder(@Value("${jwt.secret}") String secreto) {
        return NimbusJwtDecoder.withSecretKey(crearClave(secreto))
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    @Bean
    public SecurityFilterChain cadenaSeguridad(
            HttpSecurity http,
            UserDetailsService userDetailsService,
            JwtService jwtService,
            com.safareyes.cafeteria.seguridad.JwtAuthenticationEntryPoint puntoEntrada,
            com.safareyes.cafeteria.seguridad.JwtAccessDeniedHandler accesoDenegado
    ) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(autorizacion -> autorizacion
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/productos", "/productos/**",
                                "/categorias", "/categorias/**",
                                "/alergenos", "/alergenos/**")
                        .permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/alergenos", "/api/v1/alergenos/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/productos")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/productos/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/productos/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH,
                                "/productos/*/disponibilidad",
                                "/categorias/*/disponibilidad")
                        .hasAnyRole("ADMIN", "BARISTA")
                        .requestMatchers(HttpMethod.PATCH, "/productos/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/categorias/**")
                        .hasAnyRole("ADMIN", "BARISTA")
                        .requestMatchers(HttpMethod.POST, "/pedidos")
                        .hasAnyRole("CLIENTE", "BARISTA")
                        .requestMatchers(HttpMethod.GET, "/pedidos", "/pedidos/**")
                        .hasAnyRole("CLIENTE", "BARISTA", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/usuarios/**")
                        .hasAnyRole("CLIENTE", "BARISTA", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/pedidos/**")
                        .hasAnyRole("ADMIN", "BARISTA")
                        .requestMatchers(HttpMethod.POST, "/cupones")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/cupones/validar")
                        .hasAnyRole("CLIENTE", "BARISTA", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/informes/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/informes/**")
                        .hasRole("ADMIN")
                        .anyRequest().denyAll())
                .exceptionHandling(excepciones -> excepciones
                        .authenticationEntryPoint(puntoEntrada)
                        .accessDeniedHandler(accesoDenegado))
                .addFilterBefore(
                        new com.safareyes.cafeteria.seguridad.JwtAuthenticationFilter(
                                jwtService, userDetailsService),
                        UsernamePasswordAuthenticationFilter.class
                )
                .build();
    }

    private static SecretKey crearClave(String secreto) {
        byte[] bytes = secreto.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalArgumentException("jwt.secret debe tener al menos 32 bytes para HS256.");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }
}
