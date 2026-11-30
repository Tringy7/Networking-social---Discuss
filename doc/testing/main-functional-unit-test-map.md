# Main Functional Unit Test Map

This map links public behavior methods in 43 main feature components to explicit unit tests. Shared fixture/helper calls are traced to their calling scenarios; overloads share a row by method name. It is source traceability, not a requirements coverage percentage. Framework annotations and database guarantees require integration tests. Package-visible notification outbox processing is included because it is the worker entry point.

## Authentication

| Component | Production method | Unit scenarios |
| --- | --- | --- |
| [LocalAuthServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/LocalAuthServiceTest.java) | `register` | `registerCreatesPendingLocalAccountWithEncodedPasswordAndNormalizedEmail`, `registerRejectsActiveEmailWithoutSendingOtp`, `registerRejectsTakenUsernameForNewAccount`, `registerRefreshesPendingAccountAndUsesUsernameForBlankDisplayName` |
| [LocalAuthServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/LocalAuthServiceTest.java) | `resendOtp` | `resendOtpNormalizesEmailBeforeDelegating` |
| [LocalAuthServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/LocalAuthServiceTest.java) | `verifyEmailAndIssueTokens` | `verifyEmailAndIssueTokensActivatesAccountAndCreatesProfileAndPrivacy`, `verifyEmailAndIssueTokensStopsWhenOtpVerificationFails` |
| [LocalAuthServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/LocalAuthServiceTest.java) | `login` | `issuesTokensForActiveAccount`, `rejectsInactiveAccounts`, `mapsBadCredentialsAndDoesNotIssueTokens` |
| [LocalAuthServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/LocalAuthServiceTest.java) | `forgotPassword` | `rejectsPasswordResetForGoogleAccount`, `forgotPasswordSendsRecoveryOtpForActiveLocalAccount` |
| [LocalAuthServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/LocalAuthServiceTest.java) | `verifyForgotPassword` | `verifyForgotPasswordIssuesTokenOnlyAfterOtpVerification` |
| [LocalAuthServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/LocalAuthServiceTest.java) | `resetPassword` | `doesNotConsumeResetTokenWhenPasswordIsUnchanged`, `resetPasswordStoresEncodedPasswordRevokesSessionsAndConsumesToken` |
| [LocalAuthServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/LocalAuthServiceTest.java) | `requestChangePasswordOtp` | `requestChangePasswordOtpUsesCurrentLocalAccount` |
| [LocalAuthServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/LocalAuthServiceTest.java) | `verifyChangePasswordOtp` | `verifyChangePasswordOtpBindsTokenToPurposeAndCurrentAccount`, `verifyChangePasswordOtpRejectsIncorrectCodeWithoutIssuingToken` |
| [LocalAuthServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/LocalAuthServiceTest.java) | `changePassword` | `requiresChangePasswordTokenBoundToCurrentUserAndPurpose`, `changePasswordConsumesBoundTokenAndRevokesExistingSessions` |
| [TokenServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/TokenServiceTest.java) | `issueTokens` | `issueTokensCreatesDeviceSessionAndStoresHashedRefreshToken` |
| [TokenServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/TokenServiceTest.java) | `refreshToken` | `rejectsMissingRefreshTokenBeforeLookingUpSession`, `rejectsRevokedSessionBeforeLookingUpRefreshToken`, `rejectsExpiredStoredTokenWithoutRotatingIt`, `refreshTokenRotatesOldTokenWithinItsExistingSession`, `refreshTokenReuseRevokesTheEntireCompromisedSession` |
| [TokenServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/TokenServiceTest.java) | `revokeRefreshToken` | `revokeRefreshTokenRevokesCookieSessionAndAllItsTokens` |
| [TokenServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/TokenServiceTest.java) | `revokeAllUserTokens` | `revokeAllUserTokensRevokesAllActiveDeviceAndRefreshTokens` |
| [TokenServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/TokenServiceTest.java) | `listSessions` | `listSessionsMarksCurrentDeviceAndRestrictsToCurrentUser` |
| [TokenServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/TokenServiceTest.java) | `revokeSession` | `revokeSessionRevokesOwnedDeviceAndReportsWhetherItIsCurrent`, `revokeSessionCannotRevokeAnotherUsersDevice` |
| [SessionTokenValidatorTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/SessionTokenValidatorTest.java) | `validate` | `validateAcceptsActiveUnexpiredSessionForTokenSubject`, `validateRejectsMissingSessionClaimWithoutDatabaseLookup`, `validateRejectsNonStringSessionClaimWithoutDatabaseLookup`, `validateRejectsUnknownSession`, `validateRejectsRevokedSession`, `validateRejectsExpiredSession`, `validateRejectsSessionOwnedByAnotherTokenSubject`, `validateRejectsInactiveSessionOwner` |
| [SocialAuthServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/SocialAuthServiceTest.java) | `loginWithProvider` | `loginWithProviderCreatesActiveGoogleAccountWithNormalizedEmail`, `loginWithProviderReusesExistingActiveAccount`, `loginWithProviderRejectsUnverifiedProviderEmail` |
| [SocialAuthServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/SocialAuthServiceTest.java) | `handleUserHasStatusPending` | `handleUserHasStatusPendingActivatesGoogleAccountAndRemovesLocalPassword` |
| [OtpServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/OtpServiceTest.java) | `generateOtp` | `shouldGenerateSixDigitsWithExpiryAndResetAttempts` |
| [OtpServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/OtpServiceTest.java) | `verifyOtp` | `shouldConsumeMatchingCodeAtFifthAttempt`, `shouldRejectInvalidCodeWithoutConsumingStoredOtp`, `shouldRejectSixthAttemptEvenWhenCodeMatches` |
| [OtpServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/OtpServiceTest.java) | `isInCooldown` | `isInCooldownRequiresExistingPurposeSpecificCooldownKey` |
| [OtpServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/OtpServiceTest.java) | `getCooldownSeconds` | `getCooldownSecondsReturnsConfiguredResendDelay` |
| [PasswordResetTokenServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/PasswordResetTokenServiceTest.java) | `generateToken` | `generateTokenReturnsUrlSafeSecretAndStoresOnlyItsHashWithExpiry` |
| [PasswordResetTokenServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/PasswordResetTokenServiceTest.java) | `getEmailByToken` | `getEmailByTokenResolvesTheStoredHashWithoutConsumingIt`, `getEmailByTokenRejectsMissingOrExpiredToken`, `getEmailByTokenRejectsBlankTokenBeforeRedisAccess` |
| [PasswordResetTokenServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/auth/PasswordResetTokenServiceTest.java) | `consumeToken` | `consumeTokenDeletesTheHashedKey`, `consumeTokenRejectsReplayAfterSuccessfulDeletion`, `consumeTokenRejectsBlankTokenBeforeRedisAccess` |

