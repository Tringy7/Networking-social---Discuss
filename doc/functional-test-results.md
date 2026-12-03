# Discuss Functional Test Results

Historical baseline from the initial run. For the restructured testing system, see [current execution results](testing/results/execution.md) and [testing documentation](TESTING.md).

Date: 30 November 2026 (Asia/Saigon). Base commit: 584d588; tested the current working tree, including uncommitted changes.

All 150 executed automated tests passed: 132 backend tests and 18 frontend tests. No failures, errors, or skipped tests were reported. This result applies to the automated scenarios below; it does not establish complete functional coverage or production readiness.

## Execution summary

| Test layer | Executed | Passed | Failed or errored | Skipped |
| --- | ---: | ---: | ---: | ---: |
| Backend API integration | 76 | 76 | 0 | 0 |
| Backend service and entity | 56 | 56 | 0 | 0 |
| Frontend service and comment logic | 18 | 18 | 0 | 0 |
| Total | 150 | 150 | 0 | 0 |

Backend Maven build: SUCCESS. Duration: 3 minutes 22 seconds; finished at 10:24:51 +07:00. Frontend test duration: approximately 0.89 seconds.

## Environment and method

Windows 11 amd64; Maven 3.9.6; Oracle Java 22.0.2 (project release target 21); Node.js 22.18.0. Backend integration tests use the repository test configuration with Spring MockMvc and H2. Frontend tests exercise API request behavior and comment processing; these are not browser end-to-end tests.

Commands, executed from their respective directories:

```text
backend:  mvn -B test
frontend: node --test test/api-services.test.mjs test/comment-threads.test.mjs
```

PowerShell blocked the npm.ps1 launcher, so the frontend suite was run directly with Node. The initial sandboxed Maven attempt could not access C:\.m2\repository; the successful run used approved expanded access. Neither setup issue is counted as a functional test failure.

## Backend suite results

| Suite | Tests | Failures | Errors | Skipped |
| --- | ---: | ---: | ---: | ---: |
| controller.admin.AdminControllerIntegrationTest | 1 | 0 | 0 | 0 |
| controller.admin.ManageActivityLogControllerIntegrationTest | 1 | 0 | 0 | 0 |
| controller.admin.ManageCategoryControllerIntegrationTest | 2 | 0 | 0 | 0 |
| controller.admin.ManageCommunityControllerIntegrationTest | 2 | 0 | 0 | 0 |
| controller.admin.ManagePostControllerIntegrationTest | 2 | 0 | 0 | 0 |
| controller.admin.ManageReportControllerIntegrationTest | 1 | 0 | 0 | 0 |
| controller.admin.ManageReputationControllerIntegrationTest | 1 | 0 | 0 | 0 |
| controller.admin.ManageUserControllerIntegrationTest | 2 | 0 | 0 | 0 |
| controller.auth.AuthApiIntegrationTest | 12 | 0 | 0 | 0 |
| controller.chat.ChatControllerIntegrationTest | 11 | 0 | 0 | 0 |
| controller.comment.CommentControllerIntegrationTest | 5 | 0 | 0 | 0 |
| controller.comment.PostCommentControllerIntegrationTest | 1 | 0 | 0 | 0 |
| controller.community.CategoryControllerIntegrationTest | 1 | 0 | 0 | 0 |
| controller.community.CommunityControllerIntegrationTest | 3 | 0 | 0 | 0 |
| controller.community.CommunityMemberControllerIntegrationTest | 6 | 0 | 0 | 0 |
| controller.community.ExploreCommunityControllerIntegrationTest | 1 | 0 | 0 | 0 |
| controller.notification.CommunityNotificationPreferenceControllerIntegrationTest | 1 | 0 | 0 | 0 |
| controller.notification.NotificationControllerIntegrationTest | 3 | 0 | 0 | 0 |
| controller.post.PostControllerIntegrationTest | 9 | 0 | 0 | 0 |
| controller.post.PostFeedControllerIntegrationTest | 1 | 0 | 0 | 0 |
| controller.report.ReportControllerIntegrationTest | 4 | 0 | 0 | 0 |
| controller.user.UserControllerIntegrationTest | 5 | 0 | 0 | 0 |
| controller.user.UserSearchControllerIntegrationTest | 1 | 0 | 0 | 0 |
| entity.PostTest | 5 | 0 | 0 | 0 |
| service.admin.AdminReportServiceTest | 3 | 0 | 0 | 0 |
| service.admin.AdminUserServiceTest | 2 | 0 | 0 | 0 |
| service.auth.LocalAuthServiceTest | 8 | 0 | 0 | 0 |
| service.auth.TokenServiceTest | 5 | 0 | 0 | 0 |
| service.chat.ChatServiceTest | 2 | 0 | 0 | 0 |
| service.comment.CommentServiceTest | 2 | 0 | 0 | 0 |
| service.community.CommunityAuthorizationServiceTest | 4 | 0 | 0 | 0 |
| service.media.AttachmentMediaServiceTest | 1 | 0 | 0 | 0 |
| service.media.MediaStorageServiceTest | 4 | 0 | 0 | 0 |
| service.notification.NotificationOutboxWorkerTest | 4 | 0 | 0 | 0 |
| service.notification.NotificationServiceTest | 2 | 0 | 0 | 0 |
| service.post.PostAttachmentServiceTest | 3 | 0 | 0 | 0 |
| service.post.PostServiceTest | 2 | 0 | 0 | 0 |
| service.report.ReportReviewServiceTest | 2 | 0 | 0 | 0 |
| service.user.UserPrivacyServiceTest | 2 | 0 | 0 | 0 |
| service.user.UserReputationServiceTest | 5 | 0 | 0 | 0 |

