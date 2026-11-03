# OpsFlow — Backend

Java/Spring Boot REST API for the OpsFlow incident management platform. This module handles identity, workspace access, team and service management, incident workflows, and PostgreSQL persistence.

[← Project overview](../README.md) · [Frontend documentation](../frontend/README.md)

## Stack

- **Java 21 / Spring Boot 4.1.1** — REST endpoints, dependency injection, validation, services.
- **Spring Security** — stateless JWT bearer authentication and method-level authorization.
- **Spring Data JPA / Hibernate** — persistence, relationships, and optimistic locking.
- **PostgreSQL + Flyway** — relational storage and versioned database schema migrations.
- **JUnit / Spring Boot Test / MockMvc / Testcontainers** — automated tests, including PostgreSQL-backed tests.
- **Maven Wrapper + Docker** — repeatable builds and deployment.

## Domain modules

| Package | Responsibility |
| --- | --- |
| `auth` | Signup, login, password hashing, JWT issuance |
| `security` | RSA JWT encoder/decoder, authorization, CORS |
| `user` | Profiles, roles, user lifecycle |
| `workspace` | Workspace creation, membership, verification |
| `team` | Teams and team membership |
| `service` | Operational service catalog and responsible teams |
| `incident` | Reporting, ownership, reassignment, resolution, closure, pagination |
| `exception` | Domain exceptions and HTTP error handling |

The API uses controllers for HTTP endpoints, services for business rules, repositories for data access, and entities/response models for persistence and API data.

## Run locally

### Requirements

Java 21, Docker + Compose, and OpenSSL. The repository includes `./mvnw`.

From the repository root, start PostgreSQL:

```bash
docker compose up -d postgres
```

Generate a local RSA key pair:

```bash
mkdir -p .local-secrets
chmod 700 .local-secrets
umask 077
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out .local-secrets/private.pem
openssl pkey -in .local-secrets/private.pem -pubout -out .local-secrets/public.pem

export JWT_PRIVATE_KEY="file:$PWD/.local-secrets/private.pem"
export JWT_PUBLIC_KEY="file:$PWD/.local-secrets/public.pem"
```

Keep the exported variables in the same terminal, then run:

```bash
cd backend
./mvnw spring-boot:run
```

**Local defaults** in `src/main/resources/application.properties`:

| Property | Default |
| --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/opsflow` |
| `DB_USER` | `opsflow` |
| `DB_PASSWORD` | `opsflow` — local development only |
| `FRONTEND_ORIGIN` | `http://localhost:5173` |
| `JWT_PRIVATE_KEY` | Required resource path |
| `JWT_PUBLIC_KEY` | Required resource path |

The API starts on `http://localhost:8080` unless you override the server port. Flyway runs the SQL migrations under `src/main/resources/db/migration/` during startup; Hibernate uses `ddl-auto=validate` rather than creating tables automatically.

## Authentication and authorization

- `POST /api/auth/signup` creates a **VISITOR** account.
- `POST /api/auth/login` returns a **raw JWT string** in the response body.
- Use the returned token as `Authorization: Bearer <token>`.
- Tokens are signed with an RSA private key and verified using the matching RSA public key.
- The login service sets JWT expiration to **900 seconds (15 minutes)**.
- User passwords are hashed with **BCrypt**.
- Roles defined in source: `VISITOR`, `EMPLOYEE`, `AGENT`, `WORKSPACEADMIN`, `PLATFORMADMIN`.

Example login (use credentials for a locally registered account):

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"person@example.com","password":"your-password"}'
```

A token authenticates a request but does **not** grant permission for every workspace or operation. Controllers and service methods enforce role and workspace rules. There is no public endpoint that grants platform-admin access to a newly registered visitor.

## API overview

| Area | Selected endpoints |
| --- | --- |
| Authentication | `POST /api/auth/signup`, `POST /api/auth/login` |
| Current account | `GET /api/users/profile` |
| Workspaces | `GET/POST /api/workspaces`, `GET/PUT/DELETE /api/workspaces/{workspaceId}` |
| Membership | `PUT /api/workspaces/{workspaceId}/join`, member verification/removal endpoints |
| Teams | `GET/POST /api/workspaces/{workspaceId}/teams`, edit/delete/member endpoints |
| Services | `GET/POST /api/workspaces/{workspaceId}/services`, edit/delete endpoints |
| Incidents | `GET/POST /api/workspaces/{workspaceId}/incidents`, detail and edit endpoints |
| Ownership | `GET .../ownership`, `PUT .../ownership/assign` |
| Workflow | `POST .../reclassify`, `PUT .../solve`, `PUT .../close` |

For complete HTTP methods, payloads, and authorization, consult the corresponding `*Controller.java` classes and request DTOs. Not every route is accessible to every role.

### Incident data and pagination

Creating an incident accepts a request containing `title`, `description`, `severity`, and the `service` UUID (subject to authorization and domain validation). The backend associates the incident with its workspace and responsible team.

The incident list endpoints support cursor pagination:

```http
GET /api/workspaces/{workspaceId}/incidents?size=50
GET /api/workspaces/{workspaceId}/incidents?size=50&cursor=<nextCursor>
```

The response contains an `items` array and `nextCursor`, which is `null` when no further page is available. The service validates page sizes between **1 and 100**. Ordering uses `created_at DESC, id DESC`.

Incident status values are `OPEN`, `IN_PROGRESS`, `SOLVED`, and `CLOSED`. The entity includes a JPA `@Version` column, while ownership claims use a conditional database update to reduce competing claims.

## Tests

```bash
cd backend
./mvnw clean test
```

Some tests use **Testcontainers PostgreSQL**, so a running Docker daemon is required. The test suite contains controller, service, repository, workflow, and application-context tests.

The GitHub Actions backend workflow uses Java 21 and generates **temporary RSA test keys** under the runner's temporary directory before executing the same Maven test command.

## Docker

From the repository root:

```bash
docker build -t opsflow-backend:local ./backend
```

`backend/Dockerfile` builds the application in a Java 21 JDK stage and runs the JAR in a Java 21 JRE stage as non-root UID `10001`. The image does not contain database credentials or JWT keys; supply them at runtime through environment variables and mounted secrets.

## Production configuration

Production uses the `prod` profile:

```dotenv
SPRING_PROFILES_ACTIVE=prod
DB_URL=jdbc:postgresql://YOUR_HOST/YOUR_DATABASE?sslmode=require
DB_USER=YOUR_DATABASE_USER
DB_PASSWORD=YOUR_DATABASE_PASSWORD
JWT_PRIVATE_KEY=file:/etc/secrets/private.pem
JWT_PUBLIC_KEY=file:/etc/secrets/public.pem
FRONTEND_ORIGIN=https://YOUR_FRONTEND_HOST
```

The `file:` variables point to **PEM files**, not literal PEM text. Preserve the full `BEGIN ... KEY` and `END ... KEY` lines when supplying secret files. Ensure `src/main/resources/application-prod.properties` contains `spring.datasource.url=${DB_URL}`; it must not contain a literal placeholder test value.

On Render, use the Docker runtime with root directory `backend`, configure the variables under **Environment**, add the two key files under **Secret Files**, and deploy the desired Git branch. Use an exact frontend origin without a trailing `/` for CORS.

### Security notes

- Never commit `private.pem`, actual database passwords, or `.env` secrets.
- Rotate any credentials that have been publicly disclosed.
- Use a separate RSA key pair for local development, CI, and production.
- Only the signup and login endpoints are public in the Spring Security filter configuration; other requests normally require authentication.
