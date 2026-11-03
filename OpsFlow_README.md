# OpsFlow

**A full-stack incident management platform for internal operational teams.**

OpsFlow brings incident reporting, assignment, investigation, and resolution into one workspace-based system. Instead of relying on scattered emails or informal messages, organizations can centralize incidents, define responsible teams, and track work from initial report to closure.

**[Frontend demo](https://opsflow-frontend-a2zp.onrender.com)** · **[Backend API](https://opsflow-backend-75nb.onrender.com)**

> **Deployment note:** These are the project's Render deployment URLs. Availability depends on the current deployment status; the API requires authentication for most endpoints.

## What OpsFlow does

- **Workspace management:** Organize companies into independent workspaces, with platform-level administration and workspace-level access controls.
- **Role-based access:** Distinguish visitors, employees, agents, workspace administrators, and platform administrators.
- **Incident reporting:** Create incidents with a title, description, severity, and affected operational service.
- **Team routing and ownership:** Associate services with teams, route incidents to responsible teams, and let authorized agents claim work.
- **Incident lifecycle:** Track incidents through `OPEN`, `IN_PROGRESS`, `SOLVED`, and `CLOSED` states.
- **Resolution workflow:** Record a resolution and close incidents; support reassignment to another service when appropriate.
- **Workspace administration:** Manage members, teams, operational services, verification, and permissions.
- **Incident discovery:** Retrieve workspace incidents and a user's reported incidents using cursor-based pagination.

## Tech stack

| Layer | Technologies |
| --- | --- |
| Frontend | React 19, TypeScript, Vite 8, Tailwind CSS 4, React Router |
| Backend | Java 21, Spring Boot 4.1, Spring Web MVC, Spring Data JPA / Hibernate |
| Security | Spring Security, RSA-signed JWT, BCrypt, role-based authorization |
| Database | PostgreSQL, Flyway migrations |
| Testing | JUnit / Spring Boot Test, MockMvc, Testcontainers PostgreSQL |
| Delivery | Docker multi-stage backend build, GitHub Actions CI |
| Demo hosting | Render for backend/frontend, Neon for PostgreSQL |

## Architecture

```mermaid
flowchart LR
    User[Browser] -->|HTTPS| UI[React + TypeScript\nRender Static Site]
    UI -->|REST / JSON + Bearer JWT| API[Spring Boot API\nRender Docker Web Service]
    API -->|JDBC / TLS| DB[(PostgreSQL\nNeon)]
    CI[GitHub Actions] -->|Test + Build| Repo[Source repository]
```

The frontend sends requests to the Spring Boot REST API. Spring Security authenticates JWT bearer tokens and enforces authorization; service-layer rules enforce workspace and role constraints. Spring Data JPA persists domain entities in PostgreSQL, while Flyway applies versioned schema migrations when the backend starts.

### Repository structure

```text
OpsFlow/
├── .github/workflows/
│   ├── backend-ci.yml       # Maven tests, Java 21, CI RSA keys
│   └── frontend-ci.yml      # Node 22, npm install and build
├── backend/
│   ├── src/main/java/com/opsflow/backend/
│   ├── src/main/resources/db/migration/
│   ├── src/test/
│   ├── Dockerfile
│   ├── pom.xml
│   └── README.md
├── frontend/
│   ├── src/components/
│   ├── src/config.ts
│   ├── package.json
│   └── README.md
├── compose.yaml             # Local PostgreSQL
└── README.md
```

## Run locally

### Prerequisites

- **Java 21** (Maven Wrapper is included; a separate Maven installation is unnecessary)
- **Node.js 22** and npm
- **Docker** with Compose, for the local PostgreSQL database
- **OpenSSL**, to generate local JWT signing keys

### 1. Start PostgreSQL

From the repository root:

```bash
docker compose up -d postgres
```

`compose.yaml` starts a local PostgreSQL 16 database on port `5432` using development-only credentials. Do not use its example credentials in production.

### 2. Generate local JWT keys

From the repository root:

```bash
mkdir -p .local-secrets
chmod 700 .local-secrets
umask 077
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out .local-secrets/private.pem
openssl pkey -in .local-secrets/private.pem -pubout -out .local-secrets/public.pem

export JWT_PRIVATE_KEY="file:$PWD/.local-secrets/private.pem"
export JWT_PUBLIC_KEY="file:$PWD/.local-secrets/public.pem"
```

Keep these keys private. Files ending in `.pem` are ignored by the root `.gitignore`.

### 3. Start the backend

In the same terminal (so the JWT variables remain available):

```bash
cd backend
./mvnw spring-boot:run
```

The default development configuration connects to `jdbc:postgresql://localhost:5432/opsflow` with the credentials defined in `compose.yaml`. Flyway applies the migrations on startup. The API listens at `http://localhost:8080`.

### 4. Start the frontend

In a second terminal:

```bash
cd frontend
npm ci
npm run dev
```

Open the URL printed by Vite (normally `http://localhost:5173`). If no `VITE_API_URL` is configured, the frontend uses `http://localhost:8080`.

> **Access note:** A newly registered user has the `VISITOR` role. Workspace and platform administration require appropriately provisioned accounts; the project does not include a public admin registration flow.

For module-specific commands and configuration, see **[Backend README](backend/README.md)** and **[Frontend README](frontend/README.md)**.

## Selected REST endpoints

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `POST` | `/api/auth/signup` | Register a user |
| `POST` | `/api/auth/login` | Obtain a JWT |
| `GET` | `/api/users/profile` | Get the authenticated user's profile |
| `GET` | `/api/workspaces` | List workspaces |
| `POST` | `/api/workspaces` | Create a workspace (authorized role) |
| `GET` | `/api/workspaces/{workspaceId}/teams` | List workspace teams |
| `GET` | `/api/workspaces/{workspaceId}/services` | List operational services |
| `GET` | `/api/workspaces/{workspaceId}/incidents?size=50&cursor=...` | List incidents, cursor paginated |
| `POST` | `/api/workspaces/{workspaceId}/incidents` | Report an incident |
| `PUT` | `/api/workspaces/{workspaceId}/incidents/{incidentId}/ownership/assign` | Claim an incident |
| `PUT` | `/api/workspaces/{workspaceId}/incidents/{incidentId}/solve` | Submit a resolution |
| `PUT` | `/api/workspaces/{workspaceId}/incidents/{incidentId}/close` | Close an incident |

Most endpoints require `Authorization: Bearer <token>` and additional role/workspace permissions. See controller classes under `backend/src/main/java/com/opsflow/backend/` for the complete API surface.

## Testing and CI

```bash
# Backend: Docker must be available for tests using Testcontainers
cd backend
./mvnw clean test

# Frontend
cd ../frontend
npm ci
npm run lint
npm run build
```

The repository contains two GitHub Actions workflows triggered on pushes and pull requests:

- **Backend CI** uses Java 21, generates temporary RSA keys, and runs `./mvnw clean test`.
- **Frontend CI** uses Node.js 22 and runs `npm ci` followed by `npm run build`.

Deployments are managed separately from these CI checks; the workflows do not themselves deploy to Render.

## Deployment configuration

The demonstration architecture uses **Render Static Site → Render Docker Web Service → Neon PostgreSQL**.

The backend reads its production configuration from environment variables rather than hardcoded secrets:

| Variable | Description |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DB_URL` | JDBC PostgreSQL URL beginning with `jdbc:postgresql://` |
| `DB_USER`, `DB_PASSWORD` | Database credentials |
| `JWT_PRIVATE_KEY`, `JWT_PUBLIC_KEY` | `file:` resource paths to mounted PEM secret files |
| `FRONTEND_ORIGIN` | Exact HTTPS origin of the frontend (no trailing `/`) |
| `PORT` | Server port supplied by the hosting platform |

The frontend reads `VITE_API_URL` **at build time**. It should contain the backend origin without a trailing slash; the frontend code appends `/api/...` to it. React Router routes on a Render Static Site require a rewrite rule from `/*` to `/index.html`.

**Never commit credentials, production `.env` files, or private keys.** Also ensure that `backend/src/main/resources/application-prod.properties` resolves the datasource URL from `${DB_URL}` (rather than using a literal test value).

## Engineering highlights

- Domain model covers workspaces, users, teams, operational services, and incidents.
- JWT authentication and method-level authorization separate authentication from business permissions.
- Cursor pagination uses incident creation time and UUID as a deterministic ordering pair.
- Incident entities use JPA optimistic locking (`@Version`); ownership claiming uses a conditional database update.
- Flyway maintains an auditable SQL migration history.
- Backend integration tests run against PostgreSQL through Testcontainers.
- Backend builds use a multi-stage Dockerfile and run on Java 21 with a non-root UID.

## Project scope

OpsFlow is a software engineering portfolio project built to practice full-stack architecture, authentication, domain modeling, relational persistence, automated testing, and deployment. It is not presented as a production-certified enterprise SaaS product.