## User accounts and profiles

| Component | Production method | Unit scenarios |
| --- | --- | --- |
| [UserServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/user/UserServiceTest.java) | `getCurrentUser` | `getCurrentUserResolvesActiveAuthenticatedAccount` |
| [UserServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/user/UserServiceTest.java) | `getById` | `getByIdReturnsAccount` |
| [UserServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/user/UserServiceTest.java) | `getByUsername` | `getByUsernameRejectsMissingAccount` |
| [UserServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/user/UserServiceTest.java) | `getActiveByUsername` | `getActiveByUsernameReturnsActiveAccount` |
| [UserServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/user/UserServiceTest.java) | `countAll` | `countAllReturnsTotalAccountCount` |
| [UserServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/user/UserServiceTest.java) | `countByStatus` | `countByStatusReturnsFilteredAccountCount` |
| [UserServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/user/UserServiceTest.java) | `requireStatus` | `requireStatusRejectsAccountInDifferentState` |
| [UserServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/user/UserServiceTest.java) | `updateStatus` | `updateStatusChangesAndPersistsAccount` |
| [UserServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/user/UserServiceTest.java) | `findForManagement` | `findForManagementReturnsRequestedPage` |
| [UserProfileServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/user/UserProfileServiceTest.java) | `createProfile` | `createProfileAssociatesDisplayNameWithGivenUser` |
| [UserProfileServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/user/UserProfileServiceTest.java) | `createProfileIfAbsent` | `createProfileIfAbsentCreatesMissingProfile`, `createProfileIfAbsentPreservesExistingDisplayName` |
| [UserProfileServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/user/UserProfileServiceTest.java) | `upsertDisplayName` | `upsertDisplayNameUpdatesExistingProfile`, `upsertDisplayNameCreatesMissingProfile` |
| [UserProfileServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/user/UserProfileServiceTest.java) | `getMyProfile` | `getMyProfileBuildsCurrentAccountResponseWhenOptionalRowsAreMissing` |
| [UserProfileServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/user/UserProfileServiceTest.java) | `updateMyProfile` | `updateMyProfileAppliesProvidedFieldsAndPreservesOmittedFields`, `updateMyProfileCreatesMissingProfileAndPrivacyForCurrentUser` |
| [PublicUserProfileServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/user/PublicUserProfileServiceTest.java) | `getById` | `getByIdHidesPersonalFieldsWhenPrivacySettingsAreMissing` |
| [PublicUserProfileServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/user/PublicUserProfileServiceTest.java) | `getByUsername` | `getByUsernameShowsOnlyExplicitlyEnabledPersonalFields`, `getByUsernameHandlesMissingProfileWithoutInventingFields` |
| [UserSearchServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/user/UserSearchServiceTest.java) | `search` | `searchReturnsEmptyWithoutDatabaseLookupForBlankQuery`, `searchUsesUsernameWhenProfileIsMissing`, `searchReturnsProfileDisplayNameBioAndPublicAvatar` |
| [UserPrivacyServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/user/UserPrivacyServiceTest.java) | `updateMyPrivacy` | `partialUpdatePreservesOtherPreference`, `emptyUpdateReturnsDefaultsWithoutWritingSettings` |
| [UserPrivacyServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/user/UserPrivacyServiceTest.java) | `createDefaultPrivacy` | `createDefaultPrivacyCreatesSettingsForGivenAccount` |
| [UserReputationServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/user/UserReputationServiceTest.java) | `getReputation` | `appliesRankAtDefaultBoundaries`, `combinesWeightedPostAndCommentVotes` |
| [UserReputationServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/user/UserReputationServiceTest.java) | `getThresholds` | `getThresholdsUsesDefaultRanksWhenSettingsAreMissing`, `getThresholdsReturnsAdministratorConfiguredRanks` |

## Communities and categories

