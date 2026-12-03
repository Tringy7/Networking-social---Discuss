# Discuss Backend Test Implementation Review

Date: 30 November 2026, Asia/Saigon. This iteration expands meaningful behavior tests by module while preserving production behavior. It prioritizes community membership/authorization, category integrity, authentication tokens, notifications, Markdown and member mapping. It does not establish a unit test for every method in the entire backend.

A later [main-feature unit expansion](main-functional-unit-tests.md) records the current unit scenarios. The execution totals below remain this earlier backend unit/integration snapshot.

## Architecture inspected

The backend contains 302 production Java source files. Maven configures Spring Boot 4.1.1 and Java release target 21. Controllers delegate to domain services and Spring Data JPA repositories. Entities contain some domain behavior; request DTOs declare validation constraints. Mapping includes handwritten components and MapStruct-generated implementations. Lombok provides constructors and data accessors.

Security uses stateless JWT authentication, cookie/bearer token resolution, endpoint rules and method authorization. Session validation checks revocation, expiry, account status and token subject. Administrative endpoints require ADMIN. `GlobalExceptionHandler` translates domain errors to HTTP responses; community errors carry `status`, `code` and `message`, and bean validation returns field errors. Response formats differ across exception families.

Integrations include MySQL, Redis, MinIO, SMTP and Google sign-in. Service transactions cover ownership changes, membership review and notification outbox writes. Membership lookup uses a pessimistic community write lock. Existing MySQL conversation tests check concurrent uniqueness and rollback.

Inspected sources include `pom.xml`, application configuration keys, test configurations/fixtures, security and exception handling, community services/controllers/repositories/entities/DTOs, member mapping, user lookup, session/reset-token services, notifications and Markdown utilities. Tests use isolated configuration rather than development credentials.

## Testing strategy

| Layer | Responsibility | Existing tools and isolation |
| --- | --- | --- |
| Unit | Business rules, observable state, rejected writes, mapping fallbacks and utility boundaries | JUnit Jupiter, Mockito and AssertJ; no Spring context or live services |
| API integration | Controller/service/repository behavior, validation, permissions, persistence and error responses | MockMvc, Spring Security Test and isolated H2; media/rate-limit dependencies remain mocked |
| MySQL integration | Persisted relationships and transaction commit/rollback | Testcontainers and real application services/repositories against disposable infrastructure |
| Backend workflows | Cross-module HTTP, cookie and WebSocket journeys | Existing full application workflow suite; no duplicated E2E additions |

Tests follow Arrange–Act–Assert and focus on one behavior. Parameterized cases cover relevant role/status/input alternatives. Unit mocks do not prove transaction/lock guarantees, and H2 does not establish MySQL behavior. Existing dependencies suffice; none were added. Private methods and generated accessors are not tested directly.

## Unit tests added or expanded

| Class | Assessed behavior |
| --- | --- |
| `CommunityAuthorizationServiceTest` | All four public methods; membership, anonymous/inactive-community rejection, bans, private access and owner/moderator roles |
| `CommunityMemberServiceTest` | All 14 public service methods; owner creation, moderator changes, counts/lists, joining/rejoining, private requests, review, active role/pending state, leaving, kicking and ownership transfer |
| `CommunityRulesServiceTest` | Defaults, blank/null rules, BOM and newline normalization, preserved Markdown whitespace |
| `CategoryServiceTest` | All five public methods; missing resources, trimmed inputs, duplicate checks, update identity exclusion, database exception translation and protected deletion |
| `SessionTokenValidatorTest` | Valid session; missing/wrong-type claim, unknown/revoked/expired session, subject mismatch and inactive accounts |
| `PasswordResetTokenServiceTest` | All three public methods; URL-safe secret, hashed Redis storage/TTL, non-consuming lookup, absent/blank token and replay rejection |
| `NotificationServiceTest` | All five public methods; recipient-scoped actions, idempotent reads, unread/all listing, newest-first ordering, exclusions and actor fallback |
| `CommunityNotificationPreferenceServiceTest` | Both public methods; enabled default, stored preference, user/community identity and rejection before writing |
| `PostMarkdownTest` | Both utility methods; missing content, ordered deduplication, remote URL exclusion, 20/21-image boundary and literal replacements |
| `CommunityMemberMapperTest` | Identity, role and date preservation; display-name fallback and avatar URL mapping |

