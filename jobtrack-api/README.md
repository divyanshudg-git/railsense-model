# JobTrack API

JobTrack is a multi-user backend for tracking job applications. It is built with Java 21, Spring Boot, PostgreSQL, Flyway, and stateless JWT authentication.

## Features

- Email/password registration and login with BCrypt password hashing and short-lived HS256 access tokens.
- Owner-scoped job application CRUD; a user cannot read, change, or delete another user's records.
- Filtered and paginated lists with stable sorting and a maximum page size of 100.
- Request validation, structured error responses, indexed PostgreSQL tables, and Flyway schema migrations.
- Docker image and Docker Compose setup for the API and PostgreSQL.
- OpenAPI 3 specification and public Swagger UI at `/v3/api-docs` and `/swagger-ui/index.html`.
- MockMvc integration tests for registration, authentication, filtering, pagination, validation, and owner isolation.

## Run with Docker Compose

```sh
docker compose up --build
```

The API is available at `http://localhost:8080`; health is at `/actuator/health`.

## API

- `POST /api/auth/register` and `POST /api/auth/login`: `{"email":"you@example.com","password":"a-long-password"}`
- `POST /api/applications`: create a record with `company`, `roleTitle`, `status`, and ISO `appliedAt`; `jobUrl` and `notes` are optional.
- `GET /api/applications?page=0&size=20&status=APPLIED&sort=appliedAt,desc`
- `GET`, `PUT`, and `DELETE /api/applications/{id}`
- `GET /actuator/health`

Protected routes require `Authorization: Bearer <accessToken>`. Allowed statuses: `SAVED`, `APPLIED`, `OA`, `INTERVIEW`, `OFFER`, `REJECTED`, and `WITHDRAWN`.

## Tests

Run `./mvnw test` (Windows: `mvnw.cmd test`). Tests and the Render demo use in-memory H2; Docker Compose and persistent deployments use PostgreSQL and run the Flyway migration at startup.

## Render demo deployment

The included `render.yaml` deploys the API from this directory with the `demo` profile. This profile uses in-memory H2 and is for a live demonstration only: application data disappears whenever the free service restarts, redeploys, or spins down. The Swagger UI is public; application endpoints still require a bearer token. Render prompts for `APP_JWT_SECRET`, which must be a random value of at least 32 UTF-8 bytes. No hosted database is provisioned.

For a persistent deployment, set `SPRING_DATASOURCE_URL` to a PostgreSQL JDBC URL, plus `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, and a randomly generated `APP_JWT_SECRET` of at least 32 UTF-8 bytes. Never use the local Compose defaults in a public deployment. The root `vercel.json` selects Vercel's container runtime; the project directory is the Vercel root directory.

