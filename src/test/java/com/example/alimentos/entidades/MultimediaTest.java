package com.example.alimentos.entidades;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class MultimediaTest {

    @Test
    void testMultimediaCreacion() {
        Multimedia multimedia = new Multimedia();
        assertNotNull(multimedia);
    }

    @Test
    void testSettersAndGetters() {
        Multimedia multimedia = new Multimedia();

        multimedia.setIdMultimedia(1L);
        assertEquals(1L, multimedia.getIdMultimedia());

        multimedia.setRecetaId(10L);
        assertEquals(10L, multimedia.getRecetaId());

        multimedia.setTipo("FOTO");
        assertEquals("FOTO", multimedia.getTipo());

        multimedia.setUrl("http://example.com/foto.jpg");
        assertEquals("http://example.com/foto.jpg", multimedia.getUrl());

        multimedia.setNombreArchivo("foto.jpg");
        assertEquals("foto.jpg", multimedia.getNombreArchivo());

        multimedia.setDescripcion("Foto de la receta terminada");
        assertEquals("Foto de la receta terminada", multimedia.getDescripcion());

        LocalDateTime fecha = LocalDateTime.now();
        multimedia.setFechaCreacion(fecha);
        assertEquals(fecha, multimedia.getFechaCreacion());
    }

    @Test
    void testMultimediaConTipoFoto() {
        Multimedia multimedia = new Multimedia();
        multimedia.setTipo("FOTO");
        assertEquals("FOTO", multimedia.getTipo());
    }

    @Test
    void testMultimediaConTipoVideo() {
        Multimedia multimedia = new Multimedia();
        multimedia.setTipo("VIDEO");
        assertEquals("VIDEO", multimedia.getTipo());
    }

    @Test
    void testMultimediaCompleta() {
        Multimedia multimedia = new Multimedia();
        multimedia.setIdMultimedia(1L);
        multimedia.setRecetaId(10L);
        multimedia.setTipo("FOTO");
        multimedia.setUrl("http://example.com/foto.jpg");
        multimedia.setNombreArchivo("paella.jpg");
        multimedia.setDescripcion("Paella valenciana terminada");

        assertEquals(1L, multimedia.getIdMultimedia());
        assertEquals(10L, multimedia.getRecetaId());
        assertEquals("FOTO", multimedia.getTipo());
        assertNotNull(multimedia.getUrl());
        assertNotNull(multimedia.getNombreArchivo());
    }
}
