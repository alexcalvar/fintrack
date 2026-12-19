# FinTrack

API REST para gestionar gastos e ingresos personales. En el futuro, un modelo de IA con visión extraerá las transacciones de imágenes de extractos bancarios.

## Stack
Java 21 · Spring Boot 4.1 · Spring Data JPA · MySQL 8 · Flyway · SpringDoc OpenAPI · Maven

## Arranque
1. Crea la base de datos y el usuario en MySQL:
   ```sql
   CREATE DATABASE fintrack;
   CREATE USER 'fintrack_user'@'%' IDENTIFIED BY 'fintrack_pass';
   GRANT ALL ON fintrack.* TO 'fintrack_user'@'%';
   ```
2. Arranca la aplicación (Flyway crea el esquema y las categorías al iniciar):
   ```
   mvnw spring-boot:run
   ```
3. Swagger UI: http://localhost:8080/swagger-ui/index.html

## Endpoints
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/transactions` | Listado paginado. Filtros opcionales: `type`, `category`, `month` (yyyy-MM), `startDate`, `endDate`, `page`, `size` |
| GET | `/transactions/{id}` | Detalle de una transacción |

## Tests
```
mvnw test
```
Los tests usan H2 en modo MySQL con las migraciones de Flyway, así que no necesitan MySQL.

## Estructura
Arquitectura hexagonal: `api` (controladores y DTOs) → `domain` (modelo, puertos de entrada y salida) ← `application` (casos de uso) y `infrastructure` (adaptadores JPA).

## Ramas
`develop` es la rama de integración. Cada tarea va en una rama `feature/*` y se integra con una PR.
