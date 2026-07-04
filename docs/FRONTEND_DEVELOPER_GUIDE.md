# Frontend Developer Guide: Lost and Found Reporting System (LFRS)

This guide covers the two frontend surfaces in the repository:
- the JavaFX desktop UI under `src/main/resources`
- the Angular browser app under `web/`

## JavaFX Desktop Frontend

### Stack
- JavaFX FXML views
- JavaFX CSS styling
- Shared desktop navigation through `SceneManager`
- Async work through `FxAsync`

### Resource Layout
Desktop UI assets live in `src/main/resources/org/example/lfrs_group_4_oop/`:
- `fxml/auth` for login and signup
- `fxml/Dashboard.fxml` for the main dashboard
- `fxml/report/Report.fxml` for report submission
- `fxml/item/ItemDetail.fxml` for item details
- `fxml/gallery/Gallery.fxml` for the gallery
- `fxml/map/Map.fxml` for the campus map
- `fxml/user/Profile.fxml` for the profile screen
- `fxml/archive/ArchivedRecords.fxml` for archived records
- `fxml/ChatPopup.fxml` and `fxml/bot_matches.fxml` for assistant-related views
- `styles/styles.css` and `styles/table.css` for desktop styling
- `images/` for bundled images and logos
- `database/lfrs.db` for the local SQLite database

### Desktop Rules
- Do not load FXML ad hoc inside controllers. Route transitions through `SceneManager`.
- Keep expensive work off the JavaFX Application Thread using `FxAsync`.
- Keep chatbot work asynchronous and preserve the `Thinking...` placeholder behavior.
- Use `StringConverter` for `ComboBox` display values when the underlying model is not user-friendly.
- Keep JavaFX controllers under `feature.<name>.ui`.

### Desktop Behavior Highlights
- Login and signup support online/offline mode selection.
- The dashboard drives search, filters, pagination, metrics, trends, and the assistant panel.
- The report screen switches between lost-item submission and admin cataloging of found items.
- Profiles support avatar updates, password changes, and edit/view toggles.
- The shared session state is owned by `SceneManager`.

## Angular Browser Frontend

### Stack
- Angular 22.0.4
- TypeScript 6.0.3
- RxJS
- Playwright for browser tests
- Node `>=24.15.0`

### Project Layout
- `web/src/app/core` for guards, interceptors, shared services, and shared models
- `web/src/app/features` for feature-specific pages, routes, models, and services
- `web/src/app/layouts` for authenticated and auth-only shell layouts
- `web/src/app/shared` for shared browser models
- `web/src/environments` for environment-specific API URLs
- `web/tests` for Playwright journeys and helpers

### Routing And Data Flow
- Public routes: `login` and `signup`
- Authenticated shell: dashboard, items, profile, and admin archive
- Route protection: `authGuard` protects authenticated routes, `adminGuard` protects archive access
- HTTP requests use `provideHttpClient(withInterceptors([authInterceptor]))`
- API calls read from `environment.apiBaseUrl`
- Session state is persisted in `localStorage` by `AuthService`
- Production Angular builds generate `web/src/environments/environment.generated.ts` from `LFRS_API_BASE_URL` before compilation; the URL must be a non-localhost HTTPS origin with no path, such as `https://api.example.com`.

### Browser Testing
Available scripts from `web/package.json`:
- `npm start`
- `npm run build`
- `npm run configure:prod-env`
- `npm run test`
- `npm run test:unit`
- `npm run test:config`
- `npm run test:e2e`
- `npm run test:e2e:mocked`
- `npm run test:integration`
- `npm run test:smoke`
- `npm run test:sanity`
- `npm run test:regression`
- `npm run test:security`
- `npm run test:accessibility`
- `npm run test:performance`
- `npm run test:load`
- `npm run test:stress`

The full-stack path is `npm run test:e2e`; the mocked browser-only path is `npm run test:e2e:mocked`.

## Cross-Surface Notes
- The desktop client and Angular app talk to the same backend API surface.
- Keep desktop FXML/CSS guidance here; keep Angular component and route details in `web/README.md`.
- Do not treat generated browser artifacts such as `dist/`, `node_modules/`, `playwright-report/`, or `test-results/` as source documentation.
