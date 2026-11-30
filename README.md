# Team Task Tracker

A full stack task management application for organizing projects, managing project members, and tracking tasks by status and priority. The frontend is a Vue single page application; the backend exposes a secured REST API backed by PostgreSQL.

## Contents

- [Features](#features)
- [Technology stack](#technology-stack)
- [Application structure](#application-structure)
- [Prerequisites](#prerequisites)
- [Configuration](#configuration)
- [Run locally](#run-locally)
- [Frontend](#frontend)
- [Backend](#backend)
- [API overview](#api-overview)
- [Database and migrations](#database-and-migrations)
- [Testing and quality](#testing-and-quality)
- [Troubleshooting](#troubleshooting)

## Features

- Browse a dashboard, projects, project details, tasks, task details, and members.
- Create and update users, projects, project memberships, and tasks.
- Track task status and priority.
- Authenticate through Keycloak using OpenID Connect; the API validates bearer JWTs as an OAuth2 resource server.
- Scope user and project data through backend services.

## Technology stack

| Area | Technology | Use |
| --- | --- | --- |
| Frontend | Vue 3, TypeScript | Component based single page application |
| Frontend build/dev server | Vite | Local development and production bundle |
| Routing and state | Vue Router, Pinia | Navigation and shared application state |
| Authentication | keycloak-js | Browser side Keycloak integration |
| Backend | Java 21, Spring Boot 4.1.2 | REST API and application services |
| Persistence | Spring Data JPA / Hibernate | Relational persistence and ORM |
| Database | PostgreSQL 15 | Persistent application data |
| Schema migrations | Flyway | Versioned SQL migrations |
| API security | Spring Security OAuth2 Resource Server | JWT validation and endpoint security |
| Identity provider | Keycloak 24.0.1 | Login and token issuance |
| Local infrastructure | Docker Compose | PostgreSQL and Keycloak services |
| Frontend tests/tools | Vitest, Vue Test Utils, ESLint, Oxlint, Prettier | Unit tests and code quality |
| Backend tests | Spring Boot Test, H2 | Service, repository, and controller tests |

## Application structure

```text
.
├── backend/tasktracker/                 # Spring Boot API
│   └── src/main/java/com/example/tasktracker/
│       ├── controller/                  # REST endpoints
│       ├── service/                     # Business logic and access scoping
│       ├── repository/                  # JPA data access
│       ├── model/                       # Entities and enums
│       ├── dto/                          # Request and response models
│       ├── mapper/                       # Entity/DTO conversion
│       └── config/                       # Security and provisioning configuration
├── frontend/tasktracker-frontend/       # Vue + TypeScript application
│   └── src/
│       ├── views/                        # Page views
│       ├── components/                   # Reusable UI components
│       ├── layouts/                      # Shared page layouts
│       ├── stores/                       # Pinia state stores
│       ├── services/                     # API and auth operations
│       ├── api/                          # HTTP client
│       └── router/                       # Vue Router setup
└── docker-compose.yml                   # PostgreSQL and Keycloak
```

## Prerequisites

- Git
- Docker Engine and Docker Compose plugin
- Java 21
- Node.js 22.18+ (or 24.12+) and npm
- A Keycloak realm and client configured for this application (details below)

## Configuration

Create a `.env` file in the repository root for Docker Compose. Do not commit secrets.

```dotenv
POSTGRES_DB=tasktracker_db
POSTGRES_USER=postgres
POSTGRES_PASSWORD=change-me
DB_PORT=5432
KEYCLOAK_ADMIN=admin
KEYCLOAK_ADMIN_PASSWORD=change-me
KEYCLOAK_PORT=8180
```

The backend reads these database settings from the environment. It defaults to port `8081` and expects Keycloak's issuer at `http://localhost:8180/realms/tasktracker` with the `account` audience. Configure Keycloak at that address with a `tasktracker` realm and the appropriate browser client/redirect URLs for `http://localhost:5173`. Frontend Keycloak settings are initialized in `frontend/tasktracker-frontend/src/services/authService.ts`; adjust them there if your realm, client, or server URL differs.

Frontend API requests are defined through the HTTP client in `frontend/tasktracker-frontend/src/api/httpClient.ts`. Set its API base URL to match the backend host/port when running outside the defaults.

## Run locally

1. Start PostgreSQL and Keycloak:

   ```bash
   docker compose up -d
   ```

2. Configure Keycloak as described above and create/configure the frontend client and users.

3. Start the backend (from the repository root):

   ```bash
   cd backend/tasktracker
   ./mvnw spring-boot:run
   ```

   On Windows use `mvnw.cmd spring-boot:run`. The API listens on `http://localhost:8081` by default. Flyway applies the SQL migrations at startup.

4. Start the frontend in a second terminal:

   ```bash
   cd frontend/tasktracker-frontend
   npm install
   npm run dev
   ```

   Open the Vite URL, normally `http://localhost:5173`.

Stop the containers with `docker compose down`. To also remove persisted local database and Keycloak data, use `docker compose down -v`.

## Frontend

The Vue application uses Vue Router for pages and Pinia stores for user, task, project, membership, authentication, and notification state. Views cover the dashboard, login, users, projects, project details, tasks, task details, and members. Service modules encapsulate API calls; `keycloak-js` handles browser authentication. Vite serves the app during development and builds static assets for deployment.

Useful commands (run from `frontend/tasktracker-frontend`):

```bash
npm run dev          # Start development server
npm run build        # Type check and create production build
npm run preview      # Preview production build
npm run test:unit    # Run unit tests
npm run lint         # Run lint fixes
npm run format       # Format src files
```

## Backend

The backend follows a controller/service/repository structure. Controllers expose REST resources, services hold business rules and access checks, repositories use Spring Data JPA, and DTOs separate API payloads from persistence entities. Bean validation checks incoming requests; a global exception handler provides consistent error responses. Spring Security validates JWT bearer tokens against the configured Keycloak issuer. User provisioning and scope services support associating authenticated users with application data.

Useful commands (run from `backend/tasktracker`):

```bash
./mvnw spring-boot:run   # Run the API
./mvnw test              # Run backend tests
./mvnw package           # Build the application
```

## API overview

The API base URL defaults to `http://localhost:8081`. Resource controllers are located under `src/main/java/com/example/tasktracker/controller`:

| Resource | Controller | Typical operations |
| --- | --- | --- |
| Users | `UserController` | Create, read, update users |
| Projects | `ProjectController` | Create, list, read, update projects |
| Project members | `ProjectMemberController` | Add/list/remove project membership |
| Tasks | `TaskController` | Create, list, read, update tasks |

Requests to secured endpoints must include `Authorization: Bearer <access-token>`. See controller request mappings and DTO classes for the exact routes, fields, validation rules, and pagination parameters. Pagination defaults to 5 records per page and allows up to 100.

## Database and migrations

PostgreSQL is the application database. Hibernate validates the schema at startup (`ddl-auto=validate`); it does not create or update tables. Flyway owns schema changes, with migrations in `backend/tasktracker/src/main/resources/db/migration` (`V1__init_schema.sql` and subsequent versioned scripts). Add schema changes as a new migration rather than relying on ORM auto-generation.

## Testing and quality

Backend tests live under `backend/tasktracker/src/test` and use Spring Boot Test, security test support, and H2 where applicable. Frontend unit tests use Vitest and Vue Test Utils. Run the commands listed in the Frontend and Backend sections from their respective directories.

## Troubleshooting

- **Database connection fails:** check that the Compose PostgreSQL container is healthy, `.env` values match the backend environment, and the configured port is available.
- **JWT issuer/401 errors:** confirm Keycloak is reachable on port `8180`, the `tasktracker` realm exists, and its issuer exactly matches the backend `issuer-uri`.
- **Browser API/CORS errors:** ensure the frontend origin matches the backend CORS allowlist (`http://localhost:5173`) and that the API base URL is correct.
- **Schema validation fails:** verify all Flyway migrations have run and avoid manual schema changes that conflict with the migration history.
