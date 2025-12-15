package com.example.alimentos.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.impl.DefaultClaims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.PrintWriter;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JWTAuthorizationFilterTest {

    @Mock
    private JWTUtil jwtUtil;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @Mock
    private PrintWriter writer;

    @InjectMocks
    private JWTAuthorizationFilter jwtAuthorizationFilter;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void testDoFilterInternal_SinHeaderAutorizacion() throws Exception {
        when(request.getHeader(JWTUtil.HEADER_AUTHORIZATION)).thenReturn(null);

        jwtAuthorizationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void testDoFilterInternal_HeaderSinPrefijo() throws Exception {
        when(request.getHeader(JWTUtil.HEADER_AUTHORIZATION)).thenReturn("InvalidToken");

        jwtAuthorizationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void testDoFilterInternal_TokenValido() throws Exception {
        String token = "Bearer valid-token";
        Claims claims = new DefaultClaims();
        claims.setSubject("testuser");
        claims.put("authorities", Arrays.asList("ROLE_USER"));

        when(request.getHeader(JWTUtil.HEADER_AUTHORIZATION)).thenReturn(token);
        when(jwtUtil.isTokenValid(token)).thenReturn(true);
        when(jwtUtil.validateToken(token)).thenReturn(claims);

        jwtAuthorizationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals("testuser", auth.getName());
        assertEquals(1, auth.getAuthorities().size());
    }

    @Test
    void testDoFilterInternal_TokenValidoConMultiplesRoles() throws Exception {
        String token = "Bearer valid-token-admin";
        Claims claims = new DefaultClaims();
        claims.setSubject("adminuser");
        claims.put("authorities", Arrays.asList("ROLE_USER", "ROLE_ADMIN"));

        when(request.getHeader(JWTUtil.HEADER_AUTHORIZATION)).thenReturn(token);
        when(jwtUtil.isTokenValid(token)).thenReturn(true);
        when(jwtUtil.validateToken(token)).thenReturn(claims);

        jwtAuthorizationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals("adminuser", auth.getName());
        assertEquals(2, auth.getAuthorities().size());
    }

    @Test
    void testDoFilterInternal_TokenInvalido() throws Exception {
        String token = "Bearer invalid-token";

        when(request.getHeader(JWTUtil.HEADER_AUTHORIZATION)).thenReturn(token);
        when(jwtUtil.isTokenValid(token)).thenReturn(false);

        jwtAuthorizationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void testDoFilterInternal_ExcepcionAlValidar() throws Exception {
        String token = "Bearer exception-token";

        when(request.getHeader(JWTUtil.HEADER_AUTHORIZATION)).thenReturn(token);
        when(jwtUtil.isTokenValid(token)).thenThrow(new RuntimeException("Token expirado"));
        when(response.getWriter()).thenReturn(writer);

        jwtAuthorizationFilter.doFilterInternal(request, response, filterChain);

        verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
        verify(writer).write(contains("Token JWT inválido o expirado"));
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void testDoFilterInternal_ExcepcionAlExtraerClaims() throws Exception {
        String token = "Bearer malformed-token";

        when(request.getHeader(JWTUtil.HEADER_AUTHORIZATION)).thenReturn(token);
        when(jwtUtil.isTokenValid(token)).thenReturn(true);
        when(jwtUtil.validateToken(token)).thenThrow(new RuntimeException("Claims inválidos"));
        when(response.getWriter()).thenReturn(writer);

        jwtAuthorizationFilter.doFilterInternal(request, response, filterChain);

        verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
        verify(writer).write(contains("Token JWT inválido o expirado"));
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
}
