# LMS Analytics Service

Batch-computes analytics for the **Library Management System (LMS)** and serves
the Spotlight widget, staff credits, punctuality scores, and trend reports.
Reference: spec Sections 4.5, 5.5, 7, 8.2.

| Property      | Value                            |
|---------------|----------------------------------|
| Port          | `8086`                           |
| Database      | H2 file — `./data/analyticsdb`   |
| Java          | 21                               |
| Spring Boot   | 3.3.5                            |
| Spring Cloud  | 2023.0.3 (Leyton)                |
| Package       | `com.tcs.lms.analytics`          |

## Architecture: compute nightly, read instantly (spec D-08)

The service **never fans out to other services on a user request**. A
`@Scheduled` job (`AnalyticsScheduler.nightlyJob` → `AnalyticsComputeService.runNightlyAnalytics()`)
pulls raw data from Issuance, Catalogue, and User Management via Feign, computes
all statistics, and writes them into `analytics-db`. Every read endpoint then
serves from those pre-aggregated tables — which is what lets the Spotlight widget
load in milliseconds.

```
            ┌─ lb://issuance-service        (issues, fines, overdue, staff summary)
nightly ────┼─ lb://catalogue-service       (inventory, categories)
@Scheduled  └─ lb://user-management-service (active staff: names, roles)
                         │
                         ▼
                   analytics-db  ──►  read endpoints (AN-01..AN-09)
```

Cron is `analytics.scheduler.cron` (default `0 0 0 * * *`). Set
`analytics.scheduler.run-on-startup=true` for a best-effort warm-up run at boot
(handy for demos). Each downstream pull is isolated — one failing source logs and
is skipped rather than aborting the whole run.

## Data model (spec 5.5)

9 entities: `WeeklyBookStats`, `WeeklyStaffStats`, `StaffPunctualityStats`,
`StaffCredits`, `CategoryTrendStats`, `FineStats`, `InventoryHealthStats`,
`OverdueTrendStats`, `StaffActivitySummary`.

## Endpoints (spec AN-01 → AN-10)

| Method | Path | Feature |
|--------|------|---------|
| GET  | `/api/analytics/spotlight` | AN-09 aggregated widget |
| GET  | `/api/analytics/spotlight/book` | AN-01 top book |
| GET  | `/api/analytics/spotlight/staff` | AN-03 top staff |
| GET  | `/api/analytics/inventory-health` | AN-06 |
| GET  | `/api/analytics/credits/{staffId}` | AN-02 balance |
| POST | `/api/analytics/credits/{staffId}/deduct` | AN-02 deduct |
| GET  | `/api/analytics/punctuality` | AN-02 scores (MANAGER) |
| GET  | `/api/analytics/trends/categories` | AN-04 |
| GET  | `/api/analytics/fines/summary?period=` | AN-05 |
| GET  | `/api/analytics/trends/overdue` | AN-07 |
| GET  | `/api/analytics/staff-activity` | AN-08 |
| POST | `/api/analytics/run` | AN-10 manual trigger |

## Credits + punctuality (spec AN-02)

In the nightly run, `punctualityScore = onTimeReturns / totalReturns × 100`.
Staff scoring ≥ `analytics.punctuality.credit-threshold` (default 90%) earn
`analytics.punctuality.credit-award` (default 10) credits, redeemable against
fines at ₹1 : ₹1.

## Closes the Issuance credits seam

The Issuance Service calls these two routes during return / credit application.
The contract is fixed:

```
GET  /api/analytics/credits/{staffId}
     → { "staffId": "...", "creditBalance": 0.0, "punctualityScore": 0.0 }

POST /api/analytics/credits/{staffId}/deduct
     body: { "amount": 5.0 }
     → same CreditBalanceResponse shape
```

`CreditBalanceResponse` here matches Issuance's `CreditBalanceDto` field-for-field,
and the deduct body matches Issuance's `DeductCreditsRequest`.

## Build & run

```bash
mvn clean package
java -jar target/analytics-service-1.0.0.jar
```

Requires Eureka (`:8761`). Nightly pulls need Issuance (`:8083`), Catalogue
(`:8081/8082`), and User Management (`:8085`) reachable; if any are down, that
portion of the run is skipped.

## Known limitation

- **AN-04 category trends** needs a book→category mapping to attribute issue
  counts precisely. The Catalogue endpoints currently exposed give categories and
  inventory but not a direct book→category lookup for issued copies, so category
  rows are persisted with a coarse issue-volume signal. Adding a
  `GET /api/books/{id}/category` (or including categoryId on the issue feed) would
  let this compute exact per-category counts.
