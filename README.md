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
3. Swagger UI: http://localhost:8080/fintrack/swagger-ui/index.html

## Endpoints
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/fintrack/api/v1/transactions` | Listado paginado. Filtros opcionales: `type`, `category`, `month` (yyyy-MM), `startDate`, `endDate`, `page`, `size` |
| GET | `/fintrack/api/v1/transactions/{id}` | Detalle de una transacción |
| POST | `/fintrack/api/v1/transactions` | Alta manual (201 + `Location`) |
| GET | `/fintrack/api/v1/categories` | Categorías, ordenadas por nombre |

Ejemplo de alta (`categoryId` es opcional; el `id` sale de `GET /fintrack/api/v1/categories`):
```
curl -i -X POST http://localhost:8080/fintrack/api/v1/transactions -H 'Content-Type: application/json' \
  -d '{"date":"2026-12-22","amount":12.50,"description":"Cine","type":"EXPENSE","categoryId":3}'
```

## CORS
La API admite llamadas del navegador desde `http://localhost:5173`. Para otros orígenes, cambia `app.cors.allowed-origins`.

## Tests
```
mvnw test
```
Los tests usan H2 en modo MySQL con las migraciones de Flyway, así que no necesitan MySQL.

## Estructura
Arquitectura hexagonal: `api` (controladores y DTOs) → `domain` (modelo, puertos de entrada y salida) ← `application` (casos de uso) y `infrastructure` (adaptadores JPA).

## Ramas
`develop` es la rama de integración. Cada tarea va en una rama `feature/*` y se integra con una PR.