## Frontend scenario results

All scenarios passed.

| Suite | Scenarios covered | Tests |
| --- | --- | ---: |
| api-services.test.mjs | Profile privacy updates; community name encoding and approval; post pin and vote actions; multipart comments; invalid report targets; notification actions; admin forbidden responses; session refresh and retry; chat reply retry IDs; message report routing; reviewed report links; comment CRUD and votes | 12 |
| comment-threads.test.mjs | Empty and single-root threads; author-root priority; root fallback; hidden nodes and ancestry; bounded batches and new comments; precise timestamp ordering | 6 |

## Evidence and detailed cases

Backend execution log: [functional-test-run.log](../backend/target/functional-test-run.log). Per-suite machine-readable results and individual test names are in [Surefire reports](../backend/target/surefire-reports/). Build output can be replaced by subsequent runs.

### Backend API scenarios

#### AdminControllerIntegrationTest

- PASS: reportsStatisticsOnlyToAdmins

#### ManageActivityLogControllerIntegrationTest

- PASS: filtersAuditEntriesByActorAndAction

#### ManageCategoryControllerIntegrationTest

- PASS: adminCanListUpdateAndDeleteCategory
- PASS: adminCanCreateCategoryAndDuplicateSlugIsRejected

#### ManageCommunityControllerIntegrationTest

- PASS: adminCanFilterSearchAndOpenCommunities
- PASS: adminCanLockAndUnlockCommunity

#### ManagePostControllerIntegrationTest

- PASS: adminCanFilterSearchAndOpenPosts
- PASS: postRemovedByAdminCanOnlyBeRestoredThroughAdminApi

#### ManageReportControllerIntegrationTest

- PASS: listsOpensAndModeratesReports

#### ManageReputationControllerIntegrationTest

- PASS: adminCanUpdateStrictlyIncreasingReputationThresholds

#### ManageUserControllerIntegrationTest

- PASS: adminOnlyUserLockWritesAuditEntry
- PASS: adminCanListSearchOpenAndUnlockUsers

#### AuthApiIntegrationTest

- PASS: resetsPasswordWithSingleUseCookieAndRevokesPreviousSessions
- PASS: rotatesRefreshTokenAndRevokesOnlyItsSessionOnReuse
- PASS: registersResendsOtpVerifiesEmailAndLogsIn
- PASS: rejectsInvalidRegistrationBeforeCreatingAccountOrSendingOtp
- PASS: rejectsLoginWithoutIssuingSession(UserStatus, String, int, String)[1]
- PASS: rejectsLoginWithoutIssuingSession(UserStatus, String, int, String)[2]
- PASS: rejectsLoginWithoutIssuingSession(UserStatus, String, int, String)[3]
- PASS: requiresAuthenticationAndRejectsRevokingAnotherUsersSession
- PASS: signsInWithGoogleAndRejectsUnknownProvider
- PASS: rejectsMissingRefreshTokenAndAnAccessTokenInItsPlace
- PASS: logoutClearsCookiesAndRevokesSession
- PASS: changesPasswordAfterAuthenticatedOtpVerification

#### ChatControllerIntegrationTest

- PASS: allowsRepliesToConversationsWithLegacyRequestStatuses(Status)[1]
- PASS: allowsRepliesToConversationsWithLegacyRequestStatuses(Status)[2]
- PASS: allowsRepliesToConversationsWithLegacyRequestStatuses(Status)[3]
- PASS: webSocketRequiresAuthentication
- PASS: rejectsInactiveParticipantsAndRejectingOpenConversations
- PASS: authorizesMediaAndReportEvidenceSeparately
- PASS: enforcesParticipantsAndStatusAndKeepsReadReceipts
- PASS: editsRepliesAndReactionsWithoutCrossingConversationBoundaries
- PASS: webSocketDeliversCommittedChangesAndCleansUpOnClose
- PASS: serializesConcurrentRetriesWithTheSameClientId
- PASS: respectsPrivacyAndBlockDirections

