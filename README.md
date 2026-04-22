# ForoHub API 🗨️

API REST de foro desarrollada como proyecto final del programa **Oracle Next Education (ONE)** de Alura Latam + Oracle.

## Stack

- Java 17 · Spring Boot 3.2 · Spring Security 6
- JWT (Auth0 java-jwt) · Spring Data JPA · Hibernate
- PostgreSQL · Flyway (migraciones versionadas)
- SpringDoc OpenAPI (Swagger UI)
- Docker + docker-compose
- JUnit 5 + Mockito (pruebas unitarias)

## Levantar en 1 comando

```bash
docker-compose up --build
```

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html

## Endpoints principales

| Método | Endpoint | Auth | Descripción |
|--------|----------|------|-------------|
| POST | `/api/auth/register` | No | Registro de usuario |
| POST | `/api/auth/login` | No | Login → retorna JWT |
| GET | `/api/topicos` | No | Listar tópicos (paginado) |
| GET | `/api/topicos/{id}` | No | Ver tópico |
| POST | `/api/topicos` | ✅ | Crear tópico |
| PUT | `/api/topicos/{id}` | ✅ | Actualizar (solo autor) |
| DELETE | `/api/topicos/{id}` | ✅ | Eliminar (solo autor/admin) |
| GET | `/api/topicos/{id}/respuestas` | ✅ | Listar respuestas |
| POST | `/api/topicos/{id}/respuestas` | ✅ | Responder tópico |
| PATCH | `/api/topicos/{id}/respuestas/{rId}/solucion` | ✅ | Marcar solución |

## Autenticación

1. Registrarse o hacer login en `/api/auth/login`
2. Copiar el `token` de la respuesta
3. En Swagger: click en **Authorize** → pegar el token

## Filtros disponibles en GET /api/topicos

```
GET /api/topicos?curso=Java con Spring&estado=ABIERTO&page=0&size=10
```

## Decisiones técnicas

- **Soft delete en tópicos**: se marca `activo=false` en lugar de borrar, para preservar el historial del foro.
- **Stateless JWT**: sin sesiones en servidor — escala horizontalmente sin estado compartido.
- **ProblemDetail (RFC 7807)**: respuestas de error estandarizadas con `type`, `title`, `detail` y `timestamp`.
- **Constructor injection**: preferido sobre `@Autowired` en campos para facilitar pruebas unitarias.
- **Flyway**: migraciones versionadas en lugar de `ddl-auto=update` — control total del esquema en producción.

## Ejecutar tests

```bash
mvn test
```
