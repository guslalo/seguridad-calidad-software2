package com.example.alimentos.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JWTUtil {

    // Clave secreta para firmar tokens (en producción debe estar en variables de entorno)
    private static final String SECRET_KEY = "ZnJhc2VzbGFyZ2FzcGFyYWNvbG9jYXJjb21vY2xhdmVlbnVucHJvamVjdG9kZWVtZXBsb3BhcmFqd3Rjb25zcHJpbmdzZWN1cml0eQ==";

    // Tiempo de expiración del token: 10 días en milisegundos
    private static final long EXPIRATION_TIME = 864_000_000; // 10 días

    // Prefijo del token
    public static final String TOKEN_PREFIX = "Bearer ";

    // Nombre del header
    public static final String HEADER_AUTHORIZATION = "Authorization";

    /**
     * Genera un token JWT para un usuario autenticado
     * @param username Nombre de usuario
     * @param rol Rol del usuario (ej: "ADMIN", "USER")
     * @return Token JWT firmado
     */
    public String generateToken(String username, String rol) {
        List<GrantedAuthority> authorities = AuthorityUtils.commaSeparatedStringToAuthorityList(rol);

        String token = Jwts.builder()
                .setSubject(username)
                .claim("authorities", authorities.stream()
                        .map(GrantedAuthority::getAuthority)
                        .collect(Collectors.toList()))
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();

        return TOKEN_PREFIX + token;
    }

    /**
     * Valida y extrae las claims de un token JWT
     * @param token Token JWT (con o sin prefijo "Bearer ")
     * @return Claims del token
     */
    public Claims validateToken(String token) {
        // Remover el prefijo "Bearer " si existe
        String jwtToken = token.replace(TOKEN_PREFIX, "");

        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(jwtToken)
                .getBody();
    }

    /**
     * Extrae el username del token
     * @param token Token JWT
     * @return Username
     */
    public String getUsernameFromToken(String token) {
        return validateToken(token).getSubject();
    }

    /**
     * Extrae las autoridades (roles) del token
     * @param token Token JWT
     * @return Lista de autoridades
     */
    @SuppressWarnings("unchecked")
    public List<String> getAuthoritiesFromToken(String token) {
        Claims claims = validateToken(token);
        return (List<String>) claims.get("authorities");
    }

    /**
     * Verifica si el token ha expirado
     * @param token Token JWT
     * @return true si el token es válido y no ha expirado
     */
    public boolean isTokenValid(String token) {
        try {
            Claims claims = validateToken(token);
            return claims.getExpiration().after(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Obtiene la clave de firmado desde la clave secreta
     * @return Key para firmar tokens
     */
    private Key getSigningKey() {
        byte[] keyBytes = SECRET_KEY.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
