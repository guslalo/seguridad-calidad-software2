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
class RecetaControllerTest {

    @Mock
    private RecetaService recetaService;

    @Mock
    private Model model;

    @InjectMocks
    private RecetaController recetaController;

    private Receta receta;

    @BeforeEach
    void setUp() {
        receta = new Receta();
        receta.setIdReceta(1L);
        receta.setTitulo("Paella Valenciana");
        receta.setPaisOrigen("España");
    }

    @Test
    void testBuscarRecetasConQuery() {
        List<Receta> recetas = Arrays.asList(receta);
        when(recetaService.buscarPorTitulo("Paella")).thenReturn(recetas);

        String viewName = recetaController.buscarRecetas("Paella", model);

        assertEquals("buscar", viewName);
        verify(model).addAttribute(eq("recetas"), any());
        verify(model).addAttribute("query", "Paella");
        verify(recetaService).buscarPorTitulo("Paella");
    }

    @Test
    void testBuscarRecetasConQueryVacio() {
        String viewName = recetaController.buscarRecetas("", model);

        assertEquals("buscar", viewName);
        verify(model).addAttribute(eq("recetas"), any());
        verify(recetaService, never()).buscarPorTitulo(any());
    }

    @Test
    void testBuscarRecetasConQueryNull() {
        String viewName = recetaController.buscarRecetas(null, model);

        assertEquals("buscar", viewName);
        verify(recetaService, never()).buscarPorTitulo(any());
    }

    @Test
    void testVerDetalleExistente() {
        when(recetaService.obtenerPorId(1L)).thenReturn(receta);

        String viewName = recetaController.verDetalle(1L, model);

        assertEquals("detalle", viewName);
        verify(model).addAttribute("receta", receta);
        verify(recetaService).obtenerPorId(1L);
    }

    @Test
    void testVerDetalleNoExistente() {
        when(recetaService.obtenerPorId(99L)).thenReturn(null);

        String viewName = recetaController.verDetalle(99L, model);

        assertEquals("redirect:/recetas/inicio", viewName);
        verify(recetaService).obtenerPorId(99L);
    }
}
