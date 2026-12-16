# OpsFlow — Enterprise Incident Management Platform

OpsFlow is a full-stack incident management application designed to centralize operational incidents, coordinate support teams, and manage incident resolution within company workspaces.

It provides a workspace-oriented environment where employees report incidents, agents take ownership and document solutions, and administrators manage organizational resources and access.

## Features

- **Incident management:** Report, edit, classify, assign, resolve and close incidents, with priority and severity levels ranging from low to critical.
- **Incident ownership:** Agents claim incidents assigned to their team using a conditional database update that prevents competing claims from both succeeding.
- **Workspace management:** Create and administer company workspaces, manage membership and verify users.
- **Team management:** Create teams, manage members and organize operational responsibilities.
- **Service catalog:** Create, update and remove operational services associated with incident management.
- **User administration:** Manage profiles, workspace membership and user roles through dedicated interfaces.
- **Pagination:** Cursor-based incident listing with configurable page sizes.
- **Authentication and authorization:** RSA-signed JWTs, BCrypt password hashing, stateless authentication and role-based access control.

## Technology Stack

| Layer | Technologies |
| --- | --- |
| Backend | Java 21, Spring Boot 4.1.1, Spring MVC |
| Security | Spring Security, OAuth2 Resource Server, Nimbus JWT, BCrypt |
| Persistence | Spring Data JPA, Hibernate, PostgreSQL 16 |
| Database migrations | Flyway |
| Frontend | React 19, TypeScript, React Router 7, CSS, Vite |
| Testing | Spring Boot Test, Spring Security Test, JUnit, Testcontainers |
| Development tools | Maven Wrapper, npm, Docker Compose, ESLint |

## Architecture

```mermaid
flowchart LR
    UI[React / TypeScript SPA] -->|REST API / Bearer JWT| SEC[Spring Security]
    SEC --> CTRL[REST Controllers]
    CTRL --> SVC[Domain Services]
    SVC --> REPO[Spring Data JPA Repositories]
    REPO --> DB[(PostgreSQL)]
    F[Flyway] --> DB
```

The backend is organized by domain, with controllers handling HTTP requests, services implementing business rules, repositories managing persistence, and DTOs defining request and response contracts. The frontend communicates with the backend through JSON REST endpoints.

### Repository Structure

```text
.
├── backend/
│   ├── pom.xml
│   ├── mvnw
│   └── src/
│       ├── main/
│       │   ├── java/com/opsflow/backend/
│       │   │   ├── auth/
│       │   │   ├── exception/
│       │   │   ├── incident/
│       │   │   ├── security/
│       │   │   ├── service/
│       │   │   ├── team/
│       │   │   ├── user/
│       │   │   └── workspace/
│       │   └── resources/
│       │       ├── application.properties
│       │       └── db/migration/
│       └── test/
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── assets/
│   │   ├── components/
│   │   └── App.tsx
│   └── package.json
└── compose.yaml
```

## Incident Workflow

```mermaid
stateDiagram-v2
    [*] --> OPEN: Report incident
    OPEN --> IN_PROGRESS: Agent claims ownership
    IN_PROGRESS --> SOLVED: Agent records solution
    OPEN --> CLOSED: Close incident
    IN_PROGRESS --> CLOSED: Close incident
```

Incidents have separate priority and severity classifications (`LOW`, `MEDIUM`, `HIGH`, `CRITICAL`). Agents must belong to the assigned team to resolve an incident, and cannot claim incidents they reported themselves. The workflow above summarizes the main lifecycle; authorization and additional business rules are enforced by the backend.

## User Roles

| Role | Purpose |
| --- | --- |
| `VISITOR` | Newly registered or unverified user |
| `EMPLOYEE` | Verified workspace member who can report incidents |
| `AGENT` | Support team member responsible for incident handling |
| `WORKSPACEADMIN` | Workspace-level administration |
| `PLATFORMADMIN` | Platform-level administration |

New accounts start as unverified visitors. Workspace verification promotes visitors to employees. The frontend exposes dedicated administration and incident-handling views according to the user's role.

## Getting Started

### Prerequisites

- Java 21
- Node.js compatible with Vite 8 and npm (for example, Node.js 24)
- Docker and Docker Compose
- OpenSSL
- Git

### 1. Clone the repository

```bash
git clone --branch main https://github.com/Abyss-V/OpsFlow_Enterprise-Incident-Management-Platform.git
cd OpsFlow_Enterprise-Incident-Management-Platform
```

### 2. Start PostgreSQL

```bash
docker compose up -d postgres
```

The Compose configuration runs PostgreSQL 16 on port `5432` with a persistent volume. The database and username are both `opsflow`. Use the database password configured in `compose.yaml` for local development, and replace development credentials for any deployed environment.

### 3. Configure RSA keys and backend environment

From the repository root, generate an RSA key pair outside the repository:

```bash
mkdir -p "$HOME/.config/opsflow"
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 \
  -out "$HOME/.config/opsflow/private.pem"
openssl pkey -in "$HOME/.config/opsflow/private.pem" -pubout \
  -out "$HOME/.config/opsflow/public.pem"
chmod 600 "$HOME/.config/opsflow/private.pem"
```

Set the environment variables in your backend terminal:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/opsflow
export DB_USER=opsflow
export DB_PASSWORD='<password from compose.yaml>'
export JWT_PUBLIC_KEY="$(cat "$HOME/.config/opsflow/public.pem")"
export JWT_PRIVATE_KEY="$(cat "$HOME/.config/opsflow/private.pem")"
```

| Variable | Description |
| --- | --- |
| `DB_URL` | PostgreSQL JDBC URL |
| `DB_USER` | Database username |
| `DB_PASSWORD` | Database password |
| `JWT_PUBLIC_KEY` | RSA public key in PEM format |
| `JWT_PRIVATE_KEY` | RSA private key in PKCS#8 PEM format |

Never commit private keys or production credentials.

### 4. Run the backend

```bash
cd backend
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd spring-boot:run` after configuring the equivalent environment variables.

The backend uses `http://localhost:8080`. Flyway applies the database migrations at startup, and Hibernate validates the resulting schema (`ddl-auto=validate`).

### 5. Run the frontend

In a separate terminal, from the repository root:

```bash
cd frontend
npm ci
npm run dev
```

Open `http://localhost:5173` (or the URL printed by Vite). The current frontend targets the backend at `http://localhost:8080`.

> Docker Compose starts the database only; the backend and frontend are started separately. Public signup creates a visitor account, not an administrator account. Administrative workflows require appropriate existing privileged accounts.

## REST API

The following table summarizes the principal endpoints. Except for login and signup, requests require a valid Bearer token and may be subject to additional role and workspace restrictions.

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/api/auth/signup` | Register an account |
| POST | `/api/auth/login` | Authenticate and receive a JWT |
| GET | `/api/users/profile` | Retrieve the authenticated user's profile |
| GET, POST | `/api/workspaces` | List or create workspaces |
| GET, PUT, DELETE | `/api/workspaces/{workspaceId}` | Retrieve, edit or remove a workspace |
| PUT | `/api/workspaces/{workspaceId}/join` | Workspace membership operation |
| GET, POST | `/api/workspaces/{workspaceId}/incidents` | List or report incidents |
| GET, PUT | `/api/workspaces/{workspaceId}/incidents/{incidentId}` | Retrieve or edit an incident |
| GET | `/api/workspaces/{workspaceId}/incidents/{incidentId}/ownership` | Retrieve ownership candidates |
| PUT | `/api/workspaces/{workspaceId}/incidents/{incidentId}/ownership/assign` | Claim incident ownership |
| POST | `/api/workspaces/{workspaceId}/incidents/{incidentId}/reclassify` | Reclassify an incident's service |
| PUT | `/api/workspaces/{workspaceId}/incidents/{incidentId}/solve` | Record a solution |
| PUT | `/api/workspaces/{workspaceId}/incidents/{incidentId}/close` | Close an incident |
| GET, POST | `/api/workspaces/{workspaceId}/teams` | List or create teams |
| GET, PUT, DELETE | `/api/workspaces/{workspaceId}/teams/{teamId}` | Manage a team |
| GET, POST | `/api/workspaces/{workspaceId}/services` | List or create services |
| GET, PUT, DELETE | `/api/workspaces/{workspaceId}/services/{serviceId}` | Manage an operational service |
| GET | `/api/workspaces/{workspaceId}/users` | List workspace users |
| PUT | `/api/workspaces/{workspaceId}/users/{userId}/verify` | Verify workspace membership |
| PUT | `/api/workspaces/{workspaceId}/users/{userId}/role` | Change a user's role |

### Authentication Example

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"user@example.com","password":"your-password"}'
```

Use the returned JWT for protected requests:

```bash
curl http://localhost:8080/api/users/profile \
  -H "Authorization: Bearer $TOKEN"
```

Incident lists accept an optional `cursor` and a `size` parameter (default `50`, allowed range `1–100`).

## Security

- Stateless Spring Security filter chain using OAuth2 Resource Server JWT validation.
- RSA private-key signing and public-key verification with Nimbus JWT.
- Access tokens expire after 15 minutes.
- BCrypt password hashing.
- Role-based access checks and workspace-specific business rules.
- Jakarta Bean Validation for request DTOs and centralized exception handling.
- The React authentication context stores the JWT in local storage and attaches it as a Bearer token to API requests.

## Testing and Build

The backend includes controller, service, repository, integration and workflow tests. PostgreSQL Testcontainers support is included for database-backed testing; keep Docker running and configure the required backend environment when running the test suite.

```bash
cd backend
./mvnw test
./mvnw clean package
```

Frontend checks and production build:

```bash
cd frontend
npm run lint
npm run build
```

Vite writes the frontend build to `dist/`.

## Author

[Abyss-V](https://github.com/Abyss-V)
