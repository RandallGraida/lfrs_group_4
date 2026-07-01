# Playwright Test Guide

This directory contains the Playwright browser test suite for the Angular app.

## Scope
- `src/shared` holds shared fixtures, pages, utilities, and browser-level sanity coverage
- `src/auth` covers login, signup, session, accessibility, and security flows
- `src/dashboard` covers dashboard journeys
- `src/items` covers item browsing and reporting journeys
- `src/profile` covers profile workflows
- `src/archive` covers admin archive workflows

## How It Runs
- The Playwright config lives in `web/playwright.config.ts`.
- Tests run from `tests/src`.
- The default browser project is Chromium.
- Full-stack tests start the frontend and backend automatically through the Playwright `webServer` hook.

## Useful Commands
- `npm run test:e2e` for full-stack Playwright coverage
- `npm run test:e2e:mocked` for browser-only coverage
- `npm run test:integration` for the auth integration flow
- `npm run test:smoke` for the basic app smoke path
- `npm run test:sanity` for navigation sanity checks
- `npm run test:regression` for navigation regression coverage
- `npm run test:security` for auth security checks
- `npm run test:accessibility` for accessibility coverage
- `npm run test:performance` for navigation performance checks
- `npm run test:load` for load coverage
- `npm run test:stress` for stress coverage

## Output And Artifacts
- `playwright-report/` contains the HTML report output
- `playwright-results.xml` contains the JUnit results
- `test-results/` contains failure artifacts

Treat those folders as generated output, not source documentation.

