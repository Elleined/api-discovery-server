# BRIEF.md

## Purpose & Scope

`api-discovery-server` is a standalone Spring Cloud Netflix Eureka Server that acts as the dynamic service registry for Spring Boot microservices. Microservices register their live instances on startup and query the registry for client-side load balancing and service discovery. This service contains no business logic, database, or custom domain controllers.

## Core Flows & Endpoints

- **Eureka Dashboard:** `GET /` (default port `8761`) — shows registered instances, status, and renewal metrics.
- **Eureka Client Registry API:** `/eureka/**` — used by discovery clients to register, renew heartbeats, fetch the registry, and deregister.
- **Actuator Health & Info:** `GET /actuator/health` and `GET /actuator/info` (read-only access; health details controlled by `HEALTH_SHOW_DETAILS`, default `never`).

## Key Design Decisions

- **Java 25 + Spring Boot 4.x + Spring Cloud Eureka + Virtual Threads:** Running on Spring Framework 7 and Apache Tomcat 11 with virtual threads enabled (see `build.gradle` for exact versions).
- **Self-preservation as standalone registry:** `fetch-registry=false` and `register-with-eureka=false` prevent the server from attempting to register with itself.
- **Hardened production Docker Compose:** Alpine JRE 25 image (`eclipse-temurin:25-jre-alpine`), non-root user, read-only root filesystem, dropped Linux capabilities, tmpfs `/tmp`, resource limits, and `wget -q -O /dev/null` healthcheck against `127.0.0.1`.
- **Safe defaults:** `PORT:8761`, `LOG_LEVEL:INFO`, `HEALTH_SHOW_DETAILS:never`, and standard frontend `ALLOWED_ORIGINS` (dev `.env.example` enables `DEBUG` logging and detailed health output).

## Operations Snapshot

- **Dev:** Copy `deployment/dev/.env.example` to `deployment/dev/.env` and run `ApiDiscoveryServerApplication` from your IDE on port `8761`.
- **Prod:** Copy `deployment/prod/.env.example` to `deployment/prod/.env`, set `PORT`, `ALLOWED_ORIGINS`, `UID`/`GID`, and run `docker compose pull && docker compose up -d` in `deployment/prod/`.
- **Gotchas:**
  - Actuator CORS is configured separately from `CORSConfig` via `management.endpoints.web.cors.*` (which binds properties directly rather than via `CORSConfig.transform(...)`), so avoid spaces after commas in `ALLOWED_ORIGINS` and `ALLOWED_METHODS`.
  - Ensure `JAVA_HOME` points to the JDK 25 root directory (not `bin/`).
