package com.example.alimentos.servicio;

import com.example.alimentos.entidades.Valoracion;
import com.example.alimentos.repositorio.ValoracionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ValoracionServiceTest {

    @Mock
    private ValoracionRepository valoracionRepository;

    @InjectMocks
    private ValoracionService valoracionService;

    private Valoracion valoracion1;
    private Valoracion valoracion2;

    @BeforeEach
    void setUp() {
        valoracion1 = new Valoracion();
        valoracion1.setIdValoracion(1L);
        valoracion1.setRecetaId(10L);
        valoracion1.setUsuarioId(5L);
        valoracion1.setPuntuacion(5);

        valoracion2 = new Valoracion();
        valoracion2.setIdValoracion(2L);
        valoracion2.setRecetaId(10L);
        valoracion2.setUsuarioId(6L);
        valoracion2.setPuntuacion(4);
    }

    @Test
    void testListarTodas() {
        List<Valoracion> valoraciones = Arrays.asList(valoracion1, valoracion2);
        when(valoracionRepository.findAll()).thenReturn(valoraciones);

        List<Valoracion> resultado = valoracionService.listarTodas();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        verify(valoracionRepository, times(1)).findAll();
    }

    @Test
    void testListarPorReceta() {
        List<Valoracion> valoraciones = Arrays.asList(valoracion1, valoracion2);
        when(valoracionRepository.findByRecetaId(10L)).thenReturn(valoraciones);

        List<Valoracion> resultado = valoracionService.listarPorReceta(10L);

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
    }

    @Test
    void testObtenerPorId() {
        when(valoracionRepository.findById(1L)).thenReturn(Optional.of(valoracion1));

        Optional<Valoracion> resultado = valoracionService.obtenerPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals(5, resultado.get().getPuntuacion());
    }

    @Test
    void testObtenerValoracionUsuario() {
        when(valoracionRepository.findByUsuarioIdAndRecetaId(5L, 10L)).thenReturn(Optional.of(valoracion1));

        Optional<Valoracion> resultado = valoracionService.obtenerValoracionUsuario(5L, 10L);

        assertTrue(resultado.isPresent());
        assertEquals(5, resultado.get().getPuntuacion());
    }

    @Test
    void testValorarNuevo() {
        when(valoracionRepository.findByUsuarioIdAndRecetaId(5L, 10L)).thenReturn(Optional.empty());
        when(valoracionRepository.save(any(Valoracion.class))).thenReturn(valoracion1);

        Valoracion resultado = valoracionService.valorar(valoracion1);

        assertNotNull(resultado);
        verify(valoracionRepository, times(1)).save(valoracion1);
    }

    @Test
    void testValorarActualizar() {
        when(valoracionRepository.findByUsuarioIdAndRecetaId(5L, 10L)).thenReturn(Optional.of(valoracion1));
        when(valoracionRepository.save(any(Valoracion.class))).thenReturn(valoracion1);

        Valoracion nuevaValoracion = new Valoracion();
        nuevaValoracion.setUsuarioId(5L);
        nuevaValoracion.setRecetaId(10L);
        nuevaValoracion.setPuntuacion(3);

        Valoracion resultado = valoracionService.valorar(nuevaValoracion);

        assertNotNull(resultado);
        verify(valoracionRepository, times(1)).save(any(Valoracion.class));
    }

    @Test
    void testObtenerPromedioYTotal() {
        when(valoracionRepository.calcularPromedioValoracion(10L)).thenReturn(4.5);
        when(valoracionRepository.contarValoraciones(10L)).thenReturn(2L);

        Map<String, Object> resultado = valoracionService.obtenerPromedioYTotal(10L);

        assertNotNull(resultado);
        assertEquals(4.5, resultado.get("promedio"));
        assertEquals(2L, resultado.get("total"));
    }

    @Test
    void testObtenerPromedioYTotalNull() {
        when(valoracionRepository.calcularPromedioValoracion(99L)).thenReturn(null);
        when(valoracionRepository.contarValoraciones(99L)).thenReturn(0L);

        Map<String, Object> resultado = valoracionService.obtenerPromedioYTotal(99L);

        assertNotNull(resultado);
        assertEquals(0.0, resultado.get("promedio"));
        assertEquals(0L, resultado.get("total"));
    }

    @Test
    void testEliminar() {
        doNothing().when(valoracionRepository).deleteById(1L);

        valoracionService.eliminar(1L);

        verify(valoracionRepository, times(1)).deleteById(1L);
    }
}
