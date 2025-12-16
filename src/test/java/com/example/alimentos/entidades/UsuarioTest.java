package com.example.alimentos.entidades;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class UsuarioTest {

    @Test
    void testUsuarioCreacion() {
        Usuario usuario = new Usuario();
        assertNotNull(usuario);
    }

    @Test
    void testSettersAndGetters() {
        Usuario usuario = new Usuario();

        usuario.setIdUsuario(1L);
        assertEquals(1L, usuario.getIdUsuario());

        usuario.setNombre("Juan");
        assertEquals("Juan", usuario.getNombre());

        usuario.setApellido("Pérez");
        assertEquals("Pérez", usuario.getApellido());

        usuario.setUsername("jperez");
        assertEquals("jperez", usuario.getUsername());

        usuario.setCorreo("juan.perez@example.com");
        assertEquals("juan.perez@example.com", usuario.getCorreo());

        usuario.setPassword("password123");
        assertEquals("password123", usuario.getPassword());

        usuario.setRol("USER");
        assertEquals("USER", usuario.getRol());

        usuario.setEstado("ACTIVO");
        assertEquals("ACTIVO", usuario.getEstado());

        LocalDateTime fechaCreacion = LocalDateTime.now();
        usuario.setFechaCreacion(fechaCreacion);
        assertEquals(fechaCreacion, usuario.getFechaCreacion());

        LocalDateTime fechaModificacion = LocalDateTime.now();
        usuario.setFechaModificacion(fechaModificacion);
        assertEquals(fechaModificacion, usuario.getFechaModificacion());
    }

    @Test
    void testUsuarioConDatosCompletos() {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(5L);
        usuario.setNombre("María");
        usuario.setApellido("González");
        usuario.setUsername("mgonzalez");
        usuario.setCorreo("maria@example.com");
        usuario.setPassword("securepass");
        usuario.setRol("ADMIN");
        usuario.setEstado("ACTIVO");

        assertEquals(5L, usuario.getIdUsuario());
        assertEquals("María", usuario.getNombre());
        assertEquals("González", usuario.getApellido());
        assertEquals("mgonzalez", usuario.getUsername());
        assertEquals("maria@example.com", usuario.getCorreo());
        assertEquals("ADMIN", usuario.getRol());
        assertEquals("ACTIVO", usuario.getEstado());
    }

    @Test
    void testUsuarioConValoresNulos() {
        Usuario usuario = new Usuario();
        assertNull(usuario.getIdUsuario());
        assertNull(usuario.getNombre());
        assertNull(usuario.getApellido());
        assertNull(usuario.getUsername());
        assertNull(usuario.getCorreo());
        assertNull(usuario.getPassword());
        assertNull(usuario.getRol());
        assertNull(usuario.getEstado());
    }

    @Test
    void testActualizacionDatos() {
        Usuario usuario = new Usuario();
        usuario.setEstado("ACTIVO");
        assertEquals("ACTIVO", usuario.getEstado());

        usuario.setEstado("INACTIVO");
        assertEquals("INACTIVO", usuario.getEstado());
    }

    @Test
    void testUsuarioAdministrador() {
        Usuario admin = new Usuario();
        admin.setRol("ADMIN");
        admin.setEstado("ACTIVO");

        assertEquals("ADMIN", admin.getRol());
        assertEquals("ACTIVO", admin.getEstado());
    }

    @Test
    void testUsuarioRegular() {
        Usuario user = new Usuario();
        user.setRol("USER");
        user.setEstado("ACTIVO");

        assertEquals("USER", user.getRol());
        assertEquals("ACTIVO", user.getEstado());
    }
}
