package com.example.alimentos.entidades;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class ValoracionTest {

    @Test
    void testValoracionCreacion() {
        Valoracion valoracion = new Valoracion();
        assertNotNull(valoracion);
    }

    @Test
    void testSettersAndGetters() {
        Valoracion valoracion = new Valoracion();

        valoracion.setIdValoracion(1L);
        assertEquals(1L, valoracion.getIdValoracion());

        valoracion.setRecetaId(10L);
        assertEquals(10L, valoracion.getRecetaId());

        valoracion.setUsuarioId(5L);
        assertEquals(5L, valoracion.getUsuarioId());

        valoracion.setPuntuacion(5);
        assertEquals(5, valoracion.getPuntuacion());

        LocalDateTime fecha = LocalDateTime.now();
        valoracion.setFechaCreacion(fecha);
        assertEquals(fecha, valoracion.getFechaCreacion());
    }

    @Test
    void testValoracionConCincoEstrellas() {
        Valoracion valoracion = new Valoracion();
        valoracion.setPuntuacion(5);
        assertEquals(5, valoracion.getPuntuacion());
    }

    @Test
    void testValoracionConUnaEstrella() {
        Valoracion valoracion = new Valoracion();
        valoracion.setPuntuacion(1);
        assertEquals(1, valoracion.getPuntuacion());
    }

    @Test
    void testValoracionCompleta() {
        Valoracion valoracion = new Valoracion();
        valoracion.setIdValoracion(1L);
        valoracion.setRecetaId(10L);
        valoracion.setUsuarioId(5L);
        valoracion.setPuntuacion(4);

        assertEquals(1L, valoracion.getIdValoracion());
        assertEquals(10L, valoracion.getRecetaId());
        assertEquals(5L, valoracion.getUsuarioId());
        assertEquals(4, valoracion.getPuntuacion());
    }
}
