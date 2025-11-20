package com.example.alimentos.servicio;

import com.example.alimentos.entidades.Multimedia;
import com.example.alimentos.repositorio.MultimediaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class MultimediaService {

    @Autowired
    private MultimediaRepository multimediaRepository;

    public List<Multimedia> listarTodas() {
        return multimediaRepository.findAll();
    }

    public List<Multimedia> listarPorReceta(Long recetaId) {
        return multimediaRepository.findByRecetaId(recetaId);
    }

    public List<Multimedia> listarPorRecetaYTipo(Long recetaId, String tipo) {
        return multimediaRepository.findByRecetaIdAndTipo(recetaId, tipo);
    }

    public Optional<Multimedia> obtenerPorId(Long id) {
        return multimediaRepository.findById(id);
    }

    public Multimedia guardar(Multimedia multimedia) {
        return multimediaRepository.save(multimedia);
    }

    @Transactional
    public void eliminar(Long id) {
        multimediaRepository.deleteById(id);
    }

    @Transactional
    public void eliminarPorReceta(Long recetaId) {
        multimediaRepository.deleteByRecetaId(recetaId);
    }
}
