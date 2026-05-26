# LMS Catalogue Service

Owns the physical library inventory for the **Library Management System (LMS)**.
Reference: spec Sections 4.3, 5.3, 8.2.

| Property      | Value                          |
|---------------|--------------------------------|
| Ports         | `8081` and `8082` (load-balanced) |
| Database      | H2 file — `./data/cataloguedb` (shared) |
| Java          | 21                             |
| Spring Boot   | 3.3.5                          |
| Spring Cloud  | 2023.0.3 (Leyton)              |
| Package       | `com.tcs.lms.catalogue`        |

## Six modules, one process, one database (spec D-03)

| Module | Feature | Base path |
|--------|---------|-----------|
| Book | CAT-01 | `/api/books` |
| Metadata | CAT-02 | `/api/metadata` |
| Inventory | CAT-03 | `/api/inventory` |
| Copies | CAT-04 | `/api/copies` |
| Category | CAT-05 | `/api/category` |
| Author | CAT-06 | `/api/author` |
| (Search) | CAT-07 | `/api/books/search`, `?status=`, `?name=` |
| (LB demo) | CAT-08 | `/api/catalogue/instance` |

The **Book module coordinates** the others: creating a book cascades to metadata
creation, category resolution, author creation, and inventory init. `GET /api/books/{id}`
returns the aggregated `BookResponseDTO` (book + category + metadata + authors +
inventory + copies count).

## Data model (spec 5.3)

`books`, `book_authors`, `authors`, `categories`, `metadata`, `inventory`, `copies` —
all implemented as separate entities. Soft delete via `deletedAt` +
`@SQLRestriction("deleted_at IS NULL")` (Hibernate 6.4+ replacement for `@Where`).

## Key business rules implemented

- **ISBN unique** → `409 ISBN already registered`
- **Delete book** blocked if any copy is `ISSUED` → `409 Book has active issued copies`; cascades soft-delete to metadata
- **Delete category** blocked if books exist → `409`
- **Delete copy** blocked if `ISSUED` → `409`
- **Copy status transitions** validated against CAT-04's allowed set → `400` on illegal transition
- **Inventory auto-sync**: adding a copy increments total+available; status changes move counts between buckets; deletion decrements. Manual override via `PUT /api/inventory/{id}` (Admin).

Errors use RFC-7807 `ProblemDetail` (per `CLAUDE.md`).

## Internal endpoints (called by other services)

- `GET /api/books/exists/{id}` — existence check (Issuance)
- `POST /api/copies/return/{copyId}` — mark returned (Issuance)
- `PUT /api/copies` with `{id, status: ISSUED}` — flip on issue (Issuance)

## Build & run (two instances for load balancing)

```bash
mvn clean package

# Instance 1 (port 8081)
java -jar target/catalogue-service-1.0.0.jar

# Instance 2 (port 8082) — same jar, different port
java -jar target/catalogue-service-1.0.0.jar --server.port=8082
```

Verify load balancing through the Gateway:
```
GET http://localhost:8080/api/catalogue/instance   # alternates 8081 / 8082
```

## Load-balancing design notes

1. **Shared H2 file** (`AUTO_SERVER=TRUE`). Both instances open the same
   `./data/cataloguedb`. The first JVM starts an embedded H2 TCP server; the
   second connects as a client. Without `AUTO_SERVER`, the second instance
   would fail with a file-lock error.
2. **Distinct Eureka registration.** `eureka.instance.instance-id` includes the
   port so the two instances register as separate entries; otherwise the load
   balancer would only ever see one. The Gateway's `lb://catalogue-service`
   then round-robins.

## Known seam

- The spec lists `language/pageCount/price/rating` on **both** Book and
  Metadata. Both are populated on create; **Metadata is treated as the
  authoritative source** and is what `BookResponseDTO.metadata` returns. If you
  want a single source of truth, drop those columns from `Book` and keep them
  only on `Metadata`.
