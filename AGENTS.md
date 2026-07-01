//# Repository Guidelines

## Project Snapshot
This repository is a hybrid Lost and Found Reporting System with three active surfaces:
- a JavaFX desktop client booted by `HelloApplication`
- a Spring Boot API booted by `LfrsApplication`
- an Angular web client under `web/`
- a universal launcher in `AppLauncher` that selects desktop or server mode for the Java runtime
- dual data paths: local SQLite for standalone/offline use and PostgreSQL-backed REST APIs for online/server use

The current codebase has already been refactored away from the old layer-first layout. Agents should treat the feature-owned package structure as the source of truth.

## Source Of Truth
Use these files first when working in the repo:
- `docs/BACKEND_DEVELOPER_GUIDE.md`
- `docs/FRONTEND_DEVELOPER_GUIDE.md`
- `docs/SCHEMAS.md`
- `docs/testing/modular-ui-api-split.tdd.md`
- `.agent/AGENTS.md`
- `.agent/rules/`
- `.agent/skills/`

If this file conflicts with the code or the architecture tests, follow the code and tests, then update the docs.

## Project Structure
Main production code lives under `src/main/java/org/example/lfrs_group_4_oop/`.

Top-level ownership:
- `feature/shared/ui` - scene orchestration (`SceneManager`) and shared UI structures/caches
- `feature/identity` - auth, signup, login, profile, user persistence, user validation
- `feature/items` - item lifecycle, search, pagination, gallery, map, archived items, retention, matching
- `feature/claims` - claim submission, claimant persistence, claim validation
- `feature/reporting` - dashboard metrics, trends, reporting services, dashboard caching
- `feature/ai` - chatbot UI, REST API, Gemini integration, local assistant fallback
- `feature/shared` - shared config, exceptions, database bootstrap, utilities, shared UI caches
- `shared/primitives` and `shared/persistence/support` - minimal reusable base primitives and DAO/repository support

Resources live under `src/main/resources/org/example/lfrs_group_4_oop/`:
- `fxml/` for views
- `styles/` for JavaFX CSS
- `images/` for assets
- `database/lfrs.db` for the local SQLite database

The web client lives under `web/` and is currently organized into:
- `src/app/features` for feature routes/pages/services
- `src/app/core` for guards, interceptors, shared services, and cross-feature models
- `src/app/layouts` for shell layouts
- `tests/src` for Playwright page objects, fixtures, and journeys

Tests live under `src/test/java/org/example/lfrs_group_4_oop/` and currently include:
- feature tests
- architecture tests
- integration tests
- JavaFX/TestFX view tests
- Spring controller/API tests
- backend smoke/load/security/performance suites

The web app also has Angular spec tests and Playwright E2E coverage under `web/`.

## Architecture Rules
The package split is enforced by tests. Do not reintroduce the retired layout.

Hard rules:
- Do not add new production code under legacy packages like `controller`, `service`, `model`, `dao`, `repository`, `entity`, `dto`, `validator`, `database`, `util`, or `config` directly under the root package.
- Do not add new production classes under `feature/shared/web`.
- Keep feature-owned types inside the owning feature package whenever possible.
- Keep `feature/shared` narrow. It is for cross-feature infrastructure, not a dumping ground.
- Keep JavaFX controllers in `feature.<name>.ui`.
- Keep REST controllers in `feature.<name>.api`.
- Keep feature persistence contracts and JDBC implementations in `feature.<name>.persistence`.
- Keep validation in `feature.<name>.validation`.
- Keep cross-feature base support in `shared/*`, not feature business logic.

Relevant guardrails already exist in:
- `src/test/java/org/example/lfrs_group_4_oop/architecture/LayerBoundaryTest.java`
- `src/test/java/org/example/lfrs_group_4_oop/architecture/LegacyPackageMigrationTest.java`
- `src/test/java/org/example/lfrs_group_4_oop/architecture/FeatureFacadeWiringTest.java`

## Boot And Runtime Modes
Entrypoints:
- `AppLauncher` (in `shared`) chooses server mode in headless or Railway-like environments
- `HelloApplication` (in `shared`) starts the JavaFX client
- `LfrsApplication` (in `shared`) starts Spring Boot

Desktop mode details:
- `ConnectionModeService` persists whether the client is online or offline
- online mode sets `LFRS_CLIENT_MODE=true` and routes data access through HTTP APIs
- offline mode uses local SQLite and local assistant behavior
- `SceneManager` owns stage transitions and the current desktop session user

