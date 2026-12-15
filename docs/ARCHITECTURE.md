# Arquitectura

## Visión general

```mermaid
flowchart LR
    Browser["Navegador<br/>React + TypeScript"] -- "HTTP /api (JWT)" --> Nginx["Nginx (frontend)"]
    Nginx -- "proxy /api" --> API["Spring Boot API"]
    API -- "JPA / Flyway" --> DB[("PostgreSQL")]
```

- En **producción (Docker)**, Nginx sirve los estáticos de la SPA y reenvía `/api` al backend, de modo que el navegador solo habla con un origen.
- En **desarrollo**, Vite sirve la SPA en `:5173` y hace de proxy de `/api` hacia `:8080`.

## Backend

Organización **por funcionalidad** (no por capa técnica): cada paquete contiene su controlador, servicio, repositorio, entidad y DTOs.

```
Controller  →  Service  →  Repository  →  PostgreSQL
 (HTTP/DTO)   (reglas de    (Spring Data
               negocio y     JPA)
               propiedad)
```

### Seguridad

1. `POST /api/auth/login` valida credenciales (BCrypt) y devuelve un JWT firmado con HMAC-SHA256. El `sub` del token es el id del usuario.
2. `JwtAuthFilter` lee `Authorization: Bearer ...`; si el token es válido, coloca el id de usuario como *principal* en el `SecurityContext`.
3. Los controladores reciben el id con `@AuthenticationPrincipal Long userId` y lo pasan al servicio.
4. Los servicios **siempre** consultan por `(id, userId)`; un recurso de otro usuario es indistinguible de uno inexistente (`404`).

Un token ausente, inválido o caducado produce `401`.

### Modelo de datos

```mermaid
erDiagram
    USERS ||--o{ CATEGORIES : tiene
    USERS ||--o{ EXPENSES : registra
    CATEGORIES ||--o{ EXPENSES : clasifica

    USERS {
        bigint id PK
        varchar email UK
        varchar password_hash
        varchar name
        timestamptz created_at
    }
    CATEGORIES {
        bigint id PK
        bigint user_id FK
        varchar name "único por usuario"
        varchar color "#RRGGBB"
    }
    EXPENSES {
        bigint id PK
        bigint user_id FK
        bigint category_id FK
        varchar description
        numeric amount "12,2 y > 0"
        date expense_date
        timestamptz created_at
    }
```

Índice `idx_expenses_user_date (user_id, expense_date)` para acelerar los listados y las estadísticas por rango de fechas.

### Reglas de negocio

- El email es único (se normaliza a minúsculas).
- El nombre de una categoría es único por usuario (sin distinguir mayúsculas).
- Una categoría con gastos asociados no se puede borrar (`409`).
- El importe debe ser > 0 y tener como máximo 2 decimales.
- `/api/stats/monthly` devuelve siempre 12 meses, con `0` en los meses sin gastos, para simplificar el gráfico del cliente.

### Gestión de errores

`GlobalExceptionHandler` convierte las excepciones en `ProblemDetail` (RFC 9457):

| Situación | Estado |
|---|---|
| Validación de DTO fallida | `400` + mapa `errors` |
| Credenciales incorrectas / token inválido | `401` |
| Recurso inexistente o ajeno | `404` |
| Duplicados, categoría con gastos | `409` |

## Frontend

- **`api/client.ts`**: único punto de acceso HTTP. Añade el token, interpreta los `ProblemDetail` en una `ApiError` y, ante un `401`, cierra la sesión.
- **`auth/AuthContext.tsx`**: estado de sesión (usuario + token en `localStorage`).
- **`pages/`**: una página por ruta (`Dashboard`, `Expenses`, `Categories`, `Login`).
- **`components/`**: piezas reutilizables (`Layout`, `ExpenseForm`).
- **`utils/`**: funciones puras (formato de importes y fechas) con tests unitarios.

Las fechas viajan como cadenas ISO (`YYYY-MM-DD`) y nunca se convierten con `new Date("YYYY-MM-DD")` para evitar desfases por zona horaria.

## Testing

| Nivel | Herramienta | Qué cubre |
|---|---|---|
| Unitario (backend) | JUnit 5 | Generación y validación de JWT (firma, manipulación, caducidad) |
| Integración (backend) | `@SpringBootTest` + MockMvc + H2 | Flujo completo: registro, login, CRUD, filtros, estadísticas, aislamiento entre usuarios, validaciones |
| Unitario (frontend) | Vitest | Utilidades de formato y fechas |

Los tests de integración ejecutan las **mismas migraciones Flyway** que producción sobre H2 en modo PostgreSQL, por lo que no necesitan Docker.
Una mejora natural es sustituir H2 por Testcontainers para probar contra PostgreSQL real.
