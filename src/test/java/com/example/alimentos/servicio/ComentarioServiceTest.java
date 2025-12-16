package com.example.alimentos.servicio;

import com.example.alimentos.entidades.Comentario;
import com.example.alimentos.repositorio.ComentarioRepository;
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
class ComentarioServiceTest {

    @Mock
    private ComentarioRepository comentarioRepository;

    @InjectMocks
    private ComentarioService comentarioService;

    private Comentario comentario1;
    private Comentario comentario2;

    @BeforeEach
    void setUp() {
        comentario1 = new Comentario();
        comentario1.setIdComentario(1L);
        comentario1.setRecetaId(10L);
        comentario1.setUsuarioId(5L);
        comentario1.setContenido("Excelente receta!");

        comentario2 = new Comentario();
        comentario2.setIdComentario(2L);
        comentario2.setRecetaId(10L);
        comentario2.setUsuarioId(6L);
        comentario2.setContenido("Me encantó");
    }

    @Test
    void testListarTodos() {
        List<Comentario> comentarios = Arrays.asList(comentario1, comentario2);
        when(comentarioRepository.findAll()).thenReturn(comentarios);

        List<Comentario> resultado = comentarioService.listarTodos();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(comentarioRepository, times(1)).findAll();
    }

    @Test
    void testListarPorReceta() {
        List<Comentario> comentarios = Arrays.asList(comentario1, comentario2);
        when(comentarioRepository.findByRecetaIdOrderByFechaCreacionDesc(10L)).thenReturn(comentarios);

        List<Comentario> resultado = comentarioService.listarPorReceta(10L);

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(comentarioRepository, times(1)).findByRecetaIdOrderByFechaCreacionDesc(10L);
    }

    @Test
    void testListarPorUsuario() {
        List<Comentario> comentarios = Arrays.asList(comentario1);
        when(comentarioRepository.findByUsuarioId(5L)).thenReturn(comentarios);

        List<Comentario> resultado = comentarioService.listarPorUsuario(5L);

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(comentarioRepository, times(1)).findByUsuarioId(5L);
    }

    @Test
    void testObtenerPorId() {
        when(comentarioRepository.findById(1L)).thenReturn(Optional.of(comentario1));

        Optional<Comentario> resultado = comentarioService.obtenerPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals("Excelente receta!", resultado.get().getContenido());
    }

    @Test
    void testCrear() {
        when(comentarioRepository.save(any(Comentario.class))).thenReturn(comentario1);

        Comentario resultado = comentarioService.crear(comentario1);

        assertNotNull(resultado);
        assertEquals("Excelente receta!", resultado.getContenido());
        verify(comentarioRepository, times(1)).save(comentario1);
    }

    @Test
    void testActualizarExistente() {
        Comentario actualizado = new Comentario();
        actualizado.setContenido("Contenido actualizado");

        when(comentarioRepository.findById(1L)).thenReturn(Optional.of(comentario1));
        when(comentarioRepository.save(any(Comentario.class))).thenReturn(comentario1);

        Comentario resultado = comentarioService.actualizar(1L, actualizado);

        assertNotNull(resultado);
        verify(comentarioRepository, times(1)).findById(1L);
        verify(comentarioRepository, times(1)).save(any(Comentario.class));
    }

    @Test
    void testActualizarNoExistente() {
        Comentario actualizado = new Comentario();
        when(comentarioRepository.findById(99L)).thenReturn(Optional.empty());

        Comentario resultado = comentarioService.actualizar(99L, actualizado);

        assertNull(resultado);
    }

    @Test
    void testEliminar() {
        doNothing().when(comentarioRepository).deleteById(1L);

        comentarioService.eliminar(1L);

        verify(comentarioRepository, times(1)).deleteById(1L);
    }
}