#### CommentControllerIntegrationTest

- PASS: replyMustBelongToTheSamePost
- PASS: commentAuthorCanEditAndDeleteButAnotherUserCannotEdit
- PASS: acceptsMultipartCommentWithAttachment(String, String)[1]
- PASS: acceptsMultipartCommentWithAttachment(String, String)[2]
- PASS: updatesAndRemovesCurrentUsersCommentVote

#### PostCommentControllerIntegrationTest

- PASS: listsOnlyCommentsFromTheRequestedPostAndHonorsCommunityPrivacy

#### CategoryControllerIntegrationTest

- PASS: returnsPersistedCategoryToSignedInUser

#### CommunityControllerIntegrationTest

- PASS: returnsCommunityDetailsDefaultRulesAndFilteredMembers
- PASS: avatarAndBannerRoutesPassImageAndCommunityNameToImageService
- PASS: creatingCommunityMakesCreatorOwnerAndOnlyStaffCanEditIt

#### CommunityMemberControllerIntegrationTest

- PASS: privateJoinWaitsForStaffApprovalAndEnqueuesNotifications
- PASS: supportsVoluntaryDepartureAndRemovalByOwner
- PASS: publicJoinCreatesActiveMembership
- PASS: firstNewMemberBecomesOwnerAfterTheLastOwnerLeaves
- PASS: ownerManagesModeratorAndTransfersOwnership
- PASS: exposesJoinQueueOnlyToStaff

#### ExploreCommunityControllerIntegrationTest

- PASS: appliesCategoryAndNameFiltersToPublicExploreRequests

#### CommunityNotificationPreferenceControllerIntegrationTest

- PASS: communityNotificationPreferenceIsPrivateToEachMember

#### NotificationControllerIntegrationTest

- PASS: markingAndClearingReadNotificationsIsScopedToRecipient
- PASS: unreadListExcludesReadNotificationsAndOtherRecipients
- PASS: summaryChangesWhenANewNotificationReplacesTheUnreadCountOfAnOlderOne

#### PostControllerIntegrationTest

- PASS: authorCanEditPostByJsonAndMultipartAndOutsiderCannot
- PASS: postValidationRejectsMissingTitle
- PASS: changesAndRemovesVoteAndFindsPostThroughSearch
- PASS: privatePostIsHiddenFromNonmembersAndAuthorCanRestoreOwnDeletion
- PASS: createsMultipartPostAndReturnsPersistedImageKey
- PASS: onlyCommunityStaffCanPinAndUnpinPost
- PASS: createsVideoOnlyPostAndPersistsVideoAttachment
- PASS: listsSavedAndTrashedPostsOnlyForTheCurrentUser
- PASS: showsSavedPostsInSaveOrderAcrossPages

#### PostFeedControllerIntegrationTest

- PASS: limitsFeedsToRequestedAuthorOrCommunity

#### ReportControllerIntegrationTest

- PASS: listsPersonalAndCommunityReportsAndSupportsRejection(String)[1]
- PASS: listsPersonalAndCommunityReportsAndSupportsRejection(String)[2]
- PASS: ownerCanResolveReportAndMemberCannot(String)[1]
- PASS: ownerCanResolveReportAndMemberCannot(String)[2]

#### UserControllerIntegrationTest

- PASS: privacyRequiresSignInAndPersistsOnlyCurrentUsersSettings
- PASS: servesPublicProfileAndOnlyListsCurrentUsersCommunities
- PASS: avatarAndBannerEndpointsAcceptMultipartForTheCurrentUser
- PASS: profileEditIsVisibleToItsOwner(String)[1]
- PASS: profileEditIsVisibleToItsOwner(String)[2]

#### UserSearchControllerIntegrationTest

- PASS: searchesActiveUsersAndOmitsLockedAccounts

## Coverage limits and next steps

No failing assertions were observed in this run. The pass rate describes the executed tests only; requirements coverage and code coverage were not measured.

Before release, validate complete browser journeys for registration and login, post creation and attachments, community moderation, reporting, and chat. Verify production integrations separately, including MySQL behavior, Redis, email delivery, object storage, social login, and WebSocket delivery. Performance, accessibility, cross-browser compatibility, and security penetration testing were outside this run.
