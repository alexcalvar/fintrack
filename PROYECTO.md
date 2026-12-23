# FinTrack / personal-hub — Estado del proyecto

Documento de contexto: qué se quiere construir, qué hay hecho, qué se decidió y qué falta, tanto en backend
como en frontend. Actualizado a fecha 2026-12-23.

---

## 1. Visión general

### Backend: FinTrack
API REST (Java + Spring Boot) para gestionar gastos e ingresos personales a partir de imágenes de extractos
bancarios. Un modelo de IA con visión extraerá las transacciones en JSON; el backend las valida, persiste y expone
con consulta, filtrado y comparativa. Objetivo: backend robusto y demostrable; frontend mínimo para demo.

### Frontend: personal-hub
Portal web con página de inicio y varios módulos independientes. El primero es "Finanzas" (consume FinTrack);
más adelante podrían añadirse otros (alimentación, deporte...), cada uno con su propio backend. Añadir un módulo
debe ser crear una carpeta y registrarlo en una línea, sin tocar los demás.

Repositorios:
- Backend: `alexcalvar/fintrack`
- Frontend: `alexcalvar/personal-hub`

Convención de ramas (ambos): `develop` es la rama de integración; el trabajo va en `feature/*` y se integra con PR.

---

## 2. Backend (fintrack)

### 2.1 Stack real
| Capa | Plan original (PDF) | Estado real |
|---|---|---|
| Lenguaje | Java 21 | Java 21 |
| Framework | Spring Boot 3.x | **Spring Boot 4.1.1** |
| ORM | — | **Hibernate 7.4.17.Final** (override por CVE-2026-133442; quitar cuando Boot gestione >= 7.4.17) |
| BD | MySQL 8 | MySQL 8 (`jdbc:mysql://localhost:3306/fintrack`, usuario `fintrack_user`) |
| Migraciones | Flyway o Liquibase | **Flyway** (`ddl-auto: validate`) |
| Build | Maven | Maven (wrapper incluido) |
| Utilidades | — | Lombok |
| Docs API | SpringDoc | **SpringDoc 3.3.0** (`/fintrack/swagger-ui/index.html`, `/fintrack/v3/api-docs`) |
| Tests | JUnit 5 + Mockito | JUnit 5, Mockito, **H2 en modo MySQL** con las migraciones de Flyway (perfil `test`) |
| IA | Spring AI (OpenAI / Gemini) | Pendiente. Comprobar compatibilidad de Spring AI con Boot 4 |
| Docker | Opcional, sprint tardío | Pendiente |

### 2.2 Modelo de datos implementado (difiere en algo del PDF)
- `transactions` (entidad `Transaction`): `id`, `transaction_date`, `amount` DECIMAL(10,2), `description`,
  `category_id` (FK nullable), `type` (INCOME/EXPENSE), `status` (CONFIRMED/PENDING_REVIEW),
  `source` (IMAGE/MANUAL), `image_upload_id` (FK nullable), `created_at`.
  - `amount` es **siempre positivo**; el signo lo da `type` (el PDF decía positivo/negativo).
  - `category` es una **FK a la tabla `category`**, no un ENUM como en el PDF. Nullable para PENDING_REVIEW.
- `image_upload`: `id`, `filename`, `ai_provider`, `raw_response` TEXT, `processed_at`, `status`
  (SUCCESS/PARTIAL/FAILED).
- `category`: `id`, `name` (único), `description`. Sembrada en `V2` con: Alimentación, Transporte, Ocio, Salud,
  Suscripciones, Hogar, Restauración, Otros.
- Índices: `idx_transactions_date`, `idx_transactions_category`.

