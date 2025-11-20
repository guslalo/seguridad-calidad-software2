package com.example.alimentos.controllers;

import com.example.alimentos.entidades.Valoracion;
import com.example.alimentos.repositorio.UsuarioRepository;
import com.example.alimentos.servicio.ValoracionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

/**
 * Controller REST para gestión de valoraciones (ratings) de recetas
 * Endpoints privados - requieren JWT
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ValoracionController {

    @Autowired
    private ValoracionService valoracionService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    /**
     * POST /api/recetas/{id}/valorar
     * Valorar una receta (1-5 estrellas)
     * Si el usuario ya valoró, se actualiza su valoración
     */
    @PostMapping("/recetas/{id}/valorar")
    public ResponseEntity<?> valorarReceta(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body,
            Authentication authentication) {
        try {
            Integer puntuacion = body.get("puntuacion");

            // Validar puntuación
            if (puntuacion == null || puntuacion < 1 || puntuacion > 5) {
                return ResponseEntity
                        .badRequest()
                        .body("La puntuación debe ser un número entre 1 y 5");
            }

            // Obtener usuario autenticado
            String username = authentication.getName();
            var usuario = usuarioRepository.findByUsername(username);

            if (usuario == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuario no encontrado");
            }

            // Crear/actualizar valoración
            Valoracion valoracion = new Valoracion();
            valoracion.setRecetaId(id);
            valoracion.setUsuarioId(usuario.getIdUsuario());
            valoracion.setPuntuacion(puntuacion);

            Valoracion saved = valoracionService.valorar(valoracion);

            // Obtener nuevo promedio
            Map<String, Object> stats = valoracionService.obtenerPromedioYTotal(id);

            Map<String, Object> response = new java.util.HashMap<>();
            response.put("mensaje", "Valoración registrada correctamente");
            response.put("valoracion", saved);
            response.put("promedio", stats.get("promedio"));
            response.put("totalValoraciones", stats.get("total"));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al valorar receta: " + e.getMessage());
        }
    }

    /**
     * GET /api/recetas/{id}/valoracion-promedio
     * Obtener promedio de valoraciones de una receta
     */
    @GetMapping("/recetas/{id}/valoracion-promedio")
    public ResponseEntity<?> obtenerPromedioValoracion(@PathVariable Long id) {
        try {
            Map<String, Object> stats = valoracionService.obtenerPromedioYTotal(id);
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al obtener promedio: " + e.getMessage());
        }
    }

    /**
     * GET /api/recetas/{id}/mi-valoracion
     * Obtener la valoración del usuario autenticado para una receta
     */
    @GetMapping("/recetas/{id}/mi-valoracion")
    public ResponseEntity<?> obtenerMiValoracion(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            // Obtener usuario autenticado
            String username = authentication.getName();
            var usuario = usuarioRepository.findByUsername(username);

            if (usuario == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuario no encontrado");
            }

            Optional<Valoracion> valoracion =
                    valoracionService.obtenerValoracionUsuario(usuario.getIdUsuario(), id);

            if (valoracion.isPresent()) {
                return ResponseEntity.ok(valoracion.get());
            } else {
                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body("No has valorado esta receta aún");
            }

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al obtener valoración: " + e.getMessage());
        }
    }

    /**
     * DELETE /api/valoraciones/{id}
     * Eliminar una valoración
     */
    @DeleteMapping("/valoraciones/{id}")
    public ResponseEntity<?> eliminarValoracion(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            Optional<Valoracion> valoracionExistente = valoracionService.obtenerPorId(id);
            if (!valoracionExistente.isPresent()) {
                return ResponseEntity.notFound().build();
            }

            // Obtener usuario autenticado
            String username = authentication.getName();
            var usuario = usuarioRepository.findByUsername(username);

            if (usuario == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuario no encontrado");
            }

            // Verificar que el usuario es dueño de la valoración o es admin
            if (!valoracionExistente.get().getUsuarioId().equals(usuario.getIdUsuario())
                    && !"ADMIN".equals(usuario.getRol())) {
                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body("No tienes permiso para eliminar esta valoración");
            }

            valoracionService.eliminar(id);
            return ResponseEntity.ok("Valoración eliminada correctamente");

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al eliminar valoración: " + e.getMessage());
        }
    }
}
