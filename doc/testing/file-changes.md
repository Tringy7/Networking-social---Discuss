# Automated Testing File Changes

This manifest covers the testing implementation. Other pre-existing workspace edits are outside this change.

For the current three-source-root layout, see [test layers and workflows](test-layout.md) and [the latest source migration manifest](test-layout-migration.json). The tables below record the earlier migration.

## Retained and moved tests

| Previous path | Current path |
| --- | --- |
| backend/src/test/java/com/discuss/discuss/controller/admin/AdminControllerIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/admin/AdminControllerIT.java |
| backend/src/test/java/com/discuss/discuss/controller/admin/ManageActivityLogControllerIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/admin/ManageActivityLogControllerIT.java |
| backend/src/test/java/com/discuss/discuss/controller/admin/ManageCategoryControllerIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/admin/ManageCategoryControllerIT.java |
| backend/src/test/java/com/discuss/discuss/controller/admin/ManageCommunityControllerIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/admin/ManageCommunityControllerIT.java |
| backend/src/test/java/com/discuss/discuss/controller/admin/ManagePostControllerIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/admin/ManagePostControllerIT.java |
| backend/src/test/java/com/discuss/discuss/controller/admin/ManageReportControllerIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/admin/ManageReportControllerIT.java |
| backend/src/test/java/com/discuss/discuss/controller/admin/ManageReputationControllerIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/admin/ManageReputationControllerIT.java |
| backend/src/test/java/com/discuss/discuss/controller/admin/ManageUserControllerIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/admin/ManageUserControllerIT.java |
| backend/src/test/java/com/discuss/discuss/controller/auth/AuthApiIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/auth/AuthApiIT.java |
| backend/src/test/java/com/discuss/discuss/controller/chat/ChatControllerIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/chat/ChatControllerIT.java |
| backend/src/test/java/com/discuss/discuss/controller/comment/CommentControllerIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/comment/CommentControllerIT.java |
| backend/src/test/java/com/discuss/discuss/controller/comment/PostCommentControllerIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/comment/PostCommentControllerIT.java |
| backend/src/test/java/com/discuss/discuss/controller/community/CategoryControllerIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/community/CategoryControllerIT.java |
| backend/src/test/java/com/discuss/discuss/controller/community/CommunityControllerIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/community/CommunityControllerIT.java |
| backend/src/test/java/com/discuss/discuss/controller/community/CommunityMemberControllerIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/community/CommunityMemberControllerIT.java |
| backend/src/test/java/com/discuss/discuss/controller/community/ExploreCommunityControllerIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/community/ExploreCommunityControllerIT.java |
| backend/src/test/java/com/discuss/discuss/controller/notification/CommunityNotificationPreferenceControllerIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/notification/CommunityNotificationPreferenceControllerIT.java |
| backend/src/test/java/com/discuss/discuss/controller/notification/NotificationControllerIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/notification/NotificationControllerIT.java |
| backend/src/test/java/com/discuss/discuss/controller/post/PostControllerIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/post/PostControllerIT.java |
| backend/src/test/java/com/discuss/discuss/controller/post/PostFeedControllerIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/post/PostFeedControllerIT.java |
| backend/src/test/java/com/discuss/discuss/controller/report/ReportControllerIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/report/ReportControllerIT.java |
| backend/src/test/java/com/discuss/discuss/controller/user/UserControllerIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/user/UserControllerIT.java |
| backend/src/test/java/com/discuss/discuss/controller/user/UserSearchControllerIntegrationTest.java | backend/src/test/java/com/discuss/discuss/integration/controller/user/UserSearchControllerIT.java |
| backend/src/test/java/com/discuss/discuss/entity/PostTest.java | backend/src/test/java/com/discuss/discuss/unit/entity/PostTest.java |
| backend/src/test/java/com/discuss/discuss/service/admin/AdminReportServiceTest.java | backend/src/test/java/com/discuss/discuss/unit/service/admin/AdminReportServiceTest.java |
| backend/src/test/java/com/discuss/discuss/service/admin/AdminUserServiceTest.java | backend/src/test/java/com/discuss/discuss/unit/service/admin/AdminUserServiceTest.java |
| backend/src/test/java/com/discuss/discuss/service/auth/LocalAuthServiceTest.java | backend/src/test/java/com/discuss/discuss/unit/service/auth/LocalAuthServiceTest.java |
| backend/src/test/java/com/discuss/discuss/service/auth/TokenServiceTest.java | backend/src/test/java/com/discuss/discuss/unit/service/auth/TokenServiceTest.java |
| backend/src/test/java/com/discuss/discuss/service/chat/ChatServiceTest.java | backend/src/test/java/com/discuss/discuss/service/chat/ChatServiceTest.java |
| backend/src/test/java/com/discuss/discuss/service/comment/CommentServiceTest.java | backend/src/test/java/com/discuss/discuss/unit/service/comment/CommentServiceTest.java |
| backend/src/test/java/com/discuss/discuss/service/community/CommunityAuthorizationServiceTest.java | backend/src/test/java/com/discuss/discuss/unit/service/community/CommunityAuthorizationServiceTest.java |
| backend/src/test/java/com/discuss/discuss/service/media/AttachmentMediaServiceTest.java | backend/src/test/java/com/discuss/discuss/service/media/AttachmentMediaServiceTest.java |
| backend/src/test/java/com/discuss/discuss/service/media/MediaStorageServiceTest.java | backend/src/test/java/com/discuss/discuss/unit/service/media/MediaStorageServiceTest.java |
| backend/src/test/java/com/discuss/discuss/service/notification/NotificationOutboxWorkerTest.java | backend/src/test/java/com/discuss/discuss/service/notification/NotificationOutboxWorkerTest.java |
| backend/src/test/java/com/discuss/discuss/service/notification/NotificationServiceTest.java | backend/src/test/java/com/discuss/discuss/unit/service/notification/NotificationServiceTest.java |
| backend/src/test/java/com/discuss/discuss/service/post/PostAttachmentServiceTest.java | backend/src/test/java/com/discuss/discuss/unit/service/post/PostAttachmentServiceTest.java |
| backend/src/test/java/com/discuss/discuss/service/post/PostServiceTest.java | backend/src/test/java/com/discuss/discuss/unit/service/post/PostServiceTest.java |
| backend/src/test/java/com/discuss/discuss/service/report/ReportReviewServiceTest.java | backend/src/test/java/com/discuss/discuss/unit/service/report/ReportReviewServiceTest.java |
| backend/src/test/java/com/discuss/discuss/service/user/UserPrivacyServiceTest.java | backend/src/test/java/com/discuss/discuss/unit/service/user/UserPrivacyServiceTest.java |
| backend/src/test/java/com/discuss/discuss/service/user/UserReputationServiceTest.java | backend/src/test/java/com/discuss/discuss/unit/service/user/UserReputationServiceTest.java |
| frontend/test/api-services.test.mjs | frontend/tests/integration/api/api-services.test.mjs |
| frontend/test/comment-threads.test.mjs | frontend/tests/unit/utils/comment-threads.test.mjs |
| frontend/test/api-services.entry.ts | frontend/tests/support/api-services.entry.ts |

