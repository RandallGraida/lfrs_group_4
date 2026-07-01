# Java Source Tree Guide

This directory contains the Java production code for the LFRS backend and shared runtime entrypoints.

## Top-Level Entrypoints
- `org.example.lfrs_group_4_oop.shared.AppLauncher` chooses between desktop and server mode.
- `org.example.lfrs_group_4_oop.shared.HelloApplication` starts the JavaFX desktop client.
- `org.example.lfrs_group_4_oop.shared.LfrsApplication` starts the Spring Boot backend.

## Package Map
- `feature.identity` handles login, signup, profile, validation, persistence, and auth APIs.
- `feature.items` handles item lifecycle, search, pagination, archived records, gallery, map, validation, persistence, and item APIs.
- `feature.claims` handles claim submission, validation, persistence, and claim APIs.
- `feature.reporting` handles dashboard metrics, trends, cache helpers, and reporting APIs.
- `feature.ai` handles the assistant UI, chat APIs, local fallback engine, and AI support code.
- `feature.shared` holds cross-feature configuration, exceptions, database bootstrap, utilities, and shared UI cache support.
- `shared` holds the bootstrap classes and reusable base primitives/support.

## Where To Put New Code
- Put JavaFX controllers in `feature.<name>.ui`.
- Put REST controllers in `feature.<name>.api.controller`.
- Put feature-specific services in the owning feature package.
- Put feature-specific persistence in `feature.<name>.api.persistence`.
- Put validation logic in `feature.<name>.validation`.
- Put cross-feature infrastructure in `feature.shared` or `shared`, depending on scope.
- Do not add new production code under retired root-level packages such as `controller`, `service`, `model`, `dao`, `repository`, `entity`, `dto`, `validator`, `database`, `util`, or `config`.

## Persistence And Runtime Support
- Spring/JPA repositories are used for server-backed paths.
- JDBC repositories and DAO implementations support local SQLite execution.
- `shared.persistence.support` contains reusable repository/DAO base support.
- `shared.primitives` contains cross-feature primitives like `BaseEntity`.
- `feature.shared.api.persistence.database` manages database bootstrap and seeding.
- `feature.shared.api.util` contains shared helpers for async work, images, connection mode, and HTTP routing.

## Build And Test Commands
- `./mvnw clean compile`
- `./mvnw spring-boot:run`
- `./mvnw clean javafx:run`
- `./mvnw clean javafx:run -DLFRS_CLIENT_MODE=false`
- `./mvnw test`

Use targeted feature tests first when a change is localized. Use the full suite when the change affects shared code, persistence, or controller wiring.

## Architecture Constraints
- Keep feature-owned types in the owning feature package.
- Keep JavaFX controllers under `feature.<name>.ui`.
- Keep REST controllers under `feature.<name>.api.controller`.
- Keep backend and desktop state transitions routed through the shared runtime entrypoints rather than ad hoc scene loading.

