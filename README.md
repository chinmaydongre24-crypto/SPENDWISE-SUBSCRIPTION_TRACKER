# SpendWise

SpendWise is a subscription-management application with a Java 21 / Spring Boot API, PostgreSQL persistence, and a responsive HTML/CSS/vanilla JavaScript frontend.

## What is implemented

- Session-based registration, login, logout, profile management, BCrypt password hashes, and CSRF protection.
- Owner-scoped categories and subscription CRUD, filtering, search, sorting, and pagination.
- Dashboard and analytics metrics grouped by currency (no implicit currency conversion).
- Explicit free-trial conversion/cancellation, lifecycle tracking, in-app reminder scheduling, and notifications.
- Optional AI-backed financial Q&A and verified-data fallback. AI cannot change or cancel subscriptions.
- A manual cancellation assistant that guides the user to the provider; SpendWise does not cancel external services or currently expose cancellation-record CRUD endpoints.

The assistant provider is disabled by default. See `backend/DATABASE.md` for entity relationships, ownership constraints, and metric definitions.

## Repository layout

```text
backend/     Spring Boot API, JPA model, tests, Dockerfile, and Flyway migrations
frontend/    Static frontend, nginx container configuration, and Dockerfile
compose.yaml Local PostgreSQL + API + frontend stack
```

## Requirements

- Java 21 and Maven 3.9+ for running without containers.
- Docker Engine with the Compose plugin for the container stack.
- PostgreSQL 16 for a manually run backend.

## Local development without Docker

Create a PostgreSQL database and set the variables below in the same shell used to start the backend. `DB_USERNAME` and `DB_PASSWORD` are required; do not commit real credentials.

PowerShell:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/spendwise"
$env:DB_USERNAME = "spendwise"
$env:DB_PASSWORD = "your-local-password"
$env:SPRING_PROFILES_ACTIVE = "local"
$env:SESSION_COOKIE_SECURE = "false"
cd backend
mvn spring-boot:run
```

The `local` profile uses Hibernate `update` for local schema setup and disables Flyway. Do not use that profile or schema mode in production. In another terminal, serve the frontend:

```powershell
python -m http.server 5500 --directory frontend
```

Open `http://localhost:5500`. The development frontend targets `http://localhost:8080`; requests include credentials and use the CSRF token endpoint. If hosting the frontend elsewhere, set `window.SPENDWISE_API_BASE_URL` before `config.js` loads and set the API's `CORS_ALLOWED_ORIGINS` to the exact frontend origin.

Run backend tests from the repository root:

```powershell
mvn -f backend/pom.xml test
```

Tests use an isolated in-memory H2 database and do not require a running PostgreSQL server.

## Run the full stack with Docker Compose

Copy `.env.example` to `.env`, then adjust the local-only database password if desired:

```powershell
Copy-Item .env.example .env
docker compose up --build
```

Open `http://localhost:8081`. The frontend and API are same-origin through nginx; PostgreSQL is not exposed on the host. Compose runs the `production` Spring profile and Flyway migration against PostgreSQL. `.env.example` values are for local testing only, not public deployment. The local Compose stack uses HTTP, so `SESSION_COOKIE_SECURE=false` is required for browser cookies to work; never expose that setting on an internet-facing deployment.

Stop the stack with `docker compose down`. The named `spendwise-postgres` volume preserves data. To remove the database volume as well, use `docker compose down --volumes` only when intentionally discarding all local data.

## Production configuration and deployment

The `production` profile:

- Requires `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and an explicit `CORS_ALLOWED_ORIGINS`.
- Enables Flyway and validates the schema (`spring.jpa.hibernate.ddl-auto=validate`); it never runs Hibernate auto-update.
- Defaults `SESSION_COOKIE_SECURE` to `true`, hides server error details, and honors forwarded headers from a trusted TLS-terminating proxy.
- Uses the versioned schema in `backend/src/main/resources/db/migration/`.

Before deploying:

1. Provide secrets using the deployment platform's secret manager. Set a unique strong database password and, if enabled, `AI_API_KEY`; do not store production secrets in `.env`, image layers, or source control.
2. Set `SPRING_PROFILES_ACTIVE=production`, `SESSION_COOKIE_SECURE=true`, and `CORS_ALLOWED_ORIGINS` to the exact HTTPS frontend origin (no wildcard). Configure the TLS ingress/reverse proxy to forward `X-Forwarded-Proto: https` and route the frontend to port 80 in the frontend container.
3. Configure `DB_URL` to the managed PostgreSQL endpoint and preserve database backups and TLS requirements. Restrict PostgreSQL and the API to private networking; only the TLS ingress should be public.
4. Build and publish `backend/Dockerfile` and `frontend/Dockerfile` images through your CI pipeline, then deploy them with the same `compose.yaml` service wiring or your orchestrator. Apply Flyway migrations and verify application logs and health before switching traffic.
5. Keep the optional AI integration disabled unless its privacy policy and provider data-processing terms have been reviewed. The provider receives only bounded, selected-currency account context.

The Compose sample is a single-host starting point, not a production deployment: it does not provision TLS, backups, monitoring, secret management, or high availability. Use a managed PostgreSQL service or add those controls at your infrastructure layer. Never claim a deployment is complete until the target environment is actually verified.

### Environment variables

| Variable | Required | Default | Purpose |
|---|---:|---|---|
| `SPRING_PROFILES_ACTIVE` | No | `local` for documented local run; otherwise Spring default | Select `local` or `production` configuration. |
| `DB_URL` | Production | `jdbc:postgresql://localhost:5432/spendwise` outside production | JDBC URL. In Compose, use `jdbc:postgresql://db:5432/<database>`. |
| `DB_USERNAME` | Yes | None | PostgreSQL account name. |
| `DB_PASSWORD` | Yes | None | PostgreSQL password; secret-store it in production. |
| `DB_NAME` | Compose | `spendwise` | PostgreSQL database name. |
| `JPA_DDL_AUTO` | No | `update` outside production | Local-only schema behavior. Production forces `validate`. |
| `CORS_ALLOWED_ORIGINS` | Production | localhost frontend origins outside production | Comma-separated exact browser origins. |
| `SESSION_COOKIE_SECURE` | No | `true` | Require HTTPS for session and CSRF cookies; only set false for local HTTP. |
| `DB_POOL_MAX_SIZE` | No | `10` | Production Hikari maximum pool size. |
| `DB_POOL_MIN_IDLE` | No | `2` | Production Hikari minimum idle connections. |
| `AI_ASSISTANT_ENABLED` | No | `false` | Enable the optional server-side AI provider. |
| `AI_API_KEY` | When AI enabled | Empty | Provider key; backend only. |
| `AI_MODEL` | No | `gpt-4o-mini` | Provider model name. |
| `AI_API_ENDPOINT` | No | OpenAI-compatible chat-completions endpoint | Trusted operator-configured provider endpoint. |
| `FRONTEND_PORT` | Compose | `8081` | Host port for the frontend container. |

## API overview

All API routes except registration, login, and CSRF-token retrieval require an authenticated session. Mutating requests require `X-XSRF-TOKEN`.

| Feature | Routes |
|---|---|
| Authentication | `GET /api/auth/csrf`, `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/logout` |
| Profile | `GET /api/users/me`, `PATCH /api/users/me` |
| Categories | `GET /api/categories`, `POST /api/categories` |
| Subscriptions | `GET/POST /api/subscriptions`, `GET/PUT/DELETE /api/subscriptions/{id}` |
| Dashboard / analytics | `GET /api/dashboard`, `GET /api/analytics` |
| Free trials | `GET/POST /api/trials`, `POST /api/trials/{id}/convert`, `POST /api/trials/{id}/cancel` |
| Notifications | `GET /api/notifications`, `PATCH /api/notifications/{id}/read`, `POST /api/notifications/read-all` |
| Assistant | `GET /api/assistant/insights`, `POST /api/assistant/chat` |

The cancellation assistant is intentionally a manual guide. It does not automate third-party cancellations, and no cancellation-record request/status API is currently implemented.
