package com.example.alimentos.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LoginRequestTest {

    @Test
    void testLoginRequestCreacion() {
        LoginRequest loginRequest = new LoginRequest();
        assertNotNull(loginRequest);
    }

    @Test
    void testSettersAndGetters() {
        LoginRequest loginRequest = new LoginRequest();

        loginRequest.setUsername("testuser");
        assertEquals("testuser", loginRequest.getUsername());

        loginRequest.setPassword("password123");
        assertEquals("password123", loginRequest.getPassword());
    }

    @Test
    void testLoginRequestConDatos() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("admin");
        loginRequest.setPassword("admin123");

        assertEquals("admin", loginRequest.getUsername());
        assertEquals("admin123", loginRequest.getPassword());
    }
}
