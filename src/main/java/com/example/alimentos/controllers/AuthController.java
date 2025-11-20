package com.example.alimentos.controllers;

import com.example.alimentos.dto.LoginRequest;
import com.example.alimentos.dto.LoginResponse;
import com.example.alimentos.entidades.Usuario;
import com.example.alimentos.repositorio.UsuarioRepository;
import com.example.alimentos.security.JWTUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JWTUtil jwtUtil;

    /**
     * Endpoint público de autenticación
     * POST /api/login
     * @param loginRequest Credenciales del usuario
     * @return Token JWT si las credenciales son correctas
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            // Buscar usuario por username
            Usuario usuario = usuarioRepository.findByUsername(loginRequest.getUsername());

            if (usuario == null) {
                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(new LoginResponse(null, null, null, "Usuario no encontrado"));
            }

            // Validar contraseña
            if (!passwordEncoder.matches(loginRequest.getPassword(), usuario.getPassword())) {
                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(new LoginResponse(null, null, null, "Contraseña incorrecta"));
            }

            // Verificar si el usuario está activo
            if (!"ACTIVO".equals(usuario.getEstado())) {
                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(new LoginResponse(null, null, null, "Usuario inactivo"));
            }

            // Generar token JWT
            String token = jwtUtil.generateToken(usuario.getUsername(), usuario.getRol());

            // Retornar respuesta exitosa
            return ResponseEntity.ok(new LoginResponse(
                    token,
                    usuario.getUsername(),
                    usuario.getRol(),
                    "Login exitoso"
            ));

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new LoginResponse(null, null, null, "Error en el servidor: " + e.getMessage()));
        }
    }

    /**
     * Endpoint para validar si un token es válido
     * GET /api/validate-token
     * @param authorization Header Authorization con el token
     * @return true si el token es válido
     */
    @GetMapping("/validate-token")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String authorization) {
        try {
            boolean isValid = jwtUtil.isTokenValid(authorization);
            if (isValid) {
                String username = jwtUtil.getUsernameFromToken(authorization);
                return ResponseEntity.ok(new LoginResponse(
                        authorization,
                        username,
                        null,
                        "Token válido"
                ));
            } else {
                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body("Token inválido o expirado");
            }
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Token inválido: " + e.getMessage());
        }
    }
}
