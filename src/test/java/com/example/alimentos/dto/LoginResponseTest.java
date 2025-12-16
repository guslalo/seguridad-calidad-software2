package com.example.alimentos.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LoginResponseTest {

    @Test
    void testLoginResponseCreacion() {
        LoginResponse loginResponse = new LoginResponse();
        assertNotNull(loginResponse);
    }

    @Test
    void testLoginResponseConConstructor() {
        LoginResponse loginResponse = new LoginResponse(
                "fake-jwt-token",
                "testuser",
                "USER",
                "Login exitoso"
        );

        assertEquals("fake-jwt-token", loginResponse.getToken());
        assertEquals("testuser", loginResponse.getUsername());
        assertEquals("USER", loginResponse.getRol());
        assertEquals("Login exitoso", loginResponse.getMessage());
    }

    @Test
    void testSettersAndGetters() {
        LoginResponse loginResponse = new LoginResponse();

        loginResponse.setToken("token123");
        assertEquals("token123", loginResponse.getToken());

        loginResponse.setUsername("admin");
        assertEquals("admin", loginResponse.getUsername());

        loginResponse.setRol("ADMIN");
        assertEquals("ADMIN", loginResponse.getRol());

        loginResponse.setMessage("Success");
        assertEquals("Success", loginResponse.getMessage());
    }

    @Test
    void testLoginResponseError() {
        LoginResponse errorResponse = new LoginResponse(
                null,
                null,
                null,
                "Usuario no encontrado"
        );

        assertNull(errorResponse.getToken());
        assertNull(errorResponse.getUsername());
        assertNull(errorResponse.getRol());
        assertEquals("Usuario no encontrado", errorResponse.getMessage());
    }
}
