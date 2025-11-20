package com.example.alimentos.servicio;

import com.example.alimentos.entidades.Compartir;
import com.example.alimentos.repositorio.CompartirRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CompartirService {

    @Autowired
    private CompartirRepository compartirRepository;

    public List<Compartir> listarTodos() {
        return compartirRepository.findAll();
    }

    public List<Compartir> listarPorReceta(Long recetaId) {
        return compartirRepository.findByRecetaId(recetaId);
    }

    public List<Compartir> listarPorUsuario(Long usuarioId) {
        return compartirRepository.findByUsuarioId(usuarioId);
    }

    @Transactional
    public Compartir registrarCompartido(Compartir compartir) {
        return compartirRepository.save(compartir);
    }

    public Long contarCompartidos(Long recetaId) {
        return compartirRepository.contarCompartidos(recetaId);
    }

    public Map<String, Long> obtenerEstadisticas(Long recetaId) {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", compartirRepository.contarCompartidos(recetaId));
        stats.put("web", compartirRepository.contarCompartidosPorPlataforma(recetaId, "WEB"));
        stats.put("facebook", compartirRepository.contarCompartidosPorPlataforma(recetaId, "FACEBOOK"));
        stats.put("twitter", compartirRepository.contarCompartidosPorPlataforma(recetaId, "TWITTER"));
        stats.put("whatsapp", compartirRepository.contarCompartidosPorPlataforma(recetaId, "WHATSAPP"));
        return stats;
    }
}
