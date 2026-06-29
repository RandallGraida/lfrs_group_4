# UI/API Split TDD Evidence

## Source
Derived from the in-session modular monolith refactor plan for replacing `feature/shared/web` with feature-owned `ui` and `api` packages.

## User Journeys
- As a maintainer, I want JavaFX presentation classes separated from REST controllers so feature ownership is explicit.
- As a maintainer, I want `SceneManager` to live in a shared UI package so feature modules no longer imply a shared-web layer.
- As a maintainer, I want architecture tests to fail if new production classes are reintroduced under `feature/shared/web`.

## Task Report
- Added a RED architecture test that fails while production code exists under `feature/shared/web`.
  - Command: `./mvnw -q -Dtest=LayerBoundaryTest test`
  - RED evidence: `feature/shared/web should be empty after the ui/api split`
- Moved controllers into feature-owned `ui` and `api` packages, split mixed JavaFX/REST classes, updated FXML and navigation wiring, and updated module exports/opens.
  - Command: `./mvnw -q -Dtest=LayerBoundaryTest,FeatureFacadeWiringTest,AiControllerTest,ItemControllerApiTest,ReportControllerTest,LoginControllerTest,UserControllerTest,SignupControllerTest,DashboardControllerTest,DashboardControllerPaginationTest,ItemDetailControllerTest,ReportControllerViewTest,ArchivedRecordsControllerTest test`
  - GREEN evidence: command exited `0`
- Verified the broader suite after the package migration.
  - Command: `./mvnw -q test`
  - GREEN evidence: command exited `0`
- Added a second RED architecture guard for remaining catch-all shared DTO/entity/validation/repository/DAO packages.
  - Command: `./mvnw -q -Dtest=LayerBoundaryTest test`
  - RED evidence: `feature/shared/dto should be empty after feature ownership moves`
- Moved validators, feature DTOs, entities, repositories, and DAOs into feature-owned packages; kept only shared database/bootstrap, generic utilities, shared exceptions, and base support packages.
  - Commands:
    - `./mvnw -q -DskipTests compile`
    - `./mvnw -q -DskipTests test-compile`
    - `./mvnw -q -Dtest=LayerBoundaryTest,FeatureFacadeWiringTest,UserValidatorTest,ItemValidatorTest,ClaimValidatorTest,StatusTrendTest,UserTest,ItemTest,CategoryTest,ClaimTest,ClaimantTest,UserRepositoryTest,UserDaoTest,ItemRepositoryTest,ItemDaoTest,CategoryDaoTest,ClaimDaoTest,ClaimantDaoTest test`
  - GREEN evidence: all commands exited `0`
- Re-verified the entire Maven suite after the ownership split.
  - Command: `./mvnw -q test`
  - GREEN evidence: command exited `0`

## Test Specification
| # | What is guaranteed | Test file or command | Test type | Result | Evidence |
|---|--------------------|----------------------|-----------|--------|----------|
| 1 | Production code is not allowed to remain in `feature/shared/web` | `LayerBoundaryTest.noProductionClassesRemainInFeatureSharedWebPackage` | architecture | PASS | `./mvnw -q -Dtest=LayerBoundaryTest test` |
| 2 | `SceneManager` still composes feature facades after moving to `feature.shared.ui` | `FeatureFacadeWiringTest` | architecture | PASS | focused Maven test run |
| 3 | AI REST endpoints still accept chat and parse-search requests after the package move | `AiControllerTest` | unit/api | PASS | focused Maven test run |
| 4 | Item REST endpoints still preserve pagination and metrics behavior after splitting from the UI controller | `ItemControllerApiTest` | unit/api | PASS | focused Maven test run |
| 5 | Auth, user, reporting, dashboard, item detail, report view, and archived-record controller behavior still works after the move | focused Maven test run above | mixed unit/integration/view | PASS | focused Maven test run |
| 6 | The full Maven suite still passes after the package restructure | `./mvnw -q test` | regression | PASS | full Maven test run |
| 7 | Shared DTO/entity/validation/repository/DAO catch-all packages are empty after feature ownership moves | `LayerBoundaryTest.noProductionClassesRemainInFeatureSharedCatchAllPackages` | architecture | PASS | `./mvnw -q -Dtest=LayerBoundaryTest test` |
| 8 | Feature-owned validators, DTOs, entities, and persistence types still satisfy their moved unit/DAO tests | focused ownership test run above | unit/data | PASS | focused Maven test run |

## Coverage And Gaps
- Coverage command was not run separately in this session.
- Validation relied on the full existing test suite plus targeted architecture and controller tests.
- `feature/shared` still intentionally retains database bootstrap, generic utilities, and shared exceptions.
- Remaining structural work is now mostly documentation cleanup and any future reduction of direct `SceneManager` DAO construction.
