# LMS Eureka Server

Service registry for the **Library Management System (LMS)** microservice platform.
Reference: `LMS_Final_Concept_Specification.md` — Sections 3.1 (Service Registry) and 8.4 (Eureka Configuration).

| Property        | Value                          |
|-----------------|--------------------------------|
| Port            | `8761`                         |
| Database        | None (pure infrastructure)     |
| Java            | 21                             |
| Spring Boot     | 3.3.5                          |
| Spring Cloud    | 2023.0.3 (Leyton)              |
| Package         | `com.tcs.lms.eurekaserver`     |

## Role in the platform

Every other LMS service registers here and discovers peers via `lb://service-name`
URIs (no hardcoded host/port). This server must be started **first**:

```
Eureka -> User Management -> Auth -> Catalogue -> Issuance -> Analytics -> Gateway
```

## Build

```bash
mvn clean package
```

## Run

```bash
# Option A: via the Maven plugin
mvn spring-boot:run

# Option B: from the packaged jar
java -jar target/eureka-server-1.0.0.jar
```

## Verify

| What            | URL                                        |
|-----------------|--------------------------------------------|
| Eureka Dashboard| http://localhost:8761                      |
| Health Check    | http://localhost:8761/actuator/health      |
| Info            | http://localhost:8761/actuator/info        |

## Client configuration (other services)

Each LMS service uses this common pattern (Spec Section 8.5):

```properties
eureka.client.service-url.defaultZone=http://localhost:8761/eureka
eureka.instance.prefer-ip-address=true
```

## Notes

- `enable-self-preservation=false` is set for fast eviction in dev/demo
  (Spec Section 8.4). Consider leaving it at the default `true` for a real
  multi-node production cluster.
- This server does not register with itself
  (`register-with-eureka=false`, `fetch-registry=false`).
