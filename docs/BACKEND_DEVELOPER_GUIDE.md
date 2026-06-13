# Backend Developer Guide: Lost and Found Reporting System (LFRS)

This guide provides an overview of the backend architecture, technologies, and development workflows for the LFRS project.

## Technical Stack
- **Language:** Java 24
- **Database:** SQLite (Local/Default) & PostgreSQL (Production/Railway)
- **Framework:** Spring Boot 3.5.14 & JavaFX 21.0.6
- **Persistence:** JDBC (Java Database Connectivity) with dynamic routing
- **Build System:** Maven
- **Architecture:** Layered (6-Layer) with dynamic HTTP client interception
- **UI Typography:** `Helvetica` — applied globally via `-fx-font-family` in `styles.css`. All font declarations use inline CSS style attributes (`-fx-font-size`, `-fx-font-family`); FXML `<Font>` nodes are not used.

## Architecture Overview
The project follows a **Layered Architecture** with dynamic interceptors supporting a dual-execution hybrid mode.

### Package Structure
- `org.example.lfrs_group_4_oop.database`: Contains `DatabaseManager.java`. Manages multi-dialect table creation (SQLite compat and PostgreSQL SERIAL / dynamic dialect schema routing) and deterministic data seeding spanning 5 years.
- `org.example.lfrs_group_4_oop.entity`: POJOs representing database tables. Includes expanded `User` entity with `studentNo`, `program`, `section`, and `avatarPath`. All entities must have documented constructors to satisfy static analysis requirements.
- `org.example.lfrs_group_4_oop.dao`: SQL implementation for CRUD operations. **Strict Rule:** Use explicit column names in SELECT queries (No `SELECT *`). If `HttpClientUtils.isHttpMode()` is activated, the DAO queries are transparently intercepted and routed to the corresponding Spring REST API endpoints instead of SQLite.
- `org.example.lfrs_group_4_oop.repository`: Interfaces defining DAO contracts.
- `org.example.lfrs_group_4_oop.util`: Core system utilities, featuring `HttpClientUtils.java` for packaging and shipping JSON requests via HTTP REST and `ConnectionModeService.java` for persisted Online/Offline client mode.
- `org.example.lfrs_group_4_oop.validator`: Stateless input validation. Utility classes must have private constructors.
- `org.example.lfrs_group_4_oop.model`: Business logic and workflow coordination (e.g., `UserModel.registerUser`, `UserModel.updateProfile`, `UserModel.updatePassword`, `ItemModel.registerItem`). **Note:** Empty marker models (like `BaseModel`) are avoided to comply with static analysis.
- `org.example.lfrs_group_4_oop.service`: High-level services implemented as **Java 24 Records** (e.g., `ItemMatcherService`, `ItemDataAggregator`, `ReportService`). Uses modern Java Streams (`.toList()`).
- `org.example.lfrs_group_4_oop.controller`: Bridge logic between UI and models. Controllers also double as Spring `@RestController` JSON API endpoints, serving the `/api` route.
- `org.example.lfrs_group_4_oop.dto`: Data Transfer Objects optimized for UI and REST exchanges. Includes `ItemDisplayDto` (implemented using the **Builder Pattern**), `MonthlyStatusCount`, `StatusTrend`, `TrendMetrics`, and `ClaimSubmissionDto` (wrapping claim & claimant REST bodies).
- `org.example.lfrs_group_4_oop.exception`: Custom exceptions. Use `DatabaseException` to wrap low-level JDBC failures.

## Key Functional Capabilities
- **Authentication:** Managed by `SignupController` (registration) and `LoginController` (credential verification) over both GUI and HTTP REST endpoints.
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
- **Gemini AI Chatbot:** `AiController` exposes `/api/ai/chat`, and `AiService` proxies grounded chatbot requests to the Google Gemini API. The service extracts structured intent, loads candidate LFRS records, ranks matches locally, and prompts Gemini to answer only from ranked records plus LFRS policy. The frontend no longer exposes AI Search, but `/api/ai/parse-search` remains available as a backend endpoint for structured natural-language search parsing.
- **AI Response Safety & Fallbacks:** Chatbot responses must not expose private reporter data, invent available items, approve claims, or return raw database rows. If Gemini quota/rate limits occur, `AiService` returns a deterministic database-grounded fallback using the same user-friendly record format (`Matching records:`, `Record`, `Status`, `Category`, `Where`, `Reported`, `Confidence`, `Details`). Chat output uses an expanded token budget to reduce incomplete answers.
- **Offline AI Chatbot:** Offline client mode bypasses backend Gemini routes and uses `LocalAiChatService`, `ChatAssistantEngine`, and `LlamaEngine` against local SQLite records. Packaged offline AI requires the `bin/llama-cli.exe` runtime files and `bin/smollm2-360m-instruct-q4_k_m.gguf` model next to the JAR.

## Database & Profile Management
### Multi-Profile Configurations
The application manages two distinct execution configurations:
1.  **Default (SQLite / Local Dev):** Configured in `application.properties`. Spares developers from requiring a running PostgreSQL server locally. Runs instantly.
2.  **Production (PostgreSQL / Railway):** Configured in `application-prod.properties`. Activated by configuring `SPRING_PROFILES_ACTIVE=prod` in Railway environment variables.

### Gemini API Configuration
Gemini-backed AI endpoints require Google Gemini API configuration through Spring properties or environment variables:
- `GEMINI_API_KEY` maps to `gemini.api.key` and is required for live Gemini calls.
- `GEMINI_MODEL` maps to `gemini.api.model` and defaults to `gemini-3.5-flash`.
- `GEMINI_API_BASE_URL` maps to `gemini.api.base-url` and defaults to `https://generativelanguage.googleapis.com/v1beta/models`.

If the API key is missing, Gemini calls return a service-unavailable response rather than attempting a network call.

### Hybrid Execution Modes
-   **Standalone JDBC Mode:** Directly connects to local SQLite database: `src/main/java/org/example/lfrs_group_4_oop/database/lfrs.db`.
-   **HTTP Client-Server Mode:** Triggered via `-DLFRS_CLIENT_MODE=true`. Intercepts all repository/DAO calls using `HttpClientUtils` and routes them to a running Spring Boot REST API server on `localhost:8080` (or Railway production host).
-   **User Toggle:** Login and Signup expose an Online/Offline toggle backed by `ConnectionModeService`. First launch defaults to Online, the selected mode is persisted locally, and Offline data remains local-only with no sync back to the backend.

### Session Management
-   **SceneManager:** Maintains a static `currentUser` session object. Use `SceneManager.getCurrentUser()` to access the logged-in user across different controllers.

### Best Practices
-   **Try-With-Resources:** Mandatory for all JDBC objects (Connection, Statement, ResultSet).
-   **Explicit Columns:** Never use `SELECT *` in production code.
-   **Referential Integrity:** During seeding or testing, always ensure parent entities (Users/Categories) have fixed IDs or are verified before inserting child entities (Items). Use `PRAGMA foreign_keys = OFF` during data cleanup in tests.
-   **Error Handling:** Always wrap `SQLException` in the custom `DatabaseException`.

## Testing Strategy
1.  **Unit Tests:** isolated logic verification.
2.  **Data Tests:** Verification using live SQLite. Ensure referential integrity by disabling foreign keys during setup/cleanup.
3.  **Controller API Mocking:** MockMvc controllers are verified across HTTP requests (`LoginControllerTest`, `ReportControllerTest`, `UserControllerTest`).
4.  **Simulation:** Full lifecycle testing in `SystemEndToEndSimulationTest.java`.

Run all tests: `./mvnw test` (All 117 tests pass successfully)
