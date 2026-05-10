# Frontend Developer Guide: Lost and Found Reporting System (LFRS)

This guide provides an overview of the frontend development environment, UI technologies, and directory structure for the LFRS project.

## Technical Stack
- **Framework:** JavaFX 21
- **Layout:** FXML (XML-based language for defining UI structure)
- **Styling:** CSS (JavaFX CSS - `.css`)
- **Icons/Images:** Standard image formats (PNG, JPG) and SVG.

## Frontend Directory Structure
All frontend assets are located in the `src/main/resources` directory.

### Core Path
`src/main/resources/org/example/lfrs_group_4_oop/`

### Recommended Folder Structure
For better organization, FXML files are grouped by domain within the `/fxml` folder:
- `/fxml/auth`: `Login.fxml`, `Signup.fxml`
- `/fxml/item`: Item reporting and management.
- `/fxml/category`: Administrative category management.
- `/css`: Store all `.css` stylesheets here.
- `/images`: Store icons, logos, and UI-specific images here.

## Development Workflows

### 1. Navigation & View Transitions
- **SceneManager:** Do not load FXML files manually in controllers. Use the `SceneManager` utility for all transitions.
- **Dependency Injection:** The `SceneManager` is responsible for calling `setDependencies()` on controllers during view loading.

### 2. Creating a New View
1.  **Create FXML:** Create a new `.fxml` file in the appropriate domain folder.
2.  **Define Controller:** Specify the controller class in the FXML root:
    `fx:controller="org.example.lfrs_group_4_oop.controller.YourController"`
3.  **Update SceneManager:** Add a static method to `SceneManager.java` to load and display the new view.

### 3. Styling the UI
- **BootstrapFX:** Apply professional styling using classes like `btn`, `btn-primary`, or `lbl-info`.
- **Global CSS:** Use `styles/main.css` for consistent project-wide layouts.

## Best Practices
- **UI Decoupling:** Keep controllers focused on UI state. Delegate all data logic to Models/Repositories.
- **View Safety:** Check for `null` in controller `initialize()` methods before populating components (e.g., ComboBoxes).
- **Naming Conventions:**
    - FXML files: PascalCase (e.g., `Login.fxml`).
    - IDs: camelCase (e.g., `#emailField`).
