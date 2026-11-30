# Discuss Backend Testing Structure

The backend has three test suite source roots: `unit`, `integration` and `e2e`. Shared configuration remains in `resources`. Maven build-helper registers each Java source root, and Surefire/Failsafe select suites by class suffix.

| Test source root | Java files | Responsibility |
| --- | ---: | --- |
| `src/test/unit/java` | 49 | Isolated service functions, plus retained domain, mapper and validator regressions |
| `src/test/integration/java` | 32 | 28 API/infrastructure suites and four shared fixtures |
| `src/test/e2e/java` | 14 | 13 workflow suites and one shared HTTP/account helper |

## Folder tree

```text
backend/src/test/
|-- e2e/
|   `-- java/
|       `-- com/
|           `-- discuss/
|               `-- discuss/
|                   `-- e2e/
|                       |-- support/
|                       |   `-- AbstractWorkflowE2ETest.java
|                       `-- workflows/
|                           |-- AdminWorkflowE2ETest.java
|                           |-- AuthenticationWorkflowE2ETest.java
|                           |-- ChatWorkflowE2ETest.java
|                           |-- CommentWorkflowE2ETest.java
|                           |-- CommunityModerationWorkflowE2ETest.java
|                           |-- CommunityWorkflowE2ETest.java
|                           |-- CrossModuleWorkflowE2ETest.java
|                           |-- MediaWorkflowE2ETest.java
|                           |-- NotificationWorkflowE2ETest.java
|                           |-- PostWorkflowE2ETest.java
|                           |-- ReportWorkflowE2ETest.java
|                           |-- ReputationWorkflowE2ETest.java
|                           `-- UserProfileWorkflowE2ETest.java
|-- integration/
|   `-- java/
|       `-- com/
|           `-- discuss/
|               `-- discuss/
|                   |-- integration/
|                   |   |-- controller/
|                   |   |   |-- admin/
|                   |   |   |   |-- AdminControllerIT.java
|                   |   |   |   |-- ManageActivityLogControllerIT.java
|                   |   |   |   |-- ManageCategoryControllerIT.java
|                   |   |   |   |-- ManageCommunityControllerIT.java
|                   |   |   |   |-- ManagePostControllerIT.java
|                   |   |   |   |-- ManageReportControllerIT.java
|                   |   |   |   |-- ManageReputationControllerIT.java
|                   |   |   |   `-- ManageUserControllerIT.java
|                   |   |   |-- auth/
|                   |   |   |   `-- AuthApiIT.java
|                   |   |   |-- chat/
|                   |   |   |   `-- ChatControllerIT.java
|                   |   |   |-- comment/
|                   |   |   |   |-- CommentControllerIT.java
|                   |   |   |   `-- PostCommentControllerIT.java
|                   |   |   |-- community/
|                   |   |   |   |-- CategoryControllerIT.java
|                   |   |   |   |-- CommunityControllerIT.java
|                   |   |   |   |-- CommunityMemberControllerIT.java
|                   |   |   |   `-- ExploreCommunityControllerIT.java
|                   |   |   |-- notification/
|                   |   |   |   |-- CommunityNotificationPreferenceControllerIT.java
|                   |   |   |   `-- NotificationControllerIT.java
|                   |   |   |-- post/
|                   |   |   |   |-- PostControllerIT.java
|                   |   |   |   `-- PostFeedControllerIT.java
|                   |   |   |-- report/
|                   |   |   |   `-- ReportControllerIT.java
|                   |   |   `-- user/
|                   |   |       |-- UserControllerIT.java
|                   |   |       `-- UserSearchControllerIT.java
|                   |   |-- media/
|                   |   |   `-- MinioStorageIT.java
|                   |   |-- redis/
|                   |   |   `-- OtpRedisIT.java
|                   |   |-- repository/
|                   |   |   |-- CommunityMembershipTransactionIT.java
|                   |   |   `-- ConversationRepositoryIT.java
|                   |   `-- security/
|                   |       `-- EndpointAuthorizationIT.java
|                   `-- support/
|                       |-- containers/
|                       |   `-- FullStackEnvironment.java
|                       |-- AbstractApiIntegrationTest.java
|                       |-- ApiIntegrationTestConfig.java
|                       `-- BrowserTestApplication.java
|-- resources/
|   |-- mockito-extensions/
|   `-- application-test.yml
`-- unit/
    `-- java/
        `-- com/
            `-- discuss/
                `-- discuss/
                    |-- entity/
                    |   `-- PostTest.java
                    |-- mapper/
                    |   `-- community/
                    |       `-- CommunityMemberMapperTest.java
                    |-- service/
                    |   |-- admin/
                    |   |   |-- AdminCommunityServiceTest.java
                    |   |   |-- AdminPostServiceTest.java
                    |   |   |-- AdminReportServiceTest.java
                    |   |   |-- AdminReputationServiceTest.java
                    |   |   |-- AdminServiceTest.java
                    |   |   `-- AdminUserServiceTest.java
                    |   |-- audit/
                    |   |   `-- ActivityLogServiceTest.java
                    |   |-- auth/
                    |   |   |-- LocalAuthServiceTest.java
                    |   |   |-- OtpServiceTest.java
                    |   |   |-- PasswordResetTokenServiceTest.java
                    |   |   |-- SessionTokenValidatorTest.java
                    |   |   |-- SocialAuthServiceTest.java
                    |   |   `-- TokenServiceTest.java
                    |   |-- chat/
                    |   |   |-- ChatConversationServiceTest.java
                    |   |   |-- ChatMessageServiceTest.java
                    |   |   |-- ChatPrivacyServiceTest.java
                    |   |   |-- ChatReactionServiceTest.java
                    |   |   |-- ChatRequestServiceTest.java
                    |   |   `-- ChatServiceTest.java
                    |   |-- comment/
                    |   |   |-- CommentQueryServiceTest.java
                    |   |   `-- CommentServiceTest.java
                    |   |-- community/
                    |   |   |-- CategoryServiceTest.java
                    |   |   |-- CommunityAuthorizationServiceTest.java
                    |   |   |-- CommunityInfoServiceTest.java
                    |   |   |-- CommunityMemberServiceTest.java
                    |   |   |-- CommunityRulesServiceTest.java
                    |   |   `-- CommunityServiceTest.java
                    |   |-- media/
                    |   |   |-- AttachmentMediaServiceTest.java
                    |   |   |-- ImageServiceTest.java
                    |   |   `-- MediaStorageServiceTest.java
                    |   |-- notification/
                    |   |   |-- CommunityNotificationPreferenceServiceTest.java
                    |   |   |-- NotificationOutboxWorkerTest.java
                    |   |   `-- NotificationServiceTest.java
                    |   |-- post/
                    |   |   |-- PostAttachmentServiceTest.java
                    |   |   |-- PostMarkdownTest.java
                    |   |   |-- PostQueryServiceTest.java
                    |   |   `-- PostServiceTest.java
                    |   |-- report/
                    |   |   |-- ReportReviewServiceTest.java
                    |   |   `-- ReportServiceTest.java
                    |   `-- user/
                    |       |-- PublicUserProfileServiceTest.java
                    |       |-- UserPrivacyServiceTest.java
                    |       |-- UserProfileServiceTest.java
                    |       |-- UserReputationServiceTest.java
                    |       |-- UserSearchServiceTest.java
                    |       `-- UserServiceTest.java
                    `-- validator/
                        |-- PasswordMatchesValidatorTest.java
                        `-- UniqueUsernameValidatorTest.java
