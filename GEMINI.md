# Project Instructions: LFRS Group 4 OOP

## Foundational Mandate
- **Documentation Alignment:** The instructions in this file must ALWAYS follow and align with the technical standards, architectural patterns, and development workflows defined in the `docs/` folder (e.g., `BACKEND_DEVELOPER_GUIDE.md`, `FRONTEND_DEVELOPER_GUIDE.md`). The `docs/` folder is the primary source of truth for the project.
- **Cursor Codex Rules Alignment:** ALWAYS follow and align with the AI-specific instructions, guidelines, and workflows defined in the `cursor-codex-rules/` folder and its files (e.g., `llm-coding-rules/` and `skills/`).

## Project Overview
This is a modular JavaFX application developed using Java 24 and Maven. It follows the Java Platform Module System (JPMS) and incorporates a hybrid executing architecture: a standalone offline desktop app and a distributed client-server architecture communicating over HTTP REST.

## Technical Stack
- **Language:** Java 24
- **Framework:** JavaFX 21.0.6 & Spring Boot 3.5.14
- **Database:** SQLite (Local/Default) & PostgreSQL (Production/Railway)
- **Persistence:** JDBC (unified DAO layer with dynamic connection routing)
- **Build System:** Maven (using Maven Wrapper `./mvnw`)
- **Architecture:** 6-Layer Modular Architecture with dynamic HTTP client interception

## Project Structure
- **Module Name:** `org.example.lfrs_group_4_oop`
- **Base Package:** `org.example.lfrs_group_4_oop`
- **Layered Architecture:**
  - `.controller`: Bridge logic between UI and backend (Dependency Injection pattern). Controllers also double as Spring `@RestController` JSON API endpoints.
  - `.service`: High-level business logic (e.g., `ItemMatcherService`, `ItemDataAggregator`, `ReportService`).
  - `.model`: Stateful business rules and workflow coordination (e.g., `ItemModel`, `UserModel` with `updateProfile`).
  - `.validator`: Stateless input validation rules.
  - `.repository`: Interface-based persistence contracts for loose coupling.
  - `.dao`: Concrete JDBC/SQLite implementations of repositories. Uses `HttpClientUtils` to transparently forward database queries to HTTP REST endpoints when running in Client Mode.
  - `.entity`: POJOs representing database tables. `User` entity includes `studentNo`, `program`, and `section`.
  - `.dto`: Data Transfer Objects for UI optimization. Includes `ItemDisplayDto`, `MonthlyStatusCount` (group query mapping), `StatusTrend` (trend calculation wrapper), `TrendMetrics` (MoM metrics record), and `ClaimSubmissionDto` (REST request wrapping).
  - `.util`: Core system utilities, including `HttpClientUtils.java` for simulated client REST communication.
  - `.exception`: Custom system exceptions (e.g., `DatabaseException`).
  - `.database`: `DatabaseManager.java` and `lfrs.db`.
- **Main Applications:**
  - `HelloApplication.java`: Launches the JavaFX Desktop Client (defaults to `LFRS_CLIENT_MODE=true` to fetch data via REST APIs).
  - `LfrsApplication.java`: Launches the Spring Boot REST API Server (runs on `localhost:8080`).
- **Resources:**
  - `fxml/`: Subfolders organized by domain (auth, item, category, claim, claimant, report, user).
  - `styles/`: CSS files.
  - `images/`: UI assets.
  - `application.properties`: Local dev SQLite settings.
  - `application-prod.properties`: Production PostgreSQL settings for Railway.

## Development Workflows
- **Multi-Profile Database Routing:**
  - **Local Development**: Connects to the local SQLite database seamlessly via the default `application.properties` profile (zero configuration required).
  - **Production (Railway)**: Connects to the PostgreSQL instance via the active `prod` profile (`application-prod.properties`), triggered using the `SPRING_PROFILES_ACTIVE=prod` environment variable on Railway.
- **Dual Execution Modes:**
  - **Standalone Mode**: Performs direct JDBC operations to the local SQLite offline database.
  - **HTTP Client-Server Mode**: Triggered by setting `-DLFRS_CLIENT_MODE=true`. Standard DAO queries are automatically intercepted by `HttpClientUtils` and routed to the Spring Boot REST API endpoints, permitting zero-local-DB client footprint.
