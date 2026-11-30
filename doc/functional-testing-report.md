# Discuss Functional Testing Report

Report date: 30 November 2026, Asia/Saigon. Evidence snapshot: 11:31:25 +07:00 on the same date.

Discuss recorded **340 passed and 2 failed automated test cases out of 342**, giving a **99.42% pass rate**. Both failures concern real-time chat delivery. The recorded suite therefore does not meet an acceptance condition requiring all implemented automated cases to pass. These results describe the existing execution artifacts; no tests were rerun to prepare this report.

For the later backend unit and integration expansion, see [the implementation review](testing/backend-test-expansion.md). The totals below remain the earlier full-stack snapshot.

## Objective and scope

Functional testing checks whether Discuss performs the expected actions for visitors, registered users, community members, owners, moderators and administrators. The assessed areas include authentication, profiles, communities, posts, comments, chat, notifications, reports, administration, media storage and access control.

The evidence combines isolated business-rule tests, API and persistence integration tests, backend workflows and browser workflows. Unit results support the functional assessment but do not independently establish complete user journeys. Parameterized inputs count as separate executed cases; the total is not a count of distinct requirements.

## Test environment and approach

The backend uses JUnit Jupiter, Mockito, AssertJ, Spring Test, Testcontainers, Awaitility and JaCoCo. Controller integration tests include MockMvc and H2 fixtures. Dedicated infrastructure tests and backend workflows use disposable MySQL, Redis, MinIO and Mailpit services. These workflows exercise real application services and persistence.

The frontend uses Vitest, React Testing Library, MSW and Istanbul for unit and integration testing. API mocks in those layers check client behavior. Playwright browser workflows use Chromium and real backend requests with separate test accounts.

Required tools include Java 21 or later, Maven, Node.js, Python 3 and Docker. The recorded infrastructure setup uses `discuss-minio:local`; another machine must provide that image or configure a compatible image. Google authentication is tested with an isolated provider mock rather than a real Google account. See [environment and commands](TESTING.md) for reproducible setup.

## Execution results

| Test level | Executed | Passed | Failed |
| --- | ---: | ---: | ---: |
| Backend unit | 74 | 74 | 0 |
| Backend integration | 228 | 228 | 0 |
| Backend end-to-end | 4 | 3 | 1 |
| Frontend unit | 14 | 14 | 0 |
| Frontend integration | 18 | 18 | 0 |
| Browser end-to-end | 4 | 3 | 1 |
| **Total** | **342** | **340** | **2** |

The consolidated snapshot contains no skipped, blocked or not-run entries. Additional workflows remain outside the implemented suite. Of the 228 backend integration cases, 147 check endpoint authorization; the overall pass rate therefore does not imply equally detailed coverage of every business feature.

## Functional scenarios and observed outcomes

The following rows summarize related assertions. Detailed case IDs, expected outcomes, actual outcomes and execution times are available in the [case register](testing/results/execution.csv).

| Functional area | Scenarios assessed | Recorded outcome |
| --- | --- | --- |
| Authentication | Registration, email OTP activation, cookie login, profile access, token refresh and logout; invalid credentials, inactive accounts and OTP boundaries | The backend registration workflow and existing authentication cases passed. Browser login/session restoration and invalid login passed. |
| User profiles | Profile persistence, privacy rules, user search and reputation rules | Existing unit and API cases passed; a complete browser profile-edit workflow remains outside this evidence. |
| Communities | Creation, membership and role permissions; owner and moderator authorization | Existing unit/API cases passed. Browser creation with persisted ownership passed. |
| Posts | Content operations, feed behavior, attachments and state rules covered by the existing suites | Existing post unit/API cases passed. The cross-module publishing workflow passed. |
| Comments | Replies, editing/deletion permissions and comment operations | Existing comment cases passed. The backend workflow persisted comments and replies. |
| Reports and moderation | Report submission/review rules, administrator decisions and report client behavior | Existing cases passed. Community-owner review changed the reporter-visible outcome to REJECTED in the backend workflow. |
| Notifications | Recipient selection, preferences, read operations and outbox retry rules | Existing cases passed. The cross-module workflow verified persisted notifications; live socket refresh remains affected by the chat defect. |
| Administration and access control | Dashboard and management endpoints, audit filters, account decisions and protected endpoint rejection | Existing admin cases and 147 endpoint authorization cases passed. An exhaustive role matrix remains incomplete. |
| Media and infrastructure | Image validation/processing, MinIO storage operations and Redis OTP behavior | Existing media and Redis cases passed. |
| Chat persistence and HTTP | Conversation operations, participant rules, retry idempotency and recipient message history | Existing HTTP/unit cases and the backend HTTP messaging workflow passed. Repository rollback and concurrent conversation uniqueness cases passed. |
| Real-time chat | Authenticated WebSocket handshake and delivery between two independent browser accounts | Both workflow cases failed; details follow. |

