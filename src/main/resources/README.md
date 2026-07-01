# JavaFX Resources Guide

This directory contains the JavaFX UI resources used by the desktop client.

## Resource Layout
Resources live under `org/example/lfrs_group_4_oop/`:
- `fxml/auth/Login.fxml` and `fxml/auth/Signup.fxml` for authentication
- `fxml/Dashboard.fxml` for the desktop dashboard and assistant panel
- `fxml/report/Report.fxml` for report submission
- `fxml/item/ItemDetail.fxml` for item details
- `fxml/gallery/Gallery.fxml` for the gallery view
- `fxml/map/Map.fxml` for the map view
- `fxml/user/Profile.fxml` for profile management
- `fxml/archive/ArchivedRecords.fxml` for archived records
- `fxml/ChatPopup.fxml` and `fxml/bot_matches.fxml` for AI/chat-related views
- `styles/styles.css` and `styles/table.css` for desktop styling
- `images/` for bundled UI imagery and logos
- `database/lfrs.db` for the offline SQLite database

## FXML Conventions
- Keep controllers in the matching `feature.<name>.ui` package.
- Keep scene changes routed through `SceneManager` instead of loading views directly from controllers.
- Keep FXML references relative to the resource tree they live in.
- Keep JavaFX naming consistent: PascalCase FXML files and camelCase `fx:id` values.

## Styling And Assets
- `styles/styles.css` is the main desktop stylesheet.
- `styles/table.css` holds table-specific styling.
- Images in `images/` are bundled runtime assets, not generated build output.
- If a new screen needs shared imagery or icons, add them here rather than hardcoding filesystem paths.

## Runtime Notes
- The desktop app initializes the local SQLite database from this tree.
- The dashboard, report, and profile flows all depend on these resources staying in sync with the controller package names.
- If an FXML file changes controller class names, update the controller reference and the corresponding `SceneManager` load path together.

