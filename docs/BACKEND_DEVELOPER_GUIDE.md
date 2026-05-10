# Backend Developer Guide: Lost and Found Reporting System (LFRS)

This guide provides an overview of the backend architecture, technologies, and development workflows for the LFRS project.

## Technical Stack
- **Language:** Java 24
- **Database:** SQLite
- **Persistence:** JDBC (Java Database Connectivity)
- **Build System:** Maven
- **Architecture:** Layered (6-Layer)

## Architecture Overview
The project follows a **Layered Architecture** to ensure separation of concerns and maintainability.

### Package Structure
- `org.example.lfrs_group_4_oop.database`: Contains `DatabaseManager.java`. Uses **Batch Processing** for efficient initialization and seeding.
- `org.example.lfrs_group_4_oop.entity`: POJOs representing database tables.
- `org.example.lfrs_group_4_oop.dao`: SQL implementation for CRUD operations. **Strict Rule:** Use explicit column names in SELECT queries (No `SELECT *`).
- `org.example.lfrs_group_4_oop.repository`: Interfaces defining DAO contracts.
- `org.example.lfrs_group_4_oop.validator`: Stateless input validation. Utility classes must have private constructors.
- `org.example.lfrs_group_4_oop.model`: Business logic and workflow coordination (e.g., `UserModel.registerUser`).
- `org.example.lfrs_group_4_oop.service`: High-level services (e.g., `ItemMatcherService`). Uses modern Java Streams (`.toList()`).
- `org.example.lfrs_group_4_oop.controller`: Bridge logic between UI and models.
- `org.example.lfrs_group_4_oop.dto`: Data Transfer Objects optimized for the UI.
- `org.example.lfrs_group_4_oop.exception`: Custom exceptions. Use `DatabaseException` to wrap low-level JDBC failures.

## Key Functional Capabilities
- **Authentication:** Managed by `SignupController` (registration) and `LoginController` (credential verification).
- **User Roles:** New users default to "Standard User". Manual administrative creation is disabled.
- **Matching Engine:** `ItemMatcherService` identifies potential matches using keyword analysis and category filtering.
- **Search Engine:** Keyword-based searching via `ItemRepository`.

## Database Management
### SQLite Integration
Local persistence file: `src/main/java/org/example/lfrs_group_4_oop/database/lfrs.db`.

### Best Practices
- **Try-With-Resources:** Mandatory for all JDBC objects (Connection, Statement, ResultSet).
- **Explicit Columns:** Never use `SELECT *` in production code.
- **Error Handling:** Always wrap `SQLException` in the custom `DatabaseException`.

## Testing Strategy
1.  **Unit Tests:** isolated logic verification.
2.  **Data Tests:** Verification using live SQLite. Ensure referential integrity by creating required parent entities (Categories/Items) in test setup.
3.  **Simulation:** Full lifecycle testing in `SystemEndToEndSimulation.java`.

Run all tests: `./mvnw test`
