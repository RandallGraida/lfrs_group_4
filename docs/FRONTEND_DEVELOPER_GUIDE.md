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
For better organization, please follow this structure within the core path:
- `/fxml`: Store all `.fxml` layout files here.
- `/css`: Store all `.css` stylesheets here.
- `/images`: Store icons, logos, and UI-specific images here.

## Development Workflows

### 1. Creating a New View
1.  **Create FXML:** Create a new `.fxml` file in the resources folder.
2.  **Define Controller:** In the FXML root element, specify the controller class from the `controller` package:
    `fx:controller="org.example.lfrs_group_4_oop.controller.YourController"`
3.  **Link Controller:** Ensure all UI elements with `fx:id` and action handlers (`onAction="#methodName"`) have matching `@FXML` annotations in the Java controller class.

### 2. Styling the UI
- **Global Styles:** Create a `main.css` file to define consistent colors, fonts, and spacing.
- **Loading CSS:** Attach stylesheets in the FXML file or programmatically in the controller/application class:
  ```java
  scene.getStylesheets().add(getClass().getResource("css/style.css").toExternalForm());
  ```
- **Component Specific Styles:** Use inline styles only for minor adjustments; prefer external CSS classes.

### 3. Using Interactive Elements
- **ControlsFX:** Utilize advanced controls like `Notifications`, `PopOver`, and `SearchableComboBox` for a richer user experience.
- **BootstrapFX:** Apply Bootstrap-like styling to standard JavaFX controls using the provided CSS classes (e.g., `btn`, `btn-primary`).

## Best Practices
- **Separation of Concerns:** Keep layout (FXML), styling (CSS), and logic (Java Controller) strictly separate.
- **Naming Conventions:**
    - FXML files: `snake_case.fxml` (e.g., `login_view.fxml`).
    - CSS classes: `kebab-case` (e.g., `submit-button`).
- **Responsive Design:** Use layout containers like `GridPane`, `VBox`, and `HBox` with appropriate alignment and spacing to ensure the UI looks good on different window sizes.