Membership cases verify that rejected actions do not save membership or enqueue events where those effects would be incorrect. Private requests stay pending until review; rejection does not activate membership. Rejoining clears departure state. Owner transfer changes both roles and the community owner; the last private owner cannot leave alone.

See the [method-to-test map](backend-method-test-map.md) for explicit method and test names.

## Integration tests added

| Class | New scenarios |
| --- | --- |
| `CommunityMemberControllerIT` | Persist rejected review/reviewer data; reject cross-community request IDs; preserve last private owner after denied departure; prevent banned users from creating requests/events |
| `ManageCategoryControllerIT` | Invalid slug returns field validation errors without persistence; referenced category deletion returns conflict and preserves the relationship |
| `CommunityMembershipTransactionIT` | MySQL transfer commits community owner and both roles together; enclosing workflow failure rolls back all three written rows |

MySQL fixtures commit unique accounts, memberships and a private community before each test. The rollback case flushes SQL before deliberately failing and checks state in a fresh transaction. Cleanup deletes only fixture rows. Each test installs and clears its security context; HTTP authentication is assessed separately.

## Test folder correction

The initial non-clean attempt found stale IDE-generated error classes for three tests whose paths disagreed with their declared packages. `ChatServiceTest`, `AttachmentMediaServiceTest` and `NotificationOutboxWorkerTest` require production packages to access package-private behavior. Their files now use matching `service/...` test paths. The clean build removes obsolete classes without widening production visibility.

## Execution results

`mvn -B -o clean test` passed **198 cases, zero failures, errors or skips**, finishing at 12:10:31 +07:00. This is 124 additional executed cases compared with the earlier 74-case unit baseline. The clean result supersedes the initial non-clean attempt.

Final combined verification also passed:

```powershell
cd backend
mvn -B -o verify -Pall-tests -DskipE2ETests=true
```

| Layer | Test classes | Executed | Passed | Failed or errored | Skipped |
| --- | ---: | ---: | ---: | ---: | ---: |
| Unit | 28 | 198 | 198 | 0 | 0 |
| Integration | 28 | 236 | 236 | 0 | 0 |
| Total | 56 | 434 | 434 | 0 | 0 |

The final build finished at **12:16:53 +07:00**, taking 2 minutes 31 seconds. Integration execution includes eight additional cases compared with the earlier 228-case baseline. An initial integration assertion expected 403 for the last private owner's departure; the existing contract is 400. The corrected test passed in the final run, which supersedes earlier unsuccessful attempts.

Execution used Java 22.0.2 targeting release 21, Maven 3.9.6 and Docker 28.3.2. Testcontainers supplied MySQL, Redis, MinIO and Mailpit. See [the backend execution snapshot](results/backend-expansion-execution.json) for all case outcomes and test-source hashes. Raw XML is under `backend/target/surefire-reports/` and `backend/target/integration-reports/`; the combined log is `backend/target/test-expansion-final.log`. Source hashes describe this working-tree snapshot rather than an immutable release build.

Backend E2E and frontend/browser tests were explicitly excluded. Earlier chat workflow failures remain historical findings until rerun. The earlier full-stack report is a separate snapshot and must not be added to these totals.

## Production risks and remaining gaps

No production source changed. The earlier `/chat/events` route collision remains a [recorded finding](findings.md); this iteration does not claim to fix or reverify it.

Other services and role combinations still need further scenarios. Priorities include concurrent owner selection/private-request review, more MySQL queries/constraints, reaction/reputation races, outbox failure delivery, Google provider behavior and browser/recovery journeys. Category unit tests simulate database conflicts to check error translation; they do not prove MySQL races. The ownership rollback test verifies an enclosing workflow rollback, rather than every downstream failure.

Data-only DTOs, dependency wiring and framework CRUD do not receive mechanical tests. A passing scenario does not establish complete method or feature coverage. See [test setup](../TESTING.md), [folder structure](../backend-testing-structure.md) and [scope matrix](scope-matrix.md).
