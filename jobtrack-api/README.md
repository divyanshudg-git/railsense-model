# JobTrack API

JobTrack is a multi-user backend for tracking job applications. It is built with Java 21, Spring Boot, PostgreSQL, Flyway, and stateless JWT authentication.

## Features

- Email/password registration and login with BCrypt password hashing and short-lived HS256 access tokens.
- Owner-scoped job application CRUD; a user cannot read, change, or delete another user's records.
- Filtered and paginated lists with stable sorting and a maximum page size of 100.
- Request validation, structured error responses, indexed PostgreSQL tables, and Flyway schema migrations.
- Docker image and Docker Compose setup for the API and PostgreSQL.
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

Run `./mvnw test` (Windows: `mvnw.cmd test`). The test profile uses an in-memory H2 database; deployments use PostgreSQL and run the Flyway migration at startup.

## Deployment configuration

Set `SPRING_DATASOURCE_URL` to a JDBC PostgreSQL URL, plus `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, and a randomly generated `APP_JWT_SECRET` of at least 32 UTF-8 bytes. Never use the local Compose defaults in a public deployment. The root `vercel.json` selects Vercel's container runtime; the project directory is the Vercel root directory.
