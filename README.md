# 🍽️ Alimentos - Sistema de Gestión de Recetas

Sistema web de gestión de recetas con funcionalidades de comentarios, valoraciones, multimedia y compartir en redes sociales.

## 📋 Características

### Funcionalidades Implementadas

- ✅ **Autenticación JWT**: Login con token JWT para API stateless
- ✅ **Gestión de Recetas**: CRUD completo de recetas
- ✅ **Comentarios**: Comentar y valorar recetas (privado)
- ✅ **Valoraciones**: Sistema de puntuación 1-5 estrellas (privado)
- ✅ **Multimedia**: Agregar fotos y videos a recetas (privado)
- ✅ **Compartir**: Compartir recetas en redes sociales (privado)
- ✅ **Seguridad**: BCrypt para contraseñas, JWT para autenticación
- ✅ **CORS**: Configurado para desarrollo

### Arquitectura

- **Backend**: Spring Boot 3.5.7 + Spring Security + JWT
- **Base de Datos**: MySQL 8.0
- **Autenticación**: Stateless con JWT (Bearer Token)
- **Frontend**: Thymeleaf (vistas públicas)

## 🚀 Instalación y Configuración

### Pre-requisitos

- Java 17 o superior
- MySQL 8.0 o superior
- Maven 3.6+

### 1. Configurar Base de Datos

```bash
# Iniciar MySQL
mysql -u root -p

# Ejecutar script de inicialización
mysql -u root -p < src/main/resources/db/init_mysql.sql
```

El script crea:
- Base de datos `alimentos_db`
- Tablas: usuarios, recetas, multimedia, comentarios, valoraciones, compartir
- 3 usuarios de prueba (con contraseñas BCrypt):
  - **admin** / admin123 (ROL: ADMIN)
  - **user1** / password (ROL: USER)
  - **user2** / test1234 (ROL: USER)
- 5 recetas de ejemplo

### 2. Configurar Aplicación

Editar `src/main/resources/application.properties`:

```properties
# Ajustar credenciales de MySQL si es necesario
spring.datasource.username=root
spring.datasource.password=root
```

### 3. Compilar y Ejecutar

```bash
# Compilar
./mvnw clean package

# Ejecutar
./mvnw spring-boot:run
```

La aplicación estará disponible en: **http://localhost:8080**

## 📡 API Endpoints

### Endpoints Públicos (sin autenticación)

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/` | Home page |
| GET | `/home` | Home page |
| GET | `/recetas` | Listar recetas |
| GET | `/recetas/{id}` | Ver detalle de receta |
| GET | `/buscar` | Página de búsqueda |
| POST | `/api/login` | Autenticación (obtener JWT) |

### Endpoints Privados (requieren JWT)

**Multimedia:**
| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/recetas/{id}/multimedia` | Listar multimedia de receta |
| POST | `/api/recetas/{id}/multimedia` | Agregar foto/video |
| DELETE | `/api/multimedia/{id}` | Eliminar multimedia |

**Comentarios:**
| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/api/recetas/{id}/comentarios` | Listar comentarios |
| POST | `/api/recetas/{id}/comentarios` | Crear comentario |
| PUT | `/api/comentarios/{id}` | Actualizar comentario |
| DELETE | `/api/comentarios/{id}` | Eliminar comentario |

**Valoraciones:**
| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/recetas/{id}/valorar` | Valorar receta (1-5) |
| GET | `/api/recetas/{id}/valoracion-promedio` | Obtener promedio |
| GET | `/api/recetas/{id}/mi-valoracion` | Mi valoración |
| DELETE | `/api/valoraciones/{id}` | Eliminar valoración |

**Compartir:**
| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/recetas/{id}/compartir` | Compartir en plataforma |
| GET | `/api/recetas/{id}/compartir/estadisticas` | Estadísticas |
| GET | `/api/recetas/{id}/compartir` | Listar compartidos |

## 🔐 Autenticación

### 1. Obtener Token JWT

```bash
curl -X POST http://localhost:8080/api/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

**Respuesta:**
```json
{
  "token": "Bearer eyJhbGciOiJIUzUxMiJ9...",
  "username": "admin",
  "rol": "ADMIN",
  "message": "Login exitoso"
}
```

### 2. Usar Token en Peticiones

```bash
curl -X POST http://localhost:8080/api/recetas/1/comentarios \
  -H "Authorization: Bearer TU_TOKEN_AQUI" \
  -H "Content-Type: application/json" \
  -d '{"contenido": "Excelente receta!"}'
```

