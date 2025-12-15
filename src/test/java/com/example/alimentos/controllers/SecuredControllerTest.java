package com.example.alimentos.controllers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SecuredControllerTest {

    @InjectMocks
    private SecuredController securedController;

    @Test
    void testGreetingsWithDefaultValue() {
        String result = securedController.greetings("World");

        assertEquals("Hello {World}", result);
    }

    @Test
    void testGreetingsWithCustomValue() {
        String result = securedController.greetings("Claude");

        assertEquals("Hello {Claude}", result);
    }
}
