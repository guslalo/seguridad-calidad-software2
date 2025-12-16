package com.example.alimentos.controllers;

import com.example.alimentos.entidades.Receta;
import com.example.alimentos.servicio.RecetaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.Model;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ControllerHomeTest {

    @Mock
    private RecetaService recetaService;

    @Mock
    private Model model;

    @InjectMocks
    private ControllerHome controllerHome;

    private Receta receta;

    @BeforeEach
    void setUp() {
        receta = new Receta();
        receta.setIdReceta(1L);
        receta.setTitulo("Paella Valenciana");
    }

    @Test
    void testHomeDefault() {
        List<Receta> recetas = Arrays.asList(receta);
        when(recetaService.listarTodas()).thenReturn(recetas);

        String viewName = controllerHome.home("Test Name", model);

        assertEquals("Home", viewName);
        verify(model).addAttribute("name", "Test Name");
        verify(model).addAttribute(eq("recetas"), any());
        verify(recetaService).listarTodas();
    }

    @Test
    void testBuscarRecetas() {
        List<Receta> resultados = Arrays.asList(receta);
        when(recetaService.buscarPorTitulo("Paella")).thenReturn(resultados);

        String viewName = controllerHome.buscarRecetas("Paella", model);

        assertEquals("detalle", viewName);
        verify(model).addAttribute(eq("recetas"), any());
        verify(model).addAttribute("busqueda", "Paella");
    }

    @Test
    void testBuscar() {
        String viewName = controllerHome.buscar();

        assertEquals("buscar", viewName);
    }
}
