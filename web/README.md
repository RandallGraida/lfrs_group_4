# Angular Web Client Guide

This directory contains the Angular browser frontend for LFRS.

## Stack
- Angular 22.0.4
- TypeScript 6.0.3
- RxJS
- Playwright for browser testing
- Node `>=24.15.0`

## Source Layout
- `src/app/core` for guards, interceptors, services, and shared models
- `src/app/features` for feature pages, routes, services, and models
- `src/app/layouts` for the auth shell and authenticated shell
- `src/app/shared` for shared browser-only models
- `src/environments` for API base URL configuration
- `tests/` for Playwright journeys, helpers, and fixtures

## Routing And State
- Public routes are `login` and `signup`.
- The authenticated shell owns `dashboard`, `items`, `profile`, and admin `archive` routes.
- `authGuard` blocks unauthenticated access.
- `adminGuard` blocks non-admin archive access.
- `authInterceptor` attaches the Bearer token to outgoing HTTP requests.
- `AuthService` persists the current session in `localStorage`.

## Backend Integration
- All services read `environment.apiBaseUrl`.
- `AuthService` calls `/api/auth/login` and `/api/auth/signup`.
- `UsersService` calls `/api/users/by-email` and `/api/users/profile`.
- `ItemsService` calls `/api/items`, `/api/categories`, `/api/archived-items`, and `/api/claims`.
- `DashboardService` calls `/api/items/dashboard-metrics` and `/api/reports/trends`.
- `AiService` calls `/api/ai/chat` and `/api/ai/parse-search`.

Local development uses `src/environments/environment.ts`, which points at `http://localhost:8080`.
Production builds generate `src/environments/environment.generated.ts` from `LFRS_API_BASE_URL` before Angular compilation:

```bash
LFRS_API_BASE_URL=https://api.example.com npm run configure:prod-env
npm run build -- --configuration production
```

`LFRS_API_BASE_URL` must be an absolute HTTPS API origin with no path or trailing slash and must not point to localhost. The generated file is ignored by Git so each deployment can inject the correct Cloudflare Pages/API pairing.

## Commands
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

The full-stack Playwright path is `npm run test:e2e`. The mocked browser-only path is `npm run test:e2e:mocked`.

## Notes
- Keep route changes and guard changes in sync with the backend auth/session behavior.
- Treat `dist/`, `node_modules/`, `playwright-report/`, `test-results/`, and generated artifacts as build output, not source documentation.
