# Project Instructions: LFRS Group 4 OOP

## Foundational Mandate
- **Documentation Alignment:** The instructions in this file must ALWAYS follow and align with the technical standards, architectural patterns, and development workflows defined in the `docs/` folder (e.g., `BACKEND_DEVELOPER_GUIDE.md`, `FRONTEND_DEVELOPER_GUIDE.md`). The `docs/` folder is the primary source of truth for the project.

## Project Overview
This is a modular JavaFX application developed using Java 24 and Maven. It follows the Java Platform Module System (JPMS).

## Technical Stack
- **Language:** Java 24
- **Framework:** JavaFX 21.0.6
- **Database:** SQLite (Local Persistence)
- **Persistence:** JDBC
- **Build System:** Maven (using Maven Wrapper `./mvnw`)
- **Architecture:** 6-Layer Modular Architecture

## Project Structure
- **Module Name:** `org.example.lfrs_group_4_oop`
- **Base Package:** `org.example.lfrs_group_4_oop`
- **Layered Architecture:**
  - `.controller`: Bridge logic between UI and backend (Dependency Injection pattern). Includes `DashboardController`, `ReportController`, and `UserController` (Profile management).
  - `.service`: High-level business logic (e.g., `ItemMatcherService`, `ItemDataAggregator`).
  - `.model`: Stateful business rules and workflow coordination (e.g., `ItemModel`, `UserModel` with `updateProfile`).
  - `.validator`: Stateless input validation rules.
  - `.repository`: Interface-based persistence contracts for loose coupling.
  - `.dao`: Concrete JDBC/SQLite implementations of repositories. Uses `INSERT OR REPLACE` for reliable seeding.
  - `.entity`: POJOs representing database tables. `User` entity includes `studentNo`, `program`, and `section`.
  - `.dto`: Data Transfer Objects for UI optimization (e.g., `ItemDisplayDto`).
  - `.exception`: Custom system exceptions (e.g., `DatabaseException`).
  - `.database`: `DatabaseManager.java` and `lfrs.db`.
- **Main Application:** `src/main/java/org/example/lfrs_group_4_oop/HelloApplication.java`
- **Resources:**
  - `fxml/`: Subfolders organized by domain (auth, item, category, claim, claimant, report, user).
  - `styles/`: CSS files.
  - `images/`: UI assets.

## Development Workflows
- **Database:** Tables are auto-initialized and seeded on startup via `DatabaseManager`. Use `try-with-resources` for all JDBC calls. All DAOs must use explicit column names in SELECT queries.
- **Session Management:** `SceneManager` maintains a static `currentUser` session object. Access via `SceneManager.getCurrentUser()`.
- **Navigation:** Use `SceneManager` for all view transitions. It handles FXML loading, absolute resource path resolution, and Dependency Injection. Includes a global navigation bar at the top of main views (Dashboard, Report, Profile).
- **Profile Management:** Users can view and update their personal/student details via the dedicated Profile page. Updates persist to the database immediately.
- **Reporting:** Use the dedicated Report page for submitting new items. Supports photo selection via `FileChooser` and dynamic category population.
- **Dashboard:** Administrators have a comprehensive overview with a searchable/scrollable `TableView` including columns for Description, Category, Date, Location, and Status.
- **Testing:** 
  - Unit/Data tests in `src/test/java`.
  - Automated E2E simulation in `src/test/java/.../integration/SystemEndToEndSimulationTest.java`.
  - Use `./mvnw test` to run all verification.

## Coding Standards
- Adhere to standard Java naming conventions (PascalCase for classes, camelCase for methods/variables).
- Use `StringConverter` for clean `ComboBox` object displays.
- Ensure all FXML files have corresponding controllers in the same package structure.
- Maintain strict type safety and avoid raw types.
- Utility classes must have private constructors to prevent instantiation.