```

## Execution

Run from `backend/`:

| Scope | Command | Reports |
| --- | --- | --- |
| Unit | `mvn test` | `target/surefire-reports` |
| Integration | `mvn verify -Pintegration` | `target/integration-reports` |
| E2E | `mvn verify -Pe2e` | `target/e2e-reports` |
| All layers | `mvn clean verify -Pall-tests` | All three folders |
| One workflow | `mvn verify -Pe2e -Dit.test=PostWorkflowE2ETest` | `target/e2e-reports` |

Unit tests use `*Test.java` and exclude `*E2ETest.java`. Integration suites use `*IT.java`. E2E suites use `*E2ETest.java`. Reload Maven in the IDE to recognize the source-root changes.

## Unit service responsibilities

`unit/java/com/discuss/discuss/service/` groups service cases by admin, audit, auth, chat, comment, community, media, notification, post, report and user. Each test focuses on a service function or decision, with mocks at collaborator boundaries. These tests do not start Spring or containers. Keeping source paths aligned with production packages allows access to package-private service collaborators without reflection or widening production visibility.

Existing entity, mapper and validator regression tests remain in the unit layer. Shared API and container fixtures are under integration; E2E HTTP/account helpers are under e2e/support.

## Workflow responsibilities

Each workflow creates unique accounts/data and exercises real HTTP endpoints. Workflows do not depend on another workflow having run. Authentication and helper code is shared through `AbstractWorkflowE2ETest`; business assertions stay in the named workflow class. Cross-module assertions retained from the original combined class remain in `CrossModuleWorkflowE2ETest`.

See [the layout report](testing/test-layout.md), [testing setup](TESTING.md), [main function map](testing/main-functional-unit-test-map.md) and [main functional unit report](testing/main-functional-unit-tests.md).