## New test cases and fixtures

- Backend OTP unit tests and custom password/username validator tests.
- Redis OTP, MinIO storage, MySQL rollback/concurrency, and controller-route authorization integration tests.
- DiscussWorkflowE2ETest for authentication, messaging, socket delivery, community content, notifications and report review.
- FullStackEnvironment and BrowserTestApplication for isolated real infrastructure and seeded browser accounts.
- Frontend notification preferences, content input boundaries, protected routing and MSW report-store cases.
- Playwright login, community creation, and two-context messaging workflows.

## Configuration and tooling

- backend/pom.xml: runner separation, Testcontainers, Awaitility and JaCoCo.
- backend/src/test/resources/application-test.yml: isolated full-application profile.
- Existing AbstractApiIntegrationTest, ApiIntegrationTestConfig and migrated AuthApiIT: isolated API slice profile.
- frontend/package.json and package-lock.json: Vitest, RTL, MSW, Playwright, coverage and execution scripts.
- frontend/vitest.config.ts and playwright.config.ts: runner configuration and report output.
- .github/workflows/testing.yml: fast unit and HTTP regression CI with artifacts.
- tools/testing_inventory.py, tools/test_report.py, tools/run-tests.ps1: inventory, consolidation and project runner.
- .gitignore: generated artifacts and explicit testing-tool exceptions.

## Documentation

- doc/TESTING.md, doc/README.md.
- doc/testing/scope-matrix.md, source-inventory.json, findings.md and this manifest.
- doc/testing/results/: detailed JSON, CSV, Markdown, module summary and coverage results.

No production Java or frontend application source was changed by this testing implementation.
