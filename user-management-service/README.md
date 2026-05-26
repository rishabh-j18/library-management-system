# LMS User Management Service

Owns staff profiles, roles, status, and the bcrypt password hash for the
**Library Management System (LMS)**. Reference: spec Sections 4.2, 5.2, 8.2.

| Property      | Value                          |
|---------------|--------------------------------|
| Port          | `8085`                         |
| Database      | H2 file — `./data/userdb`      |
| Java          | 21                             |
| Spring Boot   | 3.3.5                          |
| Spring Cloud  | 2023.0.3 (Leyton)              |
| Package       | `com.tcs.lms.usermanagement`   |

## Data model (spec 5.2)

- **users**: `id, name, email (UNIQUE), phone, address, passwordHash, status, createdAt, updatedAt, deletedAt`
- **user_roles**: `id, userId (FK→users), role` — modelled as a first-class
  `UserRole` entity (matching the spec's data model), with a unique
  `(user_id, role)` constraint making role assignment idempotent.

Status enum: `ACTIVE | INACTIVE | SUSPENDED`.

## Admin endpoints (spec USR-01 → USR-10, via Gateway, ADMIN role)

| Method | Path | Feature |
|--------|------|---------|
| POST   | `/api/admin/users` | USR-01 create |
| GET    | `/api/admin/users` | USR-02 list (paginated, `?role=&status=`) |
| GET    | `/api/admin/users/{userId}` | USR-03 get |
| PUT    | `/api/admin/users/{userId}` | USR-04 update (profile only) |
| DELETE | `/api/admin/users/{userId}` | USR-05 soft delete |
| PATCH  | `/api/admin/users/{userId}/status/activate` | USR-06 |
| PATCH  | `/api/admin/users/{userId}/status/deactivate` | USR-07 |
| PATCH  | `/api/admin/users/{userId}/status/suspend` | USR-08 |
| POST   | `/api/admin/users/{userId}/roles` | USR-09 assign role |
| DELETE | `/api/admin/users/{userId}/roles` | USR-10 remove role |

## Internal endpoints (service-to-service, not Gateway-exposed)

| Method | Path | Consumer | Returns |
|--------|------|----------|---------|
| GET | `/api/users/by-email/{email}` | Auth (login) | hash + status |
| GET | `/api/users/{userId}/credentials` | Auth (refresh/reset) | hash + status |
| GET | `/api/users/active-summary` | Analytics (USR-11) | `[{staffId,name,roles,status}]` |
| PUT | `/api/users/{userId}/password-hash` | Auth | persists new hash |

These satisfy the contracts the **Auth Service** Feign client expects.

## Soft delete

`User` carries `@SQLRestriction("deleted_at IS NULL")` (the Hibernate 6.4+
replacement for the deprecated `@Where` mentioned in spec D-12). All queries
auto-exclude soft-deleted rows; the record is preserved for audit-trail
referential integrity. USR-05 sets `deletedAt = now()`.

## Validation rules implemented

- Unique email → `409` ("Email already registered" / "Email taken by another user")
- Invalid role → `400` (must be ADMIN/LIBRARIAN/MANAGER)
- Remove last role → `400` ("User must retain at least one role")
- Delete with active issues → `409` ("User has active issue records") — see note below
- Phone (if provided) must be 10 digits; name/email/role required
- Role assignment/removal idempotent

Errors use RFC-7807 `ProblemDetail` (per `CLAUDE.md`).

## Build & run

```bash
mvn clean package
java -jar target/user-management-service-1.0.0.jar
```

Requires Eureka (`:8761`). Start this **before** Auth (spec 8.1 order).

## Design notes / known seams

1. **USR-05 active-issue check.** Determining whether a staff member has open
   issues requires the Issuance Service. `IssuanceGuard` is the seam:
   `usermgmt.issuance-check.enabled=false` (default) allows delete and logs a
   warning; set `true` and wire a Feign client to `lb://issuance-service` once
   Issuance exists. When enabled-but-unwired it fails safe (blocks delete).

2. **USR-02 role filter.** `?status=` uses a paged repository query. `?role=`
   (alone or combined with `?status=`) resolves matching user ids from the
   junction table and pages in-memory over the result. For the training data
   volumes this is fine; at large scale this would be replaced with a single
   join query for DB-side pagination.