| Component | Production method | Unit scenarios |
| --- | --- | --- |
| [CommunityServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityServiceTest.java) | `createCommunity` | `createCommunityNormalizesNameDefaultsToPublicAndCreatesOwnerMembership`, `createCommunityRejectsTakenNameBeforeSaving`, `createCommunityTranslatesDatabaseUniquenessConflict` |
| [CommunityServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityServiceTest.java) | `updateCommunity` | `updateCommunityRequiresOwnerAndReturnsUpdatedInformation`, `updateCommunityDoesNotWriteWhenOwnerPermissionIsDenied` |
| [CommunityServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityServiceTest.java) | `getCommunityMembers` | `getCommunityMembersRequiresMembershipForPrivateCommunity` |
| [CommunityServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityServiceTest.java) | `getCommunityDetail` | `getCommunityDetailShowsCurrentRoleAndPendingPrivateRequest`, `getCommunityDetailConcealsLockedPrivateCommunityFromNonOwner` |
| [CommunityServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityServiceTest.java) | `getAllCommunitiesWithSpec` | `getAllCommunitiesWithSpecPreservesPaginationAndMapsResults` |
| [CommunityServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityServiceTest.java) | `getAllCommunities` | `getAllCommunitiesReturnsActiveCommunityPreviews` |
| [CommunityServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityServiceTest.java) | `getCommunitiesByCategorySlug` | `getCommunitiesByCategorySlugPreservesCategoryAndActiveFilter` |
| [CommunityServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityServiceTest.java) | `getAllCommunitiesOfOwner` | `getAllCommunitiesOfOwnerUsesCurrentAccount` |
| [CommunityServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityServiceTest.java) | `getAllCommunitiesOfJoin` | `getAllCommunitiesOfJoinIncludesMembershipRoleInPreview` |
| [CommunityServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityServiceTest.java) | `getCommunities` | `getCommunitiesSupportsManagementStatusAndVisibilityFilters` |
| [CommunityServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityServiceTest.java) | `searchCommunities` | `searchCommunitiesReturnsMappedPageForManagementQuery` |
| [CommunityServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityServiceTest.java) | `getCommunityDetailById` | `getCommunityDetailByIdSupportsInternalLookup` |
| [CommunityServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityServiceTest.java) | `updateStatus` | `updateStatusLocksCommunityAndNotifiesOwnerWhenBanned`, `updateStatusIsIdempotentWithoutDuplicateNotification`, `updateStatusRejectsNullBeforeAccessingRepository` |
| [CommunityServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityServiceTest.java) | `countAll` | `countAllReturnsTotalCommunityCount` |
| [CommunityServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityServiceTest.java) | `countByStatus` | `countByStatusReturnsFilteredCount` |
| [CommunityInfoServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityInfoServiceTest.java) | `createCommunityInfo` | `createCommunityInfoStoresCategoryTrimmedDescriptionAndDefaultRules` |
| [CommunityInfoServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityInfoServiceTest.java) | `updateInfo` | `updateInfoChangesProvidedDescriptionRulesCategoryAndVisibility`, `updateInfoPreservesOmittedFields` |
| [CommunityInfoServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityInfoServiceTest.java) | `getCommunityInfoByCommunity` | `getCommunityInfoByCommunityRejectsMissingInformation` |
| [CommunityInfoServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityInfoServiceTest.java) | `buildImageUrl` | `buildImageUrlReturnsNullForMissingKeyWithoutCallingStorage`, `buildImageUrlUsesPublicStorageUrlForExistingKey` |
| [CommunityInfoServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityInfoServiceTest.java) | `resolveRules` | `resolveRulesUsesDefaultForBlankInput` |
| [CommunityMemberServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityMemberServiceTest.java) | `addOwner` | `addOwnerCreatesAnActiveOwnerWithTheGivenCommunityAndUser` |
| [CommunityMemberServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityMemberServiceTest.java) | `appointModerator` | `appointModeratorPromotesAnActiveMember`, `appointModeratorRejectsAnOwnerOrExistingModerator`, `appointModeratorRejectsNonOwnerBeforeResolvingTarget` |
| [CommunityMemberServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityMemberServiceTest.java) | `removeModerator` | `removeModeratorDemotesToMemberWithoutChangingActiveStatus`, `removeModeratorRejectsOrdinaryMember` |
| [CommunityMemberServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityMemberServiceTest.java) | `countActiveMembers` | `countActiveMembersReturnsOnlyTheActiveCount` |
| [CommunityMemberServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityMemberServiceTest.java) | `getJoinedCommunities` | `getJoinedCommunitiesUsesTheCurrentUserAndActiveStatus` |
| [CommunityMemberServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityMemberServiceTest.java) | `getCommunityMembers` | `getCommunityMembersPreservesRoleFilterAndPagination` |
| [CommunityMemberServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityMemberServiceTest.java) | `joinCommunity` | `joinCommunityCreatesMemberWhenAnActiveOwnerExists`, `joinCommunityAssignsOwnerWhenNoActiveOwnerExists`, `joinCommunityReactivatesExistingMembershipAndClearsDeparture`, `joinCommunityRejectsActiveMemberWithoutCreatingAnotherMembership`, `joinCommunityRejectsBannedMemberBeforeCreatingARequest`, `joinCommunityCreatesPrivateRequestWithoutActivatingMembership`, `joinCommunityReusesPendingPrivateRequestWithoutDuplicateNotification`, `joinCommunityClosesAnOldRequestWhenCommunityIsNowPublic` |
| [CommunityMemberServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityMemberServiceTest.java) | `listJoinRequests` | `listJoinRequestsMapsPendingRequestsForAuthorizedStaff`, `listJoinRequestsRejectsPublicCommunity` |
| [CommunityMemberServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityMemberServiceTest.java) | `reviewJoinRequest` | `reviewJoinRequestApprovesAndActivatesApplicant`, `reviewJoinRequestRejectsWithoutCreatingMembership`, `reviewJoinRequestRejectsMissingRequest`, `reviewJoinRequestCannotReviewAnAlreadyClosedRequest`, `reviewJoinRequestDoesNotApproveInactiveApplicant` |
| [CommunityMemberServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityMemberServiceTest.java) | `getActiveRole` | `getActiveRoleReturnsNullWithoutActiveMembership`, `getActiveRoleReturnsThePersistedRole` |
| [CommunityMemberServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityMemberServiceTest.java) | `hasPendingJoinRequest` | `hasPendingJoinRequestIsFalseWhenNoPendingRequestExists`, `hasPendingJoinRequestIsTrueForPendingApplicant` |
| [CommunityMemberServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityMemberServiceTest.java) | `leaveCommunity` | `leaveCommunityMarksAnOrdinaryMemberLeft`, `leaveCommunityTransfersOwnershipToModeratorBeforeOrdinaryMember`, `leaveCommunityPreventsLastPrivateOwnerFromLeaving`, `leaveCommunityRejectsMissingMembership` |
| [CommunityMemberServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityMemberServiceTest.java) | `kickMember` | `kickMemberMarksActiveTargetKicked`, `kickMemberCannotRemoveOwner` |
| [CommunityMemberServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityMemberServiceTest.java) | `transferOwnership` | `transferOwnershipChangesOwnerAndKeepsPreviousOwnerAsModerator`, `transferOwnershipRejectsSelfTransferWithoutSaving`, `transferOwnershipRejectsInactiveTargetWithoutChangingOwner` |
| [CommunityAuthorizationServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityAuthorizationServiceTest.java) | `requireMembership` | `requireMembershipReturnsTheActiveMembership`, `requireMembershipRejectsMissingActiveMembership` |
| [CommunityAuthorizationServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityAuthorizationServiceTest.java) | `requireCommentPermission` | `allowsPublicCommentFromNonmemberButDeniesPrivateComment`, `rejectsBannedMemberEvenInPublicCommunity`, `requireCommentPermissionRejectsAnonymousUserBeforeLookingUpMembership`, `requireCommentPermissionRejectsInactiveCommunity`, `requireCommentPermissionAllowsActivePrivateMember`, `requireCommentPermissionRejectsInactivePrivateMember` |
| [CommunityAuthorizationServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityAuthorizationServiceTest.java) | `requireModeratorOrOwner` | `permitsActiveStaffToModerate`, `requireModeratorOrOwnerRejectsOrdinaryMember` |
| [CommunityAuthorizationServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityAuthorizationServiceTest.java) | `requireOwner` | `requireOwnerAllowsOwner`, `requireOwnerRejectsOtherRoles` |
| [CommunityRulesServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityRulesServiceTest.java) | `getDefaultRules` | `getDefaultRulesProvidesNonemptyNormalizedMarkdown`, `resolveUsesDefaultForMissingOrBlankRules` |
| [CommunityRulesServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CommunityRulesServiceTest.java) | `resolve` | `resolveUsesDefaultForMissingOrBlankRules`, `resolveNormalizesTransportArtifactsAndPreservesMarkdownWhitespace`, `resolvePreservesAnEmbeddedByteOrderMark` |
| [CategoryServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CategoryServiceTest.java) | `findAll` | `findAllReturnsCategoryResponsesInRepositoryNameOrder` |
| [CategoryServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CategoryServiceTest.java) | `getCategoryById` | `getCategoryByIdReturnsExistingCategory`, `getCategoryByIdRejectsMissingCategory` |
| [CategoryServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CategoryServiceTest.java) | `create` | `createTrimsInputsAndReturnsThePersistedIdentity`, `createRejectsDuplicateNameWithoutSaving`, `createRejectsDuplicateSlugWithoutSaving`, `createTranslatesDatabaseConflictAfterTheUniquenessPrecheck` |
| [CategoryServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CategoryServiceTest.java) | `update` | `updateExcludesItsOwnIdentityFromDuplicateChecks`, `updateRejectsMissingCategoryWithoutSaving` |
| [CategoryServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/community/CategoryServiceTest.java) | `delete` | `deleteRemovesAnUnusedCategoryAndFlushesConstraints`, `deleteRejectsCategoryReferencedByCommunity`, `deleteTranslatesConstraintFailureWhenReferenceAppearsAfterPrecheck` |

