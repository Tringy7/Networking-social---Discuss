# Discuss Automated Testing

## Architecture and scope

Tests follow the behavior pyramid: isolated branching rules in unit tests, HTTP and persistence contracts in integration tests, and complete cross-module journeys in E2E. See [scope matrix](testing/scope-matrix.md) and [source inventory](testing/source-inventory.json). The matrix includes remaining targets; it does not claim every endpoint or requirement has complete coverage.

Review the [file migration manifest](testing/file-changes.md), [findings](testing/findings.md), [results by module](testing/results/modules.md), and [coverage baseline and proposed floors](testing/results/coverage.md).

Production services, API contracts, schema definitions and UI have not been changed for testing.

```text
backend/src/test/
  unit/java/com/discuss/discuss/
    service/{admin,audit,auth,chat,comment,community,media,notification,post,report,user}/
    entity/
    mapper/
    validator/
  integration/java/com/discuss/discuss/
    integration/{controller,repository,redis,media,security}/
    support/containers/
  e2e/java/com/discuss/discuss/e2e/
    workflows/
    support/AbstractWorkflowE2ETest.java
  resources/application-test.yml
frontend/tests/
  unit/{utils,stores}/
  integration/{api,auth,report}/
  e2e/workflows/
  support/
```

Each layer is a Maven test source root, registered by build-helper-maven-plugin. Unit service packages match production packages, allowing package-private collaborators without reflection or production visibility changes. Shared API/container fixtures live in the integration source root; workflow HTTP/account helpers live in the E2E root. All roots compile into the test classpath, while Surefire/Failsafe select which suites run. Unit execution does not start Spring or containers. Reload the Maven project in the IDE after this migration.

E2E classes are separated into Authentication, UserProfile, Community, CommunityModeration, Post, Comment, Chat, Notification, Reputation, Report, Admin, Media and CrossModule workflows. The original four workflow scenarios remain enabled. See [the layout report](testing/test-layout.md), [main functional unit report](testing/main-functional-unit-tests.md) and [function map](testing/main-functional-unit-test-map.md).

## Dependencies and environment

Use Java 21 or later, Maven, Node compatible with the frontend package engine requirements, Python 3 for reporting, and Docker for real infrastructure and E2E. Run `npm ci` inside `frontend`, then `npx playwright install chromium`. PowerShell users can use `npm.cmd` and `npx.cmd` when script execution policy blocks the `.ps1` launchers.

Backend: JUnit Jupiter, Mockito, AssertJ, Spring Test, Testcontainers, Awaitility and JaCoCo. Frontend: Vitest, React Testing Library, user-event, MSW, Playwright and Istanbul coverage. Versions are recorded in Maven and the npm lockfile.

Real infrastructure uses disposable containers: MySQL 8.4, Redis 7.4, MinIO and Mailpit. Ports are dynamically allocated except the browser harness application at 18080 and Vite at 5173. No host development database, Redis, object bucket or SMTP server is used. Container cleanup uses Testcontainers/Ryuk. Do not enable reusable containers for these tests.

The current environment has the project's `discuss-minio:local` image. It is required by default. Build that image from the project's available MinIO source/binary, or supply a compatible MinIO image with `-Ddiscuss.test.minio.image=<image>`. This external prerequisite also applies to browser tests; set `JAVA_TOOL_OPTIONS=-Ddiscuss.test.minio.image=<image>` before launching Playwright. Docker Hub rejected the previously attempted public MinIO image, so image availability must be checked on new machines.

The full application uses profile `test` and explicitly loads only `application-test.yml`, preventing the development `.env` import. JWT and account credentials are test-only. Mailpit captures outbound mail locally. The profile creates tables only in a new disposable database and fails on DDL errors. The existing H2 HTTP slice uses profile `api-slice`; both profiles are confined to test sources.

The browser harness seeds `browser_alice`, `browser_bob`, and `browser_admin` with password `Browser-test-123`. These accounts exist only in its disposable database. Never point the harness at a persistent database. The harness and backend E2E use real internal services and repositories.

## Run tests

Run backend commands from `backend`:

| Scope | Command |
| --- | --- |
| Unit | `mvn test` |
| Integration | `mvn verify -Pintegration` |
| Backend E2E | `mvn verify -Pe2e` |
| All backend levels and coverage | `mvn clean verify -Pall-tests` |
| One unit module | `mvn test -Dtest=*Post*Test` |
| One integration module | `mvn verify -Pintegration -Dit.test=*Post*IT` |
| One E2E class | `mvn verify -Pe2e -Dit.test=AuthenticationWorkflowE2ETest` |
| Coverage after unit tests | `mvn verify` |

