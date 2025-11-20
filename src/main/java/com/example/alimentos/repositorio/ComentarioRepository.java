package com.example.alimentos.repositorio;

import com.example.alimentos.entidades.Comentario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComentarioRepository extends JpaRepository<Comentario, Long> {

    List<Comentario> findByRecetaId(Long recetaId);

    List<Comentario> findByUsuarioId(Long usuarioId);

    List<Comentario> findByRecetaIdOrderByFechaCreacionDesc(Long recetaId);
}
