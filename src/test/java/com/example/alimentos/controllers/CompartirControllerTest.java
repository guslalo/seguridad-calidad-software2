package com.example.alimentos.controllers;

import com.example.alimentos.entidades.Compartir;
import com.example.alimentos.entidades.Usuario;
import com.example.alimentos.repositorio.UsuarioRepository;
import com.example.alimentos.servicio.CompartirService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompartirControllerTest {

    @Mock
    private CompartirService compartirService;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private CompartirController compartirController;

    private Compartir compartir;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        compartir = new Compartir();
        compartir.setIdCompartir(1L);
        compartir.setRecetaId(10L);
        compartir.setUsuarioId(5L);
        compartir.setPlataforma("FACEBOOK");

        usuario = new Usuario();
        usuario.setIdUsuario(5L);
        usuario.setUsername("testuser");
    }

    @Test
    void testCompartirRecetaExitoso() {
        Map<String, String> body = new HashMap<>();
        body.put("plataforma", "facebook");

        when(authentication.getName()).thenReturn("testuser");
        when(usuarioRepository.findByUsername("testuser")).thenReturn(usuario);
        when(compartirService.registrarCompartido(any(Compartir.class))).thenReturn(compartir);

        ResponseEntity<?> response = compartirController.compartirReceta(10L, body, authentication);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(compartirService).registrarCompartido(any(Compartir.class));
    }

    @Test
    void testCompartirRecetaConTwitter() {
        Map<String, String> body = new HashMap<>();
        body.put("plataforma", "twitter");

        compartir.setPlataforma("TWITTER");

        when(authentication.getName()).thenReturn("testuser");
        when(usuarioRepository.findByUsername("testuser")).thenReturn(usuario);
        when(compartirService.registrarCompartido(any(Compartir.class))).thenReturn(compartir);

        ResponseEntity<?> response = compartirController.compartirReceta(10L, body, authentication);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(compartirService).registrarCompartido(any(Compartir.class));
    }

    @Test
    void testCompartirRecetaConWhatsapp() {
        Map<String, String> body = new HashMap<>();
        body.put("plataforma", "whatsapp");

        compartir.setPlataforma("WHATSAPP");

        when(authentication.getName()).thenReturn("testuser");
        when(usuarioRepository.findByUsername("testuser")).thenReturn(usuario);
        when(compartirService.registrarCompartido(any(Compartir.class))).thenReturn(compartir);

        ResponseEntity<?> response = compartirController.compartirReceta(10L, body, authentication);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void testCompartirRecetaSinPlataforma() {
        Map<String, String> body = new HashMap<>();

        ResponseEntity<?> response = compartirController.compartirReceta(10L, body, authentication);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().toString().contains("Debe especificar la plataforma"));
    }

    @Test
    void testCompartirRecetaPlataformaVacia() {
        Map<String, String> body = new HashMap<>();
        body.put("plataforma", "");

        ResponseEntity<?> response = compartirController.compartirReceta(10L, body, authentication);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void testCompartirRecetaPlataformaConEspacios() {
        Map<String, String> body = new HashMap<>();
        body.put("plataforma", "   ");

        ResponseEntity<?> response = compartirController.compartirReceta(10L, body, authentication);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void testCompartirRecetaUsuarioNoEncontrado() {
        Map<String, String> body = new HashMap<>();
        body.put("plataforma", "facebook");

        when(authentication.getName()).thenReturn("noexiste");
        when(usuarioRepository.findByUsername("noexiste")).thenReturn(null);

        ResponseEntity<?> response = compartirController.compartirReceta(10L, body, authentication);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void testCompartirRecetaConError() {
        Map<String, String> body = new HashMap<>();
        body.put("plataforma", "facebook");

        when(authentication.getName()).thenReturn("testuser");
        when(usuarioRepository.findByUsername("testuser")).thenReturn(usuario);
        when(compartirService.registrarCompartido(any(Compartir.class)))
                .thenThrow(new RuntimeException("Error de base de datos"));

        ResponseEntity<?> response = compartirController.compartirReceta(10L, body, authentication);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().toString().contains("Error al compartir receta"));
    }

    @Test
    void testObtenerEstadisticas() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("FACEBOOK", 10L);
        stats.put("TWITTER", 5L);
        stats.put("WHATSAPP", 15L);

        when(compartirService.obtenerEstadisticas(10L)).thenReturn(stats);

        ResponseEntity<?> response = compartirController.obtenerEstadisticas(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void testObtenerEstadisticasConError() {
        when(compartirService.obtenerEstadisticas(10L))
                .thenThrow(new RuntimeException("Error al obtener estadísticas"));

        ResponseEntity<?> response = compartirController.obtenerEstadisticas(10L);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().toString().contains("Error al obtener estadísticas"));
    }

    @Test
    void testListarCompartidos() {
        List<Compartir> compartidos = Arrays.asList(compartir);
        when(compartirService.listarPorReceta(10L)).thenReturn(compartidos);

        ResponseEntity<List<Compartir>> response = compartirController.listarCompartidos(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(compartirService).listarPorReceta(10L);
    }

    @Test
    void testListarCompartidosVacio() {
        when(compartirService.listarPorReceta(10L)).thenReturn(Arrays.asList());

        ResponseEntity<List<Compartir>> response = compartirController.listarCompartidos(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(0, response.getBody().size());
    }
}
