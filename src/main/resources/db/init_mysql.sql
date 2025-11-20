-- ============================================
-- Script de inicialización MySQL
-- Base de datos: alimentos_db
-- ============================================

-- Crear base de datos
CREATE DATABASE IF NOT EXISTS alimentos_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE alimentos_db;

-- ============================================
-- Tabla: USUARIOS
-- ============================================
CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100),
    apellido VARCHAR(100),
    username VARCHAR(50) NOT NULL UNIQUE,
    correo VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    rol VARCHAR(20) DEFAULT 'USER',
    estado VARCHAR(20) DEFAULT 'ACTIVO',
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_correo (correo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Tabla: RECETAS
-- ============================================
CREATE TABLE IF NOT EXISTS recetas (
    id_receta BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(200) NOT NULL,
    pais_origen VARCHAR(100),
    dificultad VARCHAR(50),
    ingredientes VARCHAR(1000),
    instrucciones TEXT,
    imagen_url VARCHAR(500),
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_titulo (titulo),
    INDEX idx_pais_origen (pais_origen)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Tabla: MULTIMEDIA (fotos y videos de recetas)
-- ============================================
CREATE TABLE IF NOT EXISTS multimedia (
    id_multimedia BIGINT AUTO_INCREMENT PRIMARY KEY,
    receta_id BIGINT NOT NULL,
    tipo VARCHAR(20) NOT NULL, -- 'FOTO' o 'VIDEO'
    url VARCHAR(500) NOT NULL,
    nombre_archivo VARCHAR(255),
    descripcion VARCHAR(500),
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (receta_id) REFERENCES recetas(id_receta) ON DELETE CASCADE,
    INDEX idx_receta_id (receta_id),
    INDEX idx_tipo (tipo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Tabla: COMENTARIOS
-- ============================================
CREATE TABLE IF NOT EXISTS comentarios (
    id_comentario BIGINT AUTO_INCREMENT PRIMARY KEY,
    receta_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    contenido TEXT NOT NULL,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (receta_id) REFERENCES recetas(id_receta) ON DELETE CASCADE,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id_usuario) ON DELETE CASCADE,
    INDEX idx_receta_id (receta_id),
    INDEX idx_usuario_id (usuario_id),
    INDEX idx_fecha (fecha_creacion)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Tabla: VALORACIONES (ratings)
-- ============================================
CREATE TABLE IF NOT EXISTS valoraciones (
    id_valoracion BIGINT AUTO_INCREMENT PRIMARY KEY,
    receta_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    puntuacion INT NOT NULL CHECK (puntuacion >= 1 AND puntuacion <= 5),
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (receta_id) REFERENCES recetas(id_receta) ON DELETE CASCADE,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id_usuario) ON DELETE CASCADE,
    UNIQUE KEY uk_usuario_receta (usuario_id, receta_id), -- Un usuario solo puede valorar una receta una vez
    INDEX idx_receta_id (receta_id),
    INDEX idx_usuario_id (usuario_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- Tabla: COMPARTIR (tracking de compartidos)
-- ============================================
CREATE TABLE IF NOT EXISTS compartir (
    id_compartir BIGINT AUTO_INCREMENT PRIMARY KEY,
    receta_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    plataforma VARCHAR(50) NOT NULL, -- 'WEB', 'FACEBOOK', 'TWITTER', 'WHATSAPP', etc.
    fecha_compartido TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (receta_id) REFERENCES recetas(id_receta) ON DELETE CASCADE,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id_usuario) ON DELETE CASCADE,
    INDEX idx_receta_id (receta_id),
    INDEX idx_usuario_id (usuario_id),
    INDEX idx_plataforma (plataforma)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- DATOS INICIALES - USUARIOS (con BCrypt)
-- ============================================
-- Contraseñas:
-- admin / admin123
-- user1 / password
-- user2 / test1234

INSERT INTO usuarios (nombre, apellido, username, correo, password, rol, estado) VALUES
('Administrador', 'Sistema', 'admin', 'admin@alimentos.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN', 'ACTIVO'),
('Juan', 'Pérez', 'user1', 'juan@example.com', '$2a$10$5Z9qGKmGXNpE8yXqDz0UqeKOqQjEhZVKr.7Jj1K8lZ2XqZ8xZ9xZe', 'USER', 'ACTIVO'),
('María', 'González', 'user2', 'maria@example.com', '$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzKYBqUqI1qDvBLYDjvSe', 'USER', 'ACTIVO');

-- ============================================
-- DATOS INICIALES - RECETAS
-- ============================================
INSERT INTO recetas (titulo, pais_origen, dificultad, ingredientes, instrucciones, imagen_url) VALUES
('Empanadas Chilenas', 'Chile', 'Media',
'Masa: 500g harina, 100g manteca, 1 taza agua tibia, sal. Relleno: 500g carne molida, 2 cebollas, comino, ají de color, aceitunas, huevo duro',
'1. Preparar la masa mezclando harina, manteca y sal. 2. Agregar agua tibia hasta formar masa. 3. Para el relleno: freír cebolla, agregar carne y condimentos. 4. Armar empanadas y hornear a 180°C por 25 minutos.',
'https://images.unsplash.com/photo-1599974792438-95a79216f992'),

('Tacos al Pastor', 'México', 'Media',
'1kg carne de cerdo, 3 chiles guajillo, 2 chiles ancho, piña, cebolla, cilantro, tortillas de maíz, achiote',
'1. Marinar la carne con chiles procesados y achiote. 2. Asar la carne en trompo o sartén. 3. Cortar en trozos pequeños. 4. Servir en tortillas con piña, cebolla y cilantro.',
'https://images.unsplash.com/photo-1565299585323-38d6b0865b47'),

('Pasta Carbonara', 'Italia', 'Fácil',
'400g spaghetti, 200g panceta, 4 huevos, 100g queso parmesano, pimienta negra, sal',
'1. Cocinar la pasta al dente. 2. Freír la panceta hasta que esté crujiente. 3. Batir huevos con queso rallado. 4. Mezclar pasta caliente con panceta y agregar huevos fuera del fuego. 5. Servir con pimienta negra.',
'https://images.unsplash.com/photo-1612874742237-6526221588e3'),

('Sushi Californiano', 'Japón', 'Difícil',
'Arroz para sushi, alga nori, aguacate, pepino, surimi, sésamo, vinagre de arroz, azúcar, sal',
'1. Preparar arroz de sushi con vinagre. 2. Extender alga nori sobre esterilla. 3. Colocar arroz, dar vuelta. 4. Agregar relleno y enrollar. 5. Cortar en porciones y decorar con sésamo.',
'https://images.unsplash.com/photo-1579584425555-c3ce17fd4351'),

('Paella Valenciana', 'España', 'Difícil',
'500g arroz bomba, pollo, conejo, garrofón, judías verdes, tomate, azafrán, aceite de oliva, pimentón',
'1. Sofreír carnes en paellera. 2. Agregar verduras y tomate. 3. Añadir arroz y pimentón. 4. Incorporar caldo con azafrán. 5. Cocinar sin remover hasta que el arroz esté en su punto.',
'https://images.unsplash.com/photo-1534080564583-6be75777b70a');

-- ============================================
-- DATOS INICIALES - MULTIMEDIA DE EJEMPLO
-- ============================================
INSERT INTO multimedia (receta_id, tipo, url, nombre_archivo, descripcion) VALUES
(1, 'FOTO', 'https://example.com/empanada1.jpg', 'empanada_masa.jpg', 'Preparación de la masa'),
(1, 'FOTO', 'https://example.com/empanada2.jpg', 'empanada_relleno.jpg', 'Relleno tradicional'),
(2, 'VIDEO', 'https://example.com/tacos_video.mp4', 'tacos_tutorial.mp4', 'Tutorial paso a paso');

-- ============================================
-- DATOS INICIALES - COMENTARIOS DE EJEMPLO
-- ============================================
INSERT INTO comentarios (receta_id, usuario_id, contenido) VALUES
(1, 2, '¡Excelente receta! Las empanadas quedaron deliciosas.'),
(1, 3, 'Muy buena explicación, fácil de seguir.'),
(2, 1, 'Los tacos al pastor son mi platillo favorito.');

-- ============================================
-- DATOS INICIALES - VALORACIONES DE EJEMPLO
-- ============================================
INSERT INTO valoraciones (receta_id, usuario_id, puntuacion) VALUES
(1, 2, 5),
(1, 3, 4),
(2, 1, 5),
(3, 2, 5),
(4, 3, 4);

-- ============================================
-- VISTA: Promedio de valoraciones por receta
-- ============================================
CREATE OR REPLACE VIEW vista_valoraciones_recetas AS
SELECT
    r.id_receta,
    r.titulo,
    COALESCE(AVG(v.puntuacion), 0) AS valoracion_promedio,
    COUNT(v.id_valoracion) AS total_valoraciones
FROM recetas r
LEFT JOIN valoraciones v ON r.id_receta = v.receta_id
GROUP BY r.id_receta, r.titulo;

-- ============================================
-- FIN DEL SCRIPT
-- ============================================
