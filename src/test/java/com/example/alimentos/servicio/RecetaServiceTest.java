package com.example.alimentos.servicio;

import com.example.alimentos.entidades.Receta;
import com.example.alimentos.repositorio.RecetaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecetaServiceTest {

    @Mock
    private RecetaRepository recetaRepository;

    @InjectMocks
    private RecetaService recetaService;

    private Receta receta1;
    private Receta receta2;

    @BeforeEach
    void setUp() {
        receta1 = new Receta();
        receta1.setIdReceta(1L);
        receta1.setTitulo("Paella Valenciana");
        receta1.setPaisOrigen("España");
        receta1.setDificultad("Media");

        receta2 = new Receta();
        receta2.setIdReceta(2L);
        receta2.setTitulo("Tacos al Pastor");
        receta2.setPaisOrigen("México");
        receta2.setDificultad("Fácil");
    }

    @Test
    void testListarTodas() {
        List<Receta> recetas = Arrays.asList(receta1, receta2);
        when(recetaRepository.findAll()).thenReturn(recetas);

        List<Receta> resultado = recetaService.listarTodas();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(recetaRepository, times(1)).findAll();
    }

    @Test
    void testObtenerPorIdExistente() {
        when(recetaRepository.findById(1L)).thenReturn(Optional.of(receta1));

        Receta resultado = recetaService.obtenerPorId(1L);

        assertNotNull(resultado);
        assertEquals("Paella Valenciana", resultado.getTitulo());
        verify(recetaRepository, times(1)).findById(1L);
    }

    @Test
    void testObtenerPorIdNoExistente() {
        when(recetaRepository.findById(99L)).thenReturn(Optional.empty());

        Receta resultado = recetaService.obtenerPorId(99L);

        assertNull(resultado);
        verify(recetaRepository, times(1)).findById(99L);
    }

    @Test
    void testBuscarPorTitulo() {
        List<Receta> recetas = Arrays.asList(receta1);
        when(recetaRepository.findByTituloContainingIgnoreCase("Paella")).thenReturn(recetas);

        List<Receta> resultado = recetaService.buscarPorTitulo("Paella");

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Paella Valenciana", resultado.get(0).getTitulo());
        verify(recetaRepository, times(1)).findByTituloContainingIgnoreCase("Paella");
    }

    @Test
    void testBuscarPorPais() {
        List<Receta> recetas = Arrays.asList(receta1);
        when(recetaRepository.findByPaisOrigenIgnoreCase("España")).thenReturn(recetas);

        List<Receta> resultado = recetaService.buscarPorPais("España");

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("España", resultado.get(0).getPaisOrigen());
        verify(recetaRepository, times(1)).findByPaisOrigenIgnoreCase("España");
    }

    @Test
    void testBuscarPorPaisNoEncontrado() {
        when(recetaRepository.findByPaisOrigenIgnoreCase("Italia")).thenReturn(Arrays.asList());

        List<Receta> resultado = recetaService.buscarPorPais("Italia");

        assertNotNull(resultado);
        assertEquals(0, resultado.size());
    }
}