## 🧪 Pruebas

Ver archivo **[TEST_API.md](./TEST_API.md)** para:
- Ejemplos completos de uso de todos los endpoints
- Escenarios de prueba
- Pruebas de seguridad
- Checklist de validación

## 🛠️ Tecnologías Utilizadas

- **Spring Boot 3.5.7**: Framework principal
- **Spring Security**: Autenticación y autorización
- **Spring Data JPA**: Persistencia de datos
- **JWT (jjwt 0.11.5)**: Tokens de autenticación
- **MySQL**: Base de datos relacional
- **BCrypt**: Hashing de contraseñas
- **Lombok**: Reducción de boilerplate
- **Thymeleaf**: Motor de templates

## 📦 Estructura del Proyecto

```
src/main/java/com/example/alimentos/
├── controllers/
│   ├── AuthController.java           # Login y validación JWT
│   ├── ComentarioController.java     # CRUD comentarios
│   ├── CompartirController.java      # Compartir recetas
│   ├── MultimediaController.java     # Fotos y videos
│   ├── ValoracionController.java     # Ratings
│   ├── ControllerHome.java           # Vistas públicas
│   └── RecetaController.java         # Gestión recetas
├── entidades/
│   ├── Usuario.java
│   ├── Receta.java
│   ├── Comentario.java
│   ├── Valoracion.java
│   ├── Multimedia.java
│   └── Compartir.java
├── repositorio/
│   └── *Repository.java              # Interfaces JPA
├── servicio/
│   └── *Service.java                 # Lógica de negocio
├── security/
│   ├── JWTUtil.java                  # Generación/validación JWT
│   └── JWTAuthorizationFilter.java   # Filtro de autenticación
├── dto/
│   ├── LoginRequest.java
│   └── LoginResponse.java
└── WebSecurityConfig.java            # Configuración seguridad

src/main/resources/
├── application.properties            # Configuración app
├── db/
│   ├── init_mysql.sql               # Script de inicialización
│   └── usuarios_bcrypt.sql          # Usuarios con BCrypt
├── templates/                        # Vistas Thymeleaf
└── static/                          # CSS, JS, imágenes
```

## 🔒 Seguridad

### Implementado

✅ **Contraseñas hasheadas con BCrypt**
✅ **Autenticación JWT stateless**
✅ **Protección de endpoints privados**
✅ **CORS configurado**
✅ **Content Security Policy (CSP)**
✅ **SameSite cookies**
✅ **Validación de propiedad de recursos** (comentarios, valoraciones)

### Recomendaciones para Producción

⚠️ Mover SECRET_KEY de JWT a variable de entorno
⚠️ Usar HTTPS en producción
⚠️ Configurar CORS restrictivo
⚠️ Implementar rate limiting
⚠️ Agregar logs de seguridad
⚠️ Usar base de datos con credenciales seguras

## 📝 Notas Importantes

1. **Tokens JWT**: Expiran en 10 días. Hacer login nuevamente si expira.
2. **Un usuario - Una valoración**: Solo se permite valorar una receta una vez por usuario.
3. **Edición de comentarios**: Solo el dueño del comentario puede editarlo.
4. **Multimedia**: Actualmente solo guarda URLs, no sube archivos al servidor.
5. **Compartir**: Registra el evento pero no integra APIs reales de redes sociales.

## 👥 Usuarios de Prueba

| Username | Password | Rol | Descripción |
|----------|----------|-----|-------------|
| admin | admin123 | ADMIN | Administrador del sistema |
| user1 | password | USER | Usuario regular |
| user2 | test1234 | USER | Usuario regular |

## 🐛 Resolución de Problemas

### Puerto 8080 ocupado
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/Mac
lsof -i :8080
kill -9 <PID>
```

### Error de conexión MySQL
```bash
# Verificar que MySQL esté corriendo
mysql -u root -p -e "SELECT 1"

# Verificar que la BD existe
mysql -u root -p -e "SHOW DATABASES LIKE 'alimentos_db'"
```

### Recompilar después de cambios
```bash
./mvnw clean install
./mvnw spring-boot:run
```

## 📚 Documentación Adicional

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Security JWT Guide](https://spring.io/guides/topicals/spring-security-architecture)
- [MySQL Documentation](https://dev.mysql.com/doc/)

## 👨‍💻 Autores

**Proyecto Académico - DuocUC**
- Asignatura: Seguridad y Calidad de Software
- Año: 2025

## 📄 Licencia

Este proyecto es de uso académico y educativo.
