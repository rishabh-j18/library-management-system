# LMS API Gateway

Single entry point for all client traffic into the **Library Management System (LMS)**.
Reference: `LMS_Final_Concept_Specification.md` — Sections 3.1, 3.2, 8.3.

| Property      | Value                        |
|---------------|------------------------------|
| Port          | `8080`                       |
| Database      | None (pure infrastructure)   |
| Java          | 21                           |
| Spring Boot   | 3.3.5                        |
| Spring Cloud  | 2023.0.3 (Leyton)            |
| Stack         | Spring Cloud Gateway (reactive / WebFlux) |
| Package       | `com.tcs.lms.apigateway`     |

## Responsibilities

1. **Routing** — every request goes to the right service via Eureka-resolved
   `lb://service-name` URIs (no hardcoded hosts). Routes are defined in
   `config/GatewayConfig.java`.
2. **JWT validation** — `TokenValidationFilter` calls
   `lb://auth-service/api/auth/validate` on every protected route.
3. **Identity forwarding** — on success, the validated `X-Staff-Id` and
   `X-Staff-Role` are added to the downstream request.
4. **Header sanitization** — `IdentityHeaderSanitizerGlobalFilter` strips any
   client-supplied `X-Staff-*` headers first, so they can never be spoofed.
5. **Swagger aggregation** — all five services' specs in one UI at
   `/swagger-ui.html`.

## Boot order

The Gateway starts **last**:

```
Eureka -> User Management -> Auth -> Catalogue -> Issuance -> Analytics -> Gateway
```

## Build & run

```bash
mvn clean package
java -jar target/api-gateway-1.0.0.jar
```

## Verify

| What               | URL                                              |
|--------------------|--------------------------------------------------|
| Aggregated Swagger | http://localhost:8080/swagger-ui.html            |
| Health             | http://localhost:8080/actuator/health            |
| Resolved routes    | http://localhost:8080/actuator/gateway/routes    |

## JWT validation flow (spec AUTH-03)

```
Client --Bearer token--> Gateway
   Gateway strips any inbound X-Staff-* headers (anti-spoofing)
   Gateway --GET lb://auth-service/api/auth/validate--> Auth Service
   Auth Service --> { staffId, role }  (or 401)
   Gateway adds X-Staff-Id + X-Staff-Role
   Gateway --routes--> downstream service
```

- Missing/invalid token  -> `401` JSON error
- Auth Service down       -> `503` JSON error
- Errors use the spec Section 9 standard error shape.

## Public vs protected auth routes

Unlike the spec's broad `/api/auth/**` exemption, this gateway splits the auth
prefix so only genuinely public endpoints skip validation:

| Public (no token)                  | Protected (token required)            |
|------------------------------------|---------------------------------------|
| `/api/auth/login`                  | `/api/auth/validate`                  |
| `/api/auth/refresh`                | `/api/auth/logout`                    |
| `/api/auth/reset-password/confirm` | `/api/auth/change-password`           |
|                                    | `/api/auth/reset-password`            |

## Important build note

This module is **reactive** (Spring Cloud Gateway runs on Netty/WebFlux). Do
**not** add `spring-boot-starter-web` — the Servlet and reactive stacks
conflict and the app will fail to start. All custom code uses `WebClient` and
`Mono`/`Flux` (non-blocking).
