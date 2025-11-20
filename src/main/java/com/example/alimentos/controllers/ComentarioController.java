package com.example.alimentos.controllers;

import com.example.alimentos.entidades.Comentario;
import com.example.alimentos.repositorio.UsuarioRepository;
import com.example.alimentos.servicio.ComentarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * Controller REST para gestión de comentarios en recetas
 * Endpoints privados - requieren JWT
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ComentarioController {

    @Autowired
    private ComentarioService comentarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    /**
     * GET /api/recetas/{id}/comentarios
     * Listar todos los comentarios de una receta
     */
    @GetMapping("/recetas/{id}/comentarios")
    public ResponseEntity<List<Comentario>> listarComentariosPorReceta(@PathVariable Long id) {
        List<Comentario> comentarios = comentarioService.listarPorReceta(id);
        return ResponseEntity.ok(comentarios);
    }

    /**
     * POST /api/recetas/{id}/comentarios
     * Crear un nuevo comentario en una receta
     */
    @PostMapping("/recetas/{id}/comentarios")
    public ResponseEntity<?> crearComentario(
            @PathVariable Long id,
            @RequestBody Comentario comentario,
            Authentication authentication) {
        try {
            // Obtener usuario autenticado
            String username = authentication.getName();
            var usuario = usuarioRepository.findByUsername(username);

            if (usuario == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuario no encontrado");
            }

            // Validar contenido
            if (comentario.getContenido() == null || comentario.getContenido().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("El contenido del comentario no puede estar vacío");
            }

            // Configurar comentario
            comentario.setRecetaId(id);
            comentario.setUsuarioId(usuario.getIdUsuario());

            Comentario saved = comentarioService.crear(comentario);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al crear comentario: " + e.getMessage());
        }
    }

    /**
     * GET /api/comentarios/{id}
     * Obtener un comentario específico
     */
    @GetMapping("/comentarios/{id}")
    public ResponseEntity<?> obtenerComentario(@PathVariable Long id) {
        Optional<Comentario> comentario = comentarioService.obtenerPorId(id);
        if (comentario.isPresent()) {
            return ResponseEntity.ok(comentario.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * PUT /api/comentarios/{id}
     * Actualizar un comentario existente
     */
    @PutMapping("/comentarios/{id}")
    public ResponseEntity<?> actualizarComentario(
            @PathVariable Long id,
            @RequestBody Comentario comentario,
            Authentication authentication) {
        try {
            // Verificar que el comentario existe
            Optional<Comentario> comentarioExistente = comentarioService.obtenerPorId(id);
            if (!comentarioExistente.isPresent()) {
                return ResponseEntity.notFound().build();
            }

            // Obtener usuario autenticado
            String username = authentication.getName();
            var usuario = usuarioRepository.findByUsername(username);

            if (usuario == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuario no encontrado");
            }

            // Verificar que el usuario es dueño del comentario
            if (!comentarioExistente.get().getUsuarioId().equals(usuario.getIdUsuario())) {
                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body("No tienes permiso para editar este comentario");
            }

            // Actualizar
            Comentario updated = comentarioService.actualizar(id, comentario);
            return ResponseEntity.ok(updated);

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al actualizar comentario: " + e.getMessage());
        }
    }

    /**
     * DELETE /api/comentarios/{id}
     * Eliminar un comentario
     */
    @DeleteMapping("/comentarios/{id}")
    public ResponseEntity<?> eliminarComentario(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            // Verificar que el comentario existe
            Optional<Comentario> comentarioExistente = comentarioService.obtenerPorId(id);
            if (!comentarioExistente.isPresent()) {
                return ResponseEntity.notFound().build();
            }

            // Obtener usuario autenticado
            String username = authentication.getName();
            var usuario = usuarioRepository.findByUsername(username);

            if (usuario == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuario no encontrado");
            }

            // Verificar que el usuario es dueño del comentario o es admin
            if (!comentarioExistente.get().getUsuarioId().equals(usuario.getIdUsuario())
                    && !"ADMIN".equals(usuario.getRol())) {
                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body("No tienes permiso para eliminar este comentario");
            }

            comentarioService.eliminar(id);
            return ResponseEntity.ok("Comentario eliminado correctamente");

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al eliminar comentario: " + e.getMessage());
        }
    }
}