## Posts and feeds

| Component | Production method | Unit scenarios |
| --- | --- | --- |
| [PostServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostServiceTest.java) | `createPost` | `createPostPublishesTrimmedTitleAndQueuesNotification`, `createPostRejectsEmptyContentBeforeWriting`, `createPostRejectsUnsupportedTypes`, `createPostStopsBeforeSavingWhenMembershipIsDenied` |
| [PostServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostServiceTest.java) | `updatePost` | `updatePostPreservesCommunityAndUpdatesContentAndAttachments`, `updatePostRejectsCommunityChangeBeforeTouchingAttachments` |
| [PostServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostServiceTest.java) | `deletePost` | `deletePostByAuthorCreatesPersonalTrashEntry`, `deletePostByModeratorRecordsThePreviousStatus`, `deletePostDeniedModeratorPermissionLeavesPublishedPostUnchanged` |
| [PostServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostServiceTest.java) | `restorePost` | `restorePostRestoresEligibleAuthorsTrashAndClearsDeletionMetadata`, `restorePostRejectsIneligibleUserWithoutChangingTrash` |
| [PostServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostServiceTest.java) | `deleteForAdmin` | `deleteForAdminMarksModerationRemoval`, `deleteForAdminDoesNotOverwriteExistingTrashMetadata` |
| [PostServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostServiceTest.java) | `restoreForAdmin` | `restoreForAdminRestoresTheStateBeforeModerationRemoval`, `restoreForAdminRejectsRemovalFromInactiveCommunity`, `restoreForAdminRejectsOrdinaryPublishedPost` |
| [PostServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostServiceTest.java) | `vote` | `voteCreatesCurrentUsersFirstVote`, `voteChangesExistingVoteWithoutInsertingDuplicate`, `voteWithNullDeletesExistingVote`, `voteWithNullIsIdempotentWhenNoVoteExists` |
| [PostServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostServiceTest.java) | `savePost` | `savePostCreatesSavedEntryForCurrentUser`, `savePostDoesNotDuplicateExistingSavedEntry`, `savePostFalseRemovesExistingSavedEntry` |
| [PostServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostServiceTest.java) | `setPinned` | `pinsAndUnpinsAfterCheckingReadAndModerationPermissions`, `deniedModeratorPermissionLeavesPostUnchanged` |
| [PostQueryServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostQueryServiceTest.java) | `list` | `listBuildsFeedForCurrentViewerAndMapsResponses`, `listRejectsPrivateCommunityFeedWithoutMembershipBeforeQueryingPosts` |
| [PostQueryServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostQueryServiceTest.java) | `listSaved` | `listSavedScopesSpecificationToCurrentAccountAndSearch` |
| [PostQueryServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostQueryServiceTest.java) | `listTrash` | `listTrashReturnsRestoreEligibilityAndStableDeletionOrder` |
| [PostQueryServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostQueryServiceTest.java) | `getPost` | `getPostChecksReadPermissionBeforeReturningResponse` |
| [PostQueryServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostQueryServiceTest.java) | `countAll` | `countAllReturnsTotalPostCount` |
| [PostQueryServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostQueryServiceTest.java) | `listForAdmin` | `listForAdminUsesNormalizedCommunityAndManagementFilters` |
| [PostQueryServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostQueryServiceTest.java) | `getForAdmin` | `getForAdminReturnsPostWithoutPublishedOnlyRestriction` |
| [PostAttachmentServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostAttachmentServiceTest.java) | `findAttachments` | `findAttachmentsReturnsRepositoryDisplayOrder` |
| [PostAttachmentServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostAttachmentServiceTest.java) | `replaceAttachments` | `replaceAttachmentsSchedulesDeletionOnlyForRemovedObjects` |
| [PostAttachmentServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostAttachmentServiceTest.java) | `validateMedia` | `acceptsOwnedPhotoReferencesAndTheirMarkdownTokens`, `rejectsAnExistingPhotoFromAnotherPost`, `rejectsUnmappedMarkdownImageAndDuplicateFileIndex` |
| [PostAttachmentServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostAttachmentServiceTest.java) | `storeNewImages` | `storeNewImagesReplacesLocalMediaReferenceWithStoredKey` |
| [PostAttachmentServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostAttachmentServiceTest.java) | `saveAttachments` | `saveAttachmentsPersistsRequestOrderAndCaptions`, `saveAttachmentsRejectsObjectAlreadyReferencedByAnotherAttachment` |
| [PostMarkdownTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostMarkdownTest.java) | `imageKeys` | `imageKeysReturnsEmptyForMissingContent`, `imageKeysDeduplicatesManagedKeysInFirstAppearanceOrder`, `imageKeysIgnoresOrdinaryRemoteImageUrls`, `imageKeysAcceptsTwentyDistinctImages`, `imageKeysRejectsTwentyOneDistinctImages` |
| [PostMarkdownTest](../../backend/src/test/unit/java/com/discuss/discuss/service/post/PostMarkdownTest.java) | `replaceImageKeys` | `replaceImageKeysPreservesNullContent`, `replaceImageKeysChangesOnlyMappedTokensAndPreservesSurroundingMarkdown`, `replaceImageKeysTreatsReplacementMetacharactersLiterally` |

