# 🧪 GUÍA DE PRUEBAS DE LA API - Alimentos

Esta guía contiene todos los endpoints disponibles y ejemplos de cómo probarlos.

## 📋 Pre-requisitos

1. MySQL instalado y corriendo en `localhost:3306`
2. Base de datos `alimentos_db` creada y con datos iniciales
3. Aplicación Spring Boot corriendo en `localhost:8080`

## 🔐 1. AUTENTICACIÓN (Público)

### Login - Obtener Token JWT

```bash
curl -X POST http://localhost:8080/api/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

**Respuesta esperada:**
```json
{
  "token": "Bearer eyJhbGciOiJIUzUxMiJ9...",
  "username": "admin",
  "rol": "ADMIN",
  "message": "Login exitoso"
}
```

### Otros usuarios de prueba:
- **Usuario 1:** `user1` / `password`
- **Usuario 2:** `user2` / `test1234`

### Validar Token

```bash
curl -X GET http://localhost:8080/api/validate-token \
  -H "Authorization: Bearer TU_TOKEN_AQUI"
```

---

## 📝 2. COMENTARIOS (Privado)

**IMPORTANTE:** Reemplaza `YOUR_JWT_TOKEN` con el token obtenido en el login.

### Listar comentarios de una receta

```bash
curl -X GET http://localhost:8080/api/recetas/1/comentarios \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Crear comentario

```bash
curl -X POST http://localhost:8080/api/recetas/1/comentarios \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "contenido": "¡Excelente receta! La probé y quedó deliciosa."
  }'
```

### Obtener un comentario específico

```bash
curl -X GET http://localhost:8080/api/comentarios/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Actualizar comentario (solo el dueño)

```bash
curl -X PUT http://localhost:8080/api/comentarios/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "contenido": "Actualicé mi comentario: La receta es increíble!"
  }'
```

### Eliminar comentario (solo el dueño o admin)

```bash
curl -X DELETE http://localhost:8080/api/comentarios/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## ⭐ 3. VALORACIONES (Privado)

### Valorar una receta (1-5 estrellas)

```bash
curl -X POST http://localhost:8080/api/recetas/1/valorar \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "puntuacion": 5
  }'
```

### Obtener promedio de valoraciones

```bash
curl -X GET http://localhost:8080/api/recetas/1/valoracion-promedio \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Respuesta esperada:**
```json
{
  "promedio": 4.5,
  "total": 12
}
```

### Obtener mi valoración de una receta

```bash
curl -X GET http://localhost:8080/api/recetas/1/mi-valoracion \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Eliminar una valoración

```bash
curl -X DELETE http://localhost:8080/api/valoraciones/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## 📸 4. MULTIMEDIA (Privado)

### Listar multimedia de una receta

```bash
curl -X GET http://localhost:8080/api/recetas/1/multimedia \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Agregar foto a una receta

```bash
curl -X POST http://localhost:8080/api/recetas/1/multimedia \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "tipo": "FOTO",
    "url": "https://example.com/mi-foto.jpg",
    "nombreArchivo": "empanada_final.jpg",
    "descripcion": "Foto del resultado final"
  }'
```

### Agregar video a una receta

```bash
curl -X POST http://localhost:8080/api/recetas/1/multimedia \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "tipo": "VIDEO",
    "url": "https://youtube.com/watch?v=abc123",
    "nombreArchivo": "tutorial_empanadas.mp4",
    "descripcion": "Video tutorial paso a paso"
  }'
```

### Listar solo fotos de una receta

```bash
curl -X GET http://localhost:8080/api/recetas/1/multimedia/tipo/FOTO \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Eliminar multimedia

```bash
curl -X DELETE http://localhost:8080/api/multimedia/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## 🔗 5. COMPARTIR RECETAS (Privado)

### Compartir una receta en una plataforma

```bash
curl -X POST http://localhost:8080/api/recetas/1/compartir \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "plataforma": "FACEBOOK"
  }'
```

**Plataformas disponibles:** WEB, FACEBOOK, TWITTER, WHATSAPP, INSTAGRAM

### Obtener estadísticas de compartidos

```bash
curl -X GET http://localhost:8080/api/recetas/1/compartir/estadisticas \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Respuesta esperada:**
```json
{
  "total": 45,
  "web": 10,
  "facebook": 20,
  "twitter": 10,
  "whatsapp": 5
}
```

### Listar todos los compartidos de una receta

```bash
curl -X GET http://localhost:8080/api/recetas/1/compartir \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## 🍽️ 6. RECETAS (Público para ver, Privado para modificar)

### Ver todas las recetas (Público)

```bash
curl -X GET http://localhost:8080/recetas
```

### Ver detalle de una receta (Público)

```bash
curl -X GET http://localhost:8080/recetas/1
```

---

## 🧪 ESCENARIOS DE PRUEBA COMPLETOS

### Escenario 1: Usuario comenta y valora una receta

