# LMS Issuance Service

Owns the book borrowing lifecycle for the **Library Management System (LMS)**.
Reference: spec Sections 4.4, 5.4, 7, 8.2.

| Property      | Value                          |
|---------------|--------------------------------|
| Port          | `8083`                         |
| Database      | H2 file — `./data/issuancedb`  |
| Java          | 21                             |
| Spring Boot   | 3.3.5                          |
| Spring Cloud  | 2023.0.3 (Leyton)              |
| Package       | `com.tcs.lms.issuance`         |

## Data model (spec 5.4)

- **issue_record**: copy/book/staff, issue/due/return dates, status, fine,
  creditsApplied, finalFineAmount, finePaid + date.
- **audit_log**: append-only event trail (never updated/deleted).

## Endpoints (spec ISS-01 → ISS-12)

| Method | Path | Feature |
|--------|------|---------|
| POST | `/api/issue` | ISS-01 issue (`{copyId}`, staffId from `X-Staff-Id`) |
| POST | `/api/issue/return` | ISS-02 return + fine |
| POST | `/api/issue/{id}/apply-credits` | ISS-03 apply credits (manual) |
| PUT  | `/api/issue/{id}/pay-fine` | ISS-04 mark fine paid |
| GET  | `/api/issue/{id}/preview-fine` | ISS-05 preview |
| GET  | `/api/issue/issued` `/returned` `/all` | ISS-06 |
| GET  | `/api/issue/member/{staffId}` `/all` | ISS-07 |
| GET  | `/api/issue/{id}/fine` | ISS-08 fine details |
| GET  | `/api/issue/overdue` | ISS-09 |
| GET  | `/api/issue/all?status=&staffId=&from=&to=` | ISS-10 filters |
| GET  | `/api/audit` | ISS-11 audit log (paginated) |
| GET  | `/api/issue/fines`, `/api/issue/staff-summary` | ISS-12 report data |

## Issue / return flow

**Issue (ISS-01):** verify copy is `AVAILABLE` via Catalogue → create `IssueRecord`
(`dueDate = issueDate + 14`) → flip copy → `ISSUED` → audit `BOOK_ISSUED`.

**Return (ISS-02):** find open record → `fine = max(0, (returnDate - dueDate) × ₹5)`
→ set `RETURNED` → flip copy → `AVAILABLE` → audit `BOOK_RETURNED`. If a fine is
due and credits exist, the response includes `availableCredits` / `applicableCredits`
so the Librarian can choose to apply them (manual, per D-06).

**Credits (ISS-03):** Librarian confirms → deduct via Analytics →
`finalFineAmount = fineAmount − creditsApplied` → audit `CREDITS_APPLIED`.

## Downstream contracts (Feign, spec Section 7)

Catalogue (`lb://catalogue-service`):
- `GET /api/copies/{id}`, `PUT /api/copies`, `POST /api/copies/return/{copyId}`, `GET /api/books/exists/{id}`

Analytics (`lb://analytics-service`):
- `GET /api/analytics/credits/{staffId}`, `POST /api/analytics/credits/{staffId}/deduct`

If Analytics is unavailable on return, the service proceeds **without** offering
credits rather than failing the return (credits are an enhancement).

## Build & run

```bash
mvn clean package
java -jar target/issuance-service-1.0.0.jar
```

Requires Eureka (`:8761`), Catalogue (`:8081`/`:8082`) for issue/return. Analytics
(`:8086`) is optional for the credits path.

## Closes the USR-05 seam

User Management's soft-delete rule ("blocked if user has active issue records")
needs an Issuance check. This service exposes:

```
GET /api/issue/member/{staffId}/has-active   ->  { "exists": true|false }
```

To activate it in User Management: set `usermgmt.issuance-check.enabled=true` and
wire a Feign client to `lb://issuance-service` calling this route.
