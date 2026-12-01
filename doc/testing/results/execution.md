# Discuss Automated Test Execution

Generated: 2026-12-01T11:19:53.023274+07:00

467 NOT RUN; 32 PASSED.

See [findings](../findings.md), [module results](modules.md), [coverage](coverage.md), and [scope matrix](../scope-matrix.md).

Results reflect current execution artifacts. NOT RUN means no current evidence; BLOCKED means an infrastructure prerequisite prevented execution. Detailed assertions remain in the linked test source. No requirements coverage percentage is implied.

| Level | PASSED | FAILED | SKIPPED | BLOCKED | NOT RUN |
| --- | ---: | ---: | ---: | ---: | ---: |
| Backend E2E | 0 | 0 | 0 | 0 | 16 |
| Backend Integration | 0 | 0 | 0 | 0 | 83 |
| Backend Unit | 0 | 0 | 0 | 0 | 364 |
| Browser E2E | 0 | 0 | 0 | 0 | 4 |
| Frontend Integration | 18 | 0 | 0 | 0 | 0 |
| Frontend Unit | 14 | 0 | 0 | 0 | 0 |

Full case fields and coverage counters are in [execution.json](execution.json); [execution.csv](execution.csv) opens in spreadsheet applications.

## Cases

| ID | Level | Module | Scenario | Status | Seconds |
| --- | --- | --- | --- | --- | ---: |
| DISCUSS-6CF4D16D64 | Backend E2E | workflows | shouldRestrictAdminAccessAndEnforceCommunityLockUntilUnlock | NOT RUN | None |
| DISCUSS-2BD8E0D44D | Backend E2E | workflows | shouldRegisterVerifyLoginRefreshAndLogoutThroughHttp | NOT RUN | None |
| DISCUSS-E4E9DF7060 | Backend E2E | workflows | shouldDeliverChatEventsAfterAuthenticatedWebSocketHandshake | NOT RUN | None |
| DISCUSS-01DCFF5A39 | Backend E2E | workflows | shouldDeduplicateRetriedMessagesAndExposeHistoryToRecipient | NOT RUN | None |
| DISCUSS-EACFBE18D4 | Backend E2E | workflows | shouldRejectAnonymousWebSocketHandshake | NOT RUN | None |
| DISCUSS-EC855470FB | Backend E2E | workflows | shouldRejectAuthenticatedWebSocketHandshakeFromUntrustedOrigin | NOT RUN | None |
| DISCUSS-D803AD63DB | Backend E2E | workflows | shouldCreateReplyEditAndDeleteCommentWithAuthorPermissions | NOT RUN | None |
| DISCUSS-F956D72844 | Backend E2E | workflows | shouldApprovePrivateMemberPromoteModeratorAndTransferOwnership | NOT RUN | None |
| DISCUSS-9D92718862 | Backend E2E | workflows | shouldCreateJoinAndLeavePublicCommunity | NOT RUN | None |
| DISCUSS-1DADC9A12F | Backend E2E | workflows | shouldPublishCommentNotifyAndReviewReportAcrossCommunityRoles | NOT RUN | None |
| DISCUSS-BAB30C6ABF | Backend E2E | workflows | shouldUploadAvatarPersistItsUrlAndReadRealStoredImage | NOT RUN | None |
| DISCUSS-5A701D2116 | Backend E2E | workflows | shouldDeliverCommentNotificationAndAllowOnlyRecipientToReadAndClearIt | NOT RUN | None |
| DISCUSS-3221C42C9F | Backend E2E | workflows | shouldPublishEditSaveDeleteAndRestoreOwnPost | NOT RUN | None |
| DISCUSS-628DA6907F | Backend E2E | workflows | shouldRejectDuplicateReportAndExposeCommunityReviewToReporter | NOT RUN | None |
| DISCUSS-68A54B3D34 | Backend E2E | workflows | shouldUpdateAuthorsReputationWhenPeerChangesAndRemovesVote | NOT RUN | None |
| DISCUSS-594DF22EFE | Backend E2E | workflows | shouldUpdateProfileAndHidePrivateFieldsFromAnotherAccount | NOT RUN | None |
| DISCUSS-20A62099F5 | Backend Integration | media | shouldUploadReadAndDeletePrivateObject | NOT RUN | None |
| DISCUSS-F0299A3FD6 | Backend Integration | redis | shouldPersistExpiryCooldownAndConsumeOnlyOnce | NOT RUN | None |
| DISCUSS-2FFD3F8453 | Backend Integration | redis | shouldLockAfterFiveWrongAttemptsAndKeepPurposesIsolated | NOT RUN | None |
| DISCUSS-E5CB88A296 | Backend Integration | repository | transferOwnershipCommitsCommunityAndBothMembershipRolesTogether | NOT RUN | None |
| DISCUSS-86881EBDCE | Backend Integration | repository | transferOwnershipRollsBackAllThreeRowsWhenEnclosingWorkflowFails | NOT RUN | None |
| DISCUSS-E95A3D095A | Backend Integration | repository | shouldRollbackConversationWhenTransactionFails | NOT RUN | None |
| DISCUSS-1F6844CF30 | Backend Integration | repository | shouldEnforceOneDirectConversationAcrossIndependentTransactions | NOT RUN | None |
| DISCUSS-58E57C08CC | Backend Integration | admin | reportsStatisticsOnlyToAdmins | NOT RUN | None |
| DISCUSS-A32FB9ADC5 | Backend Integration | admin | filtersAuditEntriesByActorAndAction | NOT RUN | None |
| DISCUSS-16D0E67754 | Backend Integration | admin | adminCanCreateCategoryAndDuplicateSlugIsRejected | NOT RUN | None |
| DISCUSS-3A56E40ADB | Backend Integration | admin | adminCanListUpdateAndDeleteCategory | NOT RUN | None |
| DISCUSS-F5901A7114 | Backend Integration | admin | invalidCategorySlugReturnsFieldValidationErrorAndDoesNotPersist | NOT RUN | None |
| DISCUSS-F32B1D5D8D | Backend Integration | admin | referencedCategoryCannotBeDeletedAndCommunityReferenceIsPreserved | NOT RUN | None |
| DISCUSS-F92642A7E5 | Backend Integration | admin | adminCanLockAndUnlockCommunity | NOT RUN | None |
| DISCUSS-B9C9FC21DC | Backend Integration | admin | adminCanFilterSearchAndOpenCommunities | NOT RUN | None |
| DISCUSS-4158099DCC | Backend Integration | admin | postRemovedByAdminCanOnlyBeRestoredThroughAdminApi | NOT RUN | None |
| DISCUSS-6781098E45 | Backend Integration | admin | adminCanFilterSearchAndOpenPosts | NOT RUN | None |
| DISCUSS-94C55F65BC | Backend Integration | admin | listsOpensAndModeratesReports | NOT RUN | None |
| DISCUSS-E4F8BEBE85 | Backend Integration | admin | adminCanUpdateStrictlyIncreasingReputationThresholds | NOT RUN | None |
| DISCUSS-224093CAB2 | Backend Integration | admin | adminOnlyUserLockWritesAuditEntry | NOT RUN | None |
| DISCUSS-C520026FDF | Backend Integration | admin | adminCanListSearchOpenAndUnlockUsers | NOT RUN | None |
| DISCUSS-36759983A1 | Backend Integration | auth | registersResendsOtpVerifiesEmailAndLogsIn | NOT RUN | None |
| DISCUSS-C5A8CA9EC3 | Backend Integration | auth | rejectsInvalidRegistrationBeforeCreatingAccountOrSendingOtp | NOT RUN | None |
| DISCUSS-C5925FA901 | Backend Integration | auth | rejectsLoginWithoutIssuingSession | NOT RUN | None |
| DISCUSS-F41A1C59C6 | Backend Integration | auth | rotatesRefreshTokenAndRevokesOnlyItsSessionOnReuse | NOT RUN | None |
| DISCUSS-AF6B378422 | Backend Integration | auth | rejectsMissingRefreshTokenAndAnAccessTokenInItsPlace | NOT RUN | None |
| DISCUSS-784354B48F | Backend Integration | auth | logoutClearsCookiesAndRevokesSession | NOT RUN | None |
| DISCUSS-8EB4DFAF69 | Backend Integration | auth | requiresAuthenticationAndRejectsRevokingAnotherUsersSession | NOT RUN | None |
| DISCUSS-6B240A6FAB | Backend Integration | auth | resetsPasswordWithSingleUseCookieAndRevokesPreviousSessions | NOT RUN | None |
| DISCUSS-21CE47A203 | Backend Integration | auth | changesPasswordAfterAuthenticatedOtpVerification | NOT RUN | None |
| DISCUSS-8138B84D5C | Backend Integration | auth | signsInWithGoogleAndRejectsUnknownProvider | NOT RUN | None |
| DISCUSS-3C89670482 | Backend Integration | chat | enforcesParticipantsAndStatusAndKeepsReadReceipts | NOT RUN | None |
| DISCUSS-79219835FC | Backend Integration | chat | allowsRepliesToConversationsWithLegacyRequestStatuses | NOT RUN | None |
| DISCUSS-8F9A19FADC | Backend Integration | chat | respectsPrivacyAndBlockDirections | NOT RUN | None |
| DISCUSS-85754FAA51 | Backend Integration | chat | rejectsInactiveParticipantsAndRejectingOpenConversations | NOT RUN | None |
| DISCUSS-EFEE94A712 | Backend Integration | chat | editsRepliesAndReactionsWithoutCrossingConversationBoundaries | NOT RUN | None |
| DISCUSS-E4FA398094 | Backend Integration | chat | serializesConcurrentRetriesWithTheSameClientId | NOT RUN | None |
| DISCUSS-27179579EE | Backend Integration | chat | authorizesMediaAndReportEvidenceSeparately | NOT RUN | None |
| DISCUSS-CB723A5B9D | Backend Integration | chat | webSocketRequiresAuthentication | NOT RUN | None |
| DISCUSS-BD12544CDF | Backend Integration | chat | routesAuthenticatedChatEventsRequestToWebSocketHandler | NOT RUN | None |
| DISCUSS-E43E56844E | Backend Integration | chat | webSocketDeliversCommittedChangesAndCleansUpOnClose | NOT RUN | None |
| DISCUSS-3E766E4C18 | Backend Integration | chat | webSocketSendsTextAndAcknowledgesRetriesWithoutDuplicatingHistory | NOT RUN | None |
| DISCUSS-D4957F1196 | Backend Integration | comment | commentAuthorCanEditAndDeleteButAnotherUserCannotEdit | NOT RUN | None |
| DISCUSS-684D0CA01D | Backend Integration | comment | replyMustBelongToTheSamePost | NOT RUN | None |
| DISCUSS-FBEF209443 | Backend Integration | comment | updatesAndRemovesCurrentUsersCommentVote | NOT RUN | None |
| DISCUSS-1AF3AEE49D | Backend Integration | comment | acceptsMultipartCommentWithAttachment | NOT RUN | None |
| DISCUSS-7C029B4D3A | Backend Integration | comment | listsOnlyCommentsFromTheRequestedPostAndHonorsCommunityPrivacy | NOT RUN | None |
| DISCUSS-2CD6FBF98D | Backend Integration | community | returnsPersistedCategoryToSignedInUser | NOT RUN | None |
| DISCUSS-63F98BD552 | Backend Integration | community | creatingCommunityMakesCreatorOwnerAndOnlyStaffCanEditIt | NOT RUN | None |
| DISCUSS-C87001EDF8 | Backend Integration | community | returnsCommunityDetailsDefaultRulesAndFilteredMembers | NOT RUN | None |
| DISCUSS-EC5E8BD10F | Backend Integration | community | avatarAndBannerRoutesPassImageAndCommunityNameToImageService | NOT RUN | None |
| DISCUSS-33CB7115CA | Backend Integration | community | publicJoinCreatesActiveMembership | NOT RUN | None |
| DISCUSS-4A13FC1F99 | Backend Integration | community | privateJoinWaitsForStaffApprovalAndEnqueuesNotifications | NOT RUN | None |
| DISCUSS-A02334AD7B | Backend Integration | community | ownerManagesModeratorAndTransfersOwnership | NOT RUN | None |
| DISCUSS-B260E1DF24 | Backend Integration | community | firstNewMemberBecomesOwnerAfterTheLastOwnerLeaves | NOT RUN | None |
| DISCUSS-50FF7CE0D6 | Backend Integration | community | supportsVoluntaryDepartureAndRemovalByOwner | NOT RUN | None |
| DISCUSS-EB8326AE4A | Backend Integration | community | exposesJoinQueueOnlyToStaff | NOT RUN | None |
| DISCUSS-B46E71510F | Backend Integration | community | rejectingPrivateJoinRequestPersistsReviewerWithoutCreatingMembership | NOT RUN | None |
| DISCUSS-79B961738A | Backend Integration | community | cannotReviewARequestBelongingToAnotherCommunity | NOT RUN | None |
| DISCUSS-8FF28F50C0 | Backend Integration | community | lastPrivateOwnerCannotLeaveAndOwnershipRemainsPersisted | NOT RUN | None |
| DISCUSS-32961C77FB | Backend Integration | community | bannedUserCannotCreatePrivateJoinRequestOrNotification | NOT RUN | None |
| DISCUSS-2CF9FB3DDA | Backend Integration | community | appliesCategoryAndNameFiltersToPublicExploreRequests | NOT RUN | None |
| DISCUSS-331472D715 | Backend Integration | notification | communityNotificationPreferenceIsPrivateToEachMember | NOT RUN | None |
| DISCUSS-1141AF1367 | Backend Integration | notification | markingAndClearingReadNotificationsIsScopedToRecipient | NOT RUN | None |
| DISCUSS-6A70C8E91B | Backend Integration | notification | summaryChangesWhenANewNotificationReplacesTheUnreadCountOfAnOlderOne | NOT RUN | None |
| DISCUSS-99E46140C7 | Backend Integration | notification | unreadListExcludesReadNotificationsAndOtherRecipients | NOT RUN | None |
| DISCUSS-41D1A911B2 | Backend Integration | post | onlyCommunityStaffCanPinAndUnpinPost | NOT RUN | None |
| DISCUSS-E83315AFDC | Backend Integration | post | showsSavedPostsInSaveOrderAcrossPages | NOT RUN | None |
| DISCUSS-700DC22637 | Backend Integration | post | postValidationRejectsMissingTitle | NOT RUN | None |
| DISCUSS-FFD46CF972 | Backend Integration | post | privatePostIsHiddenFromNonmembersAndAuthorCanRestoreOwnDeletion | NOT RUN | None |
| DISCUSS-8625EB3EB9 | Backend Integration | post | listsSavedAndTrashedPostsOnlyForTheCurrentUser | NOT RUN | None |
| DISCUSS-AA7D8745B5 | Backend Integration | post | changesAndRemovesVoteAndFindsPostThroughSearch | NOT RUN | None |
| DISCUSS-71B0E055D8 | Backend Integration | post | authorCanEditPostByJsonAndMultipartAndOutsiderCannot | NOT RUN | None |
| DISCUSS-1CCA98C849 | Backend Integration | post | createsMultipartPostAndReturnsPersistedImageKey | NOT RUN | None |
| DISCUSS-767600ADE9 | Backend Integration | post | createsVideoOnlyPostAndPersistsVideoAttachment | NOT RUN | None |
| DISCUSS-93EB37EA03 | Backend Integration | post | limitsFeedsToRequestedAuthorOrCommunity | NOT RUN | None |
| DISCUSS-36AA4D3342 | Backend Integration | report | ownerCanResolveReportAndMemberCannot | NOT RUN | None |
| DISCUSS-14347DBA38 | Backend Integration | report | listsPersonalAndCommunityReportsAndSupportsRejection | NOT RUN | None |
| DISCUSS-BEC12B6AAE | Backend Integration | user | privacyRequiresSignInAndPersistsOnlyCurrentUsersSettings | NOT RUN | None |
| DISCUSS-7A012B7B04 | Backend Integration | user | profileEditIsVisibleToItsOwner | NOT RUN | None |
| DISCUSS-F39A452CD9 | Backend Integration | user | servesPublicProfileAndOnlyListsCurrentUsersCommunities | NOT RUN | None |
| DISCUSS-3CDA7C09D1 | Backend Integration | user | avatarAndBannerEndpointsAcceptMultipartForTheCurrentUser | NOT RUN | None |
| DISCUSS-D7003DEDC8 | Backend Integration | user | searchesActiveUsersAndOmitsLockedAccounts | NOT RUN | None |
| DISCUSS-90605C49F0 | Backend Unit | entity | identifiesModerationRemovalIncludingOlderRecords | NOT RUN | None |
| DISCUSS-FB21F84A25 | Backend Unit | validator | shouldAcceptMatchingPasswordsOrDeferMissingFieldsToRequiredValidation | NOT RUN | None |
| DISCUSS-61BD3FE408 | Backend Unit | validator | shouldAttachMismatchToConfirmationField | NOT RUN | None |
| DISCUSS-CDA1C577A7 | Backend Unit | validator | shouldDelegateMissingValueValidationWithoutQueryingDatabase | NOT RUN | None |
| DISCUSS-73693A0DA4 | Backend Unit | validator | shouldRejectActiveUsernameAfterTrimming | NOT RUN | None |
| DISCUSS-250E21A215 | Backend Unit | validator | shouldAllowUsernameWithoutAnActiveAccount | NOT RUN | None |
| DISCUSS-16120C2E31 | Backend Unit | community | toMemberDTOPreservesIdentityAndUsesUsernameWithoutProfile | NOT RUN | None |
| DISCUSS-E78AF7A87D | Backend Unit | community | toMemberDTOUsesProfileDisplayNameAndPublicAvatarUrl | NOT RUN | None |
| DISCUSS-BD764276E2 | Backend Unit | community | toMemberDTOFallsBackToUsernameForBlankProfileName | NOT RUN | None |
| DISCUSS-AA70ECEA84 | Backend Unit | admin | getCommunitiesPreservesManagementFilters | NOT RUN | None |
| DISCUSS-A575EDD887 | Backend Unit | admin | searchCommunitiesPassesSearchAndFiltersToManagementQuery | NOT RUN | None |
| DISCUSS-F03E34A0BC | Backend Unit | admin | getCommunityDetailUsesInternalLookupForInactiveCommunities | NOT RUN | None |
| DISCUSS-9CE035F959 | Backend Unit | admin | lockCommunityAuditsSuccessfulStatusChange | NOT RUN | None |
| DISCUSS-B1E6A29354 | Backend Unit | admin | lockCommunityDoesNotDuplicateAuditWhenAlreadyLocked | NOT RUN | None |
| DISCUSS-7C5DD9426D | Backend Unit | admin | unlockCommunityAuditsSuccessfulStatusChange | NOT RUN | None |
| DISCUSS-B805A51FE9 | Backend Unit | admin | unlockCommunityDoesNotDuplicateAuditWhenAlreadyActive | NOT RUN | None |
| DISCUSS-DAE9947FEE | Backend Unit | admin | getPostsPassesStatusCommunityAndSearchToManagementQuery | NOT RUN | None |
| DISCUSS-C3B372142B | Backend Unit | admin | getDetailUsesManagementLookup | NOT RUN | None |
| DISCUSS-D466DE2BE1 | Backend Unit | admin | deleteAuditsAfterSuccessfulDeletion | NOT RUN | None |
| DISCUSS-38189352A2 | Backend Unit | admin | deleteDoesNotAuditWhenDeletionFails | NOT RUN | None |
| DISCUSS-C1380D1DD7 | Backend Unit | admin | restoreReturnsRestoredResponseAndAuditsItsStatus | NOT RUN | None |
| DISCUSS-0B24360CA0 | Backend Unit | admin | rejectsInvalidModerationActionsBeforeChangingAnything | NOT RUN | None |
| DISCUSS-CB3D16ADDD | Backend Unit | admin | listRoutesTargetTypeToItsQueryService | NOT RUN | None |
| DISCUSS-109C6204E8 | Backend Unit | admin | getDetailReturnsReviewedTargetDetails | NOT RUN | None |
| DISCUSS-B132C0A870 | Backend Unit | admin | getTargetReturnsModerationEvidence | NOT RUN | None |
| DISCUSS-2E2EDC28F6 | Backend Unit | admin | reviewAppliesTargetSpecificActionAndAuditsDecision | NOT RUN | None |
| DISCUSS-967FD2D08E | Backend Unit | admin | reviewDefaultsToReviewedWithoutRemovingContent | NOT RUN | None |
| DISCUSS-10A7BC49DF | Backend Unit | admin | updateThresholdsPersistsRanksAndRecordsAudit | NOT RUN | None |
| DISCUSS-6A80AA5A28 | Backend Unit | admin | statsKeepsUserCommunityPostAndCommentCountsInTheirCorrectFields | NOT RUN | None |
| DISCUSS-BD081B9C1D | Backend Unit | admin | adminCannotLockOwnAccount | NOT RUN | None |
| DISCUSS-669FE117B0 | Backend Unit | admin | unlockingRecordsAuditOnlyForAStatusChange | NOT RUN | None |
| DISCUSS-92A8344813 | Backend Unit | admin | getUsersMapsSuspendedFilterAndAccountStatusToAdminContract | NOT RUN | None |
| DISCUSS-6FD26A3807 | Backend Unit | admin | searchUsersPassesSearchStatusRoleAndPagination | NOT RUN | None |
| DISCUSS-68ADA32DDA | Backend Unit | audit | recordCapturesCurrentActorActionTargetAndNote | NOT RUN | None |
| DISCUSS-CAFA5DA79E | Backend Unit | audit | recordCommunityReportDecisionUsesStaffActorAndDecisionSpecificAction | NOT RUN | None |
| DISCUSS-FD2255A6ED | Backend Unit | audit | listMapsStoredAuditDetailsAndPagination | NOT RUN | None |
| DISCUSS-8A3BEF4255 | Backend Unit | auth | issuesTokensForActiveAccount | NOT RUN | None |
| DISCUSS-C77524E795 | Backend Unit | auth | rejectsInactiveAccounts | NOT RUN | None |
| DISCUSS-4DE73B9984 | Backend Unit | auth | mapsBadCredentialsAndDoesNotIssueTokens | NOT RUN | None |
| DISCUSS-62823382CF | Backend Unit | auth | rejectsPasswordResetForGoogleAccount | NOT RUN | None |
| DISCUSS-8D1507138F | Backend Unit | auth | doesNotConsumeResetTokenWhenPasswordIsUnchanged | NOT RUN | None |
| DISCUSS-0A2447E3BC | Backend Unit | auth | requiresChangePasswordTokenBoundToCurrentUserAndPurpose | NOT RUN | None |
| DISCUSS-F89DD51956 | Backend Unit | auth | registerCreatesPendingLocalAccountWithEncodedPasswordAndNormalizedEmail | NOT RUN | None |
| DISCUSS-0F39DC10DA | Backend Unit | auth | registerRejectsActiveEmailWithoutSendingOtp | NOT RUN | None |
| DISCUSS-19932881E2 | Backend Unit | auth | registerRejectsTakenUsernameForNewAccount | NOT RUN | None |
| DISCUSS-84D553A4AD | Backend Unit | auth | registerRefreshesPendingAccountAndUsesUsernameForBlankDisplayName | NOT RUN | None |
| DISCUSS-AC1785E200 | Backend Unit | auth | resendOtpNormalizesEmailBeforeDelegating | NOT RUN | None |
| DISCUSS-D901C32E9B | Backend Unit | auth | verifyEmailAndIssueTokensActivatesAccountAndCreatesProfileAndPrivacy | NOT RUN | None |
| DISCUSS-1249ED53A2 | Backend Unit | auth | verifyEmailAndIssueTokensStopsWhenOtpVerificationFails | NOT RUN | None |
| DISCUSS-A29D0DC346 | Backend Unit | auth | forgotPasswordSendsRecoveryOtpForActiveLocalAccount | NOT RUN | None |
| DISCUSS-C1DDCC76B3 | Backend Unit | auth | verifyForgotPasswordIssuesTokenOnlyAfterOtpVerification | NOT RUN | None |
| DISCUSS-08E1985D62 | Backend Unit | auth | resetPasswordStoresEncodedPasswordRevokesSessionsAndConsumesToken | NOT RUN | None |
| DISCUSS-DB7889B362 | Backend Unit | auth | requestChangePasswordOtpUsesCurrentLocalAccount | NOT RUN | None |
| DISCUSS-CBF6E4109D | Backend Unit | auth | verifyChangePasswordOtpBindsTokenToPurposeAndCurrentAccount | NOT RUN | None |
| DISCUSS-CD2F4B74E1 | Backend Unit | auth | verifyChangePasswordOtpRejectsIncorrectCodeWithoutIssuingToken | NOT RUN | None |
| DISCUSS-3223DBE3C5 | Backend Unit | auth | changePasswordConsumesBoundTokenAndRevokesExistingSessions | NOT RUN | None |
| DISCUSS-CFE901F5ED | Backend Unit | auth | shouldGenerateSixDigitsWithExpiryAndResetAttempts | NOT RUN | None |
| DISCUSS-F34E584B67 | Backend Unit | auth | shouldConsumeMatchingCodeAtFifthAttempt | NOT RUN | None |
| DISCUSS-BF15F1B1DD | Backend Unit | auth | shouldRejectInvalidCodeWithoutConsumingStoredOtp | NOT RUN | None |
| DISCUSS-2E202DFAEE | Backend Unit | auth | shouldRejectSixthAttemptEvenWhenCodeMatches | NOT RUN | None |
| DISCUSS-130B4BC67F | Backend Unit | auth | isInCooldownRequiresExistingPurposeSpecificCooldownKey | NOT RUN | None |
| DISCUSS-5BEF2972C3 | Backend Unit | auth | getCooldownSecondsReturnsConfiguredResendDelay | NOT RUN | None |
| DISCUSS-454B4F489C | Backend Unit | auth | generateTokenReturnsUrlSafeSecretAndStoresOnlyItsHashWithExpiry | NOT RUN | None |
| DISCUSS-5AE3E450DC | Backend Unit | auth | getEmailByTokenResolvesTheStoredHashWithoutConsumingIt | NOT RUN | None |
| DISCUSS-C24AF2D5AC | Backend Unit | auth | getEmailByTokenRejectsMissingOrExpiredToken | NOT RUN | None |
| DISCUSS-74E7D863F7 | Backend Unit | auth | getEmailByTokenRejectsBlankTokenBeforeRedisAccess | NOT RUN | None |
| DISCUSS-8A3B406A5C | Backend Unit | auth | consumeTokenDeletesTheHashedKey | NOT RUN | None |
| DISCUSS-AC1F36B27A | Backend Unit | auth | consumeTokenRejectsReplayAfterSuccessfulDeletion | NOT RUN | None |
| DISCUSS-64552C6E71 | Backend Unit | auth | consumeTokenRejectsBlankTokenBeforeRedisAccess | NOT RUN | None |
| DISCUSS-1436825B8C | Backend Unit | auth | validateAcceptsActiveUnexpiredSessionForTokenSubject | NOT RUN | None |
| DISCUSS-FD500282F8 | Backend Unit | auth | validateRejectsMissingSessionClaimWithoutDatabaseLookup | NOT RUN | None |
| DISCUSS-CFF35F311B | Backend Unit | auth | validateRejectsNonStringSessionClaimWithoutDatabaseLookup | NOT RUN | None |
| DISCUSS-2F86173131 | Backend Unit | auth | validateRejectsUnknownSession | NOT RUN | None |
| DISCUSS-67C521B26B | Backend Unit | auth | validateRejectsRevokedSession | NOT RUN | None |
| DISCUSS-040F0663E2 | Backend Unit | auth | validateRejectsExpiredSession | NOT RUN | None |
| DISCUSS-6CAFEBDD39 | Backend Unit | auth | validateRejectsSessionOwnedByAnotherTokenSubject | NOT RUN | None |
| DISCUSS-72F8361CBB | Backend Unit | auth | validateRejectsInactiveSessionOwner | NOT RUN | None |
| DISCUSS-C5399E83D2 | Backend Unit | auth | loginWithProviderCreatesActiveGoogleAccountWithNormalizedEmail | NOT RUN | None |
| DISCUSS-470FA5F227 | Backend Unit | auth | loginWithProviderReusesExistingActiveAccount | NOT RUN | None |
| DISCUSS-D83D82C373 | Backend Unit | auth | loginWithProviderRejectsUnverifiedProviderEmail | NOT RUN | None |
| DISCUSS-E17907360A | Backend Unit | auth | handleUserHasStatusPendingActivatesGoogleAccountAndRemovesLocalPassword | NOT RUN | None |
| DISCUSS-D69C593EDE | Backend Unit | auth | rejectsMissingRefreshTokenBeforeLookingUpSession | NOT RUN | None |
| DISCUSS-9B31868A0A | Backend Unit | auth | rejectsRevokedSessionBeforeLookingUpRefreshToken | NOT RUN | None |
| DISCUSS-E0A50EB456 | Backend Unit | auth | rejectsExpiredStoredTokenWithoutRotatingIt | NOT RUN | None |
| DISCUSS-FE8A4F1C3E | Backend Unit | auth | issueTokensCreatesDeviceSessionAndStoresHashedRefreshToken | NOT RUN | None |
| DISCUSS-A1E3402FB2 | Backend Unit | auth | refreshTokenRotatesOldTokenWithinItsExistingSession | NOT RUN | None |
| DISCUSS-A57C579D31 | Backend Unit | auth | refreshTokenReuseRevokesTheEntireCompromisedSession | NOT RUN | None |
| DISCUSS-90EEA3EFD5 | Backend Unit | auth | revokeRefreshTokenRevokesCookieSessionAndAllItsTokens | NOT RUN | None |
| DISCUSS-0F0AF843F8 | Backend Unit | auth | revokeAllUserTokensRevokesAllActiveDeviceAndRefreshTokens | NOT RUN | None |
| DISCUSS-F384EC458B | Backend Unit | auth | listSessionsMarksCurrentDeviceAndRestrictsToCurrentUser | NOT RUN | None |
| DISCUSS-DF3C698ECF | Backend Unit | auth | revokeSessionRevokesOwnedDeviceAndReportsWhetherItIsCurrent | NOT RUN | None |
| DISCUSS-CCFE4C48B0 | Backend Unit | auth | revokeSessionCannotRevokeAnotherUsersDevice | NOT RUN | None |
| DISCUSS-A4E4F7CCF6 | Backend Unit | chat | markConversationAsReadAdvancesReadCursorAndPublishesReceipt | NOT RUN | None |
| DISCUSS-06F0037916 | Backend Unit | chat | markConversationAsReadDoesNotMoveCursorBackwardsOrPublishDuplicateReceipt | NOT RUN | None |
| DISCUSS-D247C8C291 | Backend Unit | chat | updateConversationPreferencesUpdatesOnlyProvidedFieldsForCurrentMember | NOT RUN | None |
| DISCUSS-DD9A612610 | Backend Unit | chat | getConversationChecksMembershipAndReturnsPeerInformation | NOT RUN | None |
| DISCUSS-AC73D0E13C | Backend Unit | chat | listConversationsReturnsOnlyCurrentUsersMemberships | NOT RUN | None |
| DISCUSS-321ACAE8D3 | Backend Unit | chat | buildConversationResponseHidesRecalledPreviewText | NOT RUN | None |
| DISCUSS-9619677BD3 | Backend Unit | chat | sendMessagePersistsNewMessageAndPublishesChange | NOT RUN | None |
| DISCUSS-A898FFC0F4 | Backend Unit | chat | sendMessageReusesClientIdWithoutInsertingOrPublishingAgain | NOT RUN | None |
| DISCUSS-A20F5F8C32 | Backend Unit | chat | sendMessageRejectsEmptyTextWithoutFiles | NOT RUN | None |
| DISCUSS-EF572D85B7 | Backend Unit | chat | sendMessageRejectsMoreThanFourAttachmentsBeforeStoring | NOT RUN | None |
| DISCUSS-2F92AE3F28 | Backend Unit | chat | sendMessageRequiresReplyTargetToBeVisibleBeforeInserting | NOT RUN | None |
| DISCUSS-B8028D7598 | Backend Unit | chat | editMessageChangesOwnedVisibleTextAndPublishesEvent | NOT RUN | None |
| DISCUSS-8F145C700B | Backend Unit | chat | editMessageRejectsAnotherSendersMessage | NOT RUN | None |
| DISCUSS-01C7896871 | Backend Unit | chat | editMessageRejectsRecalledMessage | NOT RUN | None |
| DISCUSS-48B8355FE6 | Backend Unit | chat | recallMessageRecordsRecallOnlyOnce | NOT RUN | None |
| DISCUSS-0F9FD495D5 | Backend Unit | chat | hideMessageForCurrentUserIsIdempotentAndDoesNotHideForPeer | NOT RUN | None |
| DISCUSS-2A63741ACF | Backend Unit | chat | getMessageHistoryChecksMembershipAndAvoidsAttachmentQueriesForEmptyHistory | NOT RUN | None |
| DISCUSS-8033E154CA | Backend Unit | chat | allowsNewConversationsDefaultsToTrueWithoutSettings | NOT RUN | None |
| DISCUSS-2C84FAE89D | Backend Unit | chat | allowsNewConversationsReturnsExplicitPreference | NOT RUN | None |
| DISCUSS-5F0FBCC5E5 | Backend Unit | chat | updateIncomingChatPreferenceCreatesCurrentUsersSettings | NOT RUN | None |
| DISCUSS-5B33D37147 | Backend Unit | chat | setUserBlockedCreatesBlockForCurrentUserAndPeer | NOT RUN | None |
| DISCUSS-91AFAD3A7A | Backend Unit | chat | setUserBlockedDoesNotDuplicateExistingBlock | NOT RUN | None |
| DISCUSS-294C0F22B0 | Backend Unit | chat | setUserBlockedFalseDeletesOnlyCurrentUsersBlock | NOT RUN | None |
| DISCUSS-53136F9CCD | Backend Unit | chat | setUserBlockedRejectsSelfWithoutDatabaseMutation | NOT RUN | None |
| DISCUSS-37C2332898 | Backend Unit | chat | updateMessageReactionStoresSupportedReactionForCurrentUser | NOT RUN | None |
| DISCUSS-6A61CA544A | Backend Unit | chat | updateMessageReactionRejectsUnsupportedCodeWithoutSaving | NOT RUN | None |
| DISCUSS-8B085D982A | Backend Unit | chat | updateMessageReactionNullDeletesOnlyTheActorsReaction | NOT RUN | None |
| DISCUSS-A5471DB434 | Backend Unit | chat | openConversationAndSendMessageRejectsSelfMessaging | NOT RUN | None |
| DISCUSS-09679A2F5A | Backend Unit | chat | openConversationAndSendMessageReusesExistingDirectConversation | NOT RUN | None |
| DISCUSS-81920016E9 | Backend Unit | chat | openConversationAndSendMessageHonorsPeerPrivacyBeforeCreatingConversation | NOT RUN | None |
| DISCUSS-E012FFD3E5 | Backend Unit | chat | openConversationAndSendMessageCreatesAcceptedConversationWithBothParticipants | NOT RUN | None |
| DISCUSS-BF2397F56F | Backend Unit | chat | decidePendingChatRequestLetsRecipientAcceptAndPublishesChange | NOT RUN | None |
| DISCUSS-C2030C6AAD | Backend Unit | chat | directKeyDoesNotDependOnInitiator | NOT RUN | None |
| DISCUSS-62C5E9D0CD | Backend Unit | chat | onlyTheRecipientCanAcceptOrRejectAndOnlyTheSenderCanWithdraw | NOT RUN | None |
| DISCUSS-DA528618EB | Backend Unit | comment | listReturnsCommentsInRepositoryOrderAfterReadCheck | NOT RUN | None |
| DISCUSS-B53FA91C53 | Backend Unit | comment | listDoesNotLoadCommentsWhenPostReadIsDenied | NOT RUN | None |
| DISCUSS-D469FA2820 | Backend Unit | comment | rejectsEditingAnotherUsersComment | NOT RUN | None |
| DISCUSS-E60F90E0C3 | Backend Unit | comment | authorDeleteMarksCommentDeletedAndHidesItsContent | NOT RUN | None |
| DISCUSS-E868F95BC8 | Backend Unit | comment | createPersistsTrimmedVisibleCommentAndEnqueuesNotification | NOT RUN | None |
| DISCUSS-115280B5E3 | Backend Unit | comment | createReplyKeepsParentFromTheSamePost | NOT RUN | None |
| DISCUSS-0AB5B98346 | Backend Unit | comment | createRejectsParentFromAnotherPostWithoutWriting | NOT RUN | None |
| DISCUSS-9FCC75D2D7 | Backend Unit | comment | createRejectsBlankCommentWithoutAttachments | NOT RUN | None |
| DISCUSS-AF702DE06B | Backend Unit | comment | createRejectsContentOverTenThousandCharacters | NOT RUN | None |
| DISCUSS-646F136A14 | Backend Unit | comment | createAcceptsTenThousandCharacterBoundary | NOT RUN | None |
| DISCUSS-8FFACDDCEE | Backend Unit | comment | createRejectsMissingPost | NOT RUN | None |
| DISCUSS-18609350C8 | Backend Unit | comment | updateChangesAuthorsContentAfterPermissionCheck | NOT RUN | None |
| DISCUSS-FB94024694 | Backend Unit | comment | voteCreatesCurrentUsersVote | NOT RUN | None |
| DISCUSS-1466D0533B | Backend Unit | comment | voteChangesExistingVoteWithoutCreatingAnother | NOT RUN | None |
| DISCUSS-9FACF41C78 | Backend Unit | comment | voteWithNullRemovesCurrentUsersVote | NOT RUN | None |
| DISCUSS-1A4CBDE91A | Backend Unit | comment | deleteByNonAuthorRequiresModerationAndPreservesContentOnDenial | NOT RUN | None |
| DISCUSS-BD2B21FEF0 | Backend Unit | comment | deleteForAdminHidesVisibleComment | NOT RUN | None |
| DISCUSS-C0C76A0300 | Backend Unit | comment | deleteForAdminReturnsFalseForAlreadyDeletedComment | NOT RUN | None |
| DISCUSS-81526287A5 | Backend Unit | comment | countAllReturnsRepositoryCount | NOT RUN | None |
| DISCUSS-2A0D3BE9B3 | Backend Unit | community | findAllReturnsCategoryResponsesInRepositoryNameOrder | NOT RUN | None |
| DISCUSS-BD9FA0725E | Backend Unit | community | getCategoryByIdReturnsExistingCategory | NOT RUN | None |
| DISCUSS-C249D15186 | Backend Unit | community | getCategoryByIdRejectsMissingCategory | NOT RUN | None |
| DISCUSS-DEBA019DB9 | Backend Unit | community | createTrimsInputsAndReturnsThePersistedIdentity | NOT RUN | None |
| DISCUSS-B2A2F97FF5 | Backend Unit | community | createRejectsDuplicateNameWithoutSaving | NOT RUN | None |
| DISCUSS-F54F4C42A8 | Backend Unit | community | createRejectsDuplicateSlugWithoutSaving | NOT RUN | None |
| DISCUSS-A1FBE972AC | Backend Unit | community | createTranslatesDatabaseConflictAfterTheUniquenessPrecheck | NOT RUN | None |
| DISCUSS-FD58081064 | Backend Unit | community | updateExcludesItsOwnIdentityFromDuplicateChecks | NOT RUN | None |
| DISCUSS-CA05F61B5E | Backend Unit | community | updateRejectsMissingCategoryWithoutSaving | NOT RUN | None |
| DISCUSS-1F43442405 | Backend Unit | community | deleteRemovesAnUnusedCategoryAndFlushesConstraints | NOT RUN | None |
| DISCUSS-C4BE315949 | Backend Unit | community | deleteRejectsCategoryReferencedByCommunity | NOT RUN | None |
| DISCUSS-D5156C7330 | Backend Unit | community | deleteTranslatesConstraintFailureWhenReferenceAppearsAfterPrecheck | NOT RUN | None |
| DISCUSS-2FD99C2482 | Backend Unit | community | allowsPublicCommentFromNonmemberButDeniesPrivateComment | NOT RUN | None |
| DISCUSS-C10F4081B0 | Backend Unit | community | rejectsBannedMemberEvenInPublicCommunity | NOT RUN | None |
| DISCUSS-269AFCD39F | Backend Unit | community | permitsActiveStaffToModerate | NOT RUN | None |
| DISCUSS-31F958D581 | Backend Unit | community | requireMembershipReturnsTheActiveMembership | NOT RUN | None |
| DISCUSS-A71A9949EE | Backend Unit | community | requireMembershipRejectsMissingActiveMembership | NOT RUN | None |
| DISCUSS-183438093C | Backend Unit | community | requireCommentPermissionRejectsAnonymousUserBeforeLookingUpMembership | NOT RUN | None |
| DISCUSS-F0F2DC4477 | Backend Unit | community | requireCommentPermissionRejectsInactiveCommunity | NOT RUN | None |
| DISCUSS-E023F74435 | Backend Unit | community | requireCommentPermissionAllowsActivePrivateMember | NOT RUN | None |
| DISCUSS-354767EA5C | Backend Unit | community | requireCommentPermissionRejectsInactivePrivateMember | NOT RUN | None |
| DISCUSS-D76950A73F | Backend Unit | community | requireModeratorOrOwnerRejectsOrdinaryMember | NOT RUN | None |
| DISCUSS-09654781D7 | Backend Unit | community | requireOwnerAllowsOwner | NOT RUN | None |
| DISCUSS-445A18DE6C | Backend Unit | community | requireOwnerRejectsOtherRoles | NOT RUN | None |
| DISCUSS-93C3A2B29B | Backend Unit | community | createCommunityInfoStoresCategoryTrimmedDescriptionAndDefaultRules | NOT RUN | None |
| DISCUSS-6C03EC58CC | Backend Unit | community | updateInfoChangesProvidedDescriptionRulesCategoryAndVisibility | NOT RUN | None |
| DISCUSS-4ADA3B7098 | Backend Unit | community | updateInfoPreservesOmittedFields | NOT RUN | None |
| DISCUSS-1EB77B3EA4 | Backend Unit | community | getCommunityInfoByCommunityRejectsMissingInformation | NOT RUN | None |
| DISCUSS-0238F13AD1 | Backend Unit | community | buildImageUrlReturnsNullForMissingKeyWithoutCallingStorage | NOT RUN | None |
| DISCUSS-1FED2A8922 | Backend Unit | community | buildImageUrlUsesPublicStorageUrlForExistingKey | NOT RUN | None |
| DISCUSS-3B86D1929C | Backend Unit | community | resolveRulesUsesDefaultForBlankInput | NOT RUN | None |
| DISCUSS-B348CF7811 | Backend Unit | community | addOwnerCreatesAnActiveOwnerWithTheGivenCommunityAndUser | NOT RUN | None |
| DISCUSS-1DADF8EA57 | Backend Unit | community | appointModeratorPromotesAnActiveMember | NOT RUN | None |
| DISCUSS-AA31AEB977 | Backend Unit | community | appointModeratorRejectsAnOwnerOrExistingModerator | NOT RUN | None |
| DISCUSS-E4C37F01E1 | Backend Unit | community | appointModeratorRejectsNonOwnerBeforeResolvingTarget | NOT RUN | None |
| DISCUSS-E74CAA2F40 | Backend Unit | community | removeModeratorDemotesToMemberWithoutChangingActiveStatus | NOT RUN | None |
| DISCUSS-3122D165C4 | Backend Unit | community | removeModeratorRejectsOrdinaryMember | NOT RUN | None |
| DISCUSS-2C06233DF9 | Backend Unit | community | countActiveMembersReturnsOnlyTheActiveCount | NOT RUN | None |
| DISCUSS-0889AF4F5F | Backend Unit | community | getJoinedCommunitiesUsesTheCurrentUserAndActiveStatus | NOT RUN | None |
| DISCUSS-EF3F779BB5 | Backend Unit | community | getCommunityMembersPreservesRoleFilterAndPagination | NOT RUN | None |
| DISCUSS-11070F5A4A | Backend Unit | community | joinCommunityCreatesMemberWhenAnActiveOwnerExists | NOT RUN | None |
| DISCUSS-172D653120 | Backend Unit | community | joinCommunityAssignsOwnerWhenNoActiveOwnerExists | NOT RUN | None |
| DISCUSS-7C1BA09E39 | Backend Unit | community | joinCommunityReactivatesExistingMembershipAndClearsDeparture | NOT RUN | None |
| DISCUSS-E4425C4FA7 | Backend Unit | community | joinCommunityRejectsActiveMemberWithoutCreatingAnotherMembership | NOT RUN | None |
| DISCUSS-20E5CDF1CE | Backend Unit | community | joinCommunityRejectsBannedMemberBeforeCreatingARequest | NOT RUN | None |
| DISCUSS-FD46D3D92B | Backend Unit | community | joinCommunityCreatesPrivateRequestWithoutActivatingMembership | NOT RUN | None |
| DISCUSS-BC8A0FB9D4 | Backend Unit | community | joinCommunityReusesPendingPrivateRequestWithoutDuplicateNotification | NOT RUN | None |
| DISCUSS-80AEA8DAF6 | Backend Unit | community | joinCommunityClosesAnOldRequestWhenCommunityIsNowPublic | NOT RUN | None |
| DISCUSS-55021598D1 | Backend Unit | community | listJoinRequestsMapsPendingRequestsForAuthorizedStaff | NOT RUN | None |
| DISCUSS-B6972F4420 | Backend Unit | community | listJoinRequestsRejectsPublicCommunity | NOT RUN | None |
| DISCUSS-243898159B | Backend Unit | community | reviewJoinRequestApprovesAndActivatesApplicant | NOT RUN | None |
| DISCUSS-9C38283B7E | Backend Unit | community | reviewJoinRequestRejectsWithoutCreatingMembership | NOT RUN | None |
| DISCUSS-FD3E791840 | Backend Unit | community | reviewJoinRequestRejectsMissingRequest | NOT RUN | None |
| DISCUSS-6F32C89E42 | Backend Unit | community | reviewJoinRequestCannotReviewAnAlreadyClosedRequest | NOT RUN | None |
| DISCUSS-2BA863AA49 | Backend Unit | community | reviewJoinRequestDoesNotApproveInactiveApplicant | NOT RUN | None |
| DISCUSS-DA83576451 | Backend Unit | community | getActiveRoleReturnsNullWithoutActiveMembership | NOT RUN | None |
| DISCUSS-C8D57A2C1D | Backend Unit | community | getActiveRoleReturnsThePersistedRole | NOT RUN | None |
| DISCUSS-76B243EB7F | Backend Unit | community | hasPendingJoinRequestIsFalseWhenNoPendingRequestExists | NOT RUN | None |
| DISCUSS-D606A550AB | Backend Unit | community | hasPendingJoinRequestIsTrueForPendingApplicant | NOT RUN | None |
| DISCUSS-5C8E4EFC81 | Backend Unit | community | leaveCommunityMarksAnOrdinaryMemberLeft | NOT RUN | None |
| DISCUSS-10FB866DFC | Backend Unit | community | leaveCommunityTransfersOwnershipToModeratorBeforeOrdinaryMember | NOT RUN | None |
| DISCUSS-1765F8DD1C | Backend Unit | community | leaveCommunityPreventsLastPrivateOwnerFromLeaving | NOT RUN | None |
| DISCUSS-80D148437E | Backend Unit | community | leaveCommunityRejectsMissingMembership | NOT RUN | None |
| DISCUSS-65645EB4F1 | Backend Unit | community | kickMemberMarksActiveTargetKicked | NOT RUN | None |
| DISCUSS-867FD51E60 | Backend Unit | community | kickMemberCannotRemoveOwner | NOT RUN | None |
| DISCUSS-B65C94FEE5 | Backend Unit | community | transferOwnershipChangesOwnerAndKeepsPreviousOwnerAsModerator | NOT RUN | None |
| DISCUSS-D9FA741E8F | Backend Unit | community | transferOwnershipRejectsSelfTransferWithoutSaving | NOT RUN | None |
| DISCUSS-FA11CF0A17 | Backend Unit | community | transferOwnershipRejectsInactiveTargetWithoutChangingOwner | NOT RUN | None |
| DISCUSS-47B3A01BF0 | Backend Unit | community | getDefaultRulesProvidesNonemptyNormalizedMarkdown | NOT RUN | None |
| DISCUSS-ED4E95ECCC | Backend Unit | community | resolveUsesDefaultForMissingOrBlankRules | NOT RUN | None |
| DISCUSS-EDE752D431 | Backend Unit | community | resolveNormalizesTransportArtifactsAndPreservesMarkdownWhitespace | NOT RUN | None |
| DISCUSS-AA81012226 | Backend Unit | community | resolvePreservesAnEmbeddedByteOrderMark | NOT RUN | None |
| DISCUSS-DB92FC5FF1 | Backend Unit | community | createCommunityNormalizesNameDefaultsToPublicAndCreatesOwnerMembership | NOT RUN | None |
| DISCUSS-CC3BF4EE6F | Backend Unit | community | createCommunityRejectsTakenNameBeforeSaving | NOT RUN | None |
| DISCUSS-DAC163C8E1 | Backend Unit | community | createCommunityTranslatesDatabaseUniquenessConflict | NOT RUN | None |
| DISCUSS-898CC84BB7 | Backend Unit | community | updateCommunityRequiresOwnerAndReturnsUpdatedInformation | NOT RUN | None |
| DISCUSS-6BADA684E4 | Backend Unit | community | updateCommunityDoesNotWriteWhenOwnerPermissionIsDenied | NOT RUN | None |
| DISCUSS-D4AF1D2657 | Backend Unit | community | getCommunityMembersRequiresMembershipForPrivateCommunity | NOT RUN | None |
| DISCUSS-8D3122059F | Backend Unit | community | getCommunityDetailShowsCurrentRoleAndPendingPrivateRequest | NOT RUN | None |
| DISCUSS-D80D5A49AD | Backend Unit | community | getCommunityDetailConcealsLockedPrivateCommunityFromNonOwner | NOT RUN | None |
| DISCUSS-1851369755 | Backend Unit | community | getAllCommunitiesReturnsActiveCommunityPreviews | NOT RUN | None |
| DISCUSS-5446D60ADF | Backend Unit | community | getCommunitiesByCategorySlugPreservesCategoryAndActiveFilter | NOT RUN | None |
| DISCUSS-045D792182 | Backend Unit | community | getAllCommunitiesOfOwnerUsesCurrentAccount | NOT RUN | None |
| DISCUSS-E8758D716C | Backend Unit | community | getAllCommunitiesOfJoinIncludesMembershipRoleInPreview | NOT RUN | None |
| DISCUSS-067008014D | Backend Unit | community | getAllCommunitiesWithSpecPreservesPaginationAndMapsResults | NOT RUN | None |
| DISCUSS-D16EFFD5D2 | Backend Unit | community | getCommunitiesSupportsManagementStatusAndVisibilityFilters | NOT RUN | None |
| DISCUSS-DFAAF760A2 | Backend Unit | community | searchCommunitiesReturnsMappedPageForManagementQuery | NOT RUN | None |
| DISCUSS-6485E9CD12 | Backend Unit | community | getCommunityDetailByIdSupportsInternalLookup | NOT RUN | None |
| DISCUSS-0174351185 | Backend Unit | community | updateStatusLocksCommunityAndNotifiesOwnerWhenBanned | NOT RUN | None |
| DISCUSS-55F9819CBE | Backend Unit | community | updateStatusIsIdempotentWithoutDuplicateNotification | NOT RUN | None |
| DISCUSS-EAE6CA4995 | Backend Unit | community | updateStatusRejectsNullBeforeAccessingRepository | NOT RUN | None |
| DISCUSS-F563C7F3E6 | Backend Unit | community | countAllReturnsTotalCommunityCount | NOT RUN | None |
| DISCUSS-C601DDF56E | Backend Unit | community | countByStatusReturnsFilteredCount | NOT RUN | None |
| DISCUSS-6C8BAF4955 | Backend Unit | media | classifiesMediaByBytesAndTreatsHtmlAsADownload | NOT RUN | None |
| DISCUSS-EE0054AC1F | Backend Unit | media | replacingImageKeepsOldObjectUntilCommitAndThenDeletesIt | NOT RUN | None |
| DISCUSS-196F9EC765 | Backend Unit | media | replacingImageDeletesNewObjectOnRollbackAndPreservesOldObject | NOT RUN | None |
| DISCUSS-D1E969E721 | Backend Unit | media | deletePostImageAfterCommitDefersObjectDeletionUntilCommitCallback | NOT RUN | None |
| DISCUSS-539F609162 | Backend Unit | media | storePostImageRegistersCleanupForAnUncommittedUpload | NOT RUN | None |
| DISCUSS-AE5122B023 | Backend Unit | media | storePostVideoRegistersCleanupForAnUncommittedUpload | NOT RUN | None |
| DISCUSS-94E7289EBD | Backend Unit | media | storeCommentImageRegistersCleanupForAnUncommittedUpload | NOT RUN | None |
| DISCUSS-2A1A5ADCCB | Backend Unit | media | storeCommentVideoRegistersCleanupForAnUncommittedUpload | NOT RUN | None |
| DISCUSS-8438EFE26C | Backend Unit | media | storeChatImageRegistersCleanupForAnUncommittedUpload | NOT RUN | None |
| DISCUSS-060F25B1DA | Backend Unit | media | validateCommentMediaPreservesValidationErrorWithoutRegisteringCleanup | NOT RUN | None |
| DISCUSS-B9442152FB | Backend Unit | media | rejectsVideoWithoutMp4HeaderBeforeUploading | NOT RUN | None |
| DISCUSS-10B8AA2DBD | Backend Unit | media | resizesAvatarAndUsesRealImageFormatForObjectKey | NOT RUN | None |
| DISCUSS-0EC08D0F46 | Backend Unit | media | reservesCommentObjectBeforeUploadAndMarksItPrivate | NOT RUN | None |
| DISCUSS-BDA4252E69 | Backend Unit | media | rejectsCorruptImageBeforeCallingStorage | NOT RUN | None |
| DISCUSS-6209F941D6 | Backend Unit | media | storePostImageReservesObjectBeforeUploadAndUsesPostPrefix | NOT RUN | None |
| DISCUSS-5349BC8F80 | Backend Unit | media | validateCommentMediaRejectsEmptyVideoWithoutCallingStorage | NOT RUN | None |
| DISCUSS-E6759F7DF3 | Backend Unit | media | storeCommentVideoAcceptsFileTypeBoxAndUsesPrivateHeaders | NOT RUN | None |
| DISCUSS-4432D6A56F | Backend Unit | media | storeChatImageUsesPrivateCacheAndInlineContentDisposition | NOT RUN | None |
| DISCUSS-C4093315C9 | Backend Unit | media | safeDeleteAttemptsObjectRemovalAndToleratesStorageFailure | NOT RUN | None |
| DISCUSS-431B40B130 | Backend Unit | media | storePostImageTranslatesUploadFailureAfterReservingObject | NOT RUN | None |
| DISCUSS-EE84EA63F8 | Backend Unit | notification | isNewPostNotificationEnabledDefaultsToTrueForAnActiveMember | NOT RUN | None |
| DISCUSS-4840BAFEA8 | Backend Unit | notification | isNewPostNotificationEnabledReturnsTheStoredPreference | NOT RUN | None |
| DISCUSS-7E108CB766 | Backend Unit | notification | updateNewPostNotificationPreferenceWritesTheCurrentUserCommunityPair | NOT RUN | None |
| DISCUSS-47BABAAB17 | Backend Unit | notification | updateNewPostNotificationPreferenceRejectsNonmemberBeforeWriting | NOT RUN | None |
| DISCUSS-D292E9B0D4 | Backend Unit | notification | deliversToReporterAndDoesNotSendCompletedEventAgain | NOT RUN | None |
| DISCUSS-4399A29DEF | Backend Unit | notification | completesLegacyChatEventWithoutCreatingNotification | NOT RUN | None |
| DISCUSS-77C4D0684F | Backend Unit | notification | recordsStorageFailureAndStopsRetryingAtAttemptLimit | NOT RUN | None |
| DISCUSS-92B31E04A5 | Backend Unit | notification | markingAnAlreadyReadNotificationIsIdempotentForItsRecipient | NOT RUN | None |
| DISCUSS-EE3D4A00A1 | Backend Unit | notification | cannotMarkReadWhenNotificationDoesNotBelongToRecipient | NOT RUN | None |
| DISCUSS-08521385CB | Backend Unit | notification | markNotificationAsReadReturnsTrueForNewlyReadNotification | NOT RUN | None |
| DISCUSS-B3C3F3464C | Backend Unit | notification | getCurrentUserNotificationsFiltersLegacyChatAndSortsNewestFirst | NOT RUN | None |
| DISCUSS-22B78DCD60 | Backend Unit | notification | getCurrentUserNotificationSummaryExcludesLegacyChatEvenWithoutCallerExclusions | NOT RUN | None |
| DISCUSS-1657D8D95A | Backend Unit | notification | markAllNotificationsAsReadTargetsOnlyCurrentRecipient | NOT RUN | None |
| DISCUSS-84C8622FCE | Backend Unit | notification | deleteCurrentUserReadNotificationsTargetsOnlyCurrentRecipient | NOT RUN | None |
| DISCUSS-37FE56E9C2 | Backend Unit | post | acceptsOwnedPhotoReferencesAndTheirMarkdownTokens | NOT RUN | None |
| DISCUSS-9F5CAF955E | Backend Unit | post | rejectsAnExistingPhotoFromAnotherPost | NOT RUN | None |
| DISCUSS-B80E97ECC4 | Backend Unit | post | rejectsUnmappedMarkdownImageAndDuplicateFileIndex | NOT RUN | None |
| DISCUSS-926F1398CC | Backend Unit | post | findAttachmentsReturnsRepositoryDisplayOrder | NOT RUN | None |
| DISCUSS-BA2FFC4681 | Backend Unit | post | storeNewImagesReplacesLocalMediaReferenceWithStoredKey | NOT RUN | None |
| DISCUSS-C7078C68BC | Backend Unit | post | saveAttachmentsPersistsRequestOrderAndCaptions | NOT RUN | None |
| DISCUSS-0C1AE41BD4 | Backend Unit | post | saveAttachmentsRejectsObjectAlreadyReferencedByAnotherAttachment | NOT RUN | None |
| DISCUSS-792EE5DF65 | Backend Unit | post | replaceAttachmentsSchedulesDeletionOnlyForRemovedObjects | NOT RUN | None |
| DISCUSS-51094F6273 | Backend Unit | post | imageKeysReturnsEmptyForMissingContent | NOT RUN | None |
| DISCUSS-ECD55D9308 | Backend Unit | post | imageKeysDeduplicatesManagedKeysInFirstAppearanceOrder | NOT RUN | None |
| DISCUSS-E405713004 | Backend Unit | post | imageKeysIgnoresOrdinaryRemoteImageUrls | NOT RUN | None |
| DISCUSS-4FFE037810 | Backend Unit | post | imageKeysAcceptsTwentyDistinctImages | NOT RUN | None |
| DISCUSS-84B1E986D2 | Backend Unit | post | imageKeysRejectsTwentyOneDistinctImages | NOT RUN | None |
| DISCUSS-6BFEB9C7F2 | Backend Unit | post | replaceImageKeysPreservesNullContent | NOT RUN | None |
| DISCUSS-8DF9E542A4 | Backend Unit | post | replaceImageKeysChangesOnlyMappedTokensAndPreservesSurroundingMarkdown | NOT RUN | None |
| DISCUSS-417C52A856 | Backend Unit | post | replaceImageKeysTreatsReplacementMetacharactersLiterally | NOT RUN | None |
| DISCUSS-CD8FFC39DF | Backend Unit | post | listBuildsFeedForCurrentViewerAndMapsResponses | NOT RUN | None |
| DISCUSS-43595D5460 | Backend Unit | post | listRejectsPrivateCommunityFeedWithoutMembershipBeforeQueryingPosts | NOT RUN | None |
| DISCUSS-88F1B93959 | Backend Unit | post | listSavedScopesSpecificationToCurrentAccountAndSearch | NOT RUN | None |
| DISCUSS-16419861E7 | Backend Unit | post | listTrashReturnsRestoreEligibilityAndStableDeletionOrder | NOT RUN | None |
| DISCUSS-C7A335ADDC | Backend Unit | post | getPostChecksReadPermissionBeforeReturningResponse | NOT RUN | None |
| DISCUSS-DEFE5AECD7 | Backend Unit | post | listForAdminUsesNormalizedCommunityAndManagementFilters | NOT RUN | None |
| DISCUSS-A0FB8E5814 | Backend Unit | post | getForAdminReturnsPostWithoutPublishedOnlyRestriction | NOT RUN | None |
| DISCUSS-CE0D9CF720 | Backend Unit | post | countAllReturnsTotalPostCount | NOT RUN | None |
| DISCUSS-044A759595 | Backend Unit | post | pinsAndUnpinsAfterCheckingReadAndModerationPermissions | NOT RUN | None |
| DISCUSS-A7B8E5B337 | Backend Unit | post | deniedModeratorPermissionLeavesPostUnchanged | NOT RUN | None |
| DISCUSS-75CDA3FB81 | Backend Unit | post | createPostPublishesTrimmedTitleAndQueuesNotification | NOT RUN | None |
| DISCUSS-954F2E4D76 | Backend Unit | post | createPostRejectsEmptyContentBeforeWriting | NOT RUN | None |
| DISCUSS-42E666699F | Backend Unit | post | createPostRejectsUnsupportedTypes | NOT RUN | None |
| DISCUSS-028672B594 | Backend Unit | post | createPostStopsBeforeSavingWhenMembershipIsDenied | NOT RUN | None |
| DISCUSS-C5D67EAA4D | Backend Unit | post | updatePostPreservesCommunityAndUpdatesContentAndAttachments | NOT RUN | None |
| DISCUSS-2CC009683A | Backend Unit | post | updatePostRejectsCommunityChangeBeforeTouchingAttachments | NOT RUN | None |
| DISCUSS-CC3063CA98 | Backend Unit | post | deletePostByAuthorCreatesPersonalTrashEntry | NOT RUN | None |
| DISCUSS-C9E0EC36EC | Backend Unit | post | deletePostByModeratorRecordsThePreviousStatus | NOT RUN | None |
| DISCUSS-219018B685 | Backend Unit | post | deletePostDeniedModeratorPermissionLeavesPublishedPostUnchanged | NOT RUN | None |
| DISCUSS-B168B7C4B3 | Backend Unit | post | restorePostRestoresEligibleAuthorsTrashAndClearsDeletionMetadata | NOT RUN | None |
| DISCUSS-5855CDBDC6 | Backend Unit | post | restorePostRejectsIneligibleUserWithoutChangingTrash | NOT RUN | None |
| DISCUSS-A007491CE9 | Backend Unit | post | deleteForAdminMarksModerationRemoval | NOT RUN | None |
| DISCUSS-693F037248 | Backend Unit | post | deleteForAdminDoesNotOverwriteExistingTrashMetadata | NOT RUN | None |
| DISCUSS-C243933822 | Backend Unit | post | restoreForAdminRestoresTheStateBeforeModerationRemoval | NOT RUN | None |
| DISCUSS-EA69D944CD | Backend Unit | post | restoreForAdminRejectsRemovalFromInactiveCommunity | NOT RUN | None |
| DISCUSS-EF6DFA6699 | Backend Unit | post | restoreForAdminRejectsOrdinaryPublishedPost | NOT RUN | None |
| DISCUSS-E1ABFCC885 | Backend Unit | post | voteCreatesCurrentUsersFirstVote | NOT RUN | None |
| DISCUSS-3D8CE6CFA5 | Backend Unit | post | voteChangesExistingVoteWithoutInsertingDuplicate | NOT RUN | None |
| DISCUSS-1790C52862 | Backend Unit | post | voteWithNullDeletesExistingVote | NOT RUN | None |
| DISCUSS-3EF8F48E49 | Backend Unit | post | voteWithNullIsIdempotentWhenNoVoteExists | NOT RUN | None |
| DISCUSS-171DFB5733 | Backend Unit | post | savePostCreatesSavedEntryForCurrentUser | NOT RUN | None |
| DISCUSS-788F064A34 | Backend Unit | post | savePostDoesNotDuplicateExistingSavedEntry | NOT RUN | None |
| DISCUSS-C5757A62DE | Backend Unit | post | savePostFalseRemovesExistingSavedEntry | NOT RUN | None |
| DISCUSS-68043C2E5C | Backend Unit | report | communityReviewCannotHandleReportsAboutTheCommunityItself | NOT RUN | None |
| DISCUSS-5178BA6413 | Backend Unit | report | requiresModeratorOrOwnerAndRejectsBlankDecisionNoteBeforeAccessingReport | NOT RUN | None |
| DISCUSS-03E3DC7506 | Backend Unit | report | reviewRecordsDecisionActorAndTrimmedNoteAndNotifiesReporter | NOT RUN | None |
| DISCUSS-902AA7F336 | Backend Unit | report | reviewRejectsAlreadyHandledReportWithoutOverwritingDecision | NOT RUN | None |
| DISCUSS-5CA5F7B44B | Backend Unit | report | reviewForCommunityRejectsReportFromAnotherCommunity | NOT RUN | None |
| DISCUSS-F9DCE67275 | Backend Unit | report | reviewForCommunityPersistsStaffDecisionAndRecordsAudit | NOT RUN | None |
| DISCUSS-D836E26557 | Backend Unit | report | getDetailMapsStoredReportAndTargetIdentity | NOT RUN | None |
| DISCUSS-933A9D1EBD | Backend Unit | report | getTargetReturnsCapturedMessageEvidenceAndAuditsAccess | NOT RUN | None |
| DISCUSS-5F60F4F02F | Backend Unit | report | listMessagesReturnsEmptyWhenACommunityFilterCannotApplyToMessages | NOT RUN | None |
| DISCUSS-D3AE388594 | Backend Unit | report | createPersistsPendingReportForEachTargetAndQueuesNotification | NOT RUN | None |
| DISCUSS-16427C42E4 | Backend Unit | report | createRejectsDuplicatePendingReportWithoutSavingOrNotifying | NOT RUN | None |
| DISCUSS-B917735549 | Backend Unit | report | listMineRestrictsResultsToCurrentReporterAndRequestedStatus | NOT RUN | None |
| DISCUSS-A81F7807ED | Backend Unit | user | getByIdHidesPersonalFieldsWhenPrivacySettingsAreMissing | NOT RUN | None |
| DISCUSS-BC64C94EB6 | Backend Unit | user | getByUsernameShowsOnlyExplicitlyEnabledPersonalFields | NOT RUN | None |
| DISCUSS-5C6116893C | Backend Unit | user | getByUsernameHandlesMissingProfileWithoutInventingFields | NOT RUN | None |
| DISCUSS-67F835D902 | Backend Unit | user | partialUpdatePreservesOtherPreference | NOT RUN | None |
| DISCUSS-500722AB3C | Backend Unit | user | emptyUpdateReturnsDefaultsWithoutWritingSettings | NOT RUN | None |
| DISCUSS-F8D3C852B5 | Backend Unit | user | createDefaultPrivacyCreatesSettingsForGivenAccount | NOT RUN | None |
| DISCUSS-96CF3AAFB3 | Backend Unit | user | createProfileAssociatesDisplayNameWithGivenUser | NOT RUN | None |
| DISCUSS-03C50D5842 | Backend Unit | user | createProfileIfAbsentCreatesMissingProfile | NOT RUN | None |
| DISCUSS-CA8B186931 | Backend Unit | user | createProfileIfAbsentPreservesExistingDisplayName | NOT RUN | None |
| DISCUSS-00725B0F17 | Backend Unit | user | upsertDisplayNameUpdatesExistingProfile | NOT RUN | None |
| DISCUSS-253E793C32 | Backend Unit | user | upsertDisplayNameCreatesMissingProfile | NOT RUN | None |
| DISCUSS-D804F8379B | Backend Unit | user | getMyProfileBuildsCurrentAccountResponseWhenOptionalRowsAreMissing | NOT RUN | None |
| DISCUSS-B1A6615105 | Backend Unit | user | updateMyProfileAppliesProvidedFieldsAndPreservesOmittedFields | NOT RUN | None |
| DISCUSS-285F432277 | Backend Unit | user | updateMyProfileCreatesMissingProfileAndPrivacyForCurrentUser | NOT RUN | None |
| DISCUSS-0F05D208B0 | Backend Unit | user | appliesRankAtDefaultBoundaries | NOT RUN | None |
| DISCUSS-7F53701D81 | Backend Unit | user | combinesWeightedPostAndCommentVotes | NOT RUN | None |
| DISCUSS-5E139E70AF | Backend Unit | user | getThresholdsUsesDefaultRanksWhenSettingsAreMissing | NOT RUN | None |
| DISCUSS-124B07A641 | Backend Unit | user | getThresholdsReturnsAdministratorConfiguredRanks | NOT RUN | None |
| DISCUSS-3F59904BBD | Backend Unit | user | searchReturnsEmptyWithoutDatabaseLookupForBlankQuery | NOT RUN | None |
| DISCUSS-B4D50F3237 | Backend Unit | user | searchUsesUsernameWhenProfileIsMissing | NOT RUN | None |
| DISCUSS-D9A5724B19 | Backend Unit | user | searchReturnsProfileDisplayNameBioAndPublicAvatar | NOT RUN | None |
| DISCUSS-8BE078CB42 | Backend Unit | user | getCurrentUserResolvesActiveAuthenticatedAccount | NOT RUN | None |
| DISCUSS-9B308B8F35 | Backend Unit | user | getCurrentUserRejectsMissingAuthentication | NOT RUN | None |
| DISCUSS-2E11179252 | Backend Unit | user | getByIdReturnsAccount | NOT RUN | None |
| DISCUSS-539CAE15F8 | Backend Unit | user | getByUsernameRejectsMissingAccount | NOT RUN | None |
| DISCUSS-C0A50008C0 | Backend Unit | user | getActiveByUsernameReturnsActiveAccount | NOT RUN | None |
| DISCUSS-1554D3D411 | Backend Unit | user | requireStatusRejectsAccountInDifferentState | NOT RUN | None |
| DISCUSS-074EC77932 | Backend Unit | user | updateStatusChangesAndPersistsAccount | NOT RUN | None |
| DISCUSS-54D2ED439C | Backend Unit | user | countAllReturnsTotalAccountCount | NOT RUN | None |
| DISCUSS-17CBF48ADA | Backend Unit | user | countByStatusReturnsFilteredAccountCount | NOT RUN | None |
| DISCUSS-031E55DEB5 | Backend Unit | user | findForManagementReturnsRequestedPage | NOT RUN | None |
| DISCUSS-72054D4D67 | Frontend Integration | api | updates only the selected profile privacy settings | PASSED | 0.06369370000000345 |
| DISCUSS-5A15B2AAD7 | Frontend Integration | api | encodes community names and sends the join approval decision | PASSED | 0.01253299999999581 |
| DISCUSS-76710224EF | Frontend Integration | api | pins, unpins and removes the vote on a post using the appropriate methods | PASSED | 0.013091800000009243 |
| DISCUSS-A675458F97 | Frontend Integration | api | sends comment metadata and images as multipart without forcing a content type | PASSED | 0.022172100000010686 |
| DISCUSS-40EBC49AA4 | Frontend Integration | api | rejects invalid report target IDs before sending a request | PASSED | 0.007342199999999139 |
| DISCUSS-9BA9A4987E | Frontend Integration | api | sends notification actions and accepts responses with no body | PASSED | 0.010778900000004796 |
| DISCUSS-FAAC8CB8B1 | Frontend Integration | api | uses the admin lock endpoint and surfaces a forbidden result | PASSED | 0.0020826999999990223 |
| DISCUSS-77539D8825 | Frontend Integration | api | refreshes an expired session and retries the original request | PASSED | 0.012614399999991293 |
| DISCUSS-EF934DEC28 | Frontend Integration | api | sends a chat reply and preserves the client id across multipart retries | PASSED | 0.008831300000005286 |
| DISCUSS-AE90816A75 | Frontend Integration | api | routes message reports without exposing chat history through the report endpoint | PASSED | 0.001485500000009779 |
| DISCUSS-09410B4BF4 | Frontend Integration | api | opens My Reports with the matching type and outcome for every reviewed report | PASSED | 0.011174700000003214 |
| DISCUSS-97F549D6D1 | Frontend Integration | api | preserves comment list, reply, edit, delete and vote API requests | PASSED | 0.00584769999999844 |
| DISCUSS-BC3AB5EAF9 | Frontend Integration | auth | redirects an anonymous user to login | PASSED | 1.4574801000000006 |
| DISCUSS-007FC93AA2 | Frontend Integration | auth | renders the protected page for an authenticated session | PASSED | 0.227324099999998 |
| DISCUSS-566A8AD7ED | Frontend Integration | auth | waits during session restoration | PASSED | 0.31844839999999386 |
| DISCUSS-9C7612D734 | Frontend Integration | auth | lets the user retry a failed session lookup | PASSED | 4.079582900000008 |
| DISCUSS-2863645D42 | Frontend Integration | report | maps the saved report response and publishes it to the store | PASSED | 0.5859260000000067 |
| DISCUSS-A4EC1D6B0E | Frontend Integration | report | retains the previous state when the server rejects a duplicate report | PASSED | 0.39720380000000294 |
| DISCUSS-DD7E26D6B9 | Frontend Unit | stores | defaults to enabled and isolates preferences between accounts | PASSED | 0.026663099999990662 |
| DISCUSS-CA7264860D | Frontend Unit | stores | retains the current tab preference if storage cannot be written | PASSED | 0.013774699999994483 |
| DISCUSS-AF0570A082 | Frontend Unit | utils | handles an empty post and a single root | PASSED | 0.013820999999996276 |
| DISCUSS-2B8CC600AD | Frontend Unit | utils | prioritizes the earliest visible author root even outside the first display batch | PASSED | 0.08046840000001249 |
| DISCUSS-E319B9AAF2 | Frontend Unit | utils | falls back to the earliest valid root and never treats an author reply as a root | PASSED | 0.003955399999991642 |
| DISCUSS-F1C21E4F90 | Frontend Unit | utils | filters hidden nodes and preserves visible descendants and deep-link ancestry | PASSED | 0.01098420000000624 |
| DISCUSS-48643B74A0 | Frontend Unit | utils | displays bounded batches without duplicates and keeps a just-sent comment reachable | PASSED | 0.0008346000000019558 |
| DISCUSS-FB3B6B9369 | Frontend Unit | utils | sorts database timestamps with sub-millisecond precision before considering IDs | PASSED | 0.0016798000000126194 |
| DISCUSS-428F8E44BC | Frontend Unit | utils | parses search scope from   U/ alice  | PASSED | 0.023899199999999836 |
| DISCUSS-BD8969529E | Frontend Unit | utils | parses search scope from c/ java  | PASSED | 0.0034817000000039117 |
| DISCUSS-F35A59C986 | Frontend Unit | utils | parses search scope from  hello  | PASSED | 0.0011012000000046101 |
| DISCUSS-5C52CDC6DF | Frontend Unit | utils | parses search scope from  | PASSED | 0.0009752000000007683 |
| DISCUSS-F7658F5D6D | Frontend Unit | utils | creates canonical safe paths from Vietnamese titles and encoded identifiers | PASSED | 0.015233900000006543 |
| DISCUSS-6F43868EF0 | Frontend Unit | utils | includes multipart overhead and metadata in the request size boundary | PASSED | 0.032488500000006755 |
| DISCUSS-C4373FE838 | Browser E2E | auth | logs in with a real account and restores its session after reload | NOT RUN | None |
| DISCUSS-9EB0E391BA | Browser E2E | auth | keeps an invalid login on the form without issuing a session | NOT RUN | None |
| DISCUSS-2DF2FBE7E4 | Browser E2E | chat | delivers a message between two independent browser accounts | NOT RUN | None |
| DISCUSS-825BD26735 | Browser E2E | community | creates a public community through the wizard and persists its owner | NOT RUN | None |