## Comments

| Component | Production method | Unit scenarios |
| --- | --- | --- |
| [CommentServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/comment/CommentServiceTest.java) | `create` | `createPersistsTrimmedVisibleCommentAndEnqueuesNotification`, `createReplyKeepsParentFromTheSamePost`, `createRejectsParentFromAnotherPostWithoutWriting`, `createRejectsBlankCommentWithoutAttachments`, `createRejectsContentOverTenThousandCharacters`, `createAcceptsTenThousandCharacterBoundary`, `createRejectsMissingPost` |
| [CommentServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/comment/CommentServiceTest.java) | `update` | `rejectsEditingAnotherUsersComment`, `updateChangesAuthorsContentAfterPermissionCheck` |
| [CommentServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/comment/CommentServiceTest.java) | `vote` | `voteCreatesCurrentUsersVote`, `voteChangesExistingVoteWithoutCreatingAnother`, `voteWithNullRemovesCurrentUsersVote` |
| [CommentServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/comment/CommentServiceTest.java) | `delete` | `authorDeleteMarksCommentDeletedAndHidesItsContent`, `voteWithNullRemovesCurrentUsersVote`, `deleteByNonAuthorRequiresModerationAndPreservesContentOnDenial` |
| [CommentServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/comment/CommentServiceTest.java) | `deleteForAdmin` | `deleteForAdminHidesVisibleComment`, `deleteForAdminReturnsFalseForAlreadyDeletedComment` |
| [CommentServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/comment/CommentServiceTest.java) | `countAll` | `countAllReturnsRepositoryCount` |
| [CommentQueryServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/comment/CommentQueryServiceTest.java) | `list` | `listReturnsCommentsInRepositoryOrderAfterReadCheck`, `listDoesNotLoadCommentsWhenPostReadIsDenied` |

