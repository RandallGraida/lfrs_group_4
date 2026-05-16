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
- `/fxml/item`: Item management and general list views.
- `/fxml/report`: `Report.fxml` for submitting new lost/found reports.
- `/fxml/user`: `Profile.fxml` for managing user account/student details.
- `/fxml/category`: Administrative category management.
- `/styles`: Store all `.css` stylesheets here.
- `/images`: Store icons, logos, and UI-specific images here.

## Development Workflows

### 1. Navigation & Global UI
- **Navigation Bar:** Dashboard, My Reports, Report, and Profile views include a common navigation bar for seamless app-wide access.
- **SceneManager:** Do not load FXML files manually in controllers. Use the `SceneManager` utility for all transitions. It maintains a static `currentUser` session to preserve user context across screens.
- **Dependency Injection:** The `SceneManager` is responsible for calling `setDependencies()` on controllers during view loading.

### 2. Form Handling & Data Display
- **User Profile:** The `Profile.fxml` implements a "View/Edit" lifecycle where fields are read-only by default. Users can toggle "Edit Mode" to modify personal information.
- **Avatar Management:** The profile picture `ImageView` uses direct interaction via a `StackPane`. Clicking the avatar opens a `ContextMenu` to upload a new picture (via `FileChooser`) or delete the current one, persisting the absolute path to the database immediately.
- **Password Security:** The Profile view includes a dedicated section for secure password updates requiring the current password.
- **Photo Submission:** Use `javafx.stage.FileChooser` in controllers to allow users to select images. Store the absolute file path in the database.
- **TableViews & Dashboards:** The main Dashboard and "My Reports" view share a `TableView<ItemDisplayDto>` with `PropertyValueFactory` for automatic data binding. The Dashboard Controller dynamically scopes the data to the `currentUser` when in "My Reports" mode.
- **Item Details:** The `ItemDetail.fxml` displays specific information. It dynamically renders contextual instructions ("How to claim" vs "If found") based on item status and conditionally renders status update controls for Administrators.
- **ComboBox Customization:** Use `StringConverter` to ensure `ComboBox` elements display human-readable names (e.g., Category Name) instead of internal entity strings.

### 3. Styling the UI
- **BootstrapFX:** Apply professional styling using classes like `btn`, `btn-primary`, or `lbl-info`.
- **Global CSS:** Use `styles/main.css` for consistent project-wide layouts.

## Best Practices
- **UI Decoupling:** Keep controllers focused on UI state. Delegate all data logic to Models/Repositories.
- **View Safety:** Check for `null` in controller `initialize()` or `setDependencies()` methods before populating components.
- **Naming Conventions:**
    - FXML files: PascalCase (e.g., `Login.fxml`).
    - IDs: camelCase (e.g., `#emailField`).
