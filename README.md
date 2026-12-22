# API Discovery Server

A Spring Cloud Netflix Eureka Server for dynamic service registration and discovery across Spring Boot microservices, running on Java 25 with virtual threads and a hardened production Docker Compose setup.

## Tech Stack

- **Java:** 25 (Eclipse Temurin)
- **Framework:** Spring Boot 3.5.16 & Spring Cloud 2025.0.0 (`spring-cloud-starter-netflix-eureka-server`)
- **Build Tool:** Gradle Wrapper 9.9.4 (Groovy DSL)
- **Key Libraries:** Spring Boot Actuator, Spring Boot Validation, Caffeine 3.2.3
- **Static Analysis:** Error Prone 4.4.0 & NullAway 0.14.4 (JSpecify mode)
- **Containerization:** Docker (multi-stage JDK 25 build / JRE 25 Alpine runtime) & Docker Compose

## Prerequisites

- **JDK 25** (with `JAVA_HOME` pointing to the JDK root directory, not `bin/`)
- **Docker** and **Docker Compose** (for production deployment)
- **Git**
- No global Gradle installation required — use the included Gradle Wrapper (`./gradlew` / `.\gradlew.bat`)

## Project Structure

```text
api-discovery-server/
├── .github/
│   ├── workflows/ci.yml              # CI build, test, and Docker Hub push on main
│   └── dependabot.yml                # Weekly Gradle, GitHub Actions, and Docker updates
├── deployment/
│   ├── dev/
│   │   ├── .env.example              # Development environment template
│   │   └── .env                      # Local dev env (gitignored, copied from .env.example)
│   └── prod/
│       ├── .env.example              # Production environment template
│       ├── .env                      # Local prod env (gitignored, copied from .env.example)
│       └── docker-compose.yaml       # Hardened production Docker Compose stack
├── src/main/
│   ├── java/com/elleined/api_discovery_server/
│   │   ├── ApiDiscoveryServerApplication.java
│   │   └── CORSConfig.java
│   └── resources/
│       └── application.properties
├── build.gradle
├── gradle.properties
├── settings.gradle
├── Dockerfile
├── AGENTS.md
└── BRIEF.md
```

> Local `.env` files are gitignored. Always copy them from the corresponding `.env.example` template.

## Configuration & Environment Variables

### Application Variables

| Variable | Dev Default | Prod Example | Description |
| :--- | :--- | :--- | :--- |
| `PORT` | `8761` | `8761` | HTTP port for the Eureka server and dashboard |
| `LOG_LEVEL` | `DEBUG` | `INFO` | Logging level for `com.elleined.api_discovery_server` |
| `ALLOWED_ORIGINS` | `http://localhost:3000,...` | `https://app.example.com` | Comma-separated CORS allowed origins (no spaces after commas) |

### Docker Compose Variables (`deployment/prod/.env`)

| Variable | Default / Example | Description |
| :--- | :--- | :--- |
| `IMAGE_TAG` | `latest` | Docker image tag to pull from Docker Hub |
| `CONTAINER_NAME` | `api-discovery-server` | Container name |
| `TZ` | `Asia/Manila` | Container timezone |
| `UID` / `GID` | `1000` / `1000` | Host user/group IDs for non-root container execution |
| `NETWORK_NAME` | `prod-api-discovery-server-network` | Docker bridge network name |

## Setup & Running in Development Mode

All environment-backed properties in `src/main/resources/application.properties` provide dev-ready defaults, so the server runs zero-config out of the box.

1. Copy the development environment template:
   - **macOS / Linux:**
     ```bash
     cp deployment/dev/.env.example deployment/dev/.env
     ```
   - **Windows (PowerShell):**
     ```powershell
     Copy-Item deployment/dev/.env.example deployment/dev/.env
     ```
2. Open the project in your IDE (e.g., IntelliJ IDEA) and configure the run configuration for `ApiDiscoveryServerApplication` to load `deployment/dev/.env`.
3. Run `ApiDiscoveryServerApplication`.
4. Verify the server is healthy:
   ```text
   http://localhost:8761/actuator/health
   ```
   Expected response:
   ```json
   {"status":"UP"}
   ```
5. Open the Eureka Dashboard in your browser:
   ```text
   http://localhost:8761
   ```

### Registering a Microservice Client

Point your Spring Cloud Eureka client to this server's default zone:

```properties
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
```

## Setup & Running in Production Mode (Docker)

1. Copy the production environment template:
   ```bash
   cp deployment/prod/.env.example deployment/prod/.env
   ```
2. Review and update `deployment/prod/.env`:
   - `PORT=8761` (required)
   - `ALLOWED_ORIGINS=...` (required, comma-separated with no spaces)
   - `IMAGE_TAG=latest`
   - `LOG_LEVEL=INFO`
   - `UID` and `GID`: check your host user IDs with `id -u` and `id -g` (required for running the hardened non-root `read_only: true` container)
3. Pull and start the container from `deployment/prod/`:
   ```bash
   cd deployment/prod
   docker compose pull
   docker compose up -d
   ```
4. Verify the deployment:
   ```bash
   docker compose ps
   docker compose logs -f
   ```
   Health check:
   ```text
   http://localhost:8761/actuator/health
   ```
   Expected response:
   ```json
   {"status":"UP"}
   ```
5. Day-2 operations:
   - Stop the service:
     ```bash
     docker compose down
     ```
   - Update to a newer image:
     ```bash
     docker compose pull && docker compose up -d
     ```

## Access API Endpoints Easily

Eureka Dashboard (Dev): `http://localhost:8761`

---

## Code Quality

[![Quality Gate Status](https://sonarcloud.io/api/project_badges/quality_gate?project=Elleined_api-discovery-server)](https://sonarcloud.io/summary/overall?id=Elleined_api-discovery-server)
[![Reliability Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_api-discovery-server&metric=reliability_rating)](https://sonarcloud.io/summary/overall?id=Elleined_api-discovery-server)
[![Maintainability Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_api-discovery-server&metric=sqale_rating)](https://sonarcloud.io/summary/overall?id=Elleined_api-discovery-server)
[![Security Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_api-discovery-server&metric=security_rating)](https://sonarcloud.io/summary/overall?id=Elleined_api-discovery-server)
