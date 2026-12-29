# API Discovery Server

A Spring Cloud Netflix Eureka Server for dynamic service registration and discovery across Spring Boot microservices, running on Java 25 with virtual threads and a hardened production Docker Compose setup.

## Why We Need This & How It Works

### Why Do We Need a Discovery Server?

In a microservices architecture, services can scale up to many instances running on dynamic hosts and ports. Hardcoding every instance's address in configuration files or load balancers quickly becomes error-prone and difficult to maintain.

A discovery server acts as a central, live registry of all running service instances so microservices can find each other by **service name** instead of fixed URLs.

### How It Works

1. **Service Registration:** When a microservice (Eureka client) starts up, it registers itself with this discovery server using its application name, host, and port.
2. **Heartbeats & Health Tracking:** Each registered instance sends periodic heartbeats to signal that it is still `UP`. If an instance stops sending heartbeats, the server eventually evicts it from the registry.
3. **Service Lookup & Load Balancing:** Calling services (or API gateways / load balancers) fetch the live registry from this server and distribute requests across the healthy instances of the target service.

### How to Use It

1. Start this discovery server (see Development or Production setup below).
2. Configure each Spring Boot microservice client with the Eureka server URL (replace host/port if running remotely or on a non-default port):
   ```properties
   eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
   ```
3. Start your microservices — they will register automatically and appear on the Eureka Dashboard at `http://localhost:8761`.

## Tech Stack

- **Java:** 25 (Eclipse Temurin)
- **Framework:** Spring Boot 4.x & Spring Cloud Netflix Eureka Server (see `build.gradle` for exact versions)
- **Build Tool:** Gradle Wrapper (Groovy DSL)
- **Key Libraries:** Spring Boot Actuator
- **Static Analysis:** Error Prone & NullAway (JSpecify mode)
- **Containerization:** Docker (`eclipse-temurin:25-jre-alpine`) & Docker Compose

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
| `LOG_LEVEL` | `DEBUG` (default `INFO`) | `INFO` | Logging level for `com.elleined.api_discovery_server` |
| `HEALTH_SHOW_DETAILS` | `always` (default `never`) | `never` | Controls Actuator `/actuator/health` detail visibility |
| `ALLOWED_ORIGINS` | See `application.properties` / `deployment/dev/.env.example` | `https://app.example.com` | Comma-separated CORS allowed origins (no spaces; `*` is incompatible with `allowCredentials(true)`) |
| `ALLOWED_METHODS` | `GET,OPTIONS` | `GET,OPTIONS` | Comma-separated CORS allowed HTTP methods (trimmed automatically) |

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

Assuming you are already inside the `deployment/dev` directory:

1. Copy the development environment template:
   - **macOS / Linux:**
     ```bash
     cp .env.example .env
     ```
   - **Windows (PowerShell):**
     ```powershell
     Copy-Item .env.example .env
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

Assuming you are already inside the `deployment/prod` directory:

1. Copy the production environment template:
   ```bash
   cp .env.example .env
   ```
2. Review and update `.env`:
   - `PORT=8761` (required)
   - `ALLOWED_ORIGINS=...` (required, comma-separated with no spaces)
   - `IMAGE_TAG=latest`
   - `LOG_LEVEL=INFO`
   - `UID` and `GID`: check your host user IDs with `id -u` and `id -g` (required for running the hardened non-root `read_only: true` container)
3. Pull and start the container:
   ```bash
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
