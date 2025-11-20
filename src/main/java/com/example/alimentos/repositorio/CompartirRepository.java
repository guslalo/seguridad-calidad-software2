package com.example.alimentos.repositorio;

import com.example.alimentos.entidades.Compartir;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompartirRepository extends JpaRepository<Compartir, Long> {

    List<Compartir> findByRecetaId(Long recetaId);

    List<Compartir> findByUsuarioId(Long usuarioId);

    @Query("SELECT COUNT(c) FROM Compartir c WHERE c.recetaId = :recetaId")
    Long contarCompartidos(@Param("recetaId") Long recetaId);

    @Query("SELECT COUNT(c) FROM Compartir c WHERE c.recetaId = :recetaId AND c.plataforma = :plataforma")
    Long contarCompartidosPorPlataforma(@Param("recetaId") Long recetaId, @Param("plataforma") String plataforma);
}
