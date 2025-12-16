package com.example.alimentos.controllers;

import com.example.alimentos.dto.LoginRequest;
import com.example.alimentos.dto.LoginResponse;
import com.example.alimentos.entidades.Usuario;
import com.example.alimentos.repositorio.UsuarioRepository;
import com.example.alimentos.security.JWTUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Mock
    private JWTUtil jwtUtil;

    @InjectMocks
    private AuthController authController;

    private Usuario usuario;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setIdUsuario(1L);
        usuario.setUsername("testuser");
        usuario.setPassword("$2a$10$hashedPassword");
        usuario.setRol("USER");
        usuario.setEstado("ACTIVO");

        loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");
    }

    @Test
    void testLoginExitoso() {
        when(usuarioRepository.findByUsername("testuser")).thenReturn(usuario);
        when(passwordEncoder.matches("password123", "$2a$10$hashedPassword")).thenReturn(true);
        when(jwtUtil.generateToken("testuser", "USER")).thenReturn("fake-jwt-token");

        ResponseEntity<?> response = authController.login(loginRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        LoginResponse loginResponse = (LoginResponse) response.getBody();
        assertEquals("fake-jwt-token", loginResponse.getToken());
        assertEquals("testuser", loginResponse.getUsername());
        verify(usuarioRepository, times(1)).findByUsername("testuser");
    }

    @Test
    void testLoginUsuarioNoEncontrado() {
        when(usuarioRepository.findByUsername("noexiste")).thenReturn(null);

        loginRequest.setUsername("noexiste");
        ResponseEntity<?> response = authController.login(loginRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(usuarioRepository, times(1)).findByUsername("noexiste");
    }

    @Test
    void testLoginContraseñaIncorrecta() {
        when(usuarioRepository.findByUsername("testuser")).thenReturn(usuario);
        when(passwordEncoder.matches("wrongpassword", "$2a$10$hashedPassword")).thenReturn(false);

        loginRequest.setPassword("wrongpassword");
        ResponseEntity<?> response = authController.login(loginRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(passwordEncoder, times(1)).matches("wrongpassword", "$2a$10$hashedPassword");
    }

    @Test
    void testLoginUsuarioInactivo() {
        usuario.setEstado("INACTIVO");
        when(usuarioRepository.findByUsername("testuser")).thenReturn(usuario);
        when(passwordEncoder.matches("password123", "$2a$10$hashedPassword")).thenReturn(true);

        ResponseEntity<?> response = authController.login(loginRequest);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void testValidateTokenValido() {
        String token = "Bearer fake-jwt-token";
        when(jwtUtil.isTokenValid(token)).thenReturn(true);
        when(jwtUtil.getUsernameFromToken(token)).thenReturn("testuser");

        ResponseEntity<?> response = authController.validateToken(token);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(jwtUtil, times(1)).isTokenValid(token);
    }

    @Test
    void testValidateTokenInvalido() {
        String token = "Bearer invalid-token";
        when(jwtUtil.isTokenValid(token)).thenReturn(false);

        ResponseEntity<?> response = authController.validateToken(token);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void testValidateTokenConExcepcion() {
        String token = "Bearer bad-token";
        when(jwtUtil.isTokenValid(token)).thenThrow(new RuntimeException("Token malformed"));

        ResponseEntity<?> response = authController.validateToken(token);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void testLoginConExcepcion() {
        when(usuarioRepository.findByUsername(any())).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<?> response = authController.login(loginRequest);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}