```bash
# 1. Login
TOKEN=$(curl -s -X POST http://localhost:8080/api/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user1","password":"password"}' \
  | jq -r '.token')

# 2. Ver receta
curl -X GET http://localhost:8080/recetas/1

# 3. Comentar
curl -X POST http://localhost:8080/api/recetas/1/comentarios \
  -H "Authorization: $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"contenido": "Me encantó esta receta!"}'

# 4. Valorar con 5 estrellas
curl -X POST http://localhost:8080/api/recetas/1/valorar \
  -H "Authorization: $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"puntuacion": 5}'

# 5. Compartir en Facebook
curl -X POST http://localhost:8080/api/recetas/1/compartir \
  -H "Authorization: $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"plataforma": "FACEBOOK"}'
```

### Escenario 2: Agregar multimedia a una receta

```bash
# 1. Login como usuario
TOKEN=$(curl -s -X POST http://localhost:8080/api/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user1","password":"password"}' \
  | jq -r '.token')

# 2. Agregar 3 fotos
curl -X POST http://localhost:8080/api/recetas/1/multimedia \
  -H "Authorization: $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"tipo":"FOTO","url":"https://example.com/foto1.jpg","descripcion":"Ingredientes"}'

curl -X POST http://localhost:8080/api/recetas/1/multimedia \
  -H "Authorization: $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"tipo":"FOTO","url":"https://example.com/foto2.jpg","descripcion":"Proceso"}'

curl -X POST http://localhost:8080/api/recetas/1/multimedia \
  -H "Authorization: $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"tipo":"FOTO","url":"https://example.com/foto3.jpg","descripcion":"Resultado"}'

# 3. Agregar video
curl -X POST http://localhost:8080/api/recetas/1/multimedia \
  -H "Authorization: $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"tipo":"VIDEO","url":"https://youtube.com/watch?v=xyz","descripcion":"Tutorial completo"}'

# 4. Ver toda la multimedia
curl -X GET http://localhost:8080/api/recetas/1/multimedia \
  -H "Authorization: $TOKEN"
```

---

## ❌ PRUEBAS DE SEGURIDAD

### 1. Intentar acceder sin token (debe fallar)

```bash
curl -X POST http://localhost:8080/api/recetas/1/comentarios \
  -H "Content-Type: application/json" \
  -d '{"contenido": "Comentario sin autenticar"}'
```

**Respuesta esperada:** 403 Forbidden

### 2. Token inválido (debe fallar)

```bash
curl -X POST http://localhost:8080/api/recetas/1/valorar \
  -H "Authorization: Bearer TOKEN_INVALIDO_123" \
  -H "Content-Type: application/json" \
  -d '{"puntuacion": 5}'
```

**Respuesta esperada:** 403 Forbidden

### 3. Intentar editar comentario de otro usuario (debe fallar)

```bash
# Usuario 1 crea comentario
TOKEN1=$(curl -s -X POST http://localhost:8080/api/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user1","password":"password"}' | jq -r '.token')

COMMENT_ID=$(curl -s -X POST http://localhost:8080/api/recetas/1/comentarios \
  -H "Authorization: $TOKEN1" \
  -H "Content-Type: application/json" \
  -d '{"contenido": "Mi comentario"}' | jq -r '.idComentario')

# Usuario 2 intenta editar
TOKEN2=$(curl -s -X POST http://localhost:8080/api/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user2","password":"test1234"}' | jq -r '.token')

curl -X PUT http://localhost:8080/api/comentarios/$COMMENT_ID \
  -H "Authorization: $TOKEN2" \
  -H "Content-Type: application/json" \
  -d '{"contenido": "Intento editar"}'
```

**Respuesta esperada:** 403 Forbidden - "No tienes permiso para editar este comentario"

---

## ✅ CHECKLIST DE VALIDACIÓN

- [ ] Login funciona y retorna token JWT válido
- [ ] Token permite acceso a endpoints privados
- [ ] Endpoints públicos (ver recetas) funcionan sin token
- [ ] Crear comentarios requiere autenticación
- [ ] Solo el dueño puede editar/eliminar sus comentarios
- [ ] Valoraciones se registran correctamente (1-5)
- [ ] No se puede valorar dos veces la misma receta (se actualiza)
- [ ] Multimedia se puede agregar con tipo FOTO o VIDEO
- [ ] Compartir recetas registra la plataforma correctamente
- [ ] Estadísticas de compartidos se calculan bien
- [ ] Tokens inválidos/expirados son rechazados
- [ ] Promedio de valoraciones se calcula correctamente

---

## 🐛 TROUBLESHOOTING

### Error: Connection refused
- Verificar que la aplicación esté corriendo: `./mvnw spring-boot:run`
- Verificar puerto: `netstat -ano | findstr :8080`

### Error: Access denied for user 'root'@'localhost'
- Verificar credenciales de MySQL en `application.properties`
- Crear la base de datos: `mysql -u root -p < src/main/resources/db/init_mysql.sql`

### Error: Token JWT inválido
- El token expira en 10 días
- Verificar que el header Authorization tenga formato: `Bearer TOKEN`
- Hacer login nuevamente para obtener un token fresco

### Error: Table doesn't exist
- Ejecutar el script de inicialización SQL
- Verificar que `spring.jpa.hibernate.ddl-auto=update` esté en application.properties

---

**Proyecto:** Alimentos - Sistema de Gestión de Recetas
**Universidad:** DuocUC
**Curso:** Seguridad y Calidad de Software
