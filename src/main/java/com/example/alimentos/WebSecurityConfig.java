package com.example.alimentos;

import com.example.alimentos.security.JWTAuthorizationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    private final JWTAuthorizationFilter jwtAuthorizationFilter;

    public WebSecurityConfig(JWTAuthorizationFilter jwtAuthorizationFilter) {
        this.jwtAuthorizationFilter = jwtAuthorizationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Deshabilitar CSRF ya que usamos JWT (autenticación stateless)
            .csrf(csrf -> csrf.disable())

            // Configuración de sesiones: STATELESS (no usar sesiones HTTP)
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // Configuración de autorización de URLs
            .authorizeHttpRequests(authz -> authz
                // ===== APIs PÚBLICAS (sin autenticación) =====
                .requestMatchers("/").permitAll()
                .requestMatchers("/home").permitAll()
                .requestMatchers("/recetas").permitAll()
                .requestMatchers("/recetas/{id}").permitAll()
                .requestMatchers("/login").permitAll()
                .requestMatchers("/buscar").permitAll()
                .requestMatchers("/detalle").permitAll()

                // API de login público
                .requestMatchers("/api/login").permitAll()

                // Recursos estáticos públicos
                .requestMatchers("/css/**", "/js/**", "/images/**", "/fonts/**").permitAll()

                // ===== APIs PRIVADAS (requieren JWT) =====
                .requestMatchers("/api/recetas/**").authenticated()
                .requestMatchers("/api/multimedia/**").authenticated()
                .requestMatchers("/api/comentarios/**").authenticated()
                .requestMatchers("/api/valoraciones/**").authenticated()
                .requestMatchers("/api/compartir/**").authenticated()

                // Cualquier otra petición requiere autenticación
                .anyRequest().authenticated()
            )

            // Agregar el filtro JWT antes del filtro de autenticación de Spring
            .addFilterBefore(jwtAuthorizationFilter, UsernamePasswordAuthenticationFilter.class)

            // Headers de seguridad
            .headers(headers -> headers
                .contentSecurityPolicy(csp -> csp
                    .policyDirectives("default-src 'self'; " +
                                    "style-src 'self' https://fonts.googleapis.com 'unsafe-inline'; " +
                                    "font-src 'self' https://fonts.gstatic.com; " +
                                    "img-src 'self' data: https:; " +
                                    "script-src 'self';")
                )
            );

        return http.build();
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
