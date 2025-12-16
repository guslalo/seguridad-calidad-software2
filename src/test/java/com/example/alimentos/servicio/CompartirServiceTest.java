package com.example.alimentos.servicio;

import com.example.alimentos.entidades.Compartir;
import com.example.alimentos.repositorio.CompartirRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompartirServiceTest {

    @Mock
    private CompartirRepository compartirRepository;

    @InjectMocks
    private CompartirService compartirService;

    private Compartir compartir1;
    private Compartir compartir2;

    @BeforeEach
    void setUp() {
        compartir1 = new Compartir();
        compartir1.setIdCompartir(1L);
        compartir1.setRecetaId(10L);
        compartir1.setUsuarioId(5L);
        compartir1.setPlataforma("FACEBOOK");

        compartir2 = new Compartir();
        compartir2.setIdCompartir(2L);
        compartir2.setRecetaId(10L);
        compartir2.setUsuarioId(6L);
        compartir2.setPlataforma("TWITTER");
    }

    @Test
    void testListarTodos() {
        List<Compartir> compartidos = Arrays.asList(compartir1, compartir2);
        when(compartirRepository.findAll()).thenReturn(compartidos);

        List<Compartir> resultado = compartirService.listarTodos();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(compartirRepository, times(1)).findAll();
    }

    @Test
    void testListarPorReceta() {
        List<Compartir> compartidos = Arrays.asList(compartir1, compartir2);
        when(compartirRepository.findByRecetaId(10L)).thenReturn(compartidos);

        List<Compartir> resultado = compartirService.listarPorReceta(10L);

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
    }

    @Test
    void testListarPorUsuario() {
        List<Compartir> compartidos = Arrays.asList(compartir1);
        when(compartirRepository.findByUsuarioId(5L)).thenReturn(compartidos);

        List<Compartir> resultado = compartirService.listarPorUsuario(5L);

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
    }

    @Test
    void testRegistrarCompartido() {
        when(compartirRepository.save(any(Compartir.class))).thenReturn(compartir1);

        Compartir resultado = compartirService.registrarCompartido(compartir1);

        assertNotNull(resultado);
        assertEquals("FACEBOOK", resultado.getPlataforma());
        verify(compartirRepository, times(1)).save(compartir1);
    }

    @Test
    void testContarCompartidos() {
        when(compartirRepository.contarCompartidos(10L)).thenReturn(5L);

        Long resultado = compartirService.contarCompartidos(10L);

        assertEquals(5L, resultado);
        verify(compartirRepository, times(1)).contarCompartidos(10L);
    }

    @Test
    void testObtenerEstadisticas() {
        when(compartirRepository.contarCompartidos(10L)).thenReturn(10L);
        when(compartirRepository.contarCompartidosPorPlataforma(10L, "WEB")).thenReturn(3L);
        when(compartirRepository.contarCompartidosPorPlataforma(10L, "FACEBOOK")).thenReturn(4L);
        when(compartirRepository.contarCompartidosPorPlataforma(10L, "TWITTER")).thenReturn(2L);
        when(compartirRepository.contarCompartidosPorPlataforma(10L, "WHATSAPP")).thenReturn(1L);

        Map<String, Long> stats = compartirService.obtenerEstadisticas(10L);

        assertNotNull(stats);
        assertEquals(10L, stats.get("total"));
        assertEquals(3L, stats.get("web"));
        assertEquals(4L, stats.get("facebook"));
        assertEquals(2L, stats.get("twitter"));
        assertEquals(1L, stats.get("whatsapp"));
    }
}
