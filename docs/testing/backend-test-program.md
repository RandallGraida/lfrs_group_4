# Backend Test Program

This repository now treats backend testing as a categorized program instead of a single `mvn test` bucket.

## Categories

| Category | Purpose | Primary tests |
|---|---|---|
| `smoke` | Prove the Spring Boot app starts and core routes respond | [`BackendSmokeTest`](/Users/randallgraida/Documents/lfrs_group_4_oop/src/test/java/org/example/lfrs_group_4_oop/testing/BackendSmokeTest.java) |
| `sanity` | Quick post-change confidence checks | [`BackendSmokeTest`](/Users/randallgraida/Documents/lfrs_group_4_oop/src/test/java/org/example/lfrs_group_4_oop/testing/BackendSmokeTest.java) |
| `acceptance` | End-to-end backend workflows over HTTP | [`BackendAcceptanceTest`](/Users/randallgraida/Documents/lfrs_group_4_oop/src/test/java/org/example/lfrs_group_4_oop/testing/BackendAcceptanceTest.java) |
| `security` | Auth, role, and injection defenses | [`BackendSecurityTest`](/Users/randallgraida/Documents/lfrs_group_4_oop/src/test/java/org/example/lfrs_group_4_oop/testing/BackendSecurityTest.java) |
| `performance` | Single-user backend latency baseline | [`BackendPerformanceTest`](/Users/randallgraida/Documents/lfrs_group_4_oop/src/test/java/org/example/lfrs_group_4_oop/testing/BackendPerformanceTest.java) |
| `load` | Concurrent read pressure | [`BackendLoadTest`](/Users/randallgraida/Documents/lfrs_group_4_oop/src/test/java/org/example/lfrs_group_4_oop/testing/BackendLoadTest.java) |
| `stress` | Higher-concurrency mixed traffic | [`BackendStressTest`](/Users/randallgraida/Documents/lfrs_group_4_oop/src/test/java/org/example/lfrs_group_4_oop/testing/BackendStressTest.java) |
| `regression` | Stable guardrails for the moved architecture | Existing regression-tagged integration and architecture tests |

`Accessibility` and `interactive testing` remain out of scope for backend-only Spring testing and should be handled in the UI test plan.

## Commands

Run the full backend suite:

```bash
./mvnw test
```

Run smoke checks:

```bash
./mvnw -Dtest=BackendSmokeTest test
```

Run acceptance and security checks:

```bash
./mvnw -Dtest=BackendAcceptanceTest,BackendSecurityTest test
```

Run performance and concurrency checks:

```bash
./mvnw -Dtest=BackendPerformanceTest,BackendLoadTest,BackendStressTest test
```

## Notes

- The new suites use the seeded SQLite database and the real Spring Boot application context.
- `DatabaseManager.initializeDatabase()` is called before the categorized backend suites so the database state is deterministic enough for repeated runs.
- The current load and stress suites are in-process concurrency checks. They are intentionally lighter than a dedicated external `k6`/JMeter deployment, but they do exercise the live backend stack.
