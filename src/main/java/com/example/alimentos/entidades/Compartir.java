package com.example.alimentos.entidades;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "compartir")
public class Compartir {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCompartir;

    @Column(name = "receta_id", nullable = false)
    private Long recetaId;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(nullable = false, length = 50)
    private String plataforma; // "WEB", "FACEBOOK", "TWITTER", "WHATSAPP", etc.

    @Column(name = "fecha_compartido", insertable = false, updatable = false)
    private LocalDateTime fechaCompartido;
}
