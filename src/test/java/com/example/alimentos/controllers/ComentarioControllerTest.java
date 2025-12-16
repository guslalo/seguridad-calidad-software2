package com.example.alimentos.controllers;

import com.example.alimentos.entidades.Comentario;
import com.example.alimentos.entidades.Usuario;
import com.example.alimentos.repositorio.UsuarioRepository;
import com.example.alimentos.servicio.ComentarioService;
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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ComentarioControllerTest {

    @Mock
    private ComentarioService comentarioService;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private ComentarioController comentarioController;

    private Comentario comentario;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        comentario = new Comentario();
        comentario.setIdComentario(1L);
        comentario.setRecetaId(10L);
        comentario.setUsuarioId(5L);
        comentario.setContenido("Excelente receta!");

        usuario = new Usuario();
        usuario.setIdUsuario(5L);
        usuario.setUsername("testuser");
        usuario.setRol("USER");
    }

    @Test
    void testListarComentariosPorReceta() {
        List<Comentario> comentarios = Arrays.asList(comentario);
        when(comentarioService.listarPorReceta(10L)).thenReturn(comentarios);

        ResponseEntity<List<Comentario>> response = comentarioController.listarComentariosPorReceta(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void testCrearComentarioExitoso() {
        when(authentication.getName()).thenReturn("testuser");
        when(usuarioRepository.findByUsername("testuser")).thenReturn(usuario);
        when(comentarioService.crear(any(Comentario.class))).thenReturn(comentario);

        ResponseEntity<?> response = comentarioController.crearComentario(10L, comentario, authentication);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void testCrearComentarioUsuarioNoEncontrado() {
        when(authentication.getName()).thenReturn("noexiste");
        when(usuarioRepository.findByUsername("noexiste")).thenReturn(null);

        ResponseEntity<?> response = comentarioController.crearComentario(10L, comentario, authentication);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void testCrearComentarioContenidoVacio() {
        comentario.setContenido("");
        when(authentication.getName()).thenReturn("testuser");
        when(usuarioRepository.findByUsername("testuser")).thenReturn(usuario);

        ResponseEntity<?> response = comentarioController.crearComentario(10L, comentario, authentication);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void testObtenerComentarioExistente() {
        when(comentarioService.obtenerPorId(1L)).thenReturn(Optional.of(comentario));

        ResponseEntity<?> response = comentarioController.obtenerComentario(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void testObtenerComentarioNoExistente() {
        when(comentarioService.obtenerPorId(99L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = comentarioController.obtenerComentario(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testActualizarComentarioExitoso() {
        when(comentarioService.obtenerPorId(1L)).thenReturn(Optional.of(comentario));
        when(authentication.getName()).thenReturn("testuser");
        when(usuarioRepository.findByUsername("testuser")).thenReturn(usuario);
        when(comentarioService.actualizar(eq(1L), any(Comentario.class))).thenReturn(comentario);

        ResponseEntity<?> response = comentarioController.actualizarComentario(1L, comentario, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void testActualizarComentarioNoExistente() {
        when(comentarioService.obtenerPorId(99L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = comentarioController.actualizarComentario(99L, comentario, authentication);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testActualizarComentarioSinPermiso() {
        comentario.setUsuarioId(999L); // Diferente usuario
        when(comentarioService.obtenerPorId(1L)).thenReturn(Optional.of(comentario));
        when(authentication.getName()).thenReturn("testuser");
        when(usuarioRepository.findByUsername("testuser")).thenReturn(usuario);

        ResponseEntity<?> response = comentarioController.actualizarComentario(1L, comentario, authentication);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void testEliminarComentarioExitoso() {
        when(comentarioService.obtenerPorId(1L)).thenReturn(Optional.of(comentario));
        when(authentication.getName()).thenReturn("testuser");
        when(usuarioRepository.findByUsername("testuser")).thenReturn(usuario);
        doNothing().when(comentarioService).eliminar(1L);

        ResponseEntity<?> response = comentarioController.eliminarComentario(1L, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void testEliminarComentarioComoAdmin() {
        comentario.setUsuarioId(999L);
        usuario.setRol("ADMIN");
        when(comentarioService.obtenerPorId(1L)).thenReturn(Optional.of(comentario));
        when(authentication.getName()).thenReturn("admin");
        when(usuarioRepository.findByUsername("admin")).thenReturn(usuario);
        doNothing().when(comentarioService).eliminar(1L);

        ResponseEntity<?> response = comentarioController.eliminarComentario(1L, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }
}
