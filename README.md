# 💶 Expense Tracker

Aplicación web **full-stack** para controlar gastos personales: registra gastos, organízalos por categorías,
filtra por fechas y visualiza en qué se va tu dinero con gráficos mensuales.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-brightgreen)
![TypeScript](https://img.shields.io/badge/TypeScript-5-blue)
![License](https://img.shields.io/badge/license-MIT-lightgrey)

> Añade capturas de pantalla en `docs/img/`.

## ✨ Funcionalidades

- Registro e inicio de sesión con **JWT** (contraseñas cifradas con BCrypt).
- **CRUD de gastos** con paginación y filtros por rango de fechas y categoría.
- **Categorías personalizables** (nombre y color). Se crean 5 por defecto al registrarse.
- **Panel de resumen**: reparto por categoría de un mes (gráfico de anillo) y evolución anual (barras).
- Cada usuario solo puede ver y modificar **sus propios datos**.
- API documentada con **OpenAPI / Swagger UI**.

## 🧱 Stack tecnológico

| Capa | Tecnologías |
|---|---|
| Backend | Java 21, Spring Boot 3.3 (Web, Data JPA, Security, Validation, Actuator), Flyway, springdoc-openapi, jjwt |
| Base de datos | PostgreSQL 16 (H2 en modo PostgreSQL para los tests) |
| Frontend | React 18, TypeScript 5 (modo estricto), Vite 5, React Router 6, Recharts |
| Calidad | JUnit 5 + MockMvc, Vitest |
| Despliegue | Docker, Docker Compose, Nginx |

## 🚀 Inicio rápido (Docker)

Requisitos: Docker con Compose v2.

```bash
cd expense-tracker
cp .env.example .env        # y edita las contraseñas/secretos
docker compose up --build
```

| Servicio | URL |
|---|---|
| Aplicación web | http://localhost:3000 |
| API REST | http://localhost:8080/api |
| Swagger UI | http://localhost:8080/swagger-ui.html |

Crea una cuenta desde la pantalla de registro y empieza a añadir gastos.

## 🛠️ Desarrollo local

Requisitos: JDK 21, Maven 3.9+, Node 22+, Docker (solo para la base de datos).

```bash
# 1. Base de datos
docker compose up db

# 2. Backend (http://localhost:8080)
cd backend
mvn spring-boot:run

# 3. Frontend (http://localhost:5173), en otra terminal
cd frontend
npm install
npm run dev
```

Vite redirige las peticiones `/api` al backend (ver `frontend/vite.config.ts`), por lo que no hay problemas de CORS en desarrollo.

### Tests

```bash
cd backend  && mvn verify                 # unitarios + integración (H2, sin necesidad de Docker)
cd frontend && npm test                   # Vitest
cd frontend && npm run typecheck          # TypeScript
```

## ⚙️ Configuración

El backend se configura con variables de entorno (valores por defecto en `backend/src/main/resources/application.yml`):

| Variable | Descripción | Por defecto |
|---|---|---|
| `DB_URL` | URL JDBC de PostgreSQL | `jdbc:postgresql://localhost:5432/expenses` |
| `DB_USER` / `DB_PASSWORD` | Credenciales de la base de datos | `expenses` / `expenses` |
| `JWT_SECRET` | Clave de firma de los tokens (**≥ 32 caracteres**) | valor de ejemplo — **cámbialo en producción** |
| `JWT_EXPIRATION_MINUTES` | Duración del token | `120` |
| `CORS_ALLOWED_ORIGINS` | Orígenes permitidos, separados por comas | `http://localhost:5173` |

## 📚 API

La referencia interactiva está en `/swagger-ui.html`. Resumen:

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/api/auth/register` | Crea una cuenta y devuelve un token |
| `POST` | `/api/auth/login` | Inicia sesión y devuelve un token |
| `GET` | `/api/categories` | Lista las categorías del usuario |
| `POST` `PUT` `DELETE` | `/api/categories[/{id}]` | Crea, edita o borra una categoría (409 si tiene gastos) |
| `GET` | `/api/expenses?from&to&categoryId&page&size` | Lista paginada y filtrada de gastos |
| `GET` `POST` `PUT` `DELETE` | `/api/expenses[/{id}]` | Consulta, crea, edita o borra un gasto |
| `GET` | `/api/stats/by-category?from&to` | Total por categoría (por defecto, mes actual) |
| `GET` | `/api/stats/monthly?year` | Total por mes de un año (12 valores) |

Todas las rutas excepto `/api/auth/**` requieren la cabecera `Authorization: Bearer <token>`.
Los errores siguen el formato [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) (`application/problem+json`);
los errores de validación incluyen un mapa `errors` por campo.

Ejemplo:

```bash
TOKEN=$(curl -s -X POST localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"ana@example.com","password":"password123"}' | jq -r .token)

curl -X POST localhost:8080/api/expenses \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"description":"Compra semanal","amount":45.50,"date":"2026-03-15","categoryId":1}'
```

## 📖 Documentación del código

Todo el código está comentado en español: cada clase, método y función pública (y la mayoría de las privadas)
lleva su comentario con parámetros, valores devueltos y excepciones.

| Parte | Formato | Generar la documentación HTML | Resultado |
|---|---|---|---|
| Backend | Javadoc | `cd backend && mvn javadoc:javadoc` | `backend/target/site/apidocs/index.html` |
| Frontend | TSDoc + [TypeDoc](https://typedoc.org) | `cd frontend && npm install && npm run docs` | `frontend/docs-api/index.html` |

Además, la API REST tiene su propia referencia interactiva en Swagger UI (`/swagger-ui.html`).

## 🗂️ Estructura del repositorio

```
expense-tracker/
├── backend/                     # API REST (Spring Boot)
│   └── src/main/java/dev/expensetracker/
│       ├── auth/                # registro y login
│       ├── category/            # categorías
│       ├── expense/             # gastos (entidad, filtros, servicio, controlador)
│       ├── stats/               # estadísticas agregadas
│       ├── security/            # JWT, filtro, configuración de Spring Security y OpenAPI
│       ├── user/                # entidad de usuario
│       └── common/              # excepciones y manejo global de errores
├── frontend/                    # SPA (React + TypeScript)
│   └── src/{api,auth,components,pages,utils}
├── docs/ARCHITECTURE.md         # decisiones de diseño y modelo de datos
└── docker-compose.yml
```

Más detalle en [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

## 🧠 Decisiones técnicas destacadas

- **Flyway** gestiona el esquema (`ddl-auto: none`): el esquema es versionado, reproducible y revisable en PRs.
- **Aislamiento por usuario** en la capa de servicio: todas las consultas incluyen el id del usuario autenticado, y un recurso ajeno responde `404`.
- **Importes con `BigDecimal` / `NUMERIC(12,2)`**, nunca `double`, para evitar errores de redondeo.
- **Filtros dinámicos con `Specification`** en lugar de consultas con parámetros opcionales nulos, que dan problemas de tipos en PostgreSQL.
- **API stateless**: JWT en cabecera, sin sesiones en servidor, por lo que escala horizontalmente.
- **Paginación serializada vía DTO** (`PageSerializationMode.VIA_DTO`) para tener un contrato JSON estable.

## ⚠️ Limitaciones conocidas

- El token JWT se guarda en `localStorage` por simplicidad. Es vulnerable a robo si hay XSS; para producción valora cookies `HttpOnly` + protección CSRF.
- Sin *refresh tokens*: al caducar el token (2 h) hay que iniciar sesión de nuevo.
- Moneda fija en euros (EUR).

## 🗺️ Ideas para ampliar

- [ ] Integración continua (GitHub Actions: `mvn verify`, `npm run typecheck`, `npm test`, `npm run build`)
- [ ] Presupuestos mensuales por categoría con alertas
- [ ] Gastos recurrentes
- [ ] Exportación a CSV
- [ ] Tests de integración con Testcontainers contra PostgreSQL real
- [ ] Multimoneda
- [ ] Refresh tokens / cookies `HttpOnly`

## 🤝 Contribuir

Lee [CONTRIBUTING.md](CONTRIBUTING.md). ¡Las PRs son bienvenidas!

## 📄 Licencia

[MIT](LICENSE)
