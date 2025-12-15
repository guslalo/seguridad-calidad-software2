package com.example.alimentos.security;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JWTUtilTest {

    private JWTUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JWTUtil();
    }

    @Test
    void testGenerateToken() {
        String token = jwtUtil.generateToken("testuser", "USER");

        assertNotNull(token);
        assertTrue(token.startsWith("Bearer "));
    }

    @Test
    void testGenerateTokenConRolAdmin() {
        String token = jwtUtil.generateToken("admin", "ADMIN");

        assertNotNull(token);
        assertTrue(token.startsWith("Bearer "));
        assertTrue(token.length() > 20);
    }

    @Test
    void testValidateToken() {
        String token = jwtUtil.generateToken("testuser", "USER");

        Claims claims = jwtUtil.validateToken(token);

        assertNotNull(claims);
        assertEquals("testuser", claims.getSubject());
    }

    @Test
    void testGetUsernameFromToken() {
        String token = jwtUtil.generateToken("testuser", "USER");

        String username = jwtUtil.getUsernameFromToken(token);

        assertEquals("testuser", username);
    }

    @Test
    void testGetAuthoritiesFromToken() {
        String token = jwtUtil.generateToken("testuser", "USER");

        List<String> authorities = jwtUtil.getAuthoritiesFromToken(token);

        assertNotNull(authorities);
        assertTrue(authorities.size() > 0);
        assertTrue(authorities.contains("USER"));
    }

    @Test
    void testIsTokenValid() {
        String token = jwtUtil.generateToken("testuser", "USER");

        boolean isValid = jwtUtil.isTokenValid(token);

        assertTrue(isValid);
    }

    @Test
    void testIsTokenInvalid() {
        String invalidToken = "Bearer invalid.token.here";

        boolean isValid = jwtUtil.isTokenValid(invalidToken);

        assertFalse(isValid);
    }

    @Test
    void testTokenSinPrefijo() {
        String tokenCompleto = jwtUtil.generateToken("testuser", "USER");
        String tokenSinBearer = tokenCompleto.replace("Bearer ", "");

        Claims claims = jwtUtil.validateToken(tokenSinBearer);

        assertNotNull(claims);
        assertEquals("testuser", claims.getSubject());
    }

    @Test
    void testGenerateTokenConMultiplesRoles() {
        String token = jwtUtil.generateToken("admin", "ADMIN,USER");

        assertNotNull(token);

        List<String> authorities = jwtUtil.getAuthoritiesFromToken(token);
        assertTrue(authorities.size() >= 1);
    }

    @Test
    void testTokenExpiration() {
        String token = jwtUtil.generateToken("testuser", "USER");

        Claims claims = jwtUtil.validateToken(token);

        assertNotNull(claims.getExpiration());
        assertTrue(claims.getExpiration().getTime() > System.currentTimeMillis());
    }

    @Test
    void testTokenIssuedAt() {
        String token = jwtUtil.generateToken("testuser", "USER");

        Claims claims = jwtUtil.validateToken(token);

        assertNotNull(claims.getIssuedAt());
        assertTrue(claims.getIssuedAt().getTime() <= System.currentTimeMillis());
    }

    @Test
    void testValidateTokenConExcepcion() {
        String tokenInvalido = "Bearer tokenmalformado";

        assertThrows(Exception.class, () -> {
            jwtUtil.validateToken(tokenInvalido);
        });
    }
}