### 2.3 Arquitectura: hexagonal estricta
```
com.fintrack
├── api/                      adaptador de entrada REST
│   ├── controller/           TransactionController
│   ├── dto/                  PageResponse, transaction/{TransactionResponse, TransactionDetailResponse, TransactionFilterRequest}
│   └── exception/            GlobalExceptionHandler (ProblemDetail, RFC 7807)
├── application/
│   ├── usecase/              implementaciones de los casos de uso
│   └── service/              servicios con lógica compartida (vacío por ahora)
├── domain/
│   ├── model/                transaction/, image/, category/ (entidades JPA y enums)
│   ├── query/                TransactionFilter, PageQuery, PageResult (sin tipos de Spring)
│   ├── exception/            TransactionNotFoundException
│   ├── repository/           puertos de salida (TransactionRepository es interfaz pura)
│   └── usecase/              puertos de entrada (interfaces de casos de uso)
└── infrastructure/
    └── persistence/          JpaTransactionRepository, TransactionRepositoryAdapter, TransactionSpecifications
```
Decisiones:
- Dependencias: `api -> domain <- application`, `infrastructure -> domain`. El dominio no depende de Spring Data.
- Los casos de uso llevan interfaz (puerto de entrada, en `domain/usecase`) e implementación (`application/usecase`).
  Los servicios no llevan interfaz hasta que existan.
- Las entidades conservan anotaciones JPA en `domain/model` (compromiso pragmático; sin modelo de dominio separado).
- DTOs y modelo agrupados por concepto en subpaquetes (`transaction/`, `image/`, `category/`).
- Los casos de uso llevan `@Service` y `@Transactional(readOnly = true)`.
- Pendiente: `CategoryRepository` e `ImageUploadRepository` siguen extendiendo `JpaRepository` dentro de `domain`;
  se migrarán a puerto + adaptador cuando un caso de uso los necesite.

### 2.4 Endpoints de Finanzas
Base: `http://localhost:8080/fintrack/api/v1` (todas las rutas de este apartado cuelgan de ella).
Sin autenticación, un solo usuario implícito. CORS permite `http://localhost:5173` (`GET` y `POST`);
al añadir `PATCH`, `PUT` o `DELETE` hay que sumarlos en `CorsConfig`.

#### Implementados (el front los usa)
| Método | Ruta | Pantalla del front |
|---|---|---|
| GET | `/transactions` | Movimientos y listado de Detalle |
| GET | `/transactions/{id}` | Detalle |
| POST | `/transactions` | Nueva |
| GET | `/categories` | Categorías y desplegables |

#### Faltan y el front ya los espera
| Método | Ruta | Pantalla | Respuesta |
|---|---|---|---|
| GET | `/balance` | Saldo | `{ amount }` |
| GET | `/summary?startDate&endDate` (por confirmar) | Diferencial | `{ totalIncome, totalExpense, balance }` |

El front todavía llama a `/transactions/summary` para el Diferencial. Si se confirma `/summary`, hay que cambiarlo
en `personal-hub`.

#### En el plan, todavía sin pantalla
| Método | Ruta | Para qué |
|---|---|---|
| PATCH | `/transactions/{id}/category` | Asignar categoría |
| GET | `/transactions/pending` | Pendientes de revisar |
| GET | `/summary/monthly` | Resumen del mes |
| GET | `/summary/comparison` | Comparativa entre meses |
| POST | `/images/analyze` | Extraer transacciones de una imagen (IA) |
| POST | `/images/upload` | Subir, extraer y guardar (IA) |

#### Recomendados, fuera del plan
| Método | Ruta | Para qué |
|---|---|---|
| PUT | `/transactions/{id}` | Corregir una transacción |
| DELETE | `/transactions/{id}` | Borrarla |

#### Detalle de los implementados
`GET /transactions` — listado paginado con filtros opcionales:
| Parámetro | Detalle |
|---|---|
| `type` | `INCOME` o `EXPENSE` |
| `category` | nombre, sin distinguir mayúsculas; un nombre inexistente devuelve lista vacía |
| `month` | `yyyy-MM`; no combinable con `startDate`/`endDate` (400) |
| `startDate`, `endDate` | ISO `yyyy-MM-dd`; `startDate` no puede ser posterior a `endDate` |
| `page` | >= 0, por defecto 0 |
| `size` | 1-100, por defecto 20 |

Orden fijo: fecha descendente y, en empate, id descendente.
Respuesta: `{ content: TransactionResponse[], page, size, totalElements, totalPages }`.
`TransactionResponse`: `id, date, amount, description, category (nombre|null), type, status`.