## Reports and moderation

| Component | Production method | Unit scenarios |
| --- | --- | --- |
| [ReportServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/report/ReportServiceTest.java) | `listMine` | `listMineRestrictsResultsToCurrentReporterAndRequestedStatus` |
| [ReportServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/report/ReportServiceTest.java) | `create` | `createPersistsPendingReportForEachTargetAndQueuesNotification`, `createRejectsDuplicatePendingReportWithoutSavingOrNotifying` |
| [ReportReviewServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/report/ReportReviewServiceTest.java) | `listMessages` | `listMessagesReturnsEmptyWhenACommunityFilterCannotApplyToMessages` |
| [ReportReviewServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/report/ReportReviewServiceTest.java) | `getDetail` | `getDetailMapsStoredReportAndTargetIdentity` |
| [ReportReviewServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/report/ReportReviewServiceTest.java) | `getTarget` | `getTargetReturnsCapturedMessageEvidenceAndAuditsAccess` |
| [ReportReviewServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/report/ReportReviewServiceTest.java) | `review` | `reviewRecordsDecisionActorAndTrimmedNoteAndNotifiesReporter`, `reviewRejectsAlreadyHandledReportWithoutOverwritingDecision` |
| [ReportReviewServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/report/ReportReviewServiceTest.java) | `reviewForCommunity` | `communityReviewCannotHandleReportsAboutTheCommunityItself`, `requiresModeratorOrOwnerAndRejectsBlankDecisionNoteBeforeAccessingReport`, `reviewForCommunityRejectsReportFromAnotherCommunity`, `reviewForCommunityPersistsStaffDecisionAndRecordsAudit` |
| [AdminReportServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/admin/AdminReportServiceTest.java) | `list` | `listRoutesTargetTypeToItsQueryService` |
| [AdminReportServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/admin/AdminReportServiceTest.java) | `getDetail` | `getDetailReturnsReviewedTargetDetails` |
| [AdminReportServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/admin/AdminReportServiceTest.java) | `getTarget` | `getTargetReturnsModerationEvidence` |
| [AdminReportServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/admin/AdminReportServiceTest.java) | `review` | `rejectsInvalidModerationActionsBeforeChangingAnything`, `reviewAppliesTargetSpecificActionAndAuditsDecision`, `reviewDefaultsToReviewedWithoutRemovingContent` |

## Notifications

| Component | Production method | Unit scenarios |
| --- | --- | --- |
| [NotificationServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/notification/NotificationServiceTest.java) | `getCurrentUserNotifications` | `getCurrentUserNotificationsFiltersLegacyChatAndSortsNewestFirst` |
| [NotificationServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/notification/NotificationServiceTest.java) | `getCurrentUserNotificationSummary` | `getCurrentUserNotificationSummaryExcludesLegacyChatEvenWithoutCallerExclusions` |
| [NotificationServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/notification/NotificationServiceTest.java) | `markNotificationAsRead` | `markingAnAlreadyReadNotificationIsIdempotentForItsRecipient`, `cannotMarkReadWhenNotificationDoesNotBelongToRecipient`, `markNotificationAsReadReturnsTrueForNewlyReadNotification` |
| [NotificationServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/notification/NotificationServiceTest.java) | `markAllNotificationsAsRead` | `markAllNotificationsAsReadTargetsOnlyCurrentRecipient` |
| [NotificationServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/notification/NotificationServiceTest.java) | `deleteCurrentUserReadNotifications` | `deleteCurrentUserReadNotificationsTargetsOnlyCurrentRecipient` |
| [CommunityNotificationPreferenceServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/notification/CommunityNotificationPreferenceServiceTest.java) | `isNewPostNotificationEnabled` | `isNewPostNotificationEnabledDefaultsToTrueForAnActiveMember`, `isNewPostNotificationEnabledReturnsTheStoredPreference` |
| [CommunityNotificationPreferenceServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/notification/CommunityNotificationPreferenceServiceTest.java) | `updateNewPostNotificationPreference` | `updateNewPostNotificationPreferenceWritesTheCurrentUserCommunityPair`, `updateNewPostNotificationPreferenceRejectsNonmemberBeforeWriting` |
| [NotificationOutboxWorkerTest](../../backend/src/test/unit/java/com/discuss/discuss/service/notification/NotificationOutboxWorkerTest.java) | `processDueNotificationEvents` | `deliversToReporterAndDoesNotSendCompletedEventAgain`, `completesLegacyChatEventWithoutCreatingNotification`, `recordsStorageFailureAndStopsRetryingAtAttemptLimit` |

## Chat

