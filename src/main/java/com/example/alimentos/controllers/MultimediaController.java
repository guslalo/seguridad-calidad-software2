package com.example.alimentos.controllers;

import com.example.alimentos.entidades.Multimedia;
import com.example.alimentos.servicio.MultimediaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller REST para gestión de multimedia (fotos y videos) de recetas
 * Endpoints privados - requieren JWT
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class MultimediaController {

    @Autowired
    private MultimediaService multimediaService;

    /**
     * GET /api/recetas/{id}/multimedia
     * Obtener toda la multimedia de una receta
     */
    @GetMapping("/recetas/{id}/multimedia")
    public ResponseEntity<List<Multimedia>> listarMultimediaPorReceta(@PathVariable Long id) {
        List<Multimedia> multimedia = multimediaService.listarPorReceta(id);
        return ResponseEntity.ok(multimedia);
    }

    /**
     * GET /api/recetas/{id}/multimedia?tipo=FOTO|VIDEO
     * Obtener multimedia filtrada por tipo
     */
    @GetMapping("/recetas/{id}/multimedia/tipo/{tipo}")
    public ResponseEntity<List<Multimedia>> listarPorTipo(
            @PathVariable Long id,
            @PathVariable String tipo) {
        List<Multimedia> multimedia = multimediaService.listarPorRecetaYTipo(id, tipo.toUpperCase());
        return ResponseEntity.ok(multimedia);
    }

    /**
     * POST /api/recetas/{id}/multimedia
     * Agregar foto o video a una receta
     */
    @PostMapping("/recetas/{id}/multimedia")
    public ResponseEntity<?> agregarMultimedia(
            @PathVariable Long id,
            @RequestBody Multimedia multimedia,
            Authentication authentication) {
        try {
            multimedia.setRecetaId(id);

            // Validar tipo
            if (!multimedia.getTipo().equals("FOTO") && !multimedia.getTipo().equals("VIDEO")) {
                return ResponseEntity
                        .badRequest()
                        .body("Tipo inválido. Debe ser 'FOTO' o 'VIDEO'");
            }

            Multimedia saved = multimediaService.guardar(multimedia);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al guardar multimedia: " + e.getMessage());
        }
    }

    /**
     * DELETE /api/multimedia/{id}
     * Eliminar un archivo multimedia
     */
    @DeleteMapping("/multimedia/{id}")
    public ResponseEntity<?> eliminarMultimedia(@PathVariable Long id, Authentication authentication) {
        try {
            if (!multimediaService.obtenerPorId(id).isPresent()) {
                return ResponseEntity.notFound().build();
            }

            multimediaService.eliminar(id);
            return ResponseEntity.ok("Multimedia eliminada correctamente");

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al eliminar multimedia: " + e.getMessage());
        }
    }
}
