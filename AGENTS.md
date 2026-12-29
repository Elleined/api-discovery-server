# AGENTS.md

Instructions for AI coding agents working in `api-discovery-server`.

## Stack & Commands

- **Java:** 25 (toolchain enforced via `build.gradle`; ensure `JAVA_HOME` points to JDK root, not `bin/`)
- **Framework:** Spring Boot 4.x & Spring Cloud Netflix Eureka Server (see `build.gradle` for exact versions)
- **Build tool:** Gradle Wrapper (Groovy DSL)
- **Build & verify:**
  - Windows: `.\gradlew.bat build --no-daemon`
  - macOS / Linux: `./gradlew build --no-daemon`

## Architecture & Conventions

- Base package: `com.elleined.api_discovery_server`
- Keep the server self-contained (`eureka.client.fetch-registry=false`, `eureka.client.register-with-eureka=false`).
- Use constructor injection in `CORSConfig` with `@Value("${allowed-origins:}") List<String>` and `@Value("${allowed-methods:}") List<String>` (`GET,OPTIONS`).
- `CORSConfig` trims whitespace and filters blank entries from both `ALLOWED_ORIGINS` and `ALLOWED_METHODS` via `transform(List<String>)`.
- Keep Actuator CORS (`management.endpoints.web.cors.*`) aligned with `allowed-origins` and `allowed-methods` because `WebMvcConfigurer` does not cover `/actuator/**`.
- Keep `spring.threads.virtual.enabled=true`, read-only Actuator exposure (`health,info`), and `management.endpoint.health.show-details=${HEALTH_SHOW_DETAILS:never}`.
- Maintain `bootJar.archiveFileName = "${project.name}.jar"` with plain `jar` disabled so `build/libs/` contains only `api-discovery-server.jar`.
- Keep Error Prone and NullAway (`JSpecifyMode=true`, disabled on tests) enabled in `build.gradle`.

## Critical Invariants & Security

- Never commit `.env` files — only update `.env.example` templates with anonymized placeholders.
- Keep `deployment/prod/docker-compose.yaml` hardened: non-root (`UID`/`GID`), `read_only: true`, `no-new-privileges:true`, `cap_drop: [ALL]`, `/tmp` tmpfs, resource limits, and `json-file` log rotation.
- Do not change the default Eureka port (`8761`) without explicitly coordinating discovery clients.
- Do not add Springdoc OpenAPI unless custom REST controllers are introduced.