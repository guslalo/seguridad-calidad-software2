package com.example.alimentos.entidades;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "multimedia")
public class Multimedia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idMultimedia;

    @Column(name = "receta_id", nullable = false)
    private Long recetaId;

    @Column(nullable = false, length = 20)
    private String tipo; // "FOTO" o "VIDEO"

    @Column(nullable = false, length = 500)
    private String url;

    @Column(length = 255)
    private String nombreArchivo;

    @Column(length = 500)
    private String descripcion;

    @Column(name = "fecha_creacion", insertable = false, updatable = false)
    private LocalDateTime fechaCreacion;
}