`GET /transactions/{id}` — detalle. Añade `source`, `createdAt` e `image`
(`{ id, filename, aiProvider, processedAt }`, null en transacciones manuales). 404 si no existe.

`POST /transactions` — alta manual (`source=MANUAL`, `status=CONFIRMED`). Cuerpo: `date`, `amount` (positivo,
máximo 8 enteros y 2 decimales), `description` (máximo 255), `type` y `categoryId` (opcional). Devuelve 201 con
`Location` y el detalle; 400 si los datos no son válidos o la categoría no existe.

`GET /categories` — `[{ id, name, description }]`, ordenadas por nombre.

Errores (ProblemDetail): 400 `{ detail, errors: string[], ... }` por datos inválidos; 404 por id inexistente.

### 2.5 Tests (22, todos en verde)
- `TransactionControllerTest` (9): 200, 400 (tipo, mes, mes+fechas, rango invertido, size) y 404.
- `TransactionCreationTest` (6): alta, validaciones y listado de categorías.
- `CorsTest` (3): orígenes permitidos y rechazados.
- `TransactionRepositoryAdapterTest` (1): orden, paginación, filtros y carga de relaciones.
- `OpenApiDocsTest` (2): Swagger expone los endpoints y el listado responde de extremo a extremo.
- `FintrackApplicationTests` (1): carga del contexto.
Perfil `test` (`src/test/resources/application-test.yaml`): H2 en modo MySQL, Flyway activo y `ddl-auto: validate`.
Limitación: H2 no garantiza SQL idéntico a MySQL; para eso haría falta Testcontainers (requiere Docker).

