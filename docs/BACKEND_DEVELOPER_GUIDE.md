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
- `org.example.lfrs_group_4_oop.interfaces`: Contains interfaces defining the contracts for DAOs to promote loose coupling.
- `org.example.lfrs_group_4_oop.model`: Contains business logic and application state.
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
2.  Create a corresponding class in the `entity` package.

### 2. Implementing Data Access (DAO Pattern)
1.  **Interface:** Define the operations in the `interfaces` package (e.g., `UserDao.java`).
2.  **Implementation:** Create the concrete implementation in the `dao` package using JDBC (e.g., `SqliteUserDao.java`).

### 3. Best Practices
- **Resource Management:** Always use try-with-resources for `Connection`, `Statement`, and `ResultSet` objects to avoid memory leaks.
- **Type Safety:** Ensure proper mapping between SQL types and Java types in the `entity` layer.
- **Modular Rules:** New packages must be exported in `module-info.java` to be accessible by other modules or JavaFX.

## Testing
- Backend tests are located in `src/test/java/`.
- Run tests using `./mvnw test`.
- Always verify database connectivity and schema integrity when making changes to the persistence layer.
