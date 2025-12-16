package com.example.alimentos.controllers;

import com.example.alimentos.entidades.Usuario;
import com.example.alimentos.entidades.Valoracion;
import com.example.alimentos.repositorio.UsuarioRepository;
import com.example.alimentos.servicio.ValoracionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ValoracionControllerTest {

    @Mock
    private ValoracionService valoracionService;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private ValoracionController valoracionController;

    private Valoracion valoracion;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        valoracion = new Valoracion();
        valoracion.setIdValoracion(1L);
        valoracion.setRecetaId(10L);
        valoracion.setUsuarioId(5L);
        valoracion.setPuntuacion(5);

        usuario = new Usuario();
        usuario.setIdUsuario(5L);
        usuario.setUsername("testuser");
        usuario.setRol("USER");
    }

    @Test
    void testValorarRecetaExitoso() {
        Map<String, Integer> body = new HashMap<>();
        body.put("puntuacion", 5);

        Map<String, Object> stats = new HashMap<>();
        stats.put("promedio", 4.5);
        stats.put("total", 10L);

        when(authentication.getName()).thenReturn("testuser");
        when(usuarioRepository.findByUsername("testuser")).thenReturn(usuario);
        when(valoracionService.valorar(any(Valoracion.class))).thenReturn(valoracion);
        when(valoracionService.obtenerPromedioYTotal(10L)).thenReturn(stats);

        ResponseEntity<?> response = valoracionController.valorarReceta(10L, body, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void testValorarRecetaPuntuacionInvalida() {
        Map<String, Integer> body = new HashMap<>();
        body.put("puntuacion", 10); // Fuera del rango 1-5

        ResponseEntity<?> response = valoracionController.valorarReceta(10L, body, authentication);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void testValorarRecetaPuntuacionNula() {
        Map<String, Integer> body = new HashMap<>();

        ResponseEntity<?> response = valoracionController.valorarReceta(10L, body, authentication);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void testValorarRecetaUsuarioNoEncontrado() {
        Map<String, Integer> body = new HashMap<>();
        body.put("puntuacion", 5);

        when(authentication.getName()).thenReturn("noexiste");
        when(usuarioRepository.findByUsername("noexiste")).thenReturn(null);

        ResponseEntity<?> response = valoracionController.valorarReceta(10L, body, authentication);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void testObtenerPromedioValoracion() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("promedio", 4.5);
        stats.put("total", 10L);

        when(valoracionService.obtenerPromedioYTotal(10L)).thenReturn(stats);

        ResponseEntity<?> response = valoracionController.obtenerPromedioValoracion(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void testObtenerMiValoracionExistente() {
        when(authentication.getName()).thenReturn("testuser");
        when(usuarioRepository.findByUsername("testuser")).thenReturn(usuario);
        when(valoracionService.obtenerValoracionUsuario(5L, 10L)).thenReturn(Optional.of(valoracion));

        ResponseEntity<?> response = valoracionController.obtenerMiValoracion(10L, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void testObtenerMiValoracionNoExistente() {
        when(authentication.getName()).thenReturn("testuser");
        when(usuarioRepository.findByUsername("testuser")).thenReturn(usuario);
        when(valoracionService.obtenerValoracionUsuario(5L, 10L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = valoracionController.obtenerMiValoracion(10L, authentication);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testEliminarValoracionExitoso() {
        when(valoracionService.obtenerPorId(1L)).thenReturn(Optional.of(valoracion));
        when(authentication.getName()).thenReturn("testuser");
        when(usuarioRepository.findByUsername("testuser")).thenReturn(usuario);
        doNothing().when(valoracionService).eliminar(1L);

        ResponseEntity<?> response = valoracionController.eliminarValoracion(1L, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void testEliminarValoracionNoExistente() {
        when(valoracionService.obtenerPorId(99L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = valoracionController.eliminarValoracion(99L, authentication);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testEliminarValoracionComoAdmin() {
        valoracion.setUsuarioId(999L);
        usuario.setRol("ADMIN");
        when(valoracionService.obtenerPorId(1L)).thenReturn(Optional.of(valoracion));
        when(authentication.getName()).thenReturn("admin");
        when(usuarioRepository.findByUsername("admin")).thenReturn(usuario);
        doNothing().when(valoracionService).eliminar(1L);

        ResponseEntity<?> response = valoracionController.eliminarValoracion(1L, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void testEliminarValoracionSinPermiso() {
        valoracion.setUsuarioId(999L);
        when(valoracionService.obtenerPorId(1L)).thenReturn(Optional.of(valoracion));
        when(authentication.getName()).thenReturn("testuser");
        when(usuarioRepository.findByUsername("testuser")).thenReturn(usuario);

        ResponseEntity<?> response = valoracionController.eliminarValoracion(1L, authentication);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }
}
