# TaskBoard API

A personal task and label management REST API built with Spring Boot. Each user
manages their own tasks and labels behind JWT-based authentication, with
filtering, pagination, CSV export, and scheduled deadline reminders.

## Tech Stack

| Area           | Technology                                   |
|----------------|----------------------------------------------|
| Language       | Java 21 (runs on 21+)                         |
| Framework      | Spring Boot 4.1.0                             |
| Security       | Spring Security + JWT (JJWT), BCrypt          |
| Persistence    | Spring Data JPA / Hibernate                   |
| Database       | H2 (in-memory, dev) — Flyway wired but disabled |
| API Docs       | springdoc-openapi (Swagger UI)               |
| Validation     | Jakarta Bean Validation                       |
| Build          | Maven (`mvnw` wrapper), Lombok                |

## Features

- **Authentication** — register / login, stateless JWT (HS384), BCrypt-hashed passwords.
- **Ownership protection** — every query is scoped to the authenticated user; you can only see and modify your own tasks and labels.
- **Tasks** — CRUD, status workflow (`TODO → IN_PROGRESS → BLOCKED → DONE`), deadlines, label assignment, soft delete.
- **Search** — filter by status, label, deadline range, and keyword, with pagination and sorting.
- **Labels** — CRUD, unique name per user, hex-color validation, soft delete.
- **CSV export** — export completed (`DONE`) tasks as CSV.
- **Deadline reminders** — scheduled job logs tasks whose deadline is within 24 hours.
- **OpenAPI / Swagger UI** — interactive API documentation with JWT authorize support.

## Getting Started

### Prerequisites
- JDK 21 or newer
- No local database needed (uses in-memory H2)

### Run

```bash
./mvnw spring-boot:run
```

The app starts on **http://localhost:8080**.

> Run only one instance at a time. `spring-boot-devtools` is enabled, so saving a
> file auto-restarts the app — starting a second copy (e.g. from the IDE *and* the
> terminal) causes a `Port 8080 already in use` error.

### Explore the API
- **Swagger UI:** http://localhost:8080/swagger-ui/index.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs
- **H2 console:** http://localhost:8080/h2-console
  (JDBC URL `jdbc:h2:mem:taskboard`, user `sa`, empty password)

## API Overview

All `/api/tasks/**` and `/api/labels/**` endpoints require a
`Authorization: Bearer <token>` header. `/api/auth/**` and the Swagger endpoints
are public.

### Auth

| Method | Path                 | Body                              | Result                         |
|--------|----------------------|-----------------------------------|--------------------------------|
| POST   | `/api/auth/register` | `{ email, password, fullname }`   | `201` `{ token, email, fullname }` |
| POST   | `/api/auth/login`    | `{ email, password }`             | `200` `{ token, email, fullname }` |

### Tasks

| Method | Path                        | Notes                                                        |
|--------|-----------------------------|-------------------------------------------------------------|
| POST   | `/api/tasks`                | Create. Body: `{ title, description?, deadline?, labelIds? }` |
| GET    | `/api/tasks/{id}`           | Get one owned task                                          |
| GET    | `/api/tasks`                | Search + paginate (see params below)                        |
| PUT    | `/api/tasks/{id}`           | Update fields                                               |
| PATCH  | `/api/tasks/{id}/status`    | Body: `{ status }` (`TODO` \| `IN_PROGRESS` \| `BLOCKED` \| `DONE`) |
| DELETE | `/api/tasks/{id}`           | Soft delete (`204`)                                         |
| GET    | `/api/tasks/export/csv`     | CSV export of **`DONE`** tasks only                         |

**Search query parameters** (`GET /api/tasks`):
`status`, `labelId`, `deadlineFrom`, `deadlineTo` (ISO date-time), `keyword`,
`page`, `size`, `sort` (e.g. `sort=createdAt,desc`). Defaults: `size=10`,
sorted by `createdAt` descending.

### Labels

| Method | Path                | Notes                                             |
|--------|---------------------|---------------------------------------------------|
| POST   | `/api/labels`       | Create. Body: `{ name, color? }` (`color` = `#RRGGBB`) |
| GET    | `/api/labels`       | List owned labels (sorted by name)                |
| PUT    | `/api/labels/{id}`  | Update                                            |
| DELETE | `/api/labels/{id}`  | Soft delete (`204`)                               |

## Example: end-to-end with curl

```bash
# 1. Register (returns a JWT)
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"me@example.com","password":"secret123","fullname":"Me"}' \
  | python -c "import sys,json;print(json.load(sys.stdin)['token'])")

# 2. Create a task
curl -s -X POST http://localhost:8080/api/tasks \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"title":"Write docs","description":"README"}'

# 3. Mark it DONE so it appears in the CSV export
curl -s -X PATCH http://localhost:8080/api/tasks/1/status \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"status":"DONE"}'

# 4. Export completed tasks
curl -s http://localhost:8080/api/tasks/export/csv \
  -H "Authorization: Bearer $TOKEN"
```

> **Note:** the CSV export only includes tasks with status `DONE`. A newly
> created task defaults to `TODO` and will not appear until you mark it `DONE`.

## Configuration

Key settings in `src/main/resources/application.properties`:

```properties
# Database (in-memory H2 — data is wiped on every restart)
spring.datasource.url=jdbc:h2:mem:taskboard;DB_CLOSE_DELAY=-1
spring.jpa.hibernate.ddl-auto=update
spring.flyway.enabled=false

# JWT (dev secret — override via environment variable in production)
jwt.secret=<base64-encoded secret, >= 32 bytes>
jwt.expiration-ms=86400000
```

## Notes & Next Steps

- **In-memory data:** H2 runs in memory, so all data is lost on restart. For
  persistence, switch to PostgreSQL or H2 file mode.
- **Flyway:** the dependency and `db/migration` folder exist but Flyway is
  disabled and the schema is currently managed by Hibernate (`ddl-auto=update`).
  For production, add migrations and set `spring.flyway.enabled=true` with
  `ddl-auto=validate`.
- **Secrets:** the JWT secret in `application.properties` is a development
  placeholder — supply it via an environment variable or secret manager in
  production.

## Project Structure

```
src/main/java/com/example/taskboard/
├── config/       # Security & OpenAPI configuration
├── controller/   # REST controllers (Auth, Task, Label)
├── dto/          # Request/response records
├── entity/       # JPA entities (User, Task, Label, TaskStatus)
├── exception/    # Custom exceptions + global handler
├── repository/   # Spring Data JPA repositories
├── security/     # JWT service, filter, user details
├── service/      # Business logic
└── spec/         # JPA Specifications for task search
```
