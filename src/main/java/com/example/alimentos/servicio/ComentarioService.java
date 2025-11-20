package com.example.alimentos.servicio;

import com.example.alimentos.entidades.Comentario;
import com.example.alimentos.repositorio.ComentarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ComentarioService {

    @Autowired
    private ComentarioRepository comentarioRepository;

    public List<Comentario> listarTodos() {
        return comentarioRepository.findAll();
    }

    public List<Comentario> listarPorReceta(Long recetaId) {
        return comentarioRepository.findByRecetaIdOrderByFechaCreacionDesc(recetaId);
    }

    public List<Comentario> listarPorUsuario(Long usuarioId) {
        return comentarioRepository.findByUsuarioId(usuarioId);
    }

    public Optional<Comentario> obtenerPorId(Long id) {
        return comentarioRepository.findById(id);
    }

    public Comentario crear(Comentario comentario) {
        return comentarioRepository.save(comentario);
    }

    @Transactional
    public Comentario actualizar(Long id, Comentario comentarioActualizado) {
        Optional<Comentario> comentarioExistente = comentarioRepository.findById(id);
        if (comentarioExistente.isPresent()) {
            Comentario comentario = comentarioExistente.get();
            comentario.setContenido(comentarioActualizado.getContenido());
            return comentarioRepository.save(comentario);
        }
        return null;
    }

    @Transactional
    public void eliminar(Long id) {
        comentarioRepository.deleteById(id);
    }
}
