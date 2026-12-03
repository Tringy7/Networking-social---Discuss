# Automated Testing Findings

## WebSocket route collision corrected

The original 30 November 2026 run returned HTTP 400 for authenticated `/chat/events` handshakes. Spring selected `ChatConversationController#getConversation` through `/chat/{id}`, then failed to convert `events` to a numeric ID. This prevented the WebSocket handler from receiving the upgrade request.

The conversation GET mapping now uses `/{id:[0-9]+}`. Numeric conversation retrieval remains available, while `/chat/events` reaches the existing WebSocket registration. Read/preference routes, authentication, allowed origins and immediate conversation behavior are unchanged.

A clean targeted E2E build passed all four `ChatWorkflowE2ETest` scenarios at 17:34:40 +07:00 on 30 November 2026: authenticated handshake and peer event delivery; HTTP retry deduplication/history and numeric conversation retrieval; anonymous handshake rejection with 401; authenticated untrusted-origin rejection with 403.

```powershell
cd backend
mvn clean verify -Pe2e -Dit.test=ChatWorkflowE2ETest
```

The targeted `ChatControllerIT` and `EndpointAuthorizationIT` integration run also passed all 158 cases at 17:35:45 +07:00. [Verification evidence](results/chat-route-fix.json) records the 4 E2E and 158 integration cases. Other suites were not rerun for this correction.

The initial verification attempt encountered stale compiled controller output referencing an unqualified `ChatPreferencesRequestDTO`; rebuilding with `clean` removed that class-loading failure. Reload Maven in the IDE after the source-root migration so its compiler uses the current roots.

The earlier Chromium two-account failure is consistent with the same routing issue, but browser tests have not been rerun after this correction. Backend E2E delivery success does not establish browser revalidation. Earlier execution snapshots retain their original failure outcomes.

## Test configuration issues corrected

- Legacy H2 configurations were visible to full application scanning. An `api-slice` profile now separates them from real-infrastructure tests.
- Fresh MySQL schema creation attempted to drop absent foreign keys under `create-drop` with halt-on-error. Disposable test databases now use `create-only`; container disposal cleans the data.
- MySQL log-based readiness could precede successful JDBC connectivity. Infrastructure startup now waits for a listening port and a successful test database connection.
- One generated test username contained a hyphen. Test fixture usernames now respect the existing username pattern.
- The first report workflow assertion incorrectly expected a resolution note in the reporter's abbreviated DTO. It now checks the note in the review response and the outcome in `MyReportResponseDTO`, preserving both API contracts.
- Vitest uncovered-file coverage required the application's alias configuration. Istanbul provides the measured full-source baseline.
- Playwright's default artifact cleanup removed sibling Vitest result files. Browser artifacts now use a separate output directory so consolidated reports retain both layers.

## Environment prerequisite

The attempted Docker Hub MinIO image pull was rejected. Runs use the available project image `discuss-minio:local`; other machines must build that image or configure a compatible one. This prerequisite must not be replaced by a mocked storage service when running the MinIO integration test.

## Coverage and unimplemented scope

Current behavior tests do not provide full acceptance coverage. Consult the scope matrix and `TESTING.md` for remaining workflows, concurrency rules, recovery paths and provider integrations. A passing fast CI job does not imply that the real-infrastructure or browser suites ran.
