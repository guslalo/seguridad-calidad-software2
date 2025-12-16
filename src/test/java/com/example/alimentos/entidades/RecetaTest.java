package com.example.alimentos.entidades;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class RecetaTest {

    @Test
    void testRecetaCreacion() {
        Receta receta = new Receta();
        assertNotNull(receta);
    }

    @Test
    void testSettersAndGetters() {
        Receta receta = new Receta();

        receta.setIdReceta(1L);
        assertEquals(1L, receta.getIdReceta());

        receta.setTitulo("Paella Valenciana");
        assertEquals("Paella Valenciana", receta.getTitulo());

        receta.setPaisOrigen("España");
        assertEquals("España", receta.getPaisOrigen());

        receta.setDificultad("Media");
        assertEquals("Media", receta.getDificultad());

        receta.setIngredientes("Arroz, azafrán, pollo, conejo");
        assertEquals("Arroz, azafrán, pollo, conejo", receta.getIngredientes());

        receta.setInstrucciones("1. Calentar aceite 2. Sofreír");
        assertEquals("1. Calentar aceite 2. Sofreír", receta.getInstrucciones());

        receta.setImagenUrl("http://example.com/paella.jpg");
        assertEquals("http://example.com/paella.jpg", receta.getImagenUrl());

        LocalDateTime fecha = LocalDateTime.now();
        receta.setFechaCreacion(fecha);
        assertEquals(fecha, receta.getFechaCreacion());
    }

    @Test
    void testRecetaConDatosCompletos() {
        Receta receta = new Receta();
        receta.setIdReceta(10L);
        receta.setTitulo("Tacos al Pastor");
        receta.setPaisOrigen("México");
        receta.setDificultad("Fácil");
        receta.setIngredientes("Tortillas, carne de cerdo, piña");
        receta.setInstrucciones("Marinar la carne y asar");
        receta.setImagenUrl("http://example.com/tacos.jpg");

        assertEquals(10L, receta.getIdReceta());
        assertEquals("Tacos al Pastor", receta.getTitulo());
        assertEquals("México", receta.getPaisOrigen());
        assertEquals("Fácil", receta.getDificultad());
        assertNotNull(receta.getIngredientes());
        assertNotNull(receta.getInstrucciones());
    }

    @Test
    void testRecetaConValoresNulos() {
        Receta receta = new Receta();
        assertNull(receta.getIdReceta());
        assertNull(receta.getTitulo());
        assertNull(receta.getPaisOrigen());
        assertNull(receta.getDificultad());
    }

    @Test
    void testActualizacionDatos() {
        Receta receta = new Receta();
        receta.setTitulo("Título Original");
        assertEquals("Título Original", receta.getTitulo());

        receta.setTitulo("Título Actualizado");
        assertEquals("Título Actualizado", receta.getTitulo());
    }
}
