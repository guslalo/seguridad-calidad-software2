package com.example.alimentos.repositorio;

import com.example.alimentos.entidades.Multimedia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MultimediaRepository extends JpaRepository<Multimedia, Long> {

    List<Multimedia> findByRecetaId(Long recetaId);

    List<Multimedia> findByRecetaIdAndTipo(Long recetaId, String tipo);

    void deleteByRecetaId(Long recetaId);
}
