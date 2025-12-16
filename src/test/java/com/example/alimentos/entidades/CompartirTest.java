package com.example.alimentos.entidades;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class CompartirTest {

    @Test
    void testCompartirCreacion() {
        Compartir compartir = new Compartir();
        assertNotNull(compartir);
    }

    @Test
    void testSettersAndGetters() {
        Compartir compartir = new Compartir();

        compartir.setIdCompartir(1L);
        assertEquals(1L, compartir.getIdCompartir());

        compartir.setRecetaId(10L);
        assertEquals(10L, compartir.getRecetaId());

        compartir.setUsuarioId(5L);
        assertEquals(5L, compartir.getUsuarioId());

        compartir.setPlataforma("FACEBOOK");
        assertEquals("FACEBOOK", compartir.getPlataforma());

        LocalDateTime fecha = LocalDateTime.now();
        compartir.setFechaCompartido(fecha);
        assertEquals(fecha, compartir.getFechaCompartido());
    }

    @Test
    void testCompartirEnFacebook() {
        Compartir compartir = new Compartir();
        compartir.setPlataforma("FACEBOOK");
        assertEquals("FACEBOOK", compartir.getPlataforma());
    }

    @Test
    void testCompartirEnTwitter() {
        Compartir compartir = new Compartir();
        compartir.setPlataforma("TWITTER");
        assertEquals("TWITTER", compartir.getPlataforma());
    }

    @Test
    void testCompartirEnWhatsApp() {
        Compartir compartir = new Compartir();
        compartir.setPlataforma("WHATSAPP");
        assertEquals("WHATSAPP", compartir.getPlataforma());
    }

    @Test
    void testCompartirCompleto() {
        Compartir compartir = new Compartir();
        compartir.setIdCompartir(1L);
        compartir.setRecetaId(10L);
        compartir.setUsuarioId(5L);
        compartir.setPlataforma("FACEBOOK");

        assertEquals(1L, compartir.getIdCompartir());
        assertEquals(10L, compartir.getRecetaId());
        assertEquals(5L, compartir.getUsuarioId());
        assertEquals("FACEBOOK", compartir.getPlataforma());
    }
}
