# Guía de contribución

¡Gracias por querer mejorar el proyecto! Esta guía resume cómo trabajar en él.

## Entorno de desarrollo

Consulta la sección *Desarrollo local* del [README](README.md). Necesitas JDK 21, Maven 3.9+, Node 22+ y Docker.

## Flujo de trabajo

1. Crea una rama desde `main`: `git checkout -b feat/nombre-corto`.
2. Haz commits pequeños y descriptivos. Se recomienda seguir [Conventional Commits](https://www.conventionalcommits.org/es/)
   (`feat:`, `fix:`, `docs:`, `test:`, `refactor:`...).
3. El proyecto no tiene CI todavía, así que antes de abrir la Pull Request comprueba en local:
   ```bash
   cd backend  && mvn verify
   cd frontend && npm run typecheck && npm test && npm run build
   ```
4. Abre la PR describiendo **qué** cambia y **por qué**.

## Criterios de código

**Backend (Java)**
- Los controladores solo traducen HTTP; la lógica va en los servicios.
- Todo acceso a datos filtra por el usuario autenticado (nunca confíes en un id recibido sin comprobar su propietario).
- Cualquier cambio de esquema se hace con una **nueva migración Flyway** (`V2__...sql`). No edites migraciones ya existentes.
- Los endpoints nuevos llevan test de integración.
- Toda clase y método nuevo lleva **Javadoc** (descripción, `@param`, `@return`, `@throws`). Comprueba que se genera con `mvn javadoc:javadoc`.

**Frontend (TypeScript)**
- `strict` activado: nada de `any` salvo justificación.
- Las llamadas HTTP pasan siempre por `src/api/client.ts`.
- La lógica reutilizable y sin UI va en `src/utils` con su test.
- Todo componente, hook y función exportada lleva un comentario **TSDoc** (`/** ... */` con `@param` y `@returns`). Comprueba que se genera con `npm run docs`.

## Reportar errores

Abre una *issue* con los pasos para reproducirlo, el resultado esperado y el obtenido.
