# Backend Developer Guide: Lost and Found Reporting System (LFRS)

This guide provides an overview of the backend architecture, technologies, and development workflows for the LFRS project.

## Technical Stack
- **Language:** Java 24
- **Database:** PostgreSQL (Spring backend/default) & SQLite (JavaFX standalone/offline)
- **Framework:** Spring Boot 3.5.14 & JavaFX 21.0.6
- **Persistence:** JDBC (Java Database Connectivity) with dynamic routing
- **Build System:** Maven
- **Architecture:** Package-based modular monolith with dynamic HTTP client interception

## Architecture Overview
The project follows a **feature-owned modular monolith** with dynamic interceptors supporting a dual-execution hybrid mode.

### Feature Modules
- `org.example.lfrs_group_4_oop.feature.identity`: User registration, authentication, and profile workflows.
- `org.example.lfrs_group_4_oop.feature.items`: Item lifecycle, filtering, matching, gallery, and retention workflows.
- `org.example.lfrs_group_4_oop.feature.claims`: Claim processing and archived-record workflows.
- `org.example.lfrs_group_4_oop.feature.reporting`: Dashboard metrics and trend calculations.
- `org.example.lfrs_group_4_oop.feature.ai`: Gemini-backed and local assistant workflows.

### Package Structure
- `org.example.lfrs_group_4_oop.feature.shared.ui`: Includes SceneManager for desktop scene composition and navigation.
- `org.example.lfrs_group_4_oop.feature.identity`: Owns `ui`, `api`, `domain`, `persistence`, and `validation` for authentication and profile flows.
- `org.example.lfrs_group_4_oop.feature.items`: Owns item lifecycle `ui`, `api`, `domain`, `dto`, `persistence`, and validation, including archived item retention.
- `org.example.lfrs_group_4_oop.feature.claims`: Owns claim workflow `api`, `domain`, `dto`, `persistence`, and validation.
- `org.example.lfrs_group_4_oop.feature.reporting`: Owns dashboard/reporting `ui`, `api`, and reporting DTOs.
- `org.example.lfrs_group_4_oop.feature.ai`: Owns AI `ui`, `api`, and AI request/response DTOs.
- `org.example.lfrs_group_4_oop.feature.shared.api.persistence.database`: Central database bootstrap, schema creation, and deterministic seeding.
- `org.example.lfrs_group_4_oop.feature.shared.api.util`: True cross-feature utilities such as async, connection-mode, image, animation, and HTTP helpers.
- `org.example.lfrs_group_4_oop.feature.items.api.support`: Item-owned support services such as category caching.
- `org.example.lfrs_group_4_oop.feature.reporting.api.support`: Reporting-owned support services such as dashboard caching.
- `org.example.lfrs_group_4_oop.feature.ai.api.support`: Local assistant engines and AI-specific matching helpers.
- `org.example.lfrs_group_4_oop.feature.shared.ui.cache`: Shared UI infrastructure caches used by cross-feature helpers like `ImageUtils`.
- `org.example.lfrs_group_4_oop.feature.shared.api.exception`: Shared exceptions. Use `DatabaseException` to wrap low-level JDBC failures.
- `org.example.lfrs_group_4_oop.shared.persistence.support`: Shared DAO/repository base support classes.
- `org.example.lfrs_group_4_oop.shared.primitives`: Small cross-feature primitives such as `BaseEntity`.

## Key Functional Capabilities
- **Authentication:** Managed by feature-owned `ui` and `api` controllers for registration and credential verification.
- **Web auth:** `/api/auth/login` and `/api/auth/signup` return a signed `AuthSessionResponse` for browser clients, while the desktop client can still fall back to the legacy role header during the transition.
- **User Roles:** New users default to "Standard User". Manual administrative creation is disabled.
- **Profile Management:** `UserModel.updateProfile` handles the validation and persistence of user/student details.
- **Reporting:** `ItemModel.registerItem` handles the business logic for submitting lost/found reports, including category validation. All new submissions default to the 'Lost' status.
- **Metrics, Pagination & Caching:**
    - **Unified Metrics Aggregation:** Rather than counting filtered datasets in Java memory, the database executes a highly optimized status grouping query (`countMetricsWithFilters(criteria)`) returning `DashboardMetrics` in a single trip.
    - **Server-Side Pagination:** Exposes RESTful endpoint `/api/items` supporting `page` and `size` parameters. `ItemDao` appends dynamic SQL `LIMIT` and `OFFSET` clauses to database operations to ensure minimal memory usage and rapid response times.
    - **Spring Cache Engine:** To minimize query execution delays under high concurrency, Spring Boot's caching framework is integrated at the repository layer. The cache is organized into four namespaces: `items`, `itemCounts`, `itemMetrics`, and `itemTrends`. Any database state changes (save, update, delete, status change) trigger immediate, clean cache invalidation across all collections via `@CacheEvict(allEntries = true)`.
    - **Trend Computations:** MoM trends continue to group reporting trends into single efficient queries using SQLite/PostgreSQL `strftime`/`to_char` formatters to eliminate N+1 loop fetches.