Surefire runs `*Test` excluding `*E2ETest`. Failsafe has separate executions for `*IT` and `*E2ETest`; verify propagates failures. Clean once after migrating packages to remove obsolete compiled classes. Do not run simultaneous Maven builds into the same target directory.

Run frontend commands from `frontend`:

| Scope | Command |
| --- | --- |
| Unit | `npm run test:unit` |
| Integration | `npm run test:integration` |
| Unit and integration | `npm test` |
| Coverage | `npm run test:coverage` |
| Browser E2E | `npm run test:e2e` |
| One module | `npm test -- tests/integration/report` |
| One browser module | `npm run test:e2e -- tests/e2e/auth` |
| All frontend | `npm run test:all` |

Playwright starts its own backend and frontend and refuses to reuse an existing server. Leave 18080 and 5173 free. Browser tests send real requests; they do not intercept backend APIs. Browser installation and Docker may require host permission on managed workstations.

From the repository root on Windows, run `powershell -ExecutionPolicy Bypass -File tools/run-tests.ps1 -Level all`. Accepted levels are `unit`, `integration`, `e2e` and `all`. The runner continues collecting results after a failing layer, generates reports and exits nonzero if any command failed. `all` runs coverage and all E2E tests explicitly; application development startup does not run tests.

## Test data and conventions

Preserve existing behavior assertions during migration. Use Arrange–Act–Assert, descriptive condition/result names, parameterized boundary cases and nested groups where a class has multiple distinct features. Do not test data-only DTOs, Lombok methods or framework CRUD in isolation.

The H2 API fixture provides rollback-scoped users, communities and posts. Container workflow accounts use unique usernames and real registration. Redis cases use unique email keys. The MySQL concurrency case uses two threads, independent transactions, a start barrier, bounded futures and assertions on both results and the final persisted state. It tests the database uniqueness guarantee; it does not establish every service concurrency rule.

Awaitility and WebSocket message queues wait for observable results. Do not add fixed sleeps for asynchronous work. Frontend stores reset between tests; HTTP mocks are restored and MSW rejects unhandled requests. Add an E2E only when it verifies a complete user journey rather than duplicating low-level cases.

## Reports and coverage

Run `python tools/test_report.py` from the root after execution. Read [execution report](testing/results/execution.md), [JSON](testing/results/execution.json), or [CSV](testing/results/execution.csv). Each case includes an ID, module, level, feature, class, method, scenario, expected/actual assertion outcome, status, time and error. Expected outcomes summarize the test's behavior assertions; inspect the source for exact asserted fields and values. No Excel export existed, so CSV provides spreadsheet interoperability.

Statuses are PASSED, FAILED, SKIPPED, BLOCKED and NOT RUN. Missing evidence is never converted to a pass. The aggregator ignores obsolete Java packages and reports older than modified test sources. It does not prove source revision identity for arbitrary reused build artifacts: use clean builds for release evidence. Preserve or archive execution reports before the next run. Raw backend results are in `backend/target/{surefire-reports,integration-reports,e2e-reports}`. Frontend raw results are in `frontend/test-results`; browser failure traces/screenshots are available through `frontend/playwright-report`.

JaCoCo HTML/XML: `backend/target/site/jacoco/`. Its root and per-package counters report lines, branches and methods. Frontend HTML/JSON/LCOV: `frontend/coverage/`. Functions are the JavaScript equivalent of method coverage. Both tools retain untested business code in the denominator. Report JSON includes available coverage counters. JaCoCo accumulates data across separately launched layers; `mvn clean verify -Pall-tests` creates a fresh combined baseline.

Do not impose an arbitrary high coverage gate. First establish a successful clean baseline; then prevent regression in reviewed business packages and raise branch coverage as missing behavior tests are added. A future global floor should reflect that baseline, with an agreed margin, rather than excluding important services.

## Remaining scope

The implemented suite is a foundation with retained regression cases, not complete coverage of the attached specification. Remaining targets include browser registration and OTP entry, post/comment/moderation browser journeys, reconnect and offline recovery, exhaustive endpoint role matrices, all MySQL-specific queries, outbox delivery under failure, concurrent owner selection, membership approval, reactions and reputation updates. Browser community creation and two-account messaging have implemented workflow cases; consult their actual execution status, particularly the known socket defect. Google authentication still uses an isolated provider mock in existing API tests; no real Google account is used.

Workflow cases check real registration, OTP activation, cookie login, profile access, refresh, logout and captured mail; HTTP messaging, WebSocket delivery and retry idempotency; and community creation, joining, posts, comments, replies, persisted notifications and report review. Repository tests check rollback and concurrent uniqueness. These cases must not be described as comprehensive system acceptance testing, and implemented scenarios are not passes unless execution evidence confirms them.
