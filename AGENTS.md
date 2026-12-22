# AGENTS.md

Instructions for AI coding agents working in `api-discovery-server`.

## Stack & Commands

- **Java:** 25 (toolchain enforced via `build.gradle`; ensure `JAVA_HOME` points to JDK root, not `bin/`)
- **Framework:** Spring Boot `4.2.0`, Spring Cloud `2026.0.0` (Netflix Eureka Server)
- **Build tool:** Gradle Wrapper `9.9.4` (Groovy DSL)
- **Build & verify:**
  - Windows: `.\gradlew.bat build --no-daemon`
  - macOS / Linux: `./gradlew build --no-daemon`
- **Static analysis:** Error Prone `4.4.0` + NullAway `0.14.4` (JSpecify mode, `ERROR` severity) scoped to `com.elleined.api_discovery_server`. NullAway is disabled on test compilation tasks.

## Architecture & Conventions

- Base package: `com.elleined.api_discovery_server`
- Keep the server self-contained (`eureka.client.fetch-registry=false`, `eureka.client.register-with-eureka=false`).
- Use constructor injection and explicit `HttpMethod.<METHOD>.name()` values in `CORSConfig`.
- Keep `ALLOWED_ORIGINS` comma-separated **with no spaces** because `@Value("#{'${allowed-origins}'.split(',')}")` does not trim whitespace.
- Keep `spring.threads.virtual.enabled=true` and read-only Actuator exposure (`health,info`).
- Maintain `bootJar.archiveFileName = "${project.name}.jar"` with plain `jar` disabled so `build/libs/` contains only `api-discovery-server.jar`.

## Critical Invariants & Security

- Never commit `.env` files — only update `.env.example` templates with anonymized placeholders.
- Keep `deployment/prod/docker-compose.yaml` hardened: non-root (`UID`/`GID`), `read_only: true`, `no-new-privileges:true`, `cap_drop: [ALL]`, `/tmp` tmpfs, resource limits, and `json-file` log rotation.
- Do not change the default Eureka port (`8761`) without explicitly coordinating discovery clients.
- Do not add Springdoc OpenAPI unless custom REST controllers are introduced.

## Testing & Skills

- Test dependencies use JUnit 5 with modular Spring Boot 4 `*-test` starters (`spring-boot-starter-test`, `spring-boot-starter-actuator-test`, `spring-boot-starter-webmvc-test`, `spring-boot-starter-validation-test`, and `junit-platform-launcher`).
- Companion project skills are installed under `.agents/skills/` (e.g., `java-springboot`, `spring-boot-testing`, `java-junit`, `springboot-security`). Read the relevant skill before making significant changes.
