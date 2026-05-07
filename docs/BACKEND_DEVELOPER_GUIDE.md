# Backend Developer Guide: Lost and Found Reporting System (LFRS)

This guide provides an overview of the backend architecture, technologies, and development workflows for the LFRS project.

## Technical Stack
- **Language:** Java 24
- **Database:** SQLite
- **Persistence:** JDBC (Java Database Connectivity)
- **Build System:** Maven

## Architecture Overview
The project follows a **Layered Architecture** to ensure separation of concerns and maintainability.

### Package Structure
- `org.example.lfrs_group_4_oop.database`: Contains `DatabaseManager.java` for connection pooling and schema initialization.
- `org.example.lfrs_group_4_oop.entity`: Contains Plain Old Java Objects (POJOs) representing database tables (e.g., `User.java`, `Item.java`).
- `org.example.lfrs_group_4_oop.dao`: Data Access Object layer. Contains the SQL implementation for CRUD operations.
- `org.example.lfrs_group_4_oop.repository`: Contains interfaces defining the contracts for DAOs to promote loose coupling.
- `org.example.lfrs_group_4_oop.validator`: Contains stateless logic for validating input data before it reaches the models or database.
- `org.example.lfrs_group_4_oop.model`: Contains business logic, state management, and workflow coordination.
- `org.example.lfrs_group_4_oop.controller`: Handles UI events and delegates requests to the backend layers.

## Database Management
### SQLite Integration
The database is stored in a local file: `src/main/java/org/example/lfrs_group_4_oop/database/lfrs.db`.

### DatabaseManager.java
- **Connection:** Use `DatabaseManager.getConnection()` to obtain a `java.sql.Connection`.
- **Initialization:** The `initializeDatabase()` method is called on application startup to ensure all tables exist.

## Development Workflows

### 1. Adding a New Table
1.  Update the SQL initialization script in `DatabaseManager.initializeDatabase()`.
2.  Create a corresponding class in the `entity` package extending `BaseEntity`.
3.  Define a `Repository` interface and implement it in a `Dao` class.

### 2. Validation & Business Logic
1.  **Validation:** Place input validation rules (e.g., regex, null checks) in the `validator` package.
2.  **Models:** Implement stateful business logic (e.g., status transitions) in the `model` package, delegating to validators as needed.

### 3. Best Practices
- **Resource Management:** Always use try-with-resources for JDBC objects.
- **Fail Fast:** Use `Validator` classes to catch invalid data at the entry point.
- **Contract-Based:** Always program against `Repository` interfaces rather than concrete `Dao` classes in your models and controllers.

## Testing Strategy
The project uses a multi-tiered testing approach:
1.  **Unit Tests:** Located in `src/test/java/.../entity`, `model`, and `validator`. These test logic in isolation.
2.  **Data Tests:** Located in `src/test/java/.../dao` and `repository`. These use a live SQLite connection to verify SQL logic.
3.  **Integration Tests:** Located in `src/test/java/.../integration`. Uses **TestFX** to verify UI-to-Backend interaction.

Run all tests: `./mvnw test`
