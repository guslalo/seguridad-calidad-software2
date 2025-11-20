package com.example.alimentos.servicio;

import com.example.alimentos.entidades.Valoracion;
import com.example.alimentos.repositorio.ValoracionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ValoracionService {

    @Autowired
    private ValoracionRepository valoracionRepository;

    public List<Valoracion> listarTodas() {
        return valoracionRepository.findAll();
    }

    public List<Valoracion> listarPorReceta(Long recetaId) {
        return valoracionRepository.findByRecetaId(recetaId);
    }

    public Optional<Valoracion> obtenerPorId(Long id) {
        return valoracionRepository.findById(id);
    }

    public Optional<Valoracion> obtenerValoracionUsuario(Long usuarioId, Long recetaId) {
        return valoracionRepository.findByUsuarioIdAndRecetaId(usuarioId, recetaId);
    }

    @Transactional
    public Valoracion valorar(Valoracion valoracion) {
        // Verificar si el usuario ya valoró esta receta
        Optional<Valoracion> valoracionExistente =
                valoracionRepository.findByUsuarioIdAndRecetaId(
                        valoracion.getUsuarioId(),
                        valoracion.getRecetaId()
                );

        if (valoracionExistente.isPresent()) {
            // Actualizar valoración existente
            Valoracion existing = valoracionExistente.get();
            existing.setPuntuacion(valoracion.getPuntuacion());
            return valoracionRepository.save(existing);
        } else {
            // Crear nueva valoración
            return valoracionRepository.save(valoracion);
        }
    }

    public Map<String, Object> obtenerPromedioYTotal(Long recetaId) {
        Double promedio = valoracionRepository.calcularPromedioValoracion(recetaId);
        Long total = valoracionRepository.contarValoraciones(recetaId);

        Map<String, Object> resultado = new HashMap<>();
        resultado.put("promedio", promedio != null ? Math.round(promedio * 10.0) / 10.0 : 0.0);
        resultado.put("total", total);

        return resultado;
    }

    @Transactional
    public void eliminar(Long id) {
        valoracionRepository.deleteById(id);
    }
}