### 2.6 Plan de sprints (PDF) y estado
| Sprint | Contenido | Estado |
|---|---|---|
| 1 | Proyecto, BD, entidades, `GET /transactions`, SpringDoc, repo | **Hecho** (PRs #1, #6, #7, #8 mergeadas). Pendiente de verificar: arranque contra MySQL real |
| 2 | Spring AI con OpenAI, `VisionAiProvider`, `OpenAiVisionProvider`, prompt, `POST /images/analyze`, parseo y errores | Pendiente |
| 3 | `ImageProcessingService`, guardar raw antes de procesar, `PENDING_REVIEW`, `POST /images/upload`, `GET /transactions/pending`, `PATCH /transactions/{id}/category`, `POST /transactions` (ingresos manuales) | Parcial: `POST /transactions` hecho (también `GET /categories`) |
| 4 | Filtros, `summary/monthly`, `summary/comparison`, validación y tests de integración. (Los filtros de `GET /transactions` ya están hechos.) | Parcial |
| 5 | `GeminiVisionProvider`, `AiProviderFactory`, tests unitarios, `@ControllerAdvice` global, Swagger completo, frontend demo, README | Parcial (README, handler y Swagger básicos hechos) |

Decisión de diseño importante del PDF: la respuesta raw de la IA se guarda siempre antes de procesarla, para poder
reintentar el parseo sin volver a llamar a la API.

### 2.7 Fuera de alcance (según el PDF)
Multiusuario/autenticación, modelos IA locales (Ollama/llama.cpp; la arquitectura los soportará), exportación a
PDF/Excel, notificaciones. **Usuarios**: se decidió la opción A (sin `userId` en la URL). Si en el futuro se añade
multiusuario, lo correcto es obtener el usuario del token (JWT), no ponerlo en la URL.

### 2.8 Decisiones aplazadas / abiertas (backend)
1. Prefijo: resuelto. `context-path` `/fintrack` y `/api/v1` en `ApiPathConfig`.
2. CORS: resuelto. Orígenes en `app.cors.allowed-origins`.
3. Compatibilidad de Spring AI con Spring Boot 4.x (comprobar antes del Sprint 2).
4. BD de tests de integración reales: Testcontainers MySQL.
5. Si "categoría inexistente" en el filtro debería dar 400 en vez de lista vacía.
6. Ruta del Diferencial: `/summary` o `/transactions/summary`.
7. `/balance` y `/summary`: si cuentan las transacciones `PENDING_REVIEW` y si las fechas son obligatorias.
8. Si `/summary/monthly` sigue haciendo falta, ya que `/summary` con un rango de un mes daría lo mismo.

---

## 3. Frontend (personal-hub)

### 3.1 Estado actual
Repo creado en GitHub y enlazado. Solo existe el commit inicial de la plantilla de Vite en la rama `develop`.
Stack generado: React 19, TypeScript 6, Vite 8, ESLint 10 (con reglas de hooks y React Refresh).
`@vitejs/devtools` quedó instalado (se respondió que sí al asistente); no es necesario por ahora.
No hay router, tests ni estructura de carpetas todavía; `src/` tiene el contenido de ejemplo de Vite.

### 3.2 Decisiones tomadas
- React + TypeScript + Vite (por demanda laboral y ecosistema).
- ESLint (el de la plantilla) en vez de Oxlint.
- Una SPA con módulos por ruta cargados de forma perezosa (no micro-frontends, no apps separadas).
- El front vive en repositorio aparte; cada módulo habla con su propio backend (URL base configurable por módulo).
- Desarrollo en WSL (Ubuntu), con Node instalado mediante nvm (el Node de `apt` era 18, demasiado antiguo para Vite).

### 3.3 Plan por fases
**Fase 1 — Shell del portal**
1. Limpiar la plantilla de Vite.
2. Instalar React Router.
3. Carpetas: `src/app/` (shell, router, registro), `src/features/` (un directorio por módulo), `src/shared/`.
4. Layout con menú generado desde el registro y área de contenido.
5. Contrato de módulo `HubModule` (id, name, description, path, icon, pantalla con `React.lazy`) y registro `modules.ts`.
6. Página de inicio con una tarjeta por módulo.
7. Módulo "Finanzas" de relleno.
8. Página 404.
9. Tests con Vitest + Testing Library.

**Fase 2 — Núcleo de datos y UI**
- Cliente HTTP compartido con URL base por módulo (variables de entorno) y manejo de ProblemDetail.
- Tipos TypeScript generados desde `/v3/api-docs` del backend.
- TanStack Query para datos del servidor.
- Librería de componentes y tema (pendiente: Tailwind + shadcn/ui o MUI).
- Datos simulados con MSW para desarrollar sin backend.

**Fase 3 — Primera pantalla real (Finanzas)**
Tabla de transacciones con filtros (tipo, categoría, mes), paginación y panel desplegable con el detalle, usando
`GET /transactions` y `GET /transactions/{id}`.

### 3.4 Integración con el backend
- CORS o proxy de desarrollo de Vite hacia `localhost:8080` (el proxy es lo más simple al principio).
- El prefijo `/api/v1` ganaría sentido con varios backends detrás de un proxy (por ejemplo `/api/finanzas/...`).
- La autenticación es un tema transversal a futuro: un portal con varias apps suele querer inicio de sesión único.
- El Sprint 5 del PDF prevé un front mínimo de demo; la idea actual es más ambiciosa. Opciones: mantener el plan
  original y construir el portal aparte, o que el módulo Finanzas del portal sea el front de la demo.

---

## 4. Entorno y flujo de trabajo

- Desarrollo local en WSL (Ubuntu). Repos en `~/projects/`.
- Autenticación de Git desde WSL con GitHub CLI (`gh auth login`, HTTPS, GitHub.com). GitHub ya no acepta
  contraseña de la cuenta para Git.
- Sesiones de Claude Code en la nube trabajan en una rama propia `claude/<nombre>`, no en `develop`.
  Para subir a un repo hace falta la app de Claude instalada en él
  (https://github.com/apps/claude/installations/select_target). En `fintrack` funciona; en `personal-hub` el
  acceso es de lectura hasta instalarla.
- Alternativas para trabajar sobre los archivos reales: Claude Code local con la integración de VS Code o de
  JetBrains, o `claude remote-control` en la carpeta del proyecto.
- Preferencia de trabajo acordada: no escribir código ni archivos del repo si no se pide explícitamente.
