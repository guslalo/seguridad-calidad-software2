package com.example.alimentos.servicio;

import com.example.alimentos.entidades.Multimedia;
import com.example.alimentos.repositorio.MultimediaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MultimediaServiceTest {

    @Mock
    private MultimediaRepository multimediaRepository;

    @InjectMocks
    private MultimediaService multimediaService;

    private Multimedia multimedia1;
    private Multimedia multimedia2;

    @BeforeEach
    void setUp() {
        multimedia1 = new Multimedia();
        multimedia1.setIdMultimedia(1L);
        multimedia1.setRecetaId(10L);
        multimedia1.setTipo("FOTO");
        multimedia1.setUrl("http://example.com/foto1.jpg");

        multimedia2 = new Multimedia();
        multimedia2.setIdMultimedia(2L);
        multimedia2.setRecetaId(10L);
        multimedia2.setTipo("VIDEO");
        multimedia2.setUrl("http://example.com/video1.mp4");
    }

    @Test
    void testListarTodas() {
        List<Multimedia> multimedias = Arrays.asList(multimedia1, multimedia2);
        when(multimediaRepository.findAll()).thenReturn(multimedias);

        List<Multimedia> resultado = multimediaService.listarTodas();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(multimediaRepository, times(1)).findAll();
    }

    @Test
    void testListarPorReceta() {
        List<Multimedia> multimedias = Arrays.asList(multimedia1, multimedia2);
        when(multimediaRepository.findByRecetaId(10L)).thenReturn(multimedias);

        List<Multimedia> resultado = multimediaService.listarPorReceta(10L);

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(multimediaRepository, times(1)).findByRecetaId(10L);
    }

    @Test
    void testListarPorRecetaYTipo() {
        List<Multimedia> fotos = Arrays.asList(multimedia1);
        when(multimediaRepository.findByRecetaIdAndTipo(10L, "FOTO")).thenReturn(fotos);

        List<Multimedia> resultado = multimediaService.listarPorRecetaYTipo(10L, "FOTO");

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("FOTO", resultado.get(0).getTipo());
        verify(multimediaRepository, times(1)).findByRecetaIdAndTipo(10L, "FOTO");
    }

    @Test
    void testObtenerPorId() {
        when(multimediaRepository.findById(1L)).thenReturn(Optional.of(multimedia1));

        Optional<Multimedia> resultado = multimediaService.obtenerPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals("FOTO", resultado.get().getTipo());
    }

    @Test
    void testGuardar() {
        when(multimediaRepository.save(any(Multimedia.class))).thenReturn(multimedia1);

        Multimedia resultado = multimediaService.guardar(multimedia1);

        assertNotNull(resultado);
        assertEquals("FOTO", resultado.getTipo());
        verify(multimediaRepository, times(1)).save(multimedia1);
    }

    @Test
    void testEliminar() {
        doNothing().when(multimediaRepository).deleteById(1L);

        multimediaService.eliminar(1L);

        verify(multimediaRepository, times(1)).deleteById(1L);
    }

    @Test
    void testEliminarPorReceta() {
        doNothing().when(multimediaRepository).deleteByRecetaId(10L);

        multimediaService.eliminarPorReceta(10L);

        verify(multimediaRepository, times(1)).deleteByRecetaId(10L);
    }
}
