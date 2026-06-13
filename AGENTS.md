# Repository Guidelines

## Project Structure & Module Organization
This repository is a Java 24 Maven project with a hybrid JavaFX client and Spring Boot backend. Main code lives in `src/main/java/org/example/lfrs_group_4_oop/`, organized by layer: `controller`, `service`, `model`, `dao`, `repository`, `entity`, `dto`, `validator`, `util`, and `database`. UI assets live in `src/main/resources/org/example/lfrs_group_4_oop/` under `fxml/`, `styles/`, and `images/`. Tests are in `src/test/java/...`, with unit, DAO, controller, and integration coverage. Project rules and architecture guidance are in `GEMINI.md`, the `docs/` folder, and the `cursor-codex-rules/` folder.

## Build, Test, and Development Commands
- `./mvnw clean compile` — compile all Java sources.
- `./mvnw test` — run the full JUnit test suite.
- `./mvnw -DskipTests package` — build the distributable artifact quickly.
- `./mvnw spring-boot:run` — start the backend API locally.
- `./mvnw javafx:run` — launch the JavaFX client if the local setup supports JavaFX runtime execution.

## Coding Style & Naming Conventions
Use standard Java conventions: PascalCase for classes, camelCase for fields and methods, uppercase snake case for constants. Keep utility classes non-instantiable with private constructors. Prefer explicit SQL columns, not `SELECT *`. Keep controllers thin and move business rules into `model` and `service`. Match FXML/controller naming and package structure, for example `fxml/auth/Login.fxml` with `controller/LoginController.java`.

**Typography Rule:** The project font is `Helvetica`, applied globally via `-fx-font-family: 'Helvetica'` in `styles/styles.css`. Never add FXML `<Font>` nodes or `<?import javafx.scene.text.Font?>` imports to any FXML file. Declare all font sizes with inline CSS (`-fx-font-size: <N>px`) on the element's `style` attribute or within a CSS class selector.

## Performance, Async & Caching Guidelines
- **Asynchronous Execution:** All remote fetches and heavy computations on the frontend client are run asynchronously using `FxAsync.supply` or `FxAsync.run` to keep the UI thread completely responsive.
- **Unified Cache Control:** Client-side caching is managed by `ClientCacheService`. Dashboard pages are cached independently of dashboard metrics. Metrics use filter-only caching keys (`DashboardQueryState.toFilterCacheKey`) so they are reused across page navigations under the same filter.
- **Backend Caching:** Spring Boot caching annotations (`@Cacheable` and `@CacheEvict`) are applied to `ItemDao`. Cache names include `items`, `itemCounts`, `itemMetrics`, and `itemTrends`. Any status updates, additions, or deletions must evict all cache entries to preserve data consistency.

## Testing Guidelines
Testing uses JUnit 5 with Spring Boot test support and MockMvc for API tests. Place tests in the matching package under `src/test/java`. Use names like `ItemDaoTest`, `LoginControllerTest`, `ClientCacheServiceTest`, and `SystemEndToEndSimulationTest`. Run `./mvnw test` before opening a PR; add or update tests when touching DAO queries, validators, controllers, or dashboard/report flows.

## Commit & Pull Request Guidelines
Recent history uses concise conventional-style messages such as `fix: ...`, `feat: ...`, `perf(api): ...`, and `docs: ...`. Keep commits scoped and descriptive, for example `fix(auth): stabilize login flow`. PRs should summarize user-visible changes, note affected layers, include screenshots for FXML/UI updates, and mention any config or database impact.

## Configuration & Architecture Notes
`HelloApplication` launches the desktop client; `LfrsApplication` starts the backend. Local development defaults to SQLite via `application.properties`; production uses PostgreSQL via `application-prod.properties`. Follow the `docs/` folder as the primary source of truth when changing architecture, database behavior, or frontend flows.

## Gemini AI Chatbot Notes
The dashboard frontend keeps Gemini AI interaction inside the floating chatbot only; do not reintroduce the removed `AI Search` dashboard button unless explicitly requested. Chatbot sends must stay asynchronous through `FxAsync`, show an in-chat `Thinking...` assistant bubble while waiting, and replace that bubble with the final response or fallback error. Chat response formatting is handled by `AiService`; keep responses grounded in ranked LFRS records and avoid raw pipe-delimited rows, Markdown asterisks/bold, or private reporter data.

## Agent & Skills Guidance
AI contributors should also follow the rules and skills defined in `cursor-codex-rules/`, especially `cursor-codex-rules/llm-coding-rules/` and its `skills/*/SKILL.md` files. Use those skill documents for task-specific workflows such as Spring Boot patterns, verification, refactoring, testing, and documentation lookup.
