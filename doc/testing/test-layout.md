# Discuss Test Layers and Workflows

The backend test sources are separated into `backend/src/test/unit/java`, `backend/src/test/integration/java` and `backend/src/test/e2e/java`. Shared test configuration stays in `backend/src/test/resources`. The build-helper Maven plugin registers the three roots so Java packages and directory paths match, including tests for package-private service collaborators.

## Test responsibilities

| Layer | Scope | Discovery |
| --- | --- | --- |
| Unit | Individual service functions and decisions with mocked collaborators; retained domain, mapper and validator regressions | Surefire: `*Test.java`, excluding `*E2ETest.java` |
| Integration | API-to-service-to-repository interactions, security, persistence and infrastructure; shared API/container fixtures | Failsafe: `*IT.java` |
| E2E | Complete HTTP workflows using real application services, disposable MySQL, Redis, MinIO and Mailpit | Failsafe: `*E2ETest.java` |

All 49 existing unit test classes remain in the unit source root, primarily under `com/discuss/discuss/service/<feature>`. No test suite remains in a separate top-level `service` source folder. Production package visibility and business logic are unchanged.

## E2E workflow classes

Under `src/test/e2e/java/com/discuss/discuss/e2e/workflows/`:

| Class | Journey |
| --- | --- |
| `AuthenticationWorkflowE2ETest` | Registration, OTP activation, login cookies, profile access, refresh, logout and captured mail |
| `UserProfileWorkflowE2ETest` | Profile update and hiding personal fields from another signed-in account |
| `CommunityWorkflowE2ETest` | Public community creation, join and leave |
| `CommunityModerationWorkflowE2ETest` | Private request, unauthorized review rejection, approval, moderator appointment and owner transfer |
| `PostWorkflowE2ETest` | Publish, edit, save, delete, trash visibility and restoration |
| `CommentWorkflowE2ETest` | Root comment, reply, author-only editing and deletion |
| `ChatWorkflowE2ETest` | Authenticated WebSocket delivery plus HTTP message retry deduplication and recipient history |
| `NotificationWorkflowE2ETest` | Outbox-driven comment notification, recipient-only read, read-all and deletion |
| `ReputationWorkflowE2ETest` | Author score after another user upvotes, downvotes and removes a vote |
| `ReportWorkflowE2ETest` | Submission, duplicate rejection, owner review and reporter-visible outcome |
| `AdminWorkflowE2ETest` | Role restriction, administrator statistics and community lock/unlock enforcement |
| `MediaWorkflowE2ETest` | Multipart avatar upload, persisted URL and decoding the actual MinIO object |
| `CrossModuleWorkflowE2ETest` | Existing publish/comment/reply/notification/report-review journey across community roles |

The original four cases were moved without dropping their assertions: one authentication case, two chat cases and one cross-module case. Ten additional cases provide meaningful journeys for the other named workflows. There are 14 E2E cases in 13 classes, rather than empty class placeholders.

`e2e/support/AbstractWorkflowE2ETest` owns shared account creation, HTTP helpers and application configuration. Each workflow owns its business assertions and unique data. Workflows do not depend on execution order. The administrator fixture promotes only its newly registered test account and logs in again to obtain the ADMIN claim. Shared infrastructure is disposable and does not use development data.

## Commands

From `backend/`:

```powershell
mvn test
mvn verify -Pintegration
mvn verify -Pe2e
mvn verify -Pe2e -Dit.test=PostWorkflowE2ETest
mvn clean verify -Pall-tests
```

Reload the Maven project in the IDE to recognize the source roots. `resources` is configuration, not a fourth test suite. Full E2E execution still requires Docker and the configured MinIO image; see [setup](../TESTING.md).

## Verification

A later [WebSocket routing correction](findings.md#websocket-route-collision-corrected) passed all four targeted chat E2E scenarios. The table below remains the earlier layout-verification snapshot.

The clean `mvn -B -o clean verify -Pall-tests` run discovered the new source roots and executed all layers. Latest results, after the corrected media fixture was rerun:

| Layer | Test classes | Cases | Passed | Failed | Skipped |
| --- | ---: | ---: | ---: | ---: | ---: |
| Unit | 49 | 452 | 452 | 0 | 0 |
| Integration | 28 | 236 | 236 | 0 | 0 |
| E2E | 13 | 14 | 13 | 1 | 0 |
| Total | 90 | 702 | 701 | 1 | 0 |

The all-tests build finished at 17:08:12 +07:00 and failed E2E verification. The initial media fixture supplied a 32-pixel image but asserted a 256-pixel output; processing correctly avoids upscaling. Its input was changed to 512 by 300 pixels to verify resizing/cropping, and `mvn -B -o verify -Pe2e -Dit.test=MediaWorkflowE2ETest` passed at 17:09:56 +07:00. The table counts that latest media outcome once.

At that snapshot, the remaining failure was `ChatWorkflowE2ETest.shouldDeliverChatEventsAfterAuthenticatedWebSocketHandshake`: `/chat/events` is handled by `/chat/{id}`, causing HTTP 400 while converting `events` to a numeric ID. HTTP chat retry/history passed. The regression stayed enabled, and that complete run was not green. The later routing correction is documented above; it was separate from the test-structure migration.

[Backend execution evidence](results/test-layout-execution.json) records each case, source path/hash and raw report location. [Consolidated results](results/execution.md) additionally include earlier frontend artifacts; frontend/browser tests were not rerun for this migration. The main build log is `backend/target/test-layout-all.log`, and the media rerun log is `backend/target/test-layout-media-rerun.log`.

## Supporting documents

- [Complete folder tree](../backend-testing-structure.md).
- [Source migration manifest](test-layout-migration.json).
- [Main functional unit report](main-functional-unit-tests.md) and [function map](main-functional-unit-test-map.md).
- [Recorded findings](findings.md).
