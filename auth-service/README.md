# LMS Auth Service

Authentication service for the **Library Management System (LMS)**.
Issues and validates JWTs. Reference: `LMS_Final_Concept_Specification.md` — Section 4.1, 5.1, 8.2.

| Property      | Value                        |
|---------------|------------------------------|
| Port          | `8084`                       |
| Database      | H2 file — `./data/authdb`    |
| Java          | 21                           |
| Spring Boot   | 3.3.5                        |
| Spring Cloud  | 2023.0.3 (Leyton)            |
| Package       | `com.tcs.lms.auth`           |

## What it owns (and doesn't)

Auth owns only the **token tables** (`refresh_token`, `password_reset_token`).
It does **not** store staff records or password hashes — those live in the
**User Management Service**, which Auth calls over `lb://user-management-service`
via OpenFeign.

## Endpoints (spec 4.1)

| Method | Path | Public? | Feature |
|--------|------|---------|---------|
| POST | `/api/auth/login` | yes | AUTH-01 |
| POST | `/api/auth/refresh` | yes | AUTH-02 |
| GET  | `/api/auth/validate` | token | AUTH-03 (Gateway calls this) |
| POST | `/api/auth/logout` | token | AUTH-04 |
| PUT  | `/api/auth/change-password` | token | AUTH-05 |
| POST | `/api/auth/reset-password` | ADMIN | AUTH-06 |
| POST | `/api/auth/reset-password/confirm` | yes | AUTH-06 |

## Tokens

- **Access token**: JWT, HS256, 15 min, claims = subject (`staffId`) + `role`.
- **Refresh token**: opaque UUID, 7 days, stored + revocable. **Not rotated**
  on refresh (reused until its own expiry, per spec AUTH-02).

## Build & run

```bash
mvn clean package
java -jar target/auth-service-1.0.0.jar
```

Requires Eureka (`:8761`) and User Management (`:8085`) to be up for full
functionality. Login/refresh/change-password call User Management.

## Configuration you must set in production

```properties
# Base64, >= 256 bits, SHARED by every service that verifies these tokens.
JWT_SECRET=<your-base64-secret>
```

The default in `application.properties` is **dev-only**. All token-verifying
services must use the same secret.

## Integration contracts this service depends on

User Management must expose these internal routes (consumed via Feign):

| Route | Purpose |
|-------|---------|
| `GET /api/users/by-email/{email}` | login credential lookup — must return `passwordHash` + `status` |
| `GET /api/admin/users/{userId}` | fetch for refresh / reset |
| `PUT /api/users/{userId}/password-hash` | persist new hash (Auth owns hashing, User Mgmt owns storage) |

## Verify

| What        | URL                                       |
|-------------|-------------------------------------------|
| Swagger     | http://localhost:8084/swagger-ui.html     |
| H2 console  | http://localhost:8084/h2-console          |
| Health      | http://localhost:8084/actuator/health     |

Error responses use RFC-7807 `ProblemDetail` (per `CLAUDE.md`).
