package com.example.alimentos.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Filtro que intercepta cada petición HTTP y valida el token JWT
 * Si el token es válido, autentica al usuario en el contexto de Spring Security
 */
@Component
public class JWTAuthorizationFilter extends OncePerRequestFilter {

    private final JWTUtil jwtUtil;

    public JWTAuthorizationFilter(JWTUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        try {
            // Verificar si existe el header de autorización
            String header = request.getHeader(JWTUtil.HEADER_AUTHORIZATION);

            if (header == null || !header.startsWith(JWTUtil.TOKEN_PREFIX)) {
                // No hay token, continuar con el filtro (será manejado por Spring Security)
                filterChain.doFilter(request, response);
                return;
            }

            // Validar el token
            if (jwtUtil.isTokenValid(header)) {
                // Extraer información del token
                Claims claims = jwtUtil.validateToken(header);
                String username = claims.getSubject();

                @SuppressWarnings("unchecked")
                List<String> authorities = (List<String>) claims.get("authorities");

                // Crear objeto de autenticación de Spring Security
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                username,
                                null,
                                authorities.stream()
                                        .map(SimpleGrantedAuthority::new)
                                        .collect(Collectors.toList())
                        );

                // Establecer la autenticación en el contexto de seguridad
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } else {
                // Token inválido o expirado
                SecurityContextHolder.clearContext();
            }

            // Continuar con la cadena de filtros
            filterChain.doFilter(request, response);

        } catch (Exception e) {
            // En caso de error, limpiar el contexto de seguridad
            SecurityContextHolder.clearContext();
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("Token JWT inválido o expirado: " + e.getMessage());
        }
    }
}
