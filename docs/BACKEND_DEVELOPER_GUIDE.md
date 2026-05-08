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
- `org.example.lfrs_group_4_oop.database`: Contains `DatabaseManager.java` for connection pooling and schema initialization.
- `org.example.lfrs_group_4_oop.entity`: Contains Plain Old Java Objects (POJOs) representing database tables.
- `org.example.lfrs_group_4_oop.dao`: Data Access Object layer. Contains the SQL implementation for CRUD operations.
- `org.example.lfrs_group_4_oop.repository`: Interfaces defining the contracts for DAOs to promote loose coupling.
- `org.example.lfrs_group_4_oop.validator`: Stateless logic for validating input data before it reaches models or the database.
- `org.example.lfrs_group_4_oop.model`: Business logic, state management, and workflow coordination (e.g., status transitions).
- `org.example.lfrs_group_4_oop.service`: Higher-level business services like `ItemMatcherService` (matching lost/found items) and `ItemDataAggregator` (preparing DTOs for the UI).
- `org.example.lfrs_group_4_oop.controller`: Bridge logic between the UI and backend models. Handles UI events and dependency injection.
- `org.example.lfrs_group_4_oop.dto`: Data Transfer Objects (e.g., `ItemDisplayDto`) optimized for UI display.
- `org.example.lfrs_group_4_oop.exception`: Custom system exceptions (e.g., `ValidationException`, `NotFoundException`).

## Key Functional Capabilities
- **Authentication:** Managed by `UserModel.authenticate(email)`.
- **RBAC:** Admin vs. Standard User roles supported via `UserModel.isAdmin()`.
- **Matching Engine:** `ItemMatcherService` identifies potential matches between Lost and Found items based on keywords and categories.
- **Search Engine:** `ItemRepository.searchByDescription(keyword)` provides SQL-based keyword searching.
- **Claim Workflow:** `ClaimModel` coordinates the 3-way link between Item, Claimant, and Claim records.

## Database Management
### SQLite Integration
The database is stored in a local file: `src/main/java/org/example/lfrs_group_4_oop/database/lfrs.db`.

### DatabaseManager.java
- **Connection:** Use `DatabaseManager.getConnection()` to obtain a `java.sql.Connection`.
- **Initialization:** `initializeDatabase()` is called on startup to ensure all tables and relationships are established.

## Development Workflows

### 1. Adding a New Table
1.  Update the SQL initialization script in `DatabaseManager.initializeDatabase()`.
2.  Create a corresponding class in the `entity` package extending `BaseEntity`.
3.  Define a `Repository` interface and implement it in a `Dao` class.

### 2. Validation & Business Logic
1.  **Validation:** Place input validation rules in the `validator` package.
2.  **Models:** Implement stateful business logic (e.g., status transitions) in the `model` package.

### 3. Service Layer
- Use `service` for logic that coordinates multiple repositories or provides complex functionality like the `ItemMatcherService`.

### 4. Controller Pattern
- Controllers should use `setDependencies()` for model/repository injection.
- Delegate all logic to models; controllers should only handle UI state and navigation.

## Testing Strategy
1.  **Unit Tests:** Logic testing in isolation (`src/test/java/.../entity`, `model`, `validator`).
2.  **Data Tests:** SQL verification using live SQLite (`src/test/java/.../dao`, `repository`).
3.  **Integration Tests:** Simulated E2E workflows (`src/test/java/.../integration/SystemEndToEndSimulation.java`) that exercise the full backend lifecycle.

Run all tests: `./mvnw test`
