package com.example.alimentos.entidades;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class ComentarioTest {

    @Test
    void testComentarioCreacion() {
        Comentario comentario = new Comentario();
        assertNotNull(comentario);
    }

    @Test
    void testSettersAndGetters() {
        Comentario comentario = new Comentario();

        comentario.setIdComentario(1L);
        assertEquals(1L, comentario.getIdComentario());

        comentario.setRecetaId(10L);
        assertEquals(10L, comentario.getRecetaId());

        comentario.setUsuarioId(5L);
        assertEquals(5L, comentario.getUsuarioId());

        comentario.setContenido("Excelente receta!");
        assertEquals("Excelente receta!", comentario.getContenido());

        LocalDateTime fecha = LocalDateTime.now();
        comentario.setFechaCreacion(fecha);
        assertEquals(fecha, comentario.getFechaCreacion());

        comentario.setFechaModificacion(fecha);
        assertEquals(fecha, comentario.getFechaModificacion());
    }

    @Test
    void testComentarioCompleto() {
        Comentario comentario = new Comentario();
        comentario.setIdComentario(1L);
        comentario.setRecetaId(10L);
        comentario.setUsuarioId(5L);
        comentario.setContenido("Me encantó esta receta");

        assertEquals(1L, comentario.getIdComentario());
        assertEquals(10L, comentario.getRecetaId());
        assertEquals(5L, comentario.getUsuarioId());
        assertEquals("Me encantó esta receta", comentario.getContenido());
    }
}