| Component | Production method | Unit scenarios |
| --- | --- | --- |
| [ChatRequestServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/chat/ChatRequestServiceTest.java) | `openConversationAndSendMessage` | `openConversationAndSendMessageRejectsSelfMessaging`, `openConversationAndSendMessageReusesExistingDirectConversation`, `openConversationAndSendMessageHonorsPeerPrivacyBeforeCreatingConversation`, `openConversationAndSendMessageCreatesAcceptedConversationWithBothParticipants` |
| [ChatRequestServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/chat/ChatRequestServiceTest.java) | `decidePendingChatRequest` | `decidePendingChatRequestLetsRecipientAcceptAndPublishesChange` |
| [ChatRequestServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/chat/ChatRequestServiceTest.java) | `validateRequestDecision` | `onlyTheRecipientCanAcceptOrRejectAndOnlyTheSenderCanWithdraw` |
| [ChatConversationServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/chat/ChatConversationServiceTest.java) | `listConversations` | `listConversationsReturnsOnlyCurrentUsersMemberships` |
| [ChatConversationServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/chat/ChatConversationServiceTest.java) | `getConversation` | `getConversationChecksMembershipAndReturnsPeerInformation` |
| [ChatConversationServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/chat/ChatConversationServiceTest.java) | `markConversationAsRead` | `markConversationAsReadAdvancesReadCursorAndPublishesReceipt`, `markConversationAsReadDoesNotMoveCursorBackwardsOrPublishDuplicateReceipt` |
| [ChatConversationServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/chat/ChatConversationServiceTest.java) | `updateConversationPreferences` | `updateConversationPreferencesUpdatesOnlyProvidedFieldsForCurrentMember` |
| [ChatConversationServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/chat/ChatConversationServiceTest.java) | `buildConversationResponse` | `buildConversationResponseHidesRecalledPreviewText` |
| [ChatMessageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/chat/ChatMessageServiceTest.java) | `getMessageHistory` | `getMessageHistoryChecksMembershipAndAvoidsAttachmentQueriesForEmptyHistory` |
| [ChatMessageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/chat/ChatMessageServiceTest.java) | `sendMessage` | `sendMessagePersistsNewMessageAndPublishesChange`, `sendMessageReusesClientIdWithoutInsertingOrPublishingAgain`, `sendMessageRejectsEmptyTextWithoutFiles`, `sendMessageRejectsMoreThanFourAttachmentsBeforeStoring`, `sendMessageRequiresReplyTargetToBeVisibleBeforeInserting` |
| [ChatMessageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/chat/ChatMessageServiceTest.java) | `editMessage` | `editMessageChangesOwnedVisibleTextAndPublishesEvent`, `editMessageRejectsAnotherSendersMessage`, `editMessageRejectsRecalledMessage` |
| [ChatMessageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/chat/ChatMessageServiceTest.java) | `recallMessage` | `recallMessageRecordsRecallOnlyOnce` |
| [ChatMessageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/chat/ChatMessageServiceTest.java) | `hideMessageForCurrentUser` | `hideMessageForCurrentUserIsIdempotentAndDoesNotHideForPeer` |
| [ChatPrivacyServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/chat/ChatPrivacyServiceTest.java) | `allowsNewConversations` | `allowsNewConversationsDefaultsToTrueWithoutSettings`, `allowsNewConversationsReturnsExplicitPreference` |
| [ChatPrivacyServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/chat/ChatPrivacyServiceTest.java) | `updateIncomingChatPreference` | `updateIncomingChatPreferenceCreatesCurrentUsersSettings` |
| [ChatPrivacyServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/chat/ChatPrivacyServiceTest.java) | `setUserBlocked` | `setUserBlockedCreatesBlockForCurrentUserAndPeer`, `setUserBlockedDoesNotDuplicateExistingBlock`, `setUserBlockedFalseDeletesOnlyCurrentUsersBlock`, `setUserBlockedRejectsSelfWithoutDatabaseMutation` |
| [ChatReactionServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/chat/ChatReactionServiceTest.java) | `updateMessageReaction` | `updateMessageReactionStoresSupportedReactionForCurrentUser`, `updateMessageReactionRejectsUnsupportedCodeWithoutSaving`, `updateMessageReactionNullDeletesOnlyTheActorsReaction` |

## Media