## Defect affecting real-time chat

**Observed behavior:** an authenticated connection to `/chat/events` receives HTTP 400. Recorded server logs show Spring handling `events` as the ID in `/chat/{id}`, then failing to convert it to a numeric value. The WebSocket connection cannot complete. In the browser workflow, the sender sees its saved message while the recipient does not receive a live update.

| Failed case | Expected behavior | Actual behavior |
| --- | --- | --- |
| DISCUSS-7ED75696AD | Successful authenticated WebSocket handshake followed by delivery of the recipient event | `WebSocketHandshakeException`; handshake rejected |
| DISCUSS-8997AA21D6 | A message sent by one browser account becomes visible to the other account | Recipient message visibility assertion timed out |

The two failures are consistent with one routing defect. HTTP messaging remains available. The recorded findings identify a potential impact on notification refresh through the same socket. No production correction is included in this report.

Suggested correction: constrain conversation ID mappings to numeric values or adjust WebSocket mapping precedence. Verification should cover authenticated socket connection and delivery, ordinary conversation retrieval, unauthorized handshakes and origin restrictions. See the [recorded defect analysis](testing/findings.md).

## Coverage and limitations

| Instrumentation metric | Backend | Frontend |
| --- | ---: | ---: |
| Lines | 82.63% | 4.36% |
| Branches | 53.89% | 3.26% |
| Methods or functions | 88.09% | 3.36% |

These percentages measure code instrumentation, not functional requirements coverage. Frontend instrumentation covers a small portion of the application. Browser success currently establishes only the recorded login, invalid-login and community-creation journeys.

Remaining targets include browser registration with OTP, post/comment/moderation journeys, reconnect and offline recovery, exhaustive role combinations, additional MySQL-specific queries, outbox failure delivery, concurrent owner selection, private membership approval, and reaction-driven reputation updates. The [scope matrix](testing/scope-matrix.md) includes planned targets as well as existing coverage.

The report aggregates artifacts from separate runs and the current working tree. It does not establish a clean, immutable release baseline. The earlier [150-case report](functional-test-results.md) is historical and must not be added to the current totals.

## Acceptance assessment and follow-up

The recorded tests support the assessed authentication, content, community, moderation, persistence and HTTP messaging behaviors. Real-time messaging requires correction before acceptance of that feature. Overall system acceptance also requires agreement on the outstanding functional scope and a fresh successful run against the intended release revision.

1. Correct the chat route collision and rerun both failing workflows together with conversation retrieval and socket access-control regressions.
2. Prioritize browser journeys for publishing, comments, moderation and OTP registration.
3. Run a clean backend suite and frontend/browser suites against the release revision; archive raw results, coverage, logs and failure artifacts.
4. Regenerate the consolidated case register and reassess acceptance against agreed requirements.

## Supporting evidence

- [Consolidated execution results](testing/results/execution.md) and [machine-readable cases](testing/results/execution.json).
- [Results by module](testing/results/modules.md), [coverage counters](testing/results/coverage.md) and [findings](testing/findings.md).
- [Testing setup and execution commands](TESTING.md).
- Backend raw reports: `backend/target/surefire-reports`, `backend/target/integration-reports` and `backend/target/e2e-reports`.
- Frontend raw results: `frontend/test-results`; browser report and failure artifacts: `frontend/playwright-report`.
