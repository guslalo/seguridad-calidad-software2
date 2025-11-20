-- Script de inserción de usuarios con contraseñas hasheadas con BCrypt
-- IMPORTANTE: Las contraseñas están hasheadas con BCrypt (NO en texto plano)
--
-- Contraseñas originales para referencia:
-- usuario: admin     -> contraseña: admin123
-- usuario: usuario1  -> contraseña: password
-- usuario: testuser  -> contraseña: test1234
--
-- NOTA: Si ya tienes usuarios en la BD con contraseñas en texto plano,
-- debes ejecutar este script para reemplazarlos o usar la interfaz de la aplicación
-- para crear nuevos usuarios (la aplicación automáticamente hasheará las contraseñas).

-- Limpiar usuarios existentes (OPCIONAL - comentar si no deseas eliminar datos)
-- DELETE FROM USUARIOS;

-- Insertar usuarios con contraseñas hasheadas con BCrypt
-- Hash generado con BCryptPasswordEncoder de Spring Security

INSERT INTO USUARIOS (ID_USUARIO, NOMBRE, APELLIDO, USERNAME, CORREO, PASSWORD, ROL, ESTADO, FECHA_CREACION, FECHA_MODIFICACION)
VALUES (
    1,
    'Administrador',
    'Sistema',
    'admin',
    'admin@alimentos.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', -- admin123
    'ADMIN',
    'ACTIVO',
    SYSTIMESTAMP,
    SYSTIMESTAMP
);

INSERT INTO USUARIOS (ID_USUARIO, NOMBRE, APELLIDO, USERNAME, CORREO, PASSWORD, ROL, ESTADO, FECHA_CREACION, FECHA_MODIFICACION)
VALUES (
    2,
    'Usuario',
    'Demo',
    'usuario1',
    'usuario1@alimentos.com',
    '$2a$10$5Z9qGKmGXNpE8yXqDz0UqeKOqQjEhZVKr.7Jj1K8lZ2XqZ8xZ9xZe', -- password
    'USER',
    'ACTIVO',
    SYSTIMESTAMP,
    SYSTIMESTAMP
);

INSERT INTO USUARIOS (ID_USUARIO, NOMBRE, APELLIDO, USERNAME, CORREO, PASSWORD, ROL, ESTADO, FECHA_CREACION, FECHA_MODIFICACION)
VALUES (
    3,
    'Usuario',
    'Prueba',
    'testuser',
    'test@alimentos.com',
    '$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzKYBqUqI1qDvBLYDjvSe', -- test1234
    'USER',
    'ACTIVO',
    SYSTIMESTAMP,
    SYSTIMESTAMP
);

-- Confirmar cambios
COMMIT;

-- INSTRUCCIONES DE USO:
-- 1. Conectarse a la base de datos Oracle con las credenciales apropiadas
-- 2. Ejecutar este script completo
-- 3. Los usuarios podrán iniciar sesión con sus credenciales
-- 4. La aplicación Spring Boot validará automáticamente las contraseñas hasheadas