| Component | Production method | Unit scenarios |
| --- | --- | --- |
| [ImageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/media/ImageServiceTest.java) | `setAvatarForUser` | `replacingImageKeepsOldObjectUntilCommitAndThenDeletesIt`, `replacingImageDeletesNewObjectOnRollbackAndPreservesOldObject` |
| [ImageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/media/ImageServiceTest.java) | `setBannerForUser` | `replacingImageKeepsOldObjectUntilCommitAndThenDeletesIt`, `replacingImageDeletesNewObjectOnRollbackAndPreservesOldObject` |
| [ImageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/media/ImageServiceTest.java) | `setAvatarForCommunity` | `replacingImageKeepsOldObjectUntilCommitAndThenDeletesIt`, `replacingImageDeletesNewObjectOnRollbackAndPreservesOldObject` |
| [ImageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/media/ImageServiceTest.java) | `setBannerForCommunity` | `replacingImageKeepsOldObjectUntilCommitAndThenDeletesIt`, `replacingImageDeletesNewObjectOnRollbackAndPreservesOldObject` |
| [ImageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/media/ImageServiceTest.java) | `storePostImage` | `storePostImageRegistersCleanupForAnUncommittedUpload` |
| [ImageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/media/ImageServiceTest.java) | `storePostVideo` | `storePostVideoRegistersCleanupForAnUncommittedUpload` |
| [ImageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/media/ImageServiceTest.java) | `deletePostImageAfterCommit` | `deletePostImageAfterCommitDefersObjectDeletionUntilCommitCallback` |
| [ImageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/media/ImageServiceTest.java) | `validateCommentMedia` | `validateCommentMediaPreservesValidationErrorWithoutRegisteringCleanup` |
| [ImageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/media/ImageServiceTest.java) | `storeCommentVideo` | `storeCommentVideoRegistersCleanupForAnUncommittedUpload` |
| [ImageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/media/ImageServiceTest.java) | `storeCommentImage` | `storeCommentImageRegistersCleanupForAnUncommittedUpload` |
| [ImageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/media/ImageServiceTest.java) | `storeChatImage` | `storeChatImageRegistersCleanupForAnUncommittedUpload` |
| [MediaStorageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/media/MediaStorageServiceTest.java) | `store` | `resizesAvatarAndUsesRealImageFormatForObjectKey` |
| [MediaStorageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/media/MediaStorageServiceTest.java) | `storePostImage` | `storePostImageReservesObjectBeforeUploadAndUsesPostPrefix`, `storePostImageTranslatesUploadFailureAfterReservingObject` |
| [MediaStorageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/media/MediaStorageServiceTest.java) | `storePostVideo` | `rejectsVideoWithoutMp4HeaderBeforeUploading` |
| [MediaStorageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/media/MediaStorageServiceTest.java) | `validateCommentMedia` | `validateCommentMediaRejectsEmptyVideoWithoutCallingStorage` |
| [MediaStorageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/media/MediaStorageServiceTest.java) | `storeCommentVideo` | `storeCommentVideoAcceptsFileTypeBoxAndUsesPrivateHeaders` |
| [MediaStorageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/media/MediaStorageServiceTest.java) | `storeCommentImage` | `reservesCommentObjectBeforeUploadAndMarksItPrivate`, `rejectsCorruptImageBeforeCallingStorage` |
| [MediaStorageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/media/MediaStorageServiceTest.java) | `safeDelete` | `safeDeleteAttemptsObjectRemovalAndToleratesStorageFailure` |
| [MediaStorageServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/media/MediaStorageServiceTest.java) | `storeChatImage` | `storeChatImageUsesPrivateCacheAndInlineContentDisposition` |

## Administration and audit

| Component | Production method | Unit scenarios |
| --- | --- | --- |
| [AdminUserServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/admin/AdminUserServiceTest.java) | `getUsers` | `getUsersMapsSuspendedFilterAndAccountStatusToAdminContract` |
| [AdminUserServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/admin/AdminUserServiceTest.java) | `searchUsers` | `searchUsersPassesSearchStatusRoleAndPagination` |
| [AdminUserServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/admin/AdminUserServiceTest.java) | `lockUser` | `adminCannotLockOwnAccount` |
| [AdminUserServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/admin/AdminUserServiceTest.java) | `unlockUser` | `unlockingRecordsAuditOnlyForAStatusChange` |
| [AdminCommunityServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/admin/AdminCommunityServiceTest.java) | `getCommunities` | `getCommunitiesPreservesManagementFilters` |
| [AdminCommunityServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/admin/AdminCommunityServiceTest.java) | `searchCommunities` | `searchCommunitiesPassesSearchAndFiltersToManagementQuery` |
| [AdminCommunityServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/admin/AdminCommunityServiceTest.java) | `getCommunityDetail` | `getCommunityDetailUsesInternalLookupForInactiveCommunities` |
| [AdminCommunityServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/admin/AdminCommunityServiceTest.java) | `lockCommunity` | `lockCommunityAuditsSuccessfulStatusChange`, `lockCommunityDoesNotDuplicateAuditWhenAlreadyLocked` |
| [AdminCommunityServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/admin/AdminCommunityServiceTest.java) | `unlockCommunity` | `unlockCommunityAuditsSuccessfulStatusChange`, `unlockCommunityDoesNotDuplicateAuditWhenAlreadyActive` |
| [AdminPostServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/admin/AdminPostServiceTest.java) | `getPosts` | `getPostsPassesStatusCommunityAndSearchToManagementQuery` |
| [AdminPostServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/admin/AdminPostServiceTest.java) | `getDetail` | `getDetailUsesManagementLookup` |
| [AdminPostServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/admin/AdminPostServiceTest.java) | `delete` | `deleteAuditsAfterSuccessfulDeletion`, `deleteDoesNotAuditWhenDeletionFails` |
| [AdminPostServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/admin/AdminPostServiceTest.java) | `restore` | `restoreReturnsRestoredResponseAndAuditsItsStatus` |
| [AdminServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/admin/AdminServiceTest.java) | `stats` | `statsKeepsUserCommunityPostAndCommentCountsInTheirCorrectFields` |
| [AdminReputationServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/admin/AdminReputationServiceTest.java) | `updateThresholds` | `updateThresholdsPersistsRanksAndRecordsAudit` |
| [ActivityLogServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/audit/ActivityLogServiceTest.java) | `record` | `recordCapturesCurrentActorActionTargetAndNote` |
| [ActivityLogServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/audit/ActivityLogServiceTest.java) | `recordCommunityReportDecision` | `recordCommunityReportDecisionUsesStaffActorAndDecisionSpecificAction` |
| [ActivityLogServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/audit/ActivityLogServiceTest.java) | `list` | `listMapsStoredAuditDetailsAndPagination` |

The static chat decision scenarios also reside in [ChatServiceTest](../../backend/src/test/unit/java/com/discuss/discuss/service/chat/ChatServiceTest.java).
