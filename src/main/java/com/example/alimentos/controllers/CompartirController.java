package com.example.alimentos.controllers;

import com.example.alimentos.entidades.Compartir;
import com.example.alimentos.repositorio.UsuarioRepository;
import com.example.alimentos.servicio.CompartirService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller REST para compartir recetas en diferentes plataformas
 * Endpoints privados - requieren JWT
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class CompartirController {

    @Autowired
    private CompartirService compartirService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    /**
     * POST /api/recetas/{id}/compartir
     * Compartir una receta en una plataforma
     */
    @PostMapping("/recetas/{id}/compartir")
    public ResponseEntity<?> compartirReceta(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            Authentication authentication) {
        try {
            String plataforma = body.get("plataforma");
            if (plataforma == null || plataforma.trim().isEmpty()) {
                return ResponseEntity
                        .badRequest()
                        .body("Debe especificar la plataforma (WEB, FACEBOOK, TWITTER, WHATSAPP, etc.)");
            }

            // Obtener usuario autenticado
            String username = authentication.getName();
            var usuario = usuarioRepository.findByUsername(username);

            if (usuario == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuario no encontrado");
            }

            // Registrar el compartido
            Compartir compartir = new Compartir();
            compartir.setRecetaId(id);
            compartir.setUsuarioId(usuario.getIdUsuario());
            compartir.setPlataforma(plataforma.toUpperCase());

            Compartir saved = compartirService.registrarCompartido(compartir);

            // Generar URL para compartir (en producción sería la URL real del sitio)
            String urlCompartir = "http://localhost:8080/recetas/" + id;

            Map<String, Object> response = new HashMap<>();
            response.put("mensaje", "Receta compartida exitosamente");
            response.put("plataforma", plataforma.toUpperCase());
            response.put("url", urlCompartir);
            response.put("compartir", saved);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al compartir receta: " + e.getMessage());
        }
    }

    /**
     * GET /api/recetas/{id}/compartir/estadisticas
     * Obtener estadísticas de compartidos de una receta
     */
    @GetMapping("/recetas/{id}/compartir/estadisticas")
    public ResponseEntity<?> obtenerEstadisticas(@PathVariable Long id) {
        try {
            Map<String, Long> stats = compartirService.obtenerEstadisticas(id);
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al obtener estadísticas: " + e.getMessage());
        }
    }

    /**
     * GET /api/recetas/{id}/compartir
     * Listar todos los compartidos de una receta
     */
    @GetMapping("/recetas/{id}/compartir")
    public ResponseEntity<List<Compartir>> listarCompartidos(@PathVariable Long id) {
        List<Compartir> compartidos = compartirService.listarPorReceta(id);
        return ResponseEntity.ok(compartidos);
    }
}