- **Session Management:** `SceneManager` maintains a static `currentUser` session object. Access via `SceneManager.getCurrentUser()`.
- **Navigation:** Use `SceneManager` for all view transitions. It handles FXML loading, absolute resource path resolution, and Dependency Injection. Includes a global navigation bar with a solid Red background, left-aligned branding (PUP Logo) and links, and a right-aligned interactive profile avatar.
- **Authentication UI:** Modernized Login and Signup screens featuring a professional 50/50 split-pane design. The left side hosts brand-aligned marketing content (left-aligned), while the right side contains a responsive card-based form with modern gradients, inline validation, and animations.
- **Profile Management:** Users can view and update their personal/student details via the dedicated Profile page. Transitions between read-only "View" mode and "Edit" mode. Includes support for Avatar management (direct click on picture to upload/delete with deduplicated loading logic), secure Password changes, inline password strength listener feedback, and micro-animations (fade on success, tactile shake on error).
- **Reporting:** Use the dedicated Report page for submitting new items. Form supports dual segmented modes ("I Lost an Item" / "I Found an Item") with dynamic toggle-pane transitions. Submissions default to 'Lost'. Supports photo selection via `FileChooser`, dynamic category population, and high-fidelity text-area descriptions.
- **Dashboard & My Reports:** Administrators have a comprehensive overview via the Dashboard, including dynamic, database-driven overview statistics and Month-over-Month (MoM) trend indicator cards showing percentage changes. The TableView uses `CONSTRAINED_RESIZE_POLICY` for equally proportionate columns. Includes a "Reported By" column that is context-aware and hidden in the "My Reports" view.
- **Gemini AI Chatbot:** The Dashboard includes a floating LFRS Assistant chatbot backed by the Spring `/api/ai/chat` endpoint and Google Gemini API. The frontend keeps the chatbot as the only AI interaction surface; the former dashboard "AI Search" button is not part of the UI. Chat requests run asynchronously through `FxAsync`, show an in-chat `Thinking...` assistant bubble while waiting, and replace that placeholder with the final answer or error message. Chat bubbles use normal non-selectable `Label` UI styling.
- **AI Response Grounding:** `AiService` grounds responses in ranked LFRS candidate records and policy text only. Responses must avoid raw database rows, pipe-delimited output, Markdown asterisks/bold, and vague quantities. When matches exist, answers should include a plain-text `Matching records:` section with readable labels such as `Record`, `Status`, `Category`, `Where`, `Reported`, `Confidence`, and `Details`, followed by one clear next step.
- **Performance & Async Loading:** 
  - **Asynchronous Front-End (`FxAsync`):** Heavy remote fetches and UI transitions are executed off the FX Application Thread using CompletableFutures, combining page results, metrics, and trends concurrently to keep the UI exceptionally smooth and responsive.
  - **Dynamic Pagination API:** Instead of in-memory data truncation, item repository queries incorporate server-side SQL pagination (`LIMIT` and `OFFSET`) dynamically to retrieve only the required page chunk.
  - **Dual Caching Layer:** Exposes two-tiered caching. Client-side caching (`ClientCacheService`) keeps local memory maps of loaded categories, images, and item pages. Server-side caching (`@Cacheable`) in `ItemDao` optimizes metrics, counts, and trend lists on the database layer. Any database writes automatically evict the cache using `@CacheEvict`.
  - **Unified Metrics Aggregation:** A dedicated backend endpoint `/api/items/dashboard-metrics` aggregates the counts for all statuses (Total, Lost, Found, Claimed, Unclaimed) in a single database round-trip via a grouped query.
  - **Filter-Level Metrics Caching:** Metrics are cached at the filter level (`DashboardQueryState.toFilterCacheKey`) independently of page limits/numbers, ensuring that navigating through pages does not trigger redundant count queries.
  - **Efficient Joins:** All Item data retrieval queries use SQL `LEFT JOIN` on the `users` table to fetch reporter names in a single database trip, preventing N+1 query overhead. Trend metrics calculations group counts in a single query via `strftime` for maximum efficiency.
- **Testing:** 
  - Unit/Data tests in `src/test/java`.
  - Automated E2E simulation in `src/test/java/.../integration/SystemEndToEndSimulationTest.java`.
  - Use `./mvnw test` to run all verification. All 117 tests pass.

## Coding Standards
- Adhere to standard Java naming conventions (PascalCase for classes, camelCase for methods/variables).
- Enforce strict static analysis compliance (e.g., SonarQube): keep cognitive complexity low (especially in `initialize` methods), remove unused fields/classes (no empty marker models like `BaseModel`), use deferred string concatenation in logging, and extract duplicated logic.
- Ensure all entity classes have documented constructors for SonarQube compliance.
- Use `StringConverter` for clean `ComboBox` object displays.
- Ensure all FXML files have corresponding controllers in the same package structure.
- Maintain strict type safety and avoid raw types.
- Utility classes must have private constructors to prevent instantiation.

