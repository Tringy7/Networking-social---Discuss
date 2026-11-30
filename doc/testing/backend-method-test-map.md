# Backend Method to Unit Test Map

Scope: the ten components expanded in this iteration. Each listed public behavior method has at least one explicit test invocation. This is source traceability, not an execution result or proof of complete branch coverage. Private methods, constructors and the JoinResult record are excluded.

| Production component | Public method | Test methods invoking it |
| --- | --- | --- |
| `CommunityAuthorizationService` | `requireMembership` | `requireMembershipReturnsTheActiveMembership`, `requireMembershipRejectsMissingActiveMembership` |
| `CommunityAuthorizationService` | `requireCommentPermission` | `allowsPublicCommentFromNonmemberButDeniesPrivateComment`, `rejectsBannedMemberEvenInPublicCommunity`, `requireCommentPermissionRejectsAnonymousUserBeforeLookingUpMembership`, `requireCommentPermissionRejectsInactiveCommunity`, `requireCommentPermissionAllowsActivePrivateMember`, `requireCommentPermissionRejectsInactivePrivateMember` |
| `CommunityAuthorizationService` | `requireModeratorOrOwner` | `permitsActiveStaffToModerate`, `requireModeratorOrOwnerRejectsOrdinaryMember` |
| `CommunityAuthorizationService` | `requireOwner` | `requireOwnerAllowsOwner`, `requireOwnerRejectsOtherRoles` |
| `CommunityMemberService` | `addOwner` | `addOwnerCreatesAnActiveOwnerWithTheGivenCommunityAndUser` |
| `CommunityMemberService` | `appointModerator` | `appointModeratorPromotesAnActiveMember`, `appointModeratorRejectsAnOwnerOrExistingModerator`, `appointModeratorRejectsNonOwnerBeforeResolvingTarget` |
| `CommunityMemberService` | `removeModerator` | `removeModeratorDemotesToMemberWithoutChangingActiveStatus`, `removeModeratorRejectsOrdinaryMember` |
| `CommunityMemberService` | `countActiveMembers` | `countActiveMembersReturnsOnlyTheActiveCount` |
| `CommunityMemberService` | `getJoinedCommunities` | `getJoinedCommunitiesUsesTheCurrentUserAndActiveStatus` |
| `CommunityMemberService` | `getCommunityMembers` | `getCommunityMembersPreservesRoleFilterAndPagination` |
| `CommunityMemberService` | `joinCommunity` | `joinCommunityCreatesMemberWhenAnActiveOwnerExists`, `joinCommunityAssignsOwnerWhenNoActiveOwnerExists`, `joinCommunityReactivatesExistingMembershipAndClearsDeparture`, `joinCommunityRejectsActiveMemberWithoutCreatingAnotherMembership`, `joinCommunityRejectsBannedMemberBeforeCreatingARequest`, `joinCommunityCreatesPrivateRequestWithoutActivatingMembership`, `joinCommunityReusesPendingPrivateRequestWithoutDuplicateNotification`, `joinCommunityClosesAnOldRequestWhenCommunityIsNowPublic` |
| `CommunityMemberService` | `listJoinRequests` | `listJoinRequestsMapsPendingRequestsForAuthorizedStaff`, `listJoinRequestsRejectsPublicCommunity` |
| `CommunityMemberService` | `reviewJoinRequest` | `reviewJoinRequestApprovesAndActivatesApplicant`, `reviewJoinRequestRejectsWithoutCreatingMembership`, `reviewJoinRequestRejectsMissingRequest`, `reviewJoinRequestCannotReviewAnAlreadyClosedRequest`, `reviewJoinRequestDoesNotApproveInactiveApplicant` |
| `CommunityMemberService` | `getActiveRole` | `getActiveRoleReturnsNullWithoutActiveMembership`, `getActiveRoleReturnsThePersistedRole` |
| `CommunityMemberService` | `hasPendingJoinRequest` | `hasPendingJoinRequestIsFalseWhenNoPendingRequestExists`, `hasPendingJoinRequestIsTrueForPendingApplicant` |
| `CommunityMemberService` | `leaveCommunity` | `leaveCommunityMarksAnOrdinaryMemberLeft`, `leaveCommunityTransfersOwnershipToModeratorBeforeOrdinaryMember`, `leaveCommunityPreventsLastPrivateOwnerFromLeaving`, `leaveCommunityRejectsMissingMembership` |
| `CommunityMemberService` | `kickMember` | `kickMemberMarksActiveTargetKicked`, `kickMemberCannotRemoveOwner` |
| `CommunityMemberService` | `transferOwnership` | `transferOwnershipChangesOwnerAndKeepsPreviousOwnerAsModerator`, `transferOwnershipRejectsSelfTransferWithoutSaving`, `transferOwnershipRejectsInactiveTargetWithoutChangingOwner` |
| `CommunityRulesService` | `getDefaultRules` | `getDefaultRulesProvidesNonemptyNormalizedMarkdown`, `resolveUsesDefaultForMissingOrBlankRules` |
| `CommunityRulesService` | `resolve` | `resolveUsesDefaultForMissingOrBlankRules`, `resolveNormalizesTransportArtifactsAndPreservesMarkdownWhitespace`, `resolvePreservesAnEmbeddedByteOrderMark` |
| `CategoryService` | `findAll` | `findAllReturnsCategoryResponsesInRepositoryNameOrder` |
| `CategoryService` | `getCategoryById` | `getCategoryByIdReturnsExistingCategory`, `getCategoryByIdRejectsMissingCategory` |
| `CategoryService` | `create` | `createTrimsInputsAndReturnsThePersistedIdentity`, `createRejectsDuplicateNameWithoutSaving`, `createRejectsDuplicateSlugWithoutSaving`, `createTranslatesDatabaseConflictAfterTheUniquenessPrecheck` |
| `CategoryService` | `update` | `updateExcludesItsOwnIdentityFromDuplicateChecks`, `updateRejectsMissingCategoryWithoutSaving` |
| `CategoryService` | `delete` | `deleteRemovesAnUnusedCategoryAndFlushesConstraints`, `deleteRejectsCategoryReferencedByCommunity`, `deleteTranslatesConstraintFailureWhenReferenceAppearsAfterPrecheck` |
| `SessionTokenValidator` | `validate` | `validateAcceptsActiveUnexpiredSessionForTokenSubject` |
| `PasswordResetTokenService` | `generateToken` | `generateTokenReturnsUrlSafeSecretAndStoresOnlyItsHashWithExpiry` |
| `PasswordResetTokenService` | `getEmailByToken` | `getEmailByTokenResolvesTheStoredHashWithoutConsumingIt`, `getEmailByTokenRejectsMissingOrExpiredToken`, `getEmailByTokenRejectsBlankTokenBeforeRedisAccess` |
| `PasswordResetTokenService` | `consumeToken` | `consumeTokenDeletesTheHashedKey`, `consumeTokenRejectsReplayAfterSuccessfulDeletion`, `consumeTokenRejectsBlankTokenBeforeRedisAccess` |
| `NotificationService` | `getCurrentUserNotifications` | `getCurrentUserNotificationsFiltersLegacyChatAndSortsNewestFirst` |
| `NotificationService` | `getCurrentUserNotificationSummary` | `getCurrentUserNotificationSummaryExcludesLegacyChatEvenWithoutCallerExclusions` |
| `NotificationService` | `markNotificationAsRead` | `markingAnAlreadyReadNotificationIsIdempotentForItsRecipient`, `cannotMarkReadWhenNotificationDoesNotBelongToRecipient`, `markNotificationAsReadReturnsTrueForNewlyReadNotification` |
| `NotificationService` | `markAllNotificationsAsRead` | `markAllNotificationsAsReadTargetsOnlyCurrentRecipient` |
| `NotificationService` | `deleteCurrentUserReadNotifications` | `deleteCurrentUserReadNotificationsTargetsOnlyCurrentRecipient` |
| `CommunityNotificationPreferenceService` | `isNewPostNotificationEnabled` | `isNewPostNotificationEnabledDefaultsToTrueForAnActiveMember`, `isNewPostNotificationEnabledReturnsTheStoredPreference` |
| `CommunityNotificationPreferenceService` | `updateNewPostNotificationPreference` | `updateNewPostNotificationPreferenceWritesTheCurrentUserCommunityPair`, `updateNewPostNotificationPreferenceRejectsNonmemberBeforeWriting` |
| `PostMarkdown` | `imageKeys` | `imageKeysReturnsEmptyForMissingContent`, `imageKeysDeduplicatesManagedKeysInFirstAppearanceOrder`, `imageKeysIgnoresOrdinaryRemoteImageUrls`, `imageKeysAcceptsTwentyDistinctImages`, `imageKeysRejectsTwentyOneDistinctImages` |
| `PostMarkdown` | `replaceImageKeys` | `replaceImageKeysPreservesNullContent`, `replaceImageKeysChangesOnlyMappedTokensAndPreservesSurroundingMarkdown`, `replaceImageKeysTreatsReplacementMetacharactersLiterally` |
| `CommunityMemberMapper` | `toMemberDTO` | `toMemberDTOPreservesIdentityAndUsesUsernameWithoutProfile`, `toMemberDTOUsesProfileDisplayNameAndPublicAvatarUrl`, `toMemberDTOFallsBackToUsernameForBlankProfileName` |
