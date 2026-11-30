# Discuss Main Functional Unit Tests

Date: 30 November 2026, Asia/Saigon. The current backend unit evidence contains **452 passing cases across 49 test classes**, with no failures, errors or skips. This adds **254 executed cases** to the previous 198-case unit baseline and adds 21 test classes. The [function-to-test map](main-functional-unit-test-map.md) links 195 method names in 43 selected main-feature components to named scenarios.

These tests assess business functionality through isolated services, domain behavior, validators and mapping rules. Mockito replaces external collaborators; Spring contexts, HTTP requests and live databases are not required for this unit suite. The map covers the selected components, rather than every component or every branch in the backend.

The execution below is the earlier unit-expansion snapshot. See [the test-layout report](test-layout.md) for verification after moving the source roots and splitting workflows.

## Functional coverage

| Main feature | Unit behavior assessed |
| --- | --- |
| Registration and email verification | Pending account creation, normalized email, encoded password, duplicate username/email, profile name, OTP resend, activation and rejection of invalid verification |
| Local and social login | Active local account, inactive local account rejection, invalid credentials, provider email verification, Google account creation/reuse and pending account conversion |
| Password recovery and change | Recovery OTP/token flow, encoded password update, unchanged password rejection, token purpose/account binding, token consumption and session revocation |
| Sessions and tokens | Token issuance, hashed refresh storage, rotation, reuse detection, expired/revoked sessions, subject validation, logout revocation, session listing and ownership restrictions |
| Profiles, privacy and user search | Profile creation/update, omitted-field preservation, public personal-field filtering, birth-date formatting, search mapping and missing profiles |
| Communities | Creation, name normalization/conflicts, owner-only updates, details, community lists, member lists, category filtering, management queries, locked-community visibility and status notifications |
| Community membership | Public join, private requests, approval/rejection, duplicate requests, banned members, rejoining, moderator changes, kicking, leaving and ownership transfer |
| Categories and rules | Category CRUD, duplicate and in-use rejection, database exception translation, default rules, Markdown whitespace and newline normalization |
| Posts and feeds | Publishing/editing, membership denial, immutable community, personal/moderation deletion, restoration, votes, saved posts, pin permissions, feed queries, saved lists and trash restore eligibility |
| Post media and Markdown | Reference ownership, duplicate/index validation, upload reference replacement, media ordering, removed-object cleanup, managed image keys and image-count boundaries |
| Comments | Creation, replies, parent/post matching, empty/oversized content, author edits, moderation deletion, votes and read permission before listing |
| Reports | Submission for posts/comments/communities/messages, duplicate pending rejection, reporter-scoped lists, review decisions, notes, reviewer state, report isolation and captured message evidence |
| Administrator moderation | User locking, community locking, post removal/restoration, report-specific content actions, dashboard counts, rank thresholds and audit records |
| Notifications | Current-recipient operations, idempotent reads, unread/all lists, stable ordering, exclusions, community preferences and existing outbox retry/recipient scenarios |
| Chat | Immediate accepted conversation creation, existing conversation reuse, privacy denial, self-message denial, retry idempotency, message edit/recall/hide, history permission, read cursor, preferences, reactions and blocking |
| Media storage and cleanup | Image processing, MP4 header validation, private headers, filenames, reservation before upload, storage error translation, safe deletion and cleanup callbacks for post/comment/chat uploads |
| Reputation and validation | Weighted vote scores, rank boundaries, configurable thresholds, password confirmation and username validation |

The case counts below group by test source folder. A parameterized input is one executed case; a case is not equivalent to a distinct functional requirement.

| Module | Passed cases |
| --- | ---: |
| Authentication | 74 |
| Users and profiles | 37 |
| Communities and categories, including member mapper | 112 |
| Posts and feeds | 52 |
| Comments | 20 |
| Reports | 22 |
| Notifications | 18 |
| Chat | 41 |
| Media | 26 |
| Administration | 31 |
| Audit | 4 |
| Entity behavior | 5 |
| Validators | 10 |
| **Total** | **452** |

## Organization and conventions

Unit tests live under `backend/src/test/unit/java/com/discuss/discuss/service/<feature>/`. Entity, mapper and validator regressions remain under the same unit source root. The separate Maven source roots preserve matching Java package paths, including package-private service tests. See [the complete folder structure](../backend-testing-structure.md).

Each new scenario names a behavior and checks observable state, returned data, a rejection, or an important side effect. Shared fixture helpers reduce repetition. Parameterized cases cover alternatives such as vote directions, account states, report targets, image kinds and reaction codes. Existing meaningful regression scenarios are retained.

## Execution evidence

Run the entire current unit suite from `backend/`:

```powershell
mvn test
```

The full execution passed 423 cases at 12:40:43 +07:00. Subsequent additions were verified with focused runs for report/reputation, OTP/media and image cleanup. The last image run passed 15 cases at 16:52:32 +07:00. The consolidated **452** uses the latest result per class, counting rerun cases once; it is not a claim that the final 452 all ran in a single invocation.

```powershell
mvn -B -o test
mvn -B -o test -Dtest=AdminReportServiceTest,AdminReputationServiceTest,UserReputationServiceTest
mvn -B -o test -Dtest=OtpServiceTest,MediaStorageServiceTest
mvn -B -o test -Dtest=ImageServiceTest
```

All four successful commands are recorded in [the execution snapshot](results/main-functional-unit-execution.json), including individual case names, times, test sources and SHA-256 hashes. Raw XML remains under `backend/target/surefire-reports/`. Build logs are `main-features-unit-final.log`, `main-features-unit-supplement.log`, `main-features-media-otp-run.log` and `main-features-image-run.log` under `backend/target/`.

An initial new test incorrectly expected registration privacy defaults to be hidden. The entity's actual registration defaults expose birth date and location; the missing-row fallback in `updateMyPrivacy` explicitly uses hidden values. The test was corrected to verify that distinction. Production behavior was preserved.

## Limits and production risks

No production source or dependency was changed. Integration, backend E2E and frontend suites were not rerun for this unit-only expansion; their earlier execution snapshots remain separate.

- Unit mocks verify query selection, parameters and response mapping; they do not execute SQL predicates or prove constraints, locking, transaction atomicity or concurrent behavior. Use the existing MySQL integration tests for those guarantees.
- Image tests invoke registered transaction callbacks explicitly. They verify cleanup decisions, rather than real transaction propagation or database rollback.
- Google verification, Redis and object-storage calls are mocked at unit boundaries. Real provider/network delivery, media playback and socket delivery require integration/workflow tests. The MP4 test checks the implemented file-type-box validation, not complete video decoding.
- Source inspection found no explicit LOCKED/DELETED account rejection in `SocialAuthService.loginWithProvider` before calling `TokenService.issueTokens`. Local login does reject those states, and session validation separately rejects inactive accounts. The social-login account-state policy needs a dedicated regression and production review; these passing cases do not establish that behavior.
- Additional boundary/exception combinations and smaller adapters/support components remain outside the selected function map. Existing WebSocket findings and browser/recovery gaps are described in [findings](findings.md) and the [scope matrix](scope-matrix.md).

The method map and passing suite establish named scenarios for the selected main functions. They do not establish complete requirements or branch coverage.