- **Matching Engine:** `ItemMatcherService` identifies potential matches using keyword analysis and category filtering.
- **Search Engine:** Keyword-based searching and multi-parameter filtering (including `reporterId` for "My Reports") via `ItemRepository`. Optimized using SQL `LEFT JOIN` on `users` table to retrieve `reporter_name` efficiently.
- **Gemini AI Chatbot:** `feature.ai.api.AiController` exposes `/api/ai/chat`, and `AiService` proxies grounded chatbot requests to the Google Gemini API. The service extracts structured intent, loads candidate LFRS records, ranks matches locally, and prompts Gemini to answer only from ranked records plus LFRS policy. The frontend no longer exposes AI Search, but `/api/ai/parse-search` remains available as a backend endpoint for structured natural-language search parsing.
- **AI Response Safety & Fallbacks:** Chatbot responses must not expose private reporter data, invent available items, approve claims, or return raw database rows. If Gemini quota/rate limits occur, `AiService` returns a deterministic database-grounded fallback using the same user-friendly record format (`Matching records:`, `Record`, `Status`, `Category`, `Where`, `Reported`, `Confidence`, `Details`). Chat output uses an expanded token budget to reduce incomplete answers.

## Database & Profile Management
### Multi-Profile Configurations
The application manages two distinct execution configurations:
1.  **Default (PostgreSQL / Spring backend):** Configured in `application.properties`. Seeds the browser-facing backend against PostgreSQL for local development.
2.  **Production (PostgreSQL / Railway):** Configured in `application-prod.properties`. Activated by configuring `SPRING_PROFILES_ACTIVE=prod` in Railway environment variables.

### Gemini API Configuration
Gemini-backed AI endpoints require Google Gemini API configuration through Spring properties or environment variables:
- `GEMINI_API_KEY` maps to `gemini.api.key` and is required for live Gemini calls.
- `GEMINI_MODEL` maps to `gemini.api.model` and defaults to `gemini-3.5-flash`.
- `GEMINI_API_BASE_URL` maps to `gemini.api.base-url` and defaults to `https://generativelanguage.googleapis.com/v1beta/models`.

If the API key is missing, Gemini calls return a service-unavailable response rather than attempting a network call.

### Hybrid Execution Modes
-   **Standalone JDBC Mode:** Directly connects to local SQLite database: `src/main/resources/org/example/lfrs_group_4_oop/database/lfrs.db`.
-   **HTTP Client-Server Mode:** Triggered via `-DLFRS_CLIENT_MODE=true`. Intercepts all repository/DAO calls using `HttpClientUtils` and routes them to a running Spring Boot REST API server on `localhost:8080` (or Railway production host).

### Session Management
-   **SceneManager:** Lives in `feature.shared.ui`, maintains a static `currentUser` session object, and composes feature-package facades for desktop navigation.

### Best Practices
-   **Try-With-Resources:** Mandatory for all JDBC objects (Connection, Statement, ResultSet).
-   **Explicit Columns:** Never use `SELECT *` in production code.
-   **Referential Integrity:** During seeding or testing, always ensure parent entities (Users/Categories) have fixed IDs or are verified before inserting child entities (Items). Use `PRAGMA foreign_keys = OFF` during data cleanup in tests.
-   **Error Handling:** Always wrap `SQLException` in the custom `DatabaseException`.

## Testing Strategy
1.  **Unit Tests:** isolated logic verification.
2.  **Data Tests:** Verification using the desktop SQLite path. Ensure referential integrity by disabling foreign keys during setup/cleanup.
3.  **Controller API Mocking:** MockMvc controllers are verified across HTTP requests (`LoginControllerTest`, `ReportControllerTest`, `UserControllerTest`).
4.  **Simulation:** Full lifecycle testing in `SystemEndToEndSimulationTest.java`.
5.  **Backend Category Suites:** Dedicated backend testing tiers now live in [`docs/testing/backend-test-program.md`](/Users/randallgraida/Documents/lfrs_group_4_oop/docs/testing/backend-test-program.md) and cover `smoke`, `sanity`, `acceptance`, `security`, `performance`, `load`, `stress`, and `regression`.

Run all tests: `./mvnw test` (All 194 tests pass successfully)
