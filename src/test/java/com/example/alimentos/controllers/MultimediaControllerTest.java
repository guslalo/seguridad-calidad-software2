package com.example.alimentos.controllers;

import com.example.alimentos.entidades.Multimedia;
import com.example.alimentos.servicio.MultimediaService;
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
class MultimediaControllerTest {

    @Mock
    private MultimediaService multimediaService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private MultimediaController multimediaController;

    private Multimedia multimedia;

    @BeforeEach
    void setUp() {
        multimedia = new Multimedia();
        multimedia.setIdMultimedia(1L);
        multimedia.setRecetaId(10L);
        multimedia.setTipo("FOTO");
        multimedia.setUrl("http://example.com/foto.jpg");
    }

    @Test
    void testListarMultimediaPorReceta() {
        List<Multimedia> multimediaList = Arrays.asList(multimedia);
        when(multimediaService.listarPorReceta(10L)).thenReturn(multimediaList);

        ResponseEntity<List<Multimedia>> response = multimediaController.listarMultimediaPorReceta(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(multimediaService).listarPorReceta(10L);
    }

    @Test
    void testListarMultimediaPorRecetaVacia() {
        when(multimediaService.listarPorReceta(10L)).thenReturn(Arrays.asList());

        ResponseEntity<List<Multimedia>> response = multimediaController.listarMultimediaPorReceta(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(0, response.getBody().size());
    }

    @Test
    void testListarPorTipoFoto() {
        List<Multimedia> fotos = Arrays.asList(multimedia);
        when(multimediaService.listarPorRecetaYTipo(10L, "FOTO")).thenReturn(fotos);

        ResponseEntity<List<Multimedia>> response = multimediaController.listarPorTipo(10L, "foto");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(multimediaService).listarPorRecetaYTipo(10L, "FOTO");
    }

    @Test
    void testListarPorTipoVideo() {
        Multimedia video = new Multimedia();
        video.setTipo("VIDEO");
        video.setUrl("http://example.com/video.mp4");

        List<Multimedia> videos = Arrays.asList(video);
        when(multimediaService.listarPorRecetaYTipo(10L, "VIDEO")).thenReturn(videos);

        ResponseEntity<List<Multimedia>> response = multimediaController.listarPorTipo(10L, "video");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(multimediaService).listarPorRecetaYTipo(10L, "VIDEO");
    }

    @Test
    void testAgregarMultimediaFoto() {
        multimedia.setRecetaId(null); // Se establecerá en el controlador

        when(multimediaService.guardar(any(Multimedia.class))).thenReturn(multimedia);

        ResponseEntity<?> response = multimediaController.agregarMultimedia(10L, multimedia, authentication);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(10L, multimedia.getRecetaId());
        verify(multimediaService).guardar(any(Multimedia.class));
    }

    @Test
    void testAgregarMultimediaVideo() {
        Multimedia video = new Multimedia();
        video.setTipo("VIDEO");
        video.setUrl("http://example.com/video.mp4");

        when(multimediaService.guardar(any(Multimedia.class))).thenReturn(video);

        ResponseEntity<?> response = multimediaController.agregarMultimedia(10L, video, authentication);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(multimediaService).guardar(any(Multimedia.class));
    }

    @Test
    void testAgregarMultimediaTipoInvalido() {
        multimedia.setTipo("AUDIO"); // Tipo no válido

        ResponseEntity<?> response = multimediaController.agregarMultimedia(10L, multimedia, authentication);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().toString().contains("Tipo inválido"));
        verify(multimediaService, never()).guardar(any(Multimedia.class));
    }

    @Test
    void testAgregarMultimediaTipoOtroInvalido() {
        multimedia.setTipo("DOCUMENTO");

        ResponseEntity<?> response = multimediaController.agregarMultimedia(10L, multimedia, authentication);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void testAgregarMultimediaConError() {
        when(multimediaService.guardar(any(Multimedia.class)))
                .thenThrow(new RuntimeException("Error de base de datos"));

        ResponseEntity<?> response = multimediaController.agregarMultimedia(10L, multimedia, authentication);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().toString().contains("Error al guardar multimedia"));
    }

    @Test
    void testEliminarMultimediaExitoso() {
        when(multimediaService.obtenerPorId(1L)).thenReturn(Optional.of(multimedia));
        doNothing().when(multimediaService).eliminar(1L);

        ResponseEntity<?> response = multimediaController.eliminarMultimedia(1L, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Multimedia eliminada correctamente", response.getBody());
        verify(multimediaService).eliminar(1L);
    }

    @Test
    void testEliminarMultimediaNoExistente() {
        when(multimediaService.obtenerPorId(99L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = multimediaController.eliminarMultimedia(99L, authentication);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(multimediaService, never()).eliminar(anyLong());
    }

    @Test
    void testEliminarMultimediaConError() {
        when(multimediaService.obtenerPorId(1L)).thenReturn(Optional.of(multimedia));
        doThrow(new RuntimeException("Error al eliminar"))
                .when(multimediaService).eliminar(1L);

        ResponseEntity<?> response = multimediaController.eliminarMultimedia(1L, authentication);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().toString().contains("Error al eliminar multimedia"));
    }
}