Configuration files:
- `src/main/resources/application.properties` - local SQLite defaults
- `src/main/resources/application-sqlite.properties` - SQLite-specific settings
- `src/main/resources/application-prod.properties` - PostgreSQL and production settings

Key environment variables:
- `SPRING_PROFILES_ACTIVE=prod`
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `GEMINI_API_KEY`
- `GEMINI_MODEL`
- `GEMINI_API_BASE_URL`
- `LFRS_SERVER_MODE`
- `LFRS_RETENTION_ENABLED`

## Build, Run, And Test Commands
Use the Maven wrapper for Java and the `web/` package scripts for Angular.

Important toolchain note:
- `pom.xml` currently declares `java.version=24`, but `maven-compiler-plugin` is configured with `source=26`, `target=26`, and `enablePreview=true`. Treat the Java build as requiring JDK 26 preview unless the build configuration is changed.

- `./mvnw clean compile` - compile the project
- `./mvnw test` - run the full test suite
- `./mvnw clean javafx:run` - launch the desktop client
- `./mvnw clean javafx:run -DLFRS_CLIENT_MODE=false` - launch the desktop client in offline SQLite mode
- `./mvnw spring-boot:run` - run the backend locally
- `./mvnw clean package -DskipTests` - build the distributable jar quickly
- `cd web && npm run build` - build the Angular client
- `cd web && npm run test:unit` - run Angular unit tests
- `cd web && npm run test:e2e` - run full-stack Playwright tests
- `cd web && npm run test:e2e:mocked` - run mocked Playwright tests without the full backend flow

For focused verification, prefer targeted Maven or web test runs against the affected surface before a full suite run.

## Coding Guidance
Use standard Java naming conventions. Keep classes cohesive and package ownership explicit.

Backend and persistence:
- Use try-with-resources for JDBC work
- use explicit column lists, never `SELECT *`
- wrap low-level SQL failures with the project exceptions
- preserve cache invalidation behavior when changing item/reporting persistence flows
- preserve the current hybrid DAO/JPA arrangement; do not collapse JDBC DAOs and Spring Data adapters without checking the runtime mode implications

Desktop/frontend:
- do not load scenes ad hoc inside feature controllers; route transitions through `SceneManager`
- keep expensive work off the JavaFX Application Thread using `FxAsync`
- keep chatbot interactions asynchronous and preserve the `Thinking...` placeholder behavior
- keep `ComboBox` display values human-readable via `StringConverter` where needed

Web frontend:
- preserve the existing feature-based Angular structure in `web/src/app`
- keep route ownership inside the matching feature folder when possible
- keep cross-cutting auth/session logic in `web/src/app/core`

AI/chatbot:
- keep Gemini-backed responses grounded in ranked LFRS records and policy
- do not expose private reporter data
- do not return raw pipe-delimited database rows to users
- preserve deterministic fallback behavior when live Gemini calls are unavailable

## Testing Expectations
When changing behavior, update or add tests in the corresponding feature package.

Priorities:
- feature tests beside the changed package
- architecture tests for package moves and ownership changes
- API tests for REST changes
- TestFX/view tests for FXML controller behavior
- integration tests for end-to-end workflow regressions
- Angular unit/spec tests for web changes
- Playwright journeys for web user-flow changes

Useful anchors:
- `src/test/java/org/example/lfrs_group_4_oop/integration/SystemEndToEndSimulationTest.java`
- `src/test/java/org/example/lfrs_group_4_oop/integration/LoginIntegrationTest.java`
- `web/tests/src/items/tests/items-journey.fullstack.spec.ts`
- `web/tests/src/profile/tests/profile.fullstack.spec.ts`

## Documentation And Change Hygiene
If you change architecture, update the matching docs in `docs/`.
If you change package ownership or boundaries, keep `module-info.java`, FXML controller references, and architecture tests in sync.
If you change startup or deployment behavior, update both README and the relevant developer guide.
If you change the Angular surface, update the relevant `web/README.md` or frontend guide when behavior or workflows materially change.

## Commit Guidance
Use concise conventional-style commits such as:
- `feat(items): add archived record filter`
- `fix(ai): preserve offline fallback formatting`
- `docs(agents): align guidance with feature-owned packages`

Before opening a PR or handing work off:
- run the relevant targeted tests
- run `./mvnw test` when the change is broad or architectural
- mention any skipped verification explicitly
