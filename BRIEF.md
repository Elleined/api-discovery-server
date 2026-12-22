# BRIEF.md

## Purpose & Scope

`api-discovery-server` is a standalone Spring Cloud Netflix Eureka Server that acts as the dynamic service registry for Spring Boot microservices. Microservices register their live instances on startup and query the registry for client-side load balancing and service discovery. This service contains no business logic, database, or custom domain controllers.

## Core Flows & Endpoints

- **Eureka Dashboard:** `GET /` (default port `8761`) — shows registered instances, status, and renewal metrics.
- **Eureka Client Registry API:** `/eureka/**` — used by discovery clients to register, renew heartbeats, fetch the registry, and deregister.
- **Actuator Health & Info:** `GET /actuator/health` and `GET /actuator/info` (read-only access, full health details).

## Key Design Decisions

- **Java 25 + Spring Boot 3.5.16 + Virtual Threads:** Modernized baseline ready for future Spring Boot 4.x migration.
- **Error Prone + NullAway (JSpecify):** Enforced at compile time on `com.elleined.api_discovery_server`.
- **Self-preservation as standalone registry:** `fetch-registry=false` and `register-with-eureka=false` prevent the server from attempting to register with itself.
- **Hardened production Docker Compose:** Multi-stage Alpine build (`jdk` -> `jre`), non-root user, read-only root filesystem, dropped Linux capabilities, tmpfs `/tmp`, resource limits, and `wget -q -O /dev/null` healthcheck against `127.0.0.1`.
- **Zero-config local dev:** All env-backed settings in `application.properties` fall back to sensible defaults (`PORT:8761`, `LOG_LEVEL:DEBUG`, standard frontend `ALLOWED_ORIGINS`).

## Operations Snapshot

- **Dev:** Copy `deployment/dev/.env.example` to `deployment/dev/.env` and run `ApiDiscoveryServerApplication` from your IDE on port `8761`.
- **Prod:** Copy `deployment/prod/.env.example` to `deployment/prod/.env`, set `PORT`, `ALLOWED_ORIGINS`, `UID`/`GID`, and run `docker compose pull && docker compose up -d` in `deployment/prod/`.
- **Gotchas:**
  - `ALLOWED_ORIGINS` must have no spaces after commas.
  - Spring Boot 3.5.x OSS support ended June 2026 — plan a follow-up migration to Spring Boot 4.x.
