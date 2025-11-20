package com.example.alimentos.repositorio;

import com.example.alimentos.entidades.Valoracion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ValoracionRepository extends JpaRepository<Valoracion, Long> {

    List<Valoracion> findByRecetaId(Long recetaId);

    Optional<Valoracion> findByUsuarioIdAndRecetaId(Long usuarioId, Long recetaId);

    @Query("SELECT AVG(v.puntuacion) FROM Valoracion v WHERE v.recetaId = :recetaId")
    Double calcularPromedioValoracion(@Param("recetaId") Long recetaId);

    @Query("SELECT COUNT(v) FROM Valoracion v WHERE v.recetaId = :recetaId")
    Long contarValoraciones(@Param("recetaId") Long recetaId);
}
