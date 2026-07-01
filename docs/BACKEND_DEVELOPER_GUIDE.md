# Backend Developer Guide: Lost and Found Reporting System (LFRS)

This guide covers the Java backend in `src/main/java`, including the Spring Boot API, shared runtime entrypoints, persistence layers, and backend-focused development workflow.

## Stack
- Java 24
- Maven build with Java compiler target/source `24` and preview enabled in the current build
- Spring Boot 4.1.0
- JPA, JDBC, Jackson, and Spring Web
- JavaFX is present in the project because the same codebase also ships a desktop client, but this guide is about backend behavior only

## Runtime Entry Points
- `org.example.lfrs_group_4_oop.shared.AppLauncher` selects desktop or server mode.
- `org.example.lfrs_group_4_oop.shared.LfrsApplication` boots the Spring Boot backend.
- `org.example.lfrs_group_4_oop.shared.HelloApplication` boots the JavaFX client and initializes the local SQLite path.

Server mode is enabled when `LFRS_SERVER_MODE=true`, `java.awt.headless=true`, or `PORT` is present.

## Package Ownership
The backend is organized by feature, not by legacy layer names.

- `feature.identity` owns authentication, signup, user profile, validation, persistence, and browser-facing auth endpoints.
- `feature.items` owns item lifecycle, search, pagination, archived records, gallery, map, retention, validation, and item endpoints.
- `feature.claims` owns claim submission, claim validation, and claim persistence.
- `feature.reporting` owns dashboard metrics, trend calculation, and reporting endpoints.
- `feature.ai` owns the Gemini-backed assistant, local fallback assistant logic, and related controllers.
- `feature.shared` owns cross-feature runtime support such as configuration, exceptions, database bootstrap, utilities, and shared UI cache infrastructure.
- `shared` owns the application entrypoints and JPMS bootstrapping types.
- `shared.persistence.support` and `shared.primitives` contain reusable base repository and entity support.

Do not add new production code under retired root-level packages such as `controller`, `service`, `model`, `dao`, `repository`, `entity`, `dto`, `validator`, `database`, `util`, or `config`.

## Backend APIs
The current REST surface is organized as follows:

- `/api/auth` for login and signup
- `/api/users` for profile lookup and updates
- `/api/items` for item listing, search, creation, updates, status changes, classification, matches, and dashboard metrics
- `/api/archived-items` for archived record pagination
- `/api/categories` for category lookup
- `/api/claims` for claim submission
- `/api/reports/trends` for trend reporting
- `/api/ai/chat` and `/api/ai/parse-search` for assistant and search parsing support

The current browser client uses Bearer tokens through `AuthTokenService` and the Angular interceptor, while the desktop client still uses the shared session flow in `SceneManager`.

## Persistence And Data Access
- Spring-backed repositories use JPA adapters where the server expects ORM integration.
- Local desktop/offline behavior uses JDBC repositories and DAO-style implementations.
- Shared JDBC helpers live under `shared.persistence.support`.
- Always use try-with-resources for direct JDBC access.
- Use explicit column lists; do not introduce new `SELECT *` queries.
- Wrap low-level SQL failures in `DatabaseException`.

The project supports both SQLite and PostgreSQL:
- SQLite is used for the standalone desktop path.
- PostgreSQL is used by the Spring backend and production deployment.

## Configuration
Primary configuration files:
- `src/main/resources/application.properties`
- `src/main/resources/application-sqlite.properties`
- `src/main/resources/application-prod.properties`

Important runtime variables:
- `SPRING_PROFILES_ACTIVE=prod`
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `GEMINI_API_KEY`
- `GEMINI_MODEL`
- `GEMINI_API_BASE_URL`
- `LFRS_SERVER_MODE`
- `LFRS_RETENTION_ENABLED`

## Development Workflow
- Use `./mvnw clean compile` to validate a focused backend change.
- Use `./mvnw spring-boot:run` to run the API locally.
- Use `./mvnw clean javafx:run -DLFRS_CLIENT_MODE=false` if you need to exercise the desktop client against local SQLite.
- Use `./mvnw test` for broad backend validation.

Prefer targeted tests around the affected feature first, then run the full suite when changes affect shared infrastructure, persistence, or controller wiring.

## Testing Areas
- Feature tests should live beside the code they exercise.
- API/controller tests should cover REST endpoints and response payloads.
- Integration tests should cover end-to-end workflows across the chosen persistence mode.
- Architecture tests enforce package ownership and prevent regression into the retired layout.

Relevant code anchors:
- `src/test/java/org/example/lfrs_group_4_oop/architecture/LayerBoundaryTest.java`
- `src/test/java/org/example/lfrs_group_4_oop/architecture/LegacyPackageMigrationTest.java`
- `src/test/java/org/example/lfrs_group_4_oop/architecture/FeatureFacadeWiringTest.java`

