# Bộ Test Case — DISCUSS (sinh tự động từ mã test)

- **Tổng số ca tự động hóa đã thực thi:** **545 ca (100% PASS)**
  - Tầng **Backend Unit (JUnit 5):** `464` ca
  - Tầng **Frontend Unit & Integration (Vitest):** `81` ca

## 1. Tầng Backend Unit (464 ca)

| ID | US / BR | Loại ca | Mô tả kịch bản | Kết quả thực tế | File |
|---|---|---|---|---|---|
| TC-BE-UNIT-001 | Core | Positive | `identifiesModerationRemovalIncludingOlderRecords(PostStatus, PostStatus, Long, boolean)[1]` | PASS (942.0 ms) | `backend/src/test/unit/.../PostTest.java` |
| TC-BE-UNIT-002 | Core | Positive | `identifiesModerationRemovalIncludingOlderRecords(PostStatus, PostStatus, Long, boolean)[2]` | PASS (7.0 ms) | `backend/src/test/unit/.../PostTest.java` |
| TC-BE-UNIT-003 | Core | Positive | `identifiesModerationRemovalIncludingOlderRecords(PostStatus, PostStatus, Long, boolean)[3]` | PASS (12.0 ms) | `backend/src/test/unit/.../PostTest.java` |
| TC-BE-UNIT-004 | Core | Positive | `identifiesModerationRemovalIncludingOlderRecords(PostStatus, PostStatus, Long, boolean)[4]` | PASS (11.0 ms) | `backend/src/test/unit/.../PostTest.java` |
| TC-BE-UNIT-005 | Core | Positive | `identifiesModerationRemovalIncludingOlderRecords(PostStatus, PostStatus, Long, boolean)[5]` | PASS (21.0 ms) | `backend/src/test/unit/.../PostTest.java` |
| TC-BE-UNIT-006 | US-03 / BR-03 | Positive | `toMemberDTOPreservesIdentityAndUsesUsernameWithoutProfile` | PASS (196.0 ms) | `backend/src/test/unit/.../CommunityMemberMapperTest.java` |
| TC-BE-UNIT-007 | US-03 / BR-03 | Boundary | `toMemberDTOFallsBackToUsernameForBlankProfileName(String)[1]` | PASS (276.0 ms) | `backend/src/test/unit/.../CommunityMemberMapperTest.java` |
| TC-BE-UNIT-008 | US-03 / BR-03 | Boundary | `toMemberDTOFallsBackToUsernameForBlankProfileName(String)[2]` | PASS (10.0 ms) | `backend/src/test/unit/.../CommunityMemberMapperTest.java` |
| TC-BE-UNIT-009 | US-03 / BR-03 | Boundary | `toMemberDTOFallsBackToUsernameForBlankProfileName(String)[3]` | PASS (6.0 ms) | `backend/src/test/unit/.../CommunityMemberMapperTest.java` |
| TC-BE-UNIT-010 | US-03 / BR-03 | Boundary | `toMemberDTOFallsBackToUsernameForBlankProfileName(String)[4]` | PASS (5.0 ms) | `backend/src/test/unit/.../CommunityMemberMapperTest.java` |
| TC-BE-UNIT-011 | US-03 / BR-03 | Positive | `toMemberDTOUsesProfileDisplayNameAndPublicAvatarUrl` | PASS (71.0 ms) | `backend/src/test/unit/.../CommunityMemberMapperTest.java` |
| TC-BE-UNIT-012 | US-06 / BR-10 | Positive | `unlockCommunityAuditsSuccessfulStatusChange` | PASS (253.0 ms) | `backend/src/test/unit/.../AdminCommunityServiceTest.java` |
| TC-BE-UNIT-013 | US-06 / BR-10 | Positive | `searchCommunitiesPassesSearchAndFiltersToManagementQuery` | PASS (12.0 ms) | `backend/src/test/unit/.../AdminCommunityServiceTest.java` |
| TC-BE-UNIT-014 | US-06 / BR-10 | Positive | `lockCommunityAuditsSuccessfulStatusChange` | PASS (10.0 ms) | `backend/src/test/unit/.../AdminCommunityServiceTest.java` |
| TC-BE-UNIT-015 | US-06 / BR-10 | Boundary | `lockCommunityDoesNotDuplicateAuditWhenAlreadyLocked` | PASS (4.0 ms) | `backend/src/test/unit/.../AdminCommunityServiceTest.java` |
| TC-BE-UNIT-016 | US-06 / BR-10 | Positive | `getCommunitiesPreservesManagementFilters` | PASS (13.0 ms) | `backend/src/test/unit/.../AdminCommunityServiceTest.java` |
| TC-BE-UNIT-017 | US-06 / BR-10 | Positive | `getCommunityDetailUsesInternalLookupForInactiveCommunities` | PASS (13.0 ms) | `backend/src/test/unit/.../AdminCommunityServiceTest.java` |
| TC-BE-UNIT-018 | US-06 / BR-10 | Boundary | `unlockCommunityDoesNotDuplicateAuditWhenAlreadyActive` | PASS (18.0 ms) | `backend/src/test/unit/.../AdminCommunityServiceTest.java` |
| TC-BE-UNIT-019 | US-06 / BR-10 | Positive | `getPostsPassesStatusCommunityAndSearchToManagementQuery` | PASS (13.0 ms) | `backend/src/test/unit/.../AdminPostServiceTest.java` |
| TC-BE-UNIT-020 | US-06 / BR-10 | Positive | `deleteAuditsAfterSuccessfulDeletion` | PASS (52.0 ms) | `backend/src/test/unit/.../AdminPostServiceTest.java` |
| TC-BE-UNIT-021 | US-06 / BR-10 | Positive | `getDetailUsesManagementLookup` | PASS (241.0 ms) | `backend/src/test/unit/.../AdminPostServiceTest.java` |
| TC-BE-UNIT-022 | US-06 / BR-10 | Positive | `restoreReturnsRestoredResponseAndAuditsItsStatus` | PASS (33.0 ms) | `backend/src/test/unit/.../AdminPostServiceTest.java` |
| TC-BE-UNIT-023 | US-06 / BR-10 | Negative | `deleteDoesNotAuditWhenDeletionFails` | PASS (69.0 ms) | `backend/src/test/unit/.../AdminPostServiceTest.java` |
| TC-BE-UNIT-024 | US-06 / BR-10 | Positive | `reviewAppliesTargetSpecificActionAndAuditsDecision(ReportTargetType, ReportModerationAction)[1]` | PASS (178.0 ms) | `backend/src/test/unit/.../AdminReportServiceTest.java` |
| TC-BE-UNIT-025 | US-06 / BR-10 | Positive | `reviewAppliesTargetSpecificActionAndAuditsDecision(ReportTargetType, ReportModerationAction)[2]` | PASS (31.0 ms) | `backend/src/test/unit/.../AdminReportServiceTest.java` |
| TC-BE-UNIT-026 | US-06 / BR-10 | Positive | `reviewAppliesTargetSpecificActionAndAuditsDecision(ReportTargetType, ReportModerationAction)[3]` | PASS (25.0 ms) | `backend/src/test/unit/.../AdminReportServiceTest.java` |
| TC-BE-UNIT-027 | US-06 / BR-10 | Positive | `listRoutesTargetTypeToItsQueryService(ReportTargetType)[1]` | PASS (22.0 ms) | `backend/src/test/unit/.../AdminReportServiceTest.java` |
| TC-BE-UNIT-028 | US-06 / BR-10 | Positive | `listRoutesTargetTypeToItsQueryService(ReportTargetType)[2]` | PASS (12.0 ms) | `backend/src/test/unit/.../AdminReportServiceTest.java` |
| TC-BE-UNIT-029 | US-06 / BR-10 | Positive | `listRoutesTargetTypeToItsQueryService(ReportTargetType)[3]` | PASS (5.0 ms) | `backend/src/test/unit/.../AdminReportServiceTest.java` |
| TC-BE-UNIT-030 | US-06 / BR-10 | Positive | `listRoutesTargetTypeToItsQueryService(ReportTargetType)[4]` | PASS (11.0 ms) | `backend/src/test/unit/.../AdminReportServiceTest.java` |
| TC-BE-UNIT-031 | US-06 / BR-10 | Boundary | `reviewDefaultsToReviewedWithoutRemovingContent` | PASS (12.0 ms) | `backend/src/test/unit/.../AdminReportServiceTest.java` |
| TC-BE-UNIT-032 | US-06 / BR-10 | Positive | `getTargetReturnsModerationEvidence` | PASS (6.0 ms) | `backend/src/test/unit/.../AdminReportServiceTest.java` |
| TC-BE-UNIT-033 | US-06 / BR-10 | Positive | `getDetailReturnsReviewedTargetDetails` | PASS (9.0 ms) | `backend/src/test/unit/.../AdminReportServiceTest.java` |
| TC-BE-UNIT-034 | US-06 / BR-10 | Negative | `rejectsInvalidModerationActionsBeforeChangingAnything(ReportTargetType, ReportStatus, ReportModerationAction)[1]` | PASS (87.0 ms) | `backend/src/test/unit/.../AdminReportServiceTest.java` |
| TC-BE-UNIT-035 | US-06 / BR-10 | Negative | `rejectsInvalidModerationActionsBeforeChangingAnything(ReportTargetType, ReportStatus, ReportModerationAction)[2]` | PASS (7.0 ms) | `backend/src/test/unit/.../AdminReportServiceTest.java` |
| TC-BE-UNIT-036 | US-06 / BR-10 | Negative | `rejectsInvalidModerationActionsBeforeChangingAnything(ReportTargetType, ReportStatus, ReportModerationAction)[3]` | PASS (6.0 ms) | `backend/src/test/unit/.../AdminReportServiceTest.java` |
| TC-BE-UNIT-037 | US-06 / BR-10 | Positive | `updateThresholdsPersistsRanksAndRecordsAudit` | PASS (1961.0 ms) | `backend/src/test/unit/.../AdminReputationServiceTest.java` |
| TC-BE-UNIT-038 | US-06 / BR-10 | Positive | `statsKeepsUserCommunityPostAndCommentCountsInTheirCorrectFields` | PASS (221.0 ms) | `backend/src/test/unit/.../AdminServiceTest.java` |
| TC-BE-UNIT-039 | US-06 / BR-10 | Negative | `adminCannotLockOwnAccount` | PASS (22.0 ms) | `backend/src/test/unit/.../AdminUserServiceTest.java` |
| TC-BE-UNIT-040 | US-06 / BR-10 | Positive | `getUsersMapsSuspendedFilterAndAccountStatusToAdminContract` | PASS (132.0 ms) | `backend/src/test/unit/.../AdminUserServiceTest.java` |
| TC-BE-UNIT-041 | US-06 / BR-10 | Positive | `unlockingRecordsAuditOnlyForAStatusChange` | PASS (24.0 ms) | `backend/src/test/unit/.../AdminUserServiceTest.java` |
| TC-BE-UNIT-042 | US-06 / BR-10 | Positive | `searchUsersPassesSearchStatusRoleAndPagination` | PASS (15.0 ms) | `backend/src/test/unit/.../AdminUserServiceTest.java` |
| TC-BE-UNIT-043 | US-06 / BR-10 | Positive | `listMapsStoredAuditDetailsAndPagination` | PASS (14.0 ms) | `backend/src/test/unit/.../ActivityLogServiceTest.java` |
| TC-BE-UNIT-044 | US-06 / BR-10 | Positive | `recordCapturesCurrentActorActionTargetAndNote` | PASS (14.0 ms) | `backend/src/test/unit/.../ActivityLogServiceTest.java` |
| TC-BE-UNIT-045 | US-06 / BR-10 | Positive | `recordCommunityReportDecisionUsesStaffActorAndDecisionSpecificAction(ReportStatus)[1]` | PASS (7.0 ms) | `backend/src/test/unit/.../ActivityLogServiceTest.java` |
| TC-BE-UNIT-046 | US-06 / BR-10 | Positive | `recordCommunityReportDecisionUsesStaffActorAndDecisionSpecificAction(ReportStatus)[2]` | PASS (9.0 ms) | `backend/src/test/unit/.../ActivityLogServiceTest.java` |
| TC-BE-UNIT-047 | US-01 / BR-01 | Positive | `requestChangePasswordOtpUsesCurrentLocalAccount` | PASS (2858.0 ms) | `backend/src/test/unit/.../LocalAuthServiceTest.java` |
| TC-BE-UNIT-048 | US-01 / BR-01 | Positive | `requiresChangePasswordTokenBoundToCurrentUserAndPurpose` | PASS (130.0 ms) | `backend/src/test/unit/.../LocalAuthServiceTest.java` |
| TC-BE-UNIT-049 | US-01 / BR-01 | Negative | `registerRejectsTakenUsernameForNewAccount` | PASS (56.0 ms) | `backend/src/test/unit/.../LocalAuthServiceTest.java` |
| TC-BE-UNIT-050 | US-01 / BR-01 | Positive | `doesNotConsumeResetTokenWhenPasswordIsUnchanged` | PASS (37.0 ms) | `backend/src/test/unit/.../LocalAuthServiceTest.java` |
| TC-BE-UNIT-051 | US-01 / BR-01 | Positive | `issuesTokensForActiveAccount` | PASS (124.0 ms) | `backend/src/test/unit/.../LocalAuthServiceTest.java` |
| TC-BE-UNIT-052 | US-01 / BR-01 | Positive | `resetPasswordStoresEncodedPasswordRevokesSessionsAndConsumesToken` | PASS (26.0 ms) | `backend/src/test/unit/.../LocalAuthServiceTest.java` |
| TC-BE-UNIT-053 | US-01 / BR-01 | Positive | `resendOtpNormalizesEmailBeforeDelegating` | PASS (32.0 ms) | `backend/src/test/unit/.../LocalAuthServiceTest.java` |
| TC-BE-UNIT-054 | US-01 / BR-01 | Positive | `verifyEmailAndIssueTokensActivatesAccountAndCreatesProfileAndPrivacy` | PASS (42.0 ms) | `backend/src/test/unit/.../LocalAuthServiceTest.java` |
| TC-BE-UNIT-055 | US-01 / BR-01 | Negative | `rejectsPasswordResetForGoogleAccount` | PASS (27.0 ms) | `backend/src/test/unit/.../LocalAuthServiceTest.java` |
| TC-BE-UNIT-056 | US-01 / BR-01 | Positive | `verifyChangePasswordOtpBindsTokenToPurposeAndCurrentAccount` | PASS (27.0 ms) | `backend/src/test/unit/.../LocalAuthServiceTest.java` |
| TC-BE-UNIT-057 | US-01 / BR-01 | Negative | `registerRejectsActiveEmailWithoutSendingOtp` | PASS (28.0 ms) | `backend/src/test/unit/.../LocalAuthServiceTest.java` |
| TC-BE-UNIT-058 | US-01 / BR-01 | Positive | `verifyForgotPasswordIssuesTokenOnlyAfterOtpVerification` | PASS (19.0 ms) | `backend/src/test/unit/.../LocalAuthServiceTest.java` |
| TC-BE-UNIT-059 | US-01 / BR-01 | Negative | `verifyChangePasswordOtpRejectsIncorrectCodeWithoutIssuingToken` | PASS (17.0 ms) | `backend/src/test/unit/.../LocalAuthServiceTest.java` |
| TC-BE-UNIT-060 | US-01 / BR-01 | Positive | `forgotPasswordSendsRecoveryOtpForActiveLocalAccount` | PASS (14.0 ms) | `backend/src/test/unit/.../LocalAuthServiceTest.java` |
| TC-BE-UNIT-061 | US-01 / BR-01 | Positive | `registerCreatesPendingLocalAccountWithEncodedPasswordAndNormalizedEmail` | PASS (130.0 ms) | `backend/src/test/unit/.../LocalAuthServiceTest.java` |
| TC-BE-UNIT-062 | US-01 / BR-01 | Positive | `changePasswordConsumesBoundTokenAndRevokesExistingSessions` | PASS (36.0 ms) | `backend/src/test/unit/.../LocalAuthServiceTest.java` |
| TC-BE-UNIT-063 | US-01 / BR-01 | Boundary | `registerRefreshesPendingAccountAndUsesUsernameForBlankDisplayName` | PASS (62.0 ms) | `backend/src/test/unit/.../LocalAuthServiceTest.java` |
| TC-BE-UNIT-064 | US-01 / BR-01 | Negative | `verifyEmailAndIssueTokensStopsWhenOtpVerificationFails` | PASS (40.0 ms) | `backend/src/test/unit/.../LocalAuthServiceTest.java` |
| TC-BE-UNIT-065 | US-01 / BR-01 | Positive | `mapsBadCredentialsAndDoesNotIssueTokens` | PASS (56.0 ms) | `backend/src/test/unit/.../LocalAuthServiceTest.java` |
| TC-BE-UNIT-066 | US-01 / BR-01 | Negative | `rejectsInactiveAccounts(UserStatus, AuthErrorCode)[1]` | PASS (75.0 ms) | `backend/src/test/unit/.../LocalAuthServiceTest.java` |
| TC-BE-UNIT-067 | US-01 / BR-01 | Negative | `rejectsInactiveAccounts(UserStatus, AuthErrorCode)[2]` | PASS (37.0 ms) | `backend/src/test/unit/.../LocalAuthServiceTest.java` |
| TC-BE-UNIT-068 | US-01 / BR-01 | Negative | `rejectsInactiveAccounts(UserStatus, AuthErrorCode)[3]` | PASS (36.0 ms) | `backend/src/test/unit/.../LocalAuthServiceTest.java` |
| TC-BE-UNIT-069 | US-01 / BR-01 | Positive | `isInCooldownRequiresExistingPurposeSpecificCooldownKey(Boolean, boolean)[1]` | PASS (2235.0 ms) | `backend/src/test/unit/.../OtpServiceTest.java` |
| TC-BE-UNIT-070 | US-01 / BR-01 | Positive | `isInCooldownRequiresExistingPurposeSpecificCooldownKey(Boolean, boolean)[2]` | PASS (26.0 ms) | `backend/src/test/unit/.../OtpServiceTest.java` |
| TC-BE-UNIT-071 | US-01 / BR-01 | Positive | `isInCooldownRequiresExistingPurposeSpecificCooldownKey(Boolean, boolean)[3]` | PASS (11.0 ms) | `backend/src/test/unit/.../OtpServiceTest.java` |
| TC-BE-UNIT-072 | US-01 / BR-01 | Positive | `shouldGenerateSixDigitsWithExpiryAndResetAttempts` | PASS (39.0 ms) | `backend/src/test/unit/.../OtpServiceTest.java` |
| TC-BE-UNIT-073 | US-01 / BR-01 | Negative | `shouldRejectInvalidCodeWithoutConsumingStoredOtp(String)[1]` | PASS (20.0 ms) | `backend/src/test/unit/.../OtpServiceTest.java` |
| TC-BE-UNIT-074 | US-01 / BR-01 | Negative | `shouldRejectInvalidCodeWithoutConsumingStoredOtp(String)[2]` | PASS (9.0 ms) | `backend/src/test/unit/.../OtpServiceTest.java` |
| TC-BE-UNIT-075 | US-01 / BR-01 | Negative | `shouldRejectInvalidCodeWithoutConsumingStoredOtp(String)[3]` | PASS (13.0 ms) | `backend/src/test/unit/.../OtpServiceTest.java` |
| TC-BE-UNIT-076 | US-01 / BR-01 | Negative | `shouldRejectInvalidCodeWithoutConsumingStoredOtp(String)[4]` | PASS (17.0 ms) | `backend/src/test/unit/.../OtpServiceTest.java` |
| TC-BE-UNIT-077 | US-01 / BR-01 | Negative | `shouldRejectInvalidCodeWithoutConsumingStoredOtp(String)[5]` | PASS (8.0 ms) | `backend/src/test/unit/.../OtpServiceTest.java` |
| TC-BE-UNIT-078 | US-01 / BR-01 | Negative | `shouldRejectSixthAttemptEvenWhenCodeMatches` | PASS (6.0 ms) | `backend/src/test/unit/.../OtpServiceTest.java` |
| TC-BE-UNIT-079 | US-01 / BR-01 | Boundary | `shouldConsumeMatchingCodeAtFifthAttempt` | PASS (7.0 ms) | `backend/src/test/unit/.../OtpServiceTest.java` |
| TC-BE-UNIT-080 | US-01 / BR-01 | Positive | `getCooldownSecondsReturnsConfiguredResendDelay` | PASS (3.0 ms) | `backend/src/test/unit/.../OtpServiceTest.java` |
| TC-BE-UNIT-081 | US-01 / BR-01 | Negative | `getEmailByTokenRejectsMissingOrExpiredToken` | PASS (19.0 ms) | `backend/src/test/unit/.../PasswordResetTokenServiceTest.java` |
| TC-BE-UNIT-082 | US-01 / BR-01 | Positive | `getEmailByTokenResolvesTheStoredHashWithoutConsumingIt` | PASS (12.0 ms) | `backend/src/test/unit/.../PasswordResetTokenServiceTest.java` |
| TC-BE-UNIT-083 | US-01 / BR-01 | Positive | `generateTokenReturnsUrlSafeSecretAndStoresOnlyItsHashWithExpiry` | PASS (22.0 ms) | `backend/src/test/unit/.../PasswordResetTokenServiceTest.java` |
| TC-BE-UNIT-084 | US-01 / BR-01 | Negative | `getEmailByTokenRejectsBlankTokenBeforeRedisAccess(String)[1]` | PASS (4.0 ms) | `backend/src/test/unit/.../PasswordResetTokenServiceTest.java` |
| TC-BE-UNIT-085 | US-01 / BR-01 | Negative | `getEmailByTokenRejectsBlankTokenBeforeRedisAccess(String)[2]` | PASS (4.0 ms) | `backend/src/test/unit/.../PasswordResetTokenServiceTest.java` |
| TC-BE-UNIT-086 | US-01 / BR-01 | Negative | `getEmailByTokenRejectsBlankTokenBeforeRedisAccess(String)[3]` | PASS (3.0 ms) | `backend/src/test/unit/.../PasswordResetTokenServiceTest.java` |
| TC-BE-UNIT-087 | US-01 / BR-01 | Negative | `getEmailByTokenRejectsBlankTokenBeforeRedisAccess(String)[4]` | PASS (3.0 ms) | `backend/src/test/unit/.../PasswordResetTokenServiceTest.java` |
| TC-BE-UNIT-088 | US-01 / BR-01 | Negative | `consumeTokenRejectsBlankTokenBeforeRedisAccess(String)[1]` | PASS (4.0 ms) | `backend/src/test/unit/.../PasswordResetTokenServiceTest.java` |
| TC-BE-UNIT-089 | US-01 / BR-01 | Negative | `consumeTokenRejectsBlankTokenBeforeRedisAccess(String)[2]` | PASS (5.0 ms) | `backend/src/test/unit/.../PasswordResetTokenServiceTest.java` |
| TC-BE-UNIT-090 | US-01 / BR-01 | Negative | `consumeTokenRejectsBlankTokenBeforeRedisAccess(String)[3]` | PASS (9.0 ms) | `backend/src/test/unit/.../PasswordResetTokenServiceTest.java` |
| TC-BE-UNIT-091 | US-01 / BR-01 | Negative | `consumeTokenRejectsBlankTokenBeforeRedisAccess(String)[4]` | PASS (13.0 ms) | `backend/src/test/unit/.../PasswordResetTokenServiceTest.java` |
| TC-BE-UNIT-092 | US-01 / BR-01 | Positive | `consumeTokenDeletesTheHashedKey` | PASS (10.0 ms) | `backend/src/test/unit/.../PasswordResetTokenServiceTest.java` |
| TC-BE-UNIT-093 | US-01 / BR-01 | Negative | `consumeTokenRejectsReplayAfterSuccessfulDeletion` | PASS (17.0 ms) | `backend/src/test/unit/.../PasswordResetTokenServiceTest.java` |
| TC-BE-UNIT-094 | US-01 / BR-01 | Negative | `validateRejectsRevokedSession` | PASS (15.0 ms) | `backend/src/test/unit/.../SessionTokenValidatorTest.java` |
| TC-BE-UNIT-095 | US-01 / BR-01 | Negative | `validateRejectsExpiredSession` | PASS (5.0 ms) | `backend/src/test/unit/.../SessionTokenValidatorTest.java` |
| TC-BE-UNIT-096 | US-01 / BR-01 | Negative | `validateRejectsUnknownSession` | PASS (4.0 ms) | `backend/src/test/unit/.../SessionTokenValidatorTest.java` |
| TC-BE-UNIT-097 | US-01 / BR-01 | Negative | `validateRejectsNonStringSessionClaimWithoutDatabaseLookup` | PASS (1.0 ms) | `backend/src/test/unit/.../SessionTokenValidatorTest.java` |
| TC-BE-UNIT-098 | US-01 / BR-01 | Negative | `validateRejectsSessionOwnedByAnotherTokenSubject` | PASS (93.0 ms) | `backend/src/test/unit/.../SessionTokenValidatorTest.java` |
| TC-BE-UNIT-099 | US-01 / BR-01 | Negative | `validateRejectsMissingSessionClaimWithoutDatabaseLookup` | PASS (8.0 ms) | `backend/src/test/unit/.../SessionTokenValidatorTest.java` |
| TC-BE-UNIT-100 | US-01 / BR-01 | Positive | `validateAcceptsActiveUnexpiredSessionForTokenSubject` | PASS (4.0 ms) | `backend/src/test/unit/.../SessionTokenValidatorTest.java` |
| TC-BE-UNIT-101 | US-01 / BR-01 | Negative | `validateRejectsInactiveSessionOwner(UserStatus)[1]` | PASS (6.0 ms) | `backend/src/test/unit/.../SessionTokenValidatorTest.java` |
| TC-BE-UNIT-102 | US-01 / BR-01 | Negative | `validateRejectsInactiveSessionOwner(UserStatus)[2]` | PASS (5.0 ms) | `backend/src/test/unit/.../SessionTokenValidatorTest.java` |
| TC-BE-UNIT-103 | US-01 / BR-01 | Negative | `validateRejectsInactiveSessionOwner(UserStatus)[3]` | PASS (2.0 ms) | `backend/src/test/unit/.../SessionTokenValidatorTest.java` |
| TC-BE-UNIT-104 | US-01 / BR-01 | Positive | `handleUserHasStatusPendingActivatesGoogleAccountAndRemovesLocalPassword` | PASS (9.0 ms) | `backend/src/test/unit/.../SocialAuthServiceTest.java` |
| TC-BE-UNIT-105 | US-01 / BR-01 | Positive | `loginWithProviderCreatesActiveGoogleAccountWithNormalizedEmail` | PASS (22.0 ms) | `backend/src/test/unit/.../SocialAuthServiceTest.java` |
| TC-BE-UNIT-106 | US-01 / BR-01 | Negative | `loginWithProviderRejectsUnverifiedProviderEmail` | PASS (8.0 ms) | `backend/src/test/unit/.../SocialAuthServiceTest.java` |
| TC-BE-UNIT-107 | US-01 / BR-01 | Positive | `loginWithProviderReusesExistingActiveAccount` | PASS (4.0 ms) | `backend/src/test/unit/.../SocialAuthServiceTest.java` |
| TC-BE-UNIT-108 | US-01 / BR-01 | Negative | `rejectsMissingRefreshTokenBeforeLookingUpSession(String)[1]` | PASS (3301.0 ms) | `backend/src/test/unit/.../TokenServiceTest.java` |
| TC-BE-UNIT-109 | US-01 / BR-01 | Negative | `rejectsMissingRefreshTokenBeforeLookingUpSession(String)[2]` | PASS (4.0 ms) | `backend/src/test/unit/.../TokenServiceTest.java` |
| TC-BE-UNIT-110 | US-01 / BR-01 | Negative | `rejectsMissingRefreshTokenBeforeLookingUpSession(String)[3]` | PASS (5.0 ms) | `backend/src/test/unit/.../TokenServiceTest.java` |
| TC-BE-UNIT-111 | US-01 / BR-01 | Positive | `issueTokensCreatesDeviceSessionAndStoresHashedRefreshToken` | PASS (124.0 ms) | `backend/src/test/unit/.../TokenServiceTest.java` |
| TC-BE-UNIT-112 | US-01 / BR-01 | Positive | `listSessionsMarksCurrentDeviceAndRestrictsToCurrentUser` | PASS (105.0 ms) | `backend/src/test/unit/.../TokenServiceTest.java` |
| TC-BE-UNIT-113 | US-01 / BR-01 | Positive | `revokeSessionRevokesOwnedDeviceAndReportsWhetherItIsCurrent` | PASS (7.0 ms) | `backend/src/test/unit/.../TokenServiceTest.java` |
| TC-BE-UNIT-114 | US-01 / BR-01 | Positive | `refreshTokenReuseRevokesTheEntireCompromisedSession` | PASS (8.0 ms) | `backend/src/test/unit/.../TokenServiceTest.java` |
| TC-BE-UNIT-115 | US-01 / BR-01 | Positive | `refreshTokenRotatesOldTokenWithinItsExistingSession` | PASS (8.0 ms) | `backend/src/test/unit/.../TokenServiceTest.java` |
| TC-BE-UNIT-116 | US-01 / BR-01 | Positive | `revokeRefreshTokenRevokesCookieSessionAndAllItsTokens` | PASS (7.0 ms) | `backend/src/test/unit/.../TokenServiceTest.java` |
| TC-BE-UNIT-117 | US-01 / BR-01 | Positive | `revokeAllUserTokensRevokesAllActiveDeviceAndRefreshTokens` | PASS (3.0 ms) | `backend/src/test/unit/.../TokenServiceTest.java` |
| TC-BE-UNIT-118 | US-01 / BR-01 | Negative | `revokeSessionCannotRevokeAnotherUsersDevice` | PASS (5.0 ms) | `backend/src/test/unit/.../TokenServiceTest.java` |
| TC-BE-UNIT-119 | US-01 / BR-01 | Negative | `rejectsRevokedSessionBeforeLookingUpRefreshToken` | PASS (6.0 ms) | `backend/src/test/unit/.../TokenServiceTest.java` |
| TC-BE-UNIT-120 | US-01 / BR-01 | Negative | `rejectsExpiredStoredTokenWithoutRotatingIt` | PASS (9.0 ms) | `backend/src/test/unit/.../TokenServiceTest.java` |
| TC-BE-UNIT-121 | US-05 / BR-07 | Positive | `markConversationAsReadAdvancesReadCursorAndPublishesReceipt` | PASS (28.0 ms) | `backend/src/test/unit/.../ChatConversationServiceTest.java` |
| TC-BE-UNIT-122 | US-05 / BR-07 | Positive | `getConversationChecksMembershipAndReturnsPeerInformation` | PASS (63.0 ms) | `backend/src/test/unit/.../ChatConversationServiceTest.java` |
| TC-BE-UNIT-123 | US-05 / BR-07 | Positive | `buildConversationResponseHidesRecalledPreviewText` | PASS (21.0 ms) | `backend/src/test/unit/.../ChatConversationServiceTest.java` |
| TC-BE-UNIT-124 | US-05 / BR-07 | Boundary | `markConversationAsReadDoesNotMoveCursorBackwardsOrPublishDuplicateReceipt` | PASS (2.0 ms) | `backend/src/test/unit/.../ChatConversationServiceTest.java` |
| TC-BE-UNIT-125 | US-05 / BR-07 | Positive | `updateConversationPreferencesUpdatesOnlyProvidedFieldsForCurrentMember` | PASS (11.0 ms) | `backend/src/test/unit/.../ChatConversationServiceTest.java` |
| TC-BE-UNIT-126 | US-05 / BR-07 | Positive | `listConversationsReturnsOnlyCurrentUsersMemberships` | PASS (8.0 ms) | `backend/src/test/unit/.../ChatConversationServiceTest.java` |
| TC-BE-UNIT-127 | US-05 / BR-07 | Negative | `sendMessageRejectsMoreThanFourAttachmentsBeforeStoring` | PASS (13.0 ms) | `backend/src/test/unit/.../ChatMessageServiceTest.java` |
| TC-BE-UNIT-128 | US-05 / BR-07 | Positive | `sendMessageRequiresReplyTargetToBeVisibleBeforeInserting` | PASS (10.0 ms) | `backend/src/test/unit/.../ChatMessageServiceTest.java` |
| TC-BE-UNIT-129 | US-05 / BR-07 | Negative | `editMessageRejectsAnotherSendersMessage` | PASS (6.0 ms) | `backend/src/test/unit/.../ChatMessageServiceTest.java` |
| TC-BE-UNIT-130 | US-05 / BR-07 | Positive | `editMessageChangesOwnedVisibleTextAndPublishesEvent` | PASS (4.0 ms) | `backend/src/test/unit/.../ChatMessageServiceTest.java` |
| TC-BE-UNIT-131 | US-05 / BR-07 | Boundary | `getMessageHistoryChecksMembershipAndAvoidsAttachmentQueriesForEmptyHistory` | PASS (5.0 ms) | `backend/src/test/unit/.../ChatMessageServiceTest.java` |
| TC-BE-UNIT-132 | US-05 / BR-07 | Negative | `editMessageRejectsRecalledMessage` | PASS (6.0 ms) | `backend/src/test/unit/.../ChatMessageServiceTest.java` |
| TC-BE-UNIT-133 | US-05 / BR-07 | Negative | `sendMessageRejectsEmptyTextWithoutFiles` | PASS (6.0 ms) | `backend/src/test/unit/.../ChatMessageServiceTest.java` |
| TC-BE-UNIT-134 | US-05 / BR-07 | Positive | `sendMessagePersistsNewMessageAndPublishesChange` | PASS (9.0 ms) | `backend/src/test/unit/.../ChatMessageServiceTest.java` |
| TC-BE-UNIT-135 | US-05 / BR-07 | Boundary | `hideMessageForCurrentUserIsIdempotentAndDoesNotHideForPeer` | PASS (11.0 ms) | `backend/src/test/unit/.../ChatMessageServiceTest.java` |
| TC-BE-UNIT-136 | US-05 / BR-07 | Positive | `recallMessageRecordsRecallOnlyOnce` | PASS (4.0 ms) | `backend/src/test/unit/.../ChatMessageServiceTest.java` |
| TC-BE-UNIT-137 | US-05 / BR-07 | Positive | `sendMessageReusesClientIdWithoutInsertingOrPublishingAgain` | PASS (2.0 ms) | `backend/src/test/unit/.../ChatMessageServiceTest.java` |
| TC-BE-UNIT-138 | US-05 / BR-07 | Negative | `setUserBlockedDoesNotDuplicateExistingBlock` | PASS (25.0 ms) | `backend/src/test/unit/.../ChatPrivacyServiceTest.java` |
| TC-BE-UNIT-139 | US-05 / BR-07 | Positive | `updateIncomingChatPreferenceCreatesCurrentUsersSettings(boolean)[1]` | PASS (16.0 ms) | `backend/src/test/unit/.../ChatPrivacyServiceTest.java` |
| TC-BE-UNIT-140 | US-05 / BR-07 | Positive | `updateIncomingChatPreferenceCreatesCurrentUsersSettings(boolean)[2]` | PASS (3.0 ms) | `backend/src/test/unit/.../ChatPrivacyServiceTest.java` |
| TC-BE-UNIT-141 | US-05 / BR-07 | Positive | `allowsNewConversationsDefaultsToTrueWithoutSettings` | PASS (2.0 ms) | `backend/src/test/unit/.../ChatPrivacyServiceTest.java` |
| TC-BE-UNIT-142 | US-05 / BR-07 | Negative | `setUserBlockedCreatesBlockForCurrentUserAndPeer` | PASS (3.0 ms) | `backend/src/test/unit/.../ChatPrivacyServiceTest.java` |
| TC-BE-UNIT-143 | US-05 / BR-07 | Negative | `setUserBlockedRejectsSelfWithoutDatabaseMutation` | PASS (8.0 ms) | `backend/src/test/unit/.../ChatPrivacyServiceTest.java` |
| TC-BE-UNIT-144 | US-05 / BR-07 | Negative | `setUserBlockedFalseDeletesOnlyCurrentUsersBlock` | PASS (5.0 ms) | `backend/src/test/unit/.../ChatPrivacyServiceTest.java` |
| TC-BE-UNIT-145 | US-05 / BR-07 | Positive | `allowsNewConversationsReturnsExplicitPreference(boolean)[1]` | PASS (3.0 ms) | `backend/src/test/unit/.../ChatPrivacyServiceTest.java` |
| TC-BE-UNIT-146 | US-05 / BR-07 | Positive | `allowsNewConversationsReturnsExplicitPreference(boolean)[2]` | PASS (4.0 ms) | `backend/src/test/unit/.../ChatPrivacyServiceTest.java` |
| TC-BE-UNIT-147 | US-05 / BR-07 | Negative | `updateMessageReactionRejectsUnsupportedCodeWithoutSaving` | PASS (22.0 ms) | `backend/src/test/unit/.../ChatReactionServiceTest.java` |
| TC-BE-UNIT-148 | US-05 / BR-07 | Positive | `updateMessageReactionNullDeletesOnlyTheActorsReaction` | PASS (11.0 ms) | `backend/src/test/unit/.../ChatReactionServiceTest.java` |
| TC-BE-UNIT-149 | US-05 / BR-07 | Positive | `updateMessageReactionStoresSupportedReactionForCurrentUser(String)[1]` | PASS (6.0 ms) | `backend/src/test/unit/.../ChatReactionServiceTest.java` |
| TC-BE-UNIT-150 | US-05 / BR-07 | Positive | `updateMessageReactionStoresSupportedReactionForCurrentUser(String)[2]` | PASS (7.0 ms) | `backend/src/test/unit/.../ChatReactionServiceTest.java` |
| TC-BE-UNIT-151 | US-05 / BR-07 | Positive | `updateMessageReactionStoresSupportedReactionForCurrentUser(String)[3]` | PASS (9.0 ms) | `backend/src/test/unit/.../ChatReactionServiceTest.java` |
| TC-BE-UNIT-152 | US-05 / BR-07 | Positive | `updateMessageReactionStoresSupportedReactionForCurrentUser(String)[4]` | PASS (5.0 ms) | `backend/src/test/unit/.../ChatReactionServiceTest.java` |
| TC-BE-UNIT-153 | US-05 / BR-07 | Positive | `updateMessageReactionStoresSupportedReactionForCurrentUser(String)[5]` | PASS (3.0 ms) | `backend/src/test/unit/.../ChatReactionServiceTest.java` |
| TC-BE-UNIT-154 | US-05 / BR-07 | Positive | `updateMessageReactionStoresSupportedReactionForCurrentUser(String)[6]` | PASS (8.0 ms) | `backend/src/test/unit/.../ChatReactionServiceTest.java` |
| TC-BE-UNIT-155 | US-05 / BR-07 | Positive | `openConversationAndSendMessageReusesExistingDirectConversation` | PASS (37.0 ms) | `backend/src/test/unit/.../ChatRequestServiceTest.java` |
| TC-BE-UNIT-156 | US-05 / BR-07 | Positive | `openConversationAndSendMessageCreatesAcceptedConversationWithBothParticipants` | PASS (40.0 ms) | `backend/src/test/unit/.../ChatRequestServiceTest.java` |
| TC-BE-UNIT-157 | US-05 / BR-07 | Positive | `openConversationAndSendMessageHonorsPeerPrivacyBeforeCreatingConversation` | PASS (14.0 ms) | `backend/src/test/unit/.../ChatRequestServiceTest.java` |
| TC-BE-UNIT-158 | US-05 / BR-07 | Positive | `decidePendingChatRequestLetsRecipientAcceptAndPublishesChange` | PASS (27.0 ms) | `backend/src/test/unit/.../ChatRequestServiceTest.java` |
| TC-BE-UNIT-159 | US-05 / BR-07 | Negative | `openConversationAndSendMessageRejectsSelfMessaging` | PASS (13.0 ms) | `backend/src/test/unit/.../ChatRequestServiceTest.java` |
| TC-BE-UNIT-160 | US-05 / BR-07 | Negative | `onlyTheRecipientCanAcceptOrRejectAndOnlyTheSenderCanWithdraw` | PASS (63.0 ms) | `backend/src/test/unit/.../ChatServiceTest.java` |
| TC-BE-UNIT-161 | US-05 / BR-07 | Positive | `directKeyDoesNotDependOnInitiator` | PASS (17.0 ms) | `backend/src/test/unit/.../ChatServiceTest.java` |
| TC-BE-UNIT-162 | US-04 / BR-06 | Negative | `listDoesNotLoadCommentsWhenPostReadIsDenied` | PASS (15.0 ms) | `backend/src/test/unit/.../CommentQueryServiceTest.java` |
| TC-BE-UNIT-163 | US-04 / BR-06 | Positive | `listReturnsCommentsInRepositoryOrderAfterReadCheck` | PASS (12.0 ms) | `backend/src/test/unit/.../CommentQueryServiceTest.java` |
| TC-BE-UNIT-164 | US-04 / BR-06 | Negative | `createRejectsMissingPost` | PASS (1075.0 ms) | `backend/src/test/unit/.../CommentServiceTest.java` |
| TC-BE-UNIT-165 | US-04 / BR-06 | Positive | `countAllReturnsRepositoryCount` | PASS (14.0 ms) | `backend/src/test/unit/.../CommentServiceTest.java` |
| TC-BE-UNIT-166 | US-04 / BR-06 | Boundary | `authorDeleteMarksCommentDeletedAndHidesItsContent` | PASS (11.0 ms) | `backend/src/test/unit/.../CommentServiceTest.java` |
| TC-BE-UNIT-167 | US-04 / BR-06 | Positive | `voteCreatesCurrentUsersVote(VoteType)[1]` | PASS (18.0 ms) | `backend/src/test/unit/.../CommentServiceTest.java` |
| TC-BE-UNIT-168 | US-04 / BR-06 | Positive | `voteCreatesCurrentUsersVote(VoteType)[2]` | PASS (12.0 ms) | `backend/src/test/unit/.../CommentServiceTest.java` |
| TC-BE-UNIT-169 | US-04 / BR-06 | Positive | `voteChangesExistingVoteWithoutCreatingAnother` | PASS (14.0 ms) | `backend/src/test/unit/.../CommentServiceTest.java` |
| TC-BE-UNIT-170 | US-04 / BR-06 | Boundary | `createAcceptsTenThousandCharacterBoundary` | PASS (13.0 ms) | `backend/src/test/unit/.../CommentServiceTest.java` |
| TC-BE-UNIT-171 | US-04 / BR-06 | Boundary | `deleteForAdminReturnsFalseForAlreadyDeletedComment` | PASS (4.0 ms) | `backend/src/test/unit/.../CommentServiceTest.java` |
| TC-BE-UNIT-172 | US-04 / BR-06 | Boundary | `deleteByNonAuthorRequiresModerationAndPreservesContentOnDenial` | PASS (12.0 ms) | `backend/src/test/unit/.../CommentServiceTest.java` |
| TC-BE-UNIT-173 | US-04 / BR-06 | Negative | `createRejectsContentOverTenThousandCharacters` | PASS (8.0 ms) | `backend/src/test/unit/.../CommentServiceTest.java` |
| TC-BE-UNIT-174 | US-04 / BR-06 | Boundary | `updateChangesAuthorsContentAfterPermissionCheck` | PASS (10.0 ms) | `backend/src/test/unit/.../CommentServiceTest.java` |
| TC-BE-UNIT-175 | US-04 / BR-06 | Positive | `deleteForAdminHidesVisibleComment` | PASS (9.0 ms) | `backend/src/test/unit/.../CommentServiceTest.java` |
| TC-BE-UNIT-176 | US-04 / BR-06 | Positive | `createReplyKeepsParentFromTheSamePost` | PASS (12.0 ms) | `backend/src/test/unit/.../CommentServiceTest.java` |
| TC-BE-UNIT-177 | US-04 / BR-06 | Negative | `rejectsEditingAnotherUsersComment` | PASS (14.0 ms) | `backend/src/test/unit/.../CommentServiceTest.java` |
| TC-BE-UNIT-178 | US-04 / BR-06 | Negative | `createRejectsParentFromAnotherPostWithoutWriting` | PASS (9.0 ms) | `backend/src/test/unit/.../CommentServiceTest.java` |
| TC-BE-UNIT-179 | US-04 / BR-06 | Positive | `createPersistsTrimmedVisibleCommentAndEnqueuesNotification` | PASS (12.0 ms) | `backend/src/test/unit/.../CommentServiceTest.java` |
| TC-BE-UNIT-180 | US-04 / BR-06 | Positive | `voteWithNullRemovesCurrentUsersVote` | PASS (11.0 ms) | `backend/src/test/unit/.../CommentServiceTest.java` |
| TC-BE-UNIT-181 | US-04 / BR-06 | Negative | `createRejectsBlankCommentWithoutAttachments` | PASS (6.0 ms) | `backend/src/test/unit/.../CommentServiceTest.java` |
| TC-BE-UNIT-182 | US-03 / BR-03 | Positive | `createTrimsInputsAndReturnsThePersistedIdentity` | PASS (13.0 ms) | `backend/src/test/unit/.../CategoryServiceTest.java` |
| TC-BE-UNIT-183 | US-03 / BR-03 | Negative | `deleteTranslatesConstraintFailureWhenReferenceAppearsAfterPrecheck` | PASS (7.0 ms) | `backend/src/test/unit/.../CategoryServiceTest.java` |
| TC-BE-UNIT-184 | US-03 / BR-03 | Positive | `createTranslatesDatabaseConflictAfterTheUniquenessPrecheck` | PASS (6.0 ms) | `backend/src/test/unit/.../CategoryServiceTest.java` |
| TC-BE-UNIT-185 | US-03 / BR-03 | Positive | `getCategoryByIdReturnsExistingCategory` | PASS (1.0 ms) | `backend/src/test/unit/.../CategoryServiceTest.java` |
| TC-BE-UNIT-186 | US-03 / BR-03 | Boundary | `updateExcludesItsOwnIdentityFromDuplicateChecks` | PASS (8.0 ms) | `backend/src/test/unit/.../CategoryServiceTest.java` |
| TC-BE-UNIT-187 | US-03 / BR-03 | Positive | `findAllReturnsCategoryResponsesInRepositoryNameOrder` | PASS (17.0 ms) | `backend/src/test/unit/.../CategoryServiceTest.java` |
| TC-BE-UNIT-188 | US-03 / BR-03 | Negative | `createRejectsDuplicateSlugWithoutSaving` | PASS (5.0 ms) | `backend/src/test/unit/.../CategoryServiceTest.java` |
| TC-BE-UNIT-189 | US-03 / BR-03 | Negative | `updateRejectsMissingCategoryWithoutSaving` | PASS (2.0 ms) | `backend/src/test/unit/.../CategoryServiceTest.java` |
| TC-BE-UNIT-190 | US-03 / BR-03 | Negative | `createRejectsDuplicateNameWithoutSaving` | PASS (8.0 ms) | `backend/src/test/unit/.../CategoryServiceTest.java` |
| TC-BE-UNIT-191 | US-03 / BR-03 | Negative | `deleteRejectsCategoryReferencedByCommunity` | PASS (10.0 ms) | `backend/src/test/unit/.../CategoryServiceTest.java` |
| TC-BE-UNIT-192 | US-03 / BR-03 | Positive | `deleteRemovesAnUnusedCategoryAndFlushesConstraints` | PASS (7.0 ms) | `backend/src/test/unit/.../CategoryServiceTest.java` |
| TC-BE-UNIT-193 | US-03 / BR-03 | Negative | `getCategoryByIdRejectsMissingCategory` | PASS (7.0 ms) | `backend/src/test/unit/.../CategoryServiceTest.java` |
| TC-BE-UNIT-194 | US-03 / BR-03 | Positive | `requireCommentPermissionAllowsActivePrivateMember` | PASS (3.0 ms) | `backend/src/test/unit/.../CommunityAuthorizationServiceTest.java` |
| TC-BE-UNIT-195 | US-03 / BR-03 | Negative | `requireCommentPermissionRejectsInactivePrivateMember(MembershipStatus)[1]` | PASS (11.0 ms) | `backend/src/test/unit/.../CommunityAuthorizationServiceTest.java` |
| TC-BE-UNIT-196 | US-03 / BR-03 | Negative | `requireCommentPermissionRejectsInactivePrivateMember(MembershipStatus)[2]` | PASS (1.0 ms) | `backend/src/test/unit/.../CommunityAuthorizationServiceTest.java` |
| TC-BE-UNIT-197 | US-03 / BR-03 | Positive | `permitsActiveStaffToModerate(CommunityRole)[1]` | PASS (3.0 ms) | `backend/src/test/unit/.../CommunityAuthorizationServiceTest.java` |
| TC-BE-UNIT-198 | US-03 / BR-03 | Positive | `permitsActiveStaffToModerate(CommunityRole)[2]` | PASS (3.0 ms) | `backend/src/test/unit/.../CommunityAuthorizationServiceTest.java` |
| TC-BE-UNIT-199 | US-03 / BR-03 | Negative | `rejectsBannedMemberEvenInPublicCommunity` | PASS (7.0 ms) | `backend/src/test/unit/.../CommunityAuthorizationServiceTest.java` |
| TC-BE-UNIT-200 | US-03 / BR-03 | Negative | `requireModeratorOrOwnerRejectsOrdinaryMember` | PASS (3.0 ms) | `backend/src/test/unit/.../CommunityAuthorizationServiceTest.java` |
| TC-BE-UNIT-201 | US-03 / BR-03 | Positive | `allowsPublicCommentFromNonmemberButDeniesPrivateComment` | PASS (3.0 ms) | `backend/src/test/unit/.../CommunityAuthorizationServiceTest.java` |
| TC-BE-UNIT-202 | US-03 / BR-03 | Negative | `requireOwnerRejectsOtherRoles(CommunityRole)[1]` | PASS (8.0 ms) | `backend/src/test/unit/.../CommunityAuthorizationServiceTest.java` |
| TC-BE-UNIT-203 | US-03 / BR-03 | Negative | `requireOwnerRejectsOtherRoles(CommunityRole)[2]` | PASS (4.0 ms) | `backend/src/test/unit/.../CommunityAuthorizationServiceTest.java` |
| TC-BE-UNIT-204 | US-03 / BR-03 | Positive | `requireOwnerAllowsOwner` | PASS (4.0 ms) | `backend/src/test/unit/.../CommunityAuthorizationServiceTest.java` |
| TC-BE-UNIT-205 | US-03 / BR-03 | Negative | `requireMembershipRejectsMissingActiveMembership` | PASS (5.0 ms) | `backend/src/test/unit/.../CommunityAuthorizationServiceTest.java` |
| TC-BE-UNIT-206 | US-03 / BR-03 | Negative | `requireCommentPermissionRejectsAnonymousUserBeforeLookingUpMembership` | PASS (4.0 ms) | `backend/src/test/unit/.../CommunityAuthorizationServiceTest.java` |
| TC-BE-UNIT-207 | US-03 / BR-03 | Positive | `requireMembershipReturnsTheActiveMembership` | PASS (2.0 ms) | `backend/src/test/unit/.../CommunityAuthorizationServiceTest.java` |
| TC-BE-UNIT-208 | US-03 / BR-03 | Negative | `requireCommentPermissionRejectsInactiveCommunity(CommunityStatus)[1]` | PASS (1.0 ms) | `backend/src/test/unit/.../CommunityAuthorizationServiceTest.java` |
| TC-BE-UNIT-209 | US-03 / BR-03 | Positive | `updateInfoPreservesOmittedFields` | PASS (7.0 ms) | `backend/src/test/unit/.../CommunityInfoServiceTest.java` |
| TC-BE-UNIT-210 | US-03 / BR-03 | Negative | `getCommunityInfoByCommunityRejectsMissingInformation` | PASS (3.0 ms) | `backend/src/test/unit/.../CommunityInfoServiceTest.java` |
| TC-BE-UNIT-211 | US-03 / BR-03 | Positive | `buildImageUrlUsesPublicStorageUrlForExistingKey` | PASS (2.0 ms) | `backend/src/test/unit/.../CommunityInfoServiceTest.java` |
| TC-BE-UNIT-212 | US-03 / BR-03 | Boundary | `resolveRulesUsesDefaultForBlankInput` | PASS (3.0 ms) | `backend/src/test/unit/.../CommunityInfoServiceTest.java` |
| TC-BE-UNIT-213 | US-03 / BR-03 | Positive | `updateInfoChangesProvidedDescriptionRulesCategoryAndVisibility` | PASS (8.0 ms) | `backend/src/test/unit/.../CommunityInfoServiceTest.java` |
| TC-BE-UNIT-214 | US-03 / BR-03 | Negative | `buildImageUrlReturnsNullForMissingKeyWithoutCallingStorage` | PASS (1.0 ms) | `backend/src/test/unit/.../CommunityInfoServiceTest.java` |
| TC-BE-UNIT-215 | US-03 / BR-03 | Positive | `createCommunityInfoStoresCategoryTrimmedDescriptionAndDefaultRules` | PASS (11.0 ms) | `backend/src/test/unit/.../CommunityInfoServiceTest.java` |
| TC-BE-UNIT-216 | US-03 / BR-03 | Positive | `leaveCommunityTransfersOwnershipToModeratorBeforeOrdinaryMember` | PASS (19.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-217 | US-03 / BR-03 | Negative | `reviewJoinRequestCannotReviewAnAlreadyClosedRequest` | PASS (15.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-218 | US-03 / BR-03 | Positive | `joinCommunityCreatesMemberWhenAnActiveOwnerExists` | PASS (27.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-219 | US-03 / BR-03 | Boundary | `joinCommunityReusesPendingPrivateRequestWithoutDuplicateNotification` | PASS (9.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-220 | US-03 / BR-03 | Positive | `joinCommunityAssignsOwnerWhenNoActiveOwnerExists` | PASS (7.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-221 | US-03 / BR-03 | Positive | `joinCommunityReactivatesExistingMembershipAndClearsDeparture(MembershipStatus)[1]` | PASS (3.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-222 | US-03 / BR-03 | Positive | `joinCommunityReactivatesExistingMembershipAndClearsDeparture(MembershipStatus)[2]` | PASS (11.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-223 | US-03 / BR-03 | Negative | `kickMemberCannotRemoveOwner` | PASS (20.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-224 | US-03 / BR-03 | Positive | `leaveCommunityPreventsLastPrivateOwnerFromLeaving` | PASS (18.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-225 | US-03 / BR-03 | Negative | `transferOwnershipRejectsSelfTransferWithoutSaving` | PASS (8.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-226 | US-03 / BR-03 | Negative | `removeModeratorRejectsOrdinaryMember` | PASS (22.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-227 | US-03 / BR-03 | Positive | `removeModeratorDemotesToMemberWithoutChangingActiveStatus` | PASS (12.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-228 | US-03 / BR-03 | Positive | `reviewJoinRequestApprovesAndActivatesApplicant` | PASS (19.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-229 | US-03 / BR-03 | Positive | `countActiveMembersReturnsOnlyTheActiveCount` | PASS (8.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-230 | US-03 / BR-03 | Positive | `transferOwnershipChangesOwnerAndKeepsPreviousOwnerAsModerator` | PASS (18.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-231 | US-03 / BR-03 | Positive | `appointModeratorPromotesAnActiveMember` | PASS (13.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-232 | US-03 / BR-03 | Positive | `getActiveRoleReturnsThePersistedRole` | PASS (6.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-233 | US-03 / BR-03 | Negative | `transferOwnershipRejectsInactiveTargetWithoutChangingOwner(MembershipStatus)[1]` | PASS (13.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-234 | US-03 / BR-03 | Negative | `transferOwnershipRejectsInactiveTargetWithoutChangingOwner(MembershipStatus)[2]` | PASS (19.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-235 | US-03 / BR-03 | Negative | `transferOwnershipRejectsInactiveTargetWithoutChangingOwner(MembershipStatus)[3]` | PASS (6.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-236 | US-03 / BR-03 | Positive | `hasPendingJoinRequestIsTrueForPendingApplicant` | PASS (4.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-237 | US-03 / BR-03 | Positive | `getCommunityMembersPreservesRoleFilterAndPagination` | PASS (11.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-238 | US-03 / BR-03 | Positive | `getActiveRoleReturnsNullWithoutActiveMembership` | PASS (1.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-239 | US-03 / BR-03 | Negative | `reviewJoinRequestRejectsMissingRequest` | PASS (3.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-240 | US-03 / BR-03 | Negative | `appointModeratorRejectsNonOwnerBeforeResolvingTarget` | PASS (6.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-241 | US-03 / BR-03 | Positive | `reviewJoinRequestDoesNotApproveInactiveApplicant(UserStatus)[1]` | PASS (7.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-242 | US-03 / BR-03 | Positive | `reviewJoinRequestDoesNotApproveInactiveApplicant(UserStatus)[2]` | PASS (4.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-243 | US-03 / BR-03 | Positive | `reviewJoinRequestDoesNotApproveInactiveApplicant(UserStatus)[3]` | PASS (3.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-244 | US-03 / BR-03 | Positive | `hasPendingJoinRequestIsFalseWhenNoPendingRequestExists` | PASS (1.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-245 | US-03 / BR-03 | Positive | `addOwnerCreatesAnActiveOwnerWithTheGivenCommunityAndUser` | PASS (13.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-246 | US-03 / BR-03 | Negative | `joinCommunityRejectsBannedMemberBeforeCreatingARequest` | PASS (3.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-247 | US-03 / BR-03 | Negative | `reviewJoinRequestRejectsWithoutCreatingMembership` | PASS (4.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-248 | US-03 / BR-03 | Positive | `kickMemberMarksActiveTargetKicked` | PASS (3.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-249 | US-03 / BR-03 | Positive | `joinCommunityClosesAnOldRequestWhenCommunityIsNowPublic` | PASS (4.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-250 | US-03 / BR-03 | Negative | `listJoinRequestsRejectsPublicCommunity` | PASS (3.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-251 | US-03 / BR-03 | Positive | `leaveCommunityMarksAnOrdinaryMemberLeft` | PASS (3.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-252 | US-03 / BR-03 | Positive | `listJoinRequestsMapsPendingRequestsForAuthorizedStaff` | PASS (5.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-253 | US-03 / BR-03 | Negative | `leaveCommunityRejectsMissingMembership` | PASS (3.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-254 | US-03 / BR-03 | Negative | `joinCommunityRejectsActiveMemberWithoutCreatingAnotherMembership` | PASS (3.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-255 | US-03 / BR-03 | Negative | `appointModeratorRejectsAnOwnerOrExistingModerator(CommunityRole)[1]` | PASS (6.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-256 | US-03 / BR-03 | Negative | `appointModeratorRejectsAnOwnerOrExistingModerator(CommunityRole)[2]` | PASS (6.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-257 | US-03 / BR-03 | Positive | `joinCommunityCreatesPrivateRequestWithoutActivatingMembership` | PASS (9.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-258 | US-03 / BR-03 | Positive | `getJoinedCommunitiesUsesTheCurrentUserAndActiveStatus` | PASS (2.0 ms) | `backend/src/test/unit/.../CommunityMemberServiceTest.java` |
| TC-BE-UNIT-259 | US-03 / BR-03 | Negative | `resolveUsesDefaultForMissingOrBlankRules(String)[1]` | PASS (3.0 ms) | `backend/src/test/unit/.../CommunityRulesServiceTest.java` |
| TC-BE-UNIT-260 | US-03 / BR-03 | Negative | `resolveUsesDefaultForMissingOrBlankRules(String)[2]` | PASS (2.0 ms) | `backend/src/test/unit/.../CommunityRulesServiceTest.java` |
| TC-BE-UNIT-261 | US-03 / BR-03 | Negative | `resolveUsesDefaultForMissingOrBlankRules(String)[3]` | PASS (3.0 ms) | `backend/src/test/unit/.../CommunityRulesServiceTest.java` |
| TC-BE-UNIT-262 | US-03 / BR-03 | Negative | `resolveUsesDefaultForMissingOrBlankRules(String)[4]` | PASS (1.0 ms) | `backend/src/test/unit/.../CommunityRulesServiceTest.java` |
| TC-BE-UNIT-263 | US-03 / BR-03 | Negative | `resolveUsesDefaultForMissingOrBlankRules(String)[5]` | PASS (2.0 ms) | `backend/src/test/unit/.../CommunityRulesServiceTest.java` |
| TC-BE-UNIT-264 | US-03 / BR-03 | Boundary | `getDefaultRulesProvidesNonemptyNormalizedMarkdown` | PASS (4.0 ms) | `backend/src/test/unit/.../CommunityRulesServiceTest.java` |
| TC-BE-UNIT-265 | US-03 / BR-03 | Positive | `resolvePreservesAnEmbeddedByteOrderMark` | PASS (7.0 ms) | `backend/src/test/unit/.../CommunityRulesServiceTest.java` |
| TC-BE-UNIT-266 | US-03 / BR-03 | Positive | `resolveNormalizesTransportArtifactsAndPreservesMarkdownWhitespace` | PASS (1.0 ms) | `backend/src/test/unit/.../CommunityRulesServiceTest.java` |
| TC-BE-UNIT-267 | US-03 / BR-03 | Positive | `getAllCommunitiesOfJoinIncludesMembershipRoleInPreview` | PASS (25.0 ms) | `backend/src/test/unit/.../CommunityServiceTest.java` |
| TC-BE-UNIT-268 | US-03 / BR-03 | Negative | `updateStatusRejectsNullBeforeAccessingRepository` | PASS (13.0 ms) | `backend/src/test/unit/.../CommunityServiceTest.java` |
| TC-BE-UNIT-269 | US-03 / BR-03 | Positive | `getCommunitiesSupportsManagementStatusAndVisibilityFilters` | PASS (28.0 ms) | `backend/src/test/unit/.../CommunityServiceTest.java` |
| TC-BE-UNIT-270 | US-03 / BR-03 | Positive | `createCommunityNormalizesNameDefaultsToPublicAndCreatesOwnerMembership` | PASS (31.0 ms) | `backend/src/test/unit/.../CommunityServiceTest.java` |
| TC-BE-UNIT-271 | US-03 / BR-03 | Positive | `getAllCommunitiesWithSpecPreservesPaginationAndMapsResults` | PASS (36.0 ms) | `backend/src/test/unit/.../CommunityServiceTest.java` |
| TC-BE-UNIT-272 | US-03 / BR-03 | Positive | `getCommunitiesByCategorySlugPreservesCategoryAndActiveFilter` | PASS (11.0 ms) | `backend/src/test/unit/.../CommunityServiceTest.java` |
| TC-BE-UNIT-273 | US-03 / BR-03 | Positive | `getCommunityMembersRequiresMembershipForPrivateCommunity` | PASS (20.0 ms) | `backend/src/test/unit/.../CommunityServiceTest.java` |
| TC-BE-UNIT-274 | US-03 / BR-03 | Positive | `getAllCommunitiesReturnsActiveCommunityPreviews` | PASS (20.0 ms) | `backend/src/test/unit/.../CommunityServiceTest.java` |
| TC-BE-UNIT-275 | US-03 / BR-03 | Positive | `countAllReturnsTotalCommunityCount` | PASS (57.0 ms) | `backend/src/test/unit/.../CommunityServiceTest.java` |
| TC-BE-UNIT-276 | US-03 / BR-03 | Negative | `updateStatusLocksCommunityAndNotifiesOwnerWhenBanned` | PASS (35.0 ms) | `backend/src/test/unit/.../CommunityServiceTest.java` |
| TC-BE-UNIT-277 | US-03 / BR-03 | Positive | `getCommunityDetailConcealsLockedPrivateCommunityFromNonOwner` | PASS (32.0 ms) | `backend/src/test/unit/.../CommunityServiceTest.java` |
| TC-BE-UNIT-278 | US-03 / BR-03 | Negative | `createCommunityRejectsTakenNameBeforeSaving` | PASS (8.0 ms) | `backend/src/test/unit/.../CommunityServiceTest.java` |
| TC-BE-UNIT-279 | US-03 / BR-03 | Positive | `createCommunityTranslatesDatabaseUniquenessConflict` | PASS (39.0 ms) | `backend/src/test/unit/.../CommunityServiceTest.java` |
| TC-BE-UNIT-280 | US-03 / BR-03 | Positive | `getCommunityDetailShowsCurrentRoleAndPendingPrivateRequest` | PASS (38.0 ms) | `backend/src/test/unit/.../CommunityServiceTest.java` |
| TC-BE-UNIT-281 | US-03 / BR-03 | Positive | `updateCommunityRequiresOwnerAndReturnsUpdatedInformation` | PASS (21.0 ms) | `backend/src/test/unit/.../CommunityServiceTest.java` |
| TC-BE-UNIT-282 | US-03 / BR-03 | Positive | `countByStatusReturnsFilteredCount` | PASS (7.0 ms) | `backend/src/test/unit/.../CommunityServiceTest.java` |
| TC-BE-UNIT-283 | US-03 / BR-03 | Negative | `updateCommunityDoesNotWriteWhenOwnerPermissionIsDenied` | PASS (10.0 ms) | `backend/src/test/unit/.../CommunityServiceTest.java` |
| TC-BE-UNIT-284 | US-03 / BR-03 | Positive | `searchCommunitiesReturnsMappedPageForManagementQuery` | PASS (10.0 ms) | `backend/src/test/unit/.../CommunityServiceTest.java` |
| TC-BE-UNIT-285 | US-03 / BR-03 | Boundary | `updateStatusIsIdempotentWithoutDuplicateNotification` | PASS (1.0 ms) | `backend/src/test/unit/.../CommunityServiceTest.java` |
| TC-BE-UNIT-286 | US-03 / BR-03 | Positive | `getAllCommunitiesOfOwnerUsesCurrentAccount` | PASS (5.0 ms) | `backend/src/test/unit/.../CommunityServiceTest.java` |
| TC-BE-UNIT-287 | US-03 / BR-03 | Positive | `getCommunityDetailByIdSupportsInternalLookup` | PASS (6.0 ms) | `backend/src/test/unit/.../CommunityServiceTest.java` |
| TC-BE-UNIT-288 | US-04 / BR-05 | Positive | `classifiesMediaByBytesAndTreatsHtmlAsADownload` | PASS (2.0 ms) | `backend/src/test/unit/.../AttachmentMediaServiceTest.java` |
| TC-BE-UNIT-289 | US-04 / BR-05 | Positive | `deletePostImageAfterCommitDefersObjectDeletionUntilCommitCallback` | PASS (51.0 ms) | `backend/src/test/unit/.../ImageServiceTest.java` |
| TC-BE-UNIT-290 | US-04 / BR-05 | Positive | `storeCommentImageRegistersCleanupForAnUncommittedUpload` | PASS (19.0 ms) | `backend/src/test/unit/.../ImageServiceTest.java` |
| TC-BE-UNIT-291 | US-04 / BR-05 | Positive | `replacingImageKeepsOldObjectUntilCommitAndThenDeletesIt(ImageKind)[1]` | PASS (13.0 ms) | `backend/src/test/unit/.../ImageServiceTest.java` |
| TC-BE-UNIT-292 | US-04 / BR-05 | Positive | `replacingImageKeepsOldObjectUntilCommitAndThenDeletesIt(ImageKind)[2]` | PASS (7.0 ms) | `backend/src/test/unit/.../ImageServiceTest.java` |
| TC-BE-UNIT-293 | US-04 / BR-05 | Positive | `replacingImageKeepsOldObjectUntilCommitAndThenDeletesIt(ImageKind)[3]` | PASS (10.0 ms) | `backend/src/test/unit/.../ImageServiceTest.java` |
| TC-BE-UNIT-294 | US-04 / BR-05 | Positive | `replacingImageKeepsOldObjectUntilCommitAndThenDeletesIt(ImageKind)[4]` | PASS (5.0 ms) | `backend/src/test/unit/.../ImageServiceTest.java` |
| TC-BE-UNIT-295 | US-04 / BR-05 | Positive | `storePostImageRegistersCleanupForAnUncommittedUpload` | PASS (3.0 ms) | `backend/src/test/unit/.../ImageServiceTest.java` |
| TC-BE-UNIT-296 | US-04 / BR-05 | Positive | `storeChatImageRegistersCleanupForAnUncommittedUpload` | PASS (7.0 ms) | `backend/src/test/unit/.../ImageServiceTest.java` |
| TC-BE-UNIT-297 | US-04 / BR-05 | Positive | `storeCommentVideoRegistersCleanupForAnUncommittedUpload` | PASS (4.0 ms) | `backend/src/test/unit/.../ImageServiceTest.java` |
| TC-BE-UNIT-298 | US-04 / BR-05 | Positive | `storePostVideoRegistersCleanupForAnUncommittedUpload` | PASS (10.0 ms) | `backend/src/test/unit/.../ImageServiceTest.java` |
| TC-BE-UNIT-299 | US-04 / BR-05 | Positive | `replacingImageDeletesNewObjectOnRollbackAndPreservesOldObject(ImageKind)[1]` | PASS (13.0 ms) | `backend/src/test/unit/.../ImageServiceTest.java` |
| TC-BE-UNIT-300 | US-04 / BR-05 | Positive | `replacingImageDeletesNewObjectOnRollbackAndPreservesOldObject(ImageKind)[2]` | PASS (12.0 ms) | `backend/src/test/unit/.../ImageServiceTest.java` |
| TC-BE-UNIT-301 | US-04 / BR-05 | Positive | `replacingImageDeletesNewObjectOnRollbackAndPreservesOldObject(ImageKind)[3]` | PASS (4.0 ms) | `backend/src/test/unit/.../ImageServiceTest.java` |
| TC-BE-UNIT-302 | US-04 / BR-05 | Positive | `replacingImageDeletesNewObjectOnRollbackAndPreservesOldObject(ImageKind)[4]` | PASS (2.0 ms) | `backend/src/test/unit/.../ImageServiceTest.java` |
| TC-BE-UNIT-303 | US-04 / BR-05 | Positive | `validateCommentMediaPreservesValidationErrorWithoutRegisteringCleanup` | PASS (4.0 ms) | `backend/src/test/unit/.../ImageServiceTest.java` |
| TC-BE-UNIT-304 | US-04 / BR-05 | Negative | `storePostImageTranslatesUploadFailureAfterReservingObject` | PASS (275.0 ms) | `backend/src/test/unit/.../MediaStorageServiceTest.java` |
| TC-BE-UNIT-305 | US-04 / BR-05 | Negative | `rejectsCorruptImageBeforeCallingStorage` | PASS (4.0 ms) | `backend/src/test/unit/.../MediaStorageServiceTest.java` |
| TC-BE-UNIT-306 | US-04 / BR-05 | Positive | `resizesAvatarAndUsesRealImageFormatForObjectKey` | PASS (675.0 ms) | `backend/src/test/unit/.../MediaStorageServiceTest.java` |
| TC-BE-UNIT-307 | US-04 / BR-05 | Negative | `validateCommentMediaRejectsEmptyVideoWithoutCallingStorage` | PASS (8.0 ms) | `backend/src/test/unit/.../MediaStorageServiceTest.java` |
| TC-BE-UNIT-308 | US-04 / BR-05 | Positive | `storeCommentVideoAcceptsFileTypeBoxAndUsesPrivateHeaders` | PASS (9.0 ms) | `backend/src/test/unit/.../MediaStorageServiceTest.java` |
| TC-BE-UNIT-309 | US-04 / BR-05 | Positive | `storePostImageReservesObjectBeforeUploadAndUsesPostPrefix` | PASS (44.0 ms) | `backend/src/test/unit/.../MediaStorageServiceTest.java` |
| TC-BE-UNIT-310 | US-04 / BR-05 | Boundary | `storeChatImageUsesPrivateCacheAndInlineContentDisposition` | PASS (53.0 ms) | `backend/src/test/unit/.../MediaStorageServiceTest.java` |
| TC-BE-UNIT-311 | US-04 / BR-05 | Negative | `rejectsVideoWithoutMp4HeaderBeforeUploading` | PASS (7.0 ms) | `backend/src/test/unit/.../MediaStorageServiceTest.java` |
| TC-BE-UNIT-312 | US-04 / BR-05 | Positive | `reservesCommentObjectBeforeUploadAndMarksItPrivate` | PASS (53.0 ms) | `backend/src/test/unit/.../MediaStorageServiceTest.java` |
| TC-BE-UNIT-313 | US-04 / BR-05 | Negative | `safeDeleteAttemptsObjectRemovalAndToleratesStorageFailure` | PASS (28.0 ms) | `backend/src/test/unit/.../MediaStorageServiceTest.java` |
| TC-BE-UNIT-314 | US-05 / BR-08 | Negative | `updateNewPostNotificationPreferenceRejectsNonmemberBeforeWriting` | PASS (11.0 ms) | `backend/src/test/unit/.../CommunityNotificationPreferenceServiceTest.java` |
| TC-BE-UNIT-315 | US-05 / BR-08 | Boundary | `updateNewPostNotificationPreferenceWritesTheCurrentUserCommunityPair(boolean)[1]` | PASS (10.0 ms) | `backend/src/test/unit/.../CommunityNotificationPreferenceServiceTest.java` |
| TC-BE-UNIT-316 | US-05 / BR-08 | Boundary | `updateNewPostNotificationPreferenceWritesTheCurrentUserCommunityPair(boolean)[2]` | PASS (3.0 ms) | `backend/src/test/unit/.../CommunityNotificationPreferenceServiceTest.java` |
| TC-BE-UNIT-317 | US-05 / BR-08 | Positive | `isNewPostNotificationEnabledDefaultsToTrueForAnActiveMember` | PASS (9.0 ms) | `backend/src/test/unit/.../CommunityNotificationPreferenceServiceTest.java` |
| TC-BE-UNIT-318 | US-05 / BR-08 | Positive | `isNewPostNotificationEnabledReturnsTheStoredPreference(boolean)[1]` | PASS (95.0 ms) | `backend/src/test/unit/.../CommunityNotificationPreferenceServiceTest.java` |
| TC-BE-UNIT-319 | US-05 / BR-08 | Positive | `isNewPostNotificationEnabledReturnsTheStoredPreference(boolean)[2]` | PASS (16.0 ms) | `backend/src/test/unit/.../CommunityNotificationPreferenceServiceTest.java` |
| TC-BE-UNIT-320 | US-05 / BR-08 | Negative | `recordsStorageFailureAndStopsRetryingAtAttemptLimit(int, OutboxStatus)[1]` | PASS (148.0 ms) | `backend/src/test/unit/.../NotificationOutboxWorkerTest.java` |
| TC-BE-UNIT-321 | US-05 / BR-08 | Negative | `recordsStorageFailureAndStopsRetryingAtAttemptLimit(int, OutboxStatus)[2]` | PASS (25.0 ms) | `backend/src/test/unit/.../NotificationOutboxWorkerTest.java` |
| TC-BE-UNIT-322 | US-05 / BR-08 | Positive | `completesLegacyChatEventWithoutCreatingNotification` | PASS (24.0 ms) | `backend/src/test/unit/.../NotificationOutboxWorkerTest.java` |
| TC-BE-UNIT-323 | US-05 / BR-08 | Positive | `deliversToReporterAndDoesNotSendCompletedEventAgain` | PASS (42.0 ms) | `backend/src/test/unit/.../NotificationOutboxWorkerTest.java` |
| TC-BE-UNIT-324 | US-05 / BR-08 | Positive | `deliversNewCommunityPostsToSubscribedHomeFeeds` | PASS (1203.0 ms) | `backend/src/test/unit/.../NotificationPublisherTest.java` |
| TC-BE-UNIT-325 | US-05 / BR-08 | Positive | `deliversPostAndCommentRealtimeEventsToPostSubscribersIncludingGuestsForPublicPosts` | PASS (51.0 ms) | `backend/src/test/unit/.../NotificationPublisherTest.java` |
| TC-BE-UNIT-326 | US-05 / BR-08 | Positive | `deniesGuestPostSubscriptionForPrivateCommunities` | PASS (14.0 ms) | `backend/src/test/unit/.../NotificationPublisherTest.java` |
| TC-BE-UNIT-327 | US-05 / BR-08 | Positive | `sendsOnlyToRegisteredSessionsOfTheRecipient` | PASS (41.0 ms) | `backend/src/test/unit/.../NotificationPublisherTest.java` |
| TC-BE-UNIT-328 | US-05 / BR-08 | Positive | `deniesSubscriptionToPrivateCommunitiesAndDoesNotDeliverTheirPosts` | PASS (18.0 ms) | `backend/src/test/unit/.../NotificationPublisherTest.java` |
| TC-BE-UNIT-329 | US-05 / BR-08 | Positive | `markAllNotificationsAsReadTargetsOnlyCurrentRecipient` | PASS (5.0 ms) | `backend/src/test/unit/.../NotificationServiceTest.java` |
| TC-BE-UNIT-330 | US-05 / BR-08 | Positive | `getCurrentUserNotificationsFiltersLegacyChatAndSortsNewestFirst(boolean)[1]` | PASS (12.0 ms) | `backend/src/test/unit/.../NotificationServiceTest.java` |
| TC-BE-UNIT-331 | US-05 / BR-08 | Positive | `getCurrentUserNotificationsFiltersLegacyChatAndSortsNewestFirst(boolean)[2]` | PASS (6.0 ms) | `backend/src/test/unit/.../NotificationServiceTest.java` |
| TC-BE-UNIT-332 | US-05 / BR-08 | Boundary | `markingAnAlreadyReadNotificationIsIdempotentForItsRecipient` | PASS (3.0 ms) | `backend/src/test/unit/.../NotificationServiceTest.java` |
| TC-BE-UNIT-333 | US-05 / BR-08 | Positive | `getCurrentUserNotificationSummaryExcludesLegacyChatEvenWithoutCallerExclusions` | PASS (78.0 ms) | `backend/src/test/unit/.../NotificationServiceTest.java` |
| TC-BE-UNIT-334 | US-05 / BR-08 | Positive | `markNotificationAsReadReturnsTrueForNewlyReadNotification` | PASS (5.0 ms) | `backend/src/test/unit/.../NotificationServiceTest.java` |
| TC-BE-UNIT-335 | US-05 / BR-08 | Positive | `deleteCurrentUserReadNotificationsTargetsOnlyCurrentRecipient` | PASS (4.0 ms) | `backend/src/test/unit/.../NotificationServiceTest.java` |
| TC-BE-UNIT-336 | US-05 / BR-08 | Negative | `cannotMarkReadWhenNotificationDoesNotBelongToRecipient` | PASS (3.0 ms) | `backend/src/test/unit/.../NotificationServiceTest.java` |
| TC-BE-UNIT-337 | US-04 / BR-04 | Positive | `findAttachmentsReturnsRepositoryDisplayOrder` | PASS (5.0 ms) | `backend/src/test/unit/.../PostAttachmentServiceTest.java` |
| TC-BE-UNIT-338 | US-04 / BR-04 | Positive | `saveAttachmentsPersistsRequestOrderAndCaptions` | PASS (11.0 ms) | `backend/src/test/unit/.../PostAttachmentServiceTest.java` |
| TC-BE-UNIT-339 | US-04 / BR-04 | Negative | `rejectsUnmappedMarkdownImageAndDuplicateFileIndex` | PASS (13.0 ms) | `backend/src/test/unit/.../PostAttachmentServiceTest.java` |
| TC-BE-UNIT-340 | US-04 / BR-04 | Negative | `saveAttachmentsRejectsObjectAlreadyReferencedByAnotherAttachment` | PASS (4.0 ms) | `backend/src/test/unit/.../PostAttachmentServiceTest.java` |
| TC-BE-UNIT-341 | US-04 / BR-04 | Negative | `rejectsAnExistingPhotoFromAnotherPost` | PASS (1.0 ms) | `backend/src/test/unit/.../PostAttachmentServiceTest.java` |
| TC-BE-UNIT-342 | US-04 / BR-04 | Positive | `storeNewImagesReplacesLocalMediaReferenceWithStoredKey(MediaType)[1]` | PASS (4.0 ms) | `backend/src/test/unit/.../PostAttachmentServiceTest.java` |
| TC-BE-UNIT-343 | US-04 / BR-04 | Positive | `storeNewImagesReplacesLocalMediaReferenceWithStoredKey(MediaType)[2]` | PASS (2.0 ms) | `backend/src/test/unit/.../PostAttachmentServiceTest.java` |
| TC-BE-UNIT-344 | US-04 / BR-04 | Positive | `acceptsOwnedPhotoReferencesAndTheirMarkdownTokens` | PASS (0.0 ms) | `backend/src/test/unit/.../PostAttachmentServiceTest.java` |
| TC-BE-UNIT-345 | US-04 / BR-04 | Positive | `replaceAttachmentsSchedulesDeletionOnlyForRemovedObjects` | PASS (8.0 ms) | `backend/src/test/unit/.../PostAttachmentServiceTest.java` |
| TC-BE-UNIT-346 | US-04 / BR-04 | Negative | `imageKeysReturnsEmptyForMissingContent(String)[1]` | PASS (2.0 ms) | `backend/src/test/unit/.../PostMarkdownTest.java` |
| TC-BE-UNIT-347 | US-04 / BR-04 | Negative | `imageKeysReturnsEmptyForMissingContent(String)[2]` | PASS (5.0 ms) | `backend/src/test/unit/.../PostMarkdownTest.java` |
| TC-BE-UNIT-348 | US-04 / BR-04 | Positive | `replaceImageKeysChangesOnlyMappedTokensAndPreservesSurroundingMarkdown` | PASS (5.0 ms) | `backend/src/test/unit/.../PostMarkdownTest.java` |
| TC-BE-UNIT-349 | US-04 / BR-04 | Negative | `imageKeysRejectsTwentyOneDistinctImages` | PASS (8.0 ms) | `backend/src/test/unit/.../PostMarkdownTest.java` |
| TC-BE-UNIT-350 | US-04 / BR-04 | Positive | `imageKeysAcceptsTwentyDistinctImages` | PASS (1.0 ms) | `backend/src/test/unit/.../PostMarkdownTest.java` |
| TC-BE-UNIT-351 | US-04 / BR-04 | Boundary | `replaceImageKeysPreservesNullContent` | PASS (3.0 ms) | `backend/src/test/unit/.../PostMarkdownTest.java` |
| TC-BE-UNIT-352 | US-04 / BR-04 | Boundary | `imageKeysDeduplicatesManagedKeysInFirstAppearanceOrder` | PASS (2.0 ms) | `backend/src/test/unit/.../PostMarkdownTest.java` |
| TC-BE-UNIT-353 | US-04 / BR-04 | Positive | `imageKeysIgnoresOrdinaryRemoteImageUrls` | PASS (2.0 ms) | `backend/src/test/unit/.../PostMarkdownTest.java` |
| TC-BE-UNIT-354 | US-04 / BR-04 | Positive | `replaceImageKeysTreatsReplacementMetacharactersLiterally` | PASS (1.0 ms) | `backend/src/test/unit/.../PostMarkdownTest.java` |
| TC-BE-UNIT-355 | US-04 / BR-04 | Positive | `listTrashReturnsRestoreEligibilityAndStableDeletionOrder` | PASS (8.0 ms) | `backend/src/test/unit/.../PostQueryServiceTest.java` |
| TC-BE-UNIT-356 | US-04 / BR-04 | Positive | `listBuildsFeedForCurrentViewerAndMapsResponses` | PASS (17.0 ms) | `backend/src/test/unit/.../PostQueryServiceTest.java` |
| TC-BE-UNIT-357 | US-04 / BR-04 | Positive | `getPostChecksReadPermissionBeforeReturningResponse` | PASS (4.0 ms) | `backend/src/test/unit/.../PostQueryServiceTest.java` |
| TC-BE-UNIT-358 | US-04 / BR-04 | Positive | `listForAdminUsesNormalizedCommunityAndManagementFilters` | PASS (3.0 ms) | `backend/src/test/unit/.../PostQueryServiceTest.java` |
| TC-BE-UNIT-359 | US-04 / BR-04 | Positive | `getForAdminReturnsPostWithoutPublishedOnlyRestriction` | PASS (4.0 ms) | `backend/src/test/unit/.../PostQueryServiceTest.java` |
| TC-BE-UNIT-360 | US-04 / BR-04 | Negative | `listRejectsPrivateCommunityFeedWithoutMembershipBeforeQueryingPosts` | PASS (3.0 ms) | `backend/src/test/unit/.../PostQueryServiceTest.java` |
| TC-BE-UNIT-361 | US-04 / BR-04 | Positive | `listSavedScopesSpecificationToCurrentAccountAndSearch` | PASS (10.0 ms) | `backend/src/test/unit/.../PostQueryServiceTest.java` |
| TC-BE-UNIT-362 | US-04 / BR-04 | Positive | `countAllReturnsTotalPostCount` | PASS (3.0 ms) | `backend/src/test/unit/.../PostQueryServiceTest.java` |
| TC-BE-UNIT-363 | US-04 / BR-04 | Positive | `deletePostByAuthorCreatesPersonalTrashEntry` | PASS (458.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-364 | US-04 / BR-04 | Positive | `voteWithNullDeletesExistingVote` | PASS (6.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-365 | US-04 / BR-04 | Negative | `restorePostRejectsIneligibleUserWithoutChangingTrash` | PASS (9.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-366 | US-04 / BR-04 | Positive | `savePostFalseRemovesExistingSavedEntry` | PASS (7.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-367 | US-04 / BR-04 | Negative | `deniedModeratorPermissionLeavesPostUnchanged` | PASS (6.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-368 | US-04 / BR-04 | Positive | `deleteForAdminMarksModerationRemoval` | PASS (11.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-369 | US-04 / BR-04 | Boundary | `updatePostPreservesCommunityAndUpdatesContentAndAttachments` | PASS (17.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-370 | US-04 / BR-04 | Boundary | `voteWithNullIsIdempotentWhenNoVoteExists` | PASS (6.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-371 | US-04 / BR-04 | Negative | `updatePostRejectsCommunityChangeBeforeTouchingAttachments` | PASS (6.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-372 | US-04 / BR-04 | Negative | `createPostStopsBeforeSavingWhenMembershipIsDenied` | PASS (8.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-373 | US-04 / BR-04 | Boundary | `voteChangesExistingVoteWithoutInsertingDuplicate` | PASS (9.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-374 | US-04 / BR-04 | Positive | `pinsAndUnpinsAfterCheckingReadAndModerationPermissions` | PASS (10.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-375 | US-04 / BR-04 | Positive | `deleteForAdminDoesNotOverwriteExistingTrashMetadata` | PASS (6.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-376 | US-04 / BR-04 | Positive | `restorePostRestoresEligibleAuthorsTrashAndClearsDeletionMetadata` | PASS (9.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-377 | US-04 / BR-04 | Negative | `deletePostDeniedModeratorPermissionLeavesPublishedPostUnchanged` | PASS (4.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-378 | US-04 / BR-04 | Positive | `savePostCreatesSavedEntryForCurrentUser` | PASS (13.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-379 | US-04 / BR-04 | Positive | `deletePostByModeratorRecordsThePreviousStatus` | PASS (5.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-380 | US-04 / BR-04 | Positive | `voteCreatesCurrentUsersFirstVote(VoteType)[1]` | PASS (7.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-381 | US-04 / BR-04 | Positive | `voteCreatesCurrentUsersFirstVote(VoteType)[2]` | PASS (7.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-382 | US-04 / BR-04 | Negative | `createPostRejectsUnsupportedTypes(PostType)[1]` | PASS (5.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-383 | US-04 / BR-04 | Negative | `createPostRejectsEmptyContentBeforeWriting` | PASS (6.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-384 | US-04 / BR-04 | Negative | `restoreForAdminRejectsRemovalFromInactiveCommunity` | PASS (12.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-385 | US-04 / BR-04 | Boundary | `savePostDoesNotDuplicateExistingSavedEntry` | PASS (6.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-386 | US-04 / BR-04 | Negative | `restoreForAdminRejectsOrdinaryPublishedPost` | PASS (4.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-387 | US-04 / BR-04 | Positive | `restoreForAdminRestoresTheStateBeforeModerationRemoval` | PASS (4.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-388 | US-04 / BR-04 | Positive | `createPostPublishesTrimmedTitleAndQueuesNotification` | PASS (14.0 ms) | `backend/src/test/unit/.../PostServiceTest.java` |
| TC-BE-UNIT-389 | US-06 / BR-09 | Negative | `communityReviewCannotHandleReportsAboutTheCommunityItself` | PASS (291.0 ms) | `backend/src/test/unit/.../ReportReviewServiceTest.java` |
| TC-BE-UNIT-390 | US-06 / BR-09 | Positive | `getDetailMapsStoredReportAndTargetIdentity` | PASS (15.0 ms) | `backend/src/test/unit/.../ReportReviewServiceTest.java` |
| TC-BE-UNIT-391 | US-06 / BR-09 | Positive | `reviewForCommunityPersistsStaffDecisionAndRecordsAudit` | PASS (10.0 ms) | `backend/src/test/unit/.../ReportReviewServiceTest.java` |
| TC-BE-UNIT-392 | US-06 / BR-09 | Negative | `reviewForCommunityRejectsReportFromAnotherCommunity` | PASS (8.0 ms) | `backend/src/test/unit/.../ReportReviewServiceTest.java` |
| TC-BE-UNIT-393 | US-06 / BR-09 | Negative | `listMessagesReturnsEmptyWhenACommunityFilterCannotApplyToMessages` | PASS (7.0 ms) | `backend/src/test/unit/.../ReportReviewServiceTest.java` |
| TC-BE-UNIT-394 | US-06 / BR-09 | Negative | `requiresModeratorOrOwnerAndRejectsBlankDecisionNoteBeforeAccessingReport` | PASS (7.0 ms) | `backend/src/test/unit/.../ReportReviewServiceTest.java` |
| TC-BE-UNIT-395 | US-06 / BR-09 | Positive | `getTargetReturnsCapturedMessageEvidenceAndAuditsAccess` | PASS (12.0 ms) | `backend/src/test/unit/.../ReportReviewServiceTest.java` |
| TC-BE-UNIT-396 | US-06 / BR-09 | Positive | `reviewRecordsDecisionActorAndTrimmedNoteAndNotifiesReporter(ReportStatus)[1]` | PASS (6.0 ms) | `backend/src/test/unit/.../ReportReviewServiceTest.java` |
| TC-BE-UNIT-397 | US-06 / BR-09 | Positive | `reviewRecordsDecisionActorAndTrimmedNoteAndNotifiesReporter(ReportStatus)[2]` | PASS (6.0 ms) | `backend/src/test/unit/.../ReportReviewServiceTest.java` |
| TC-BE-UNIT-398 | US-06 / BR-09 | Negative | `reviewRejectsAlreadyHandledReportWithoutOverwritingDecision` | PASS (7.0 ms) | `backend/src/test/unit/.../ReportReviewServiceTest.java` |
| TC-BE-UNIT-399 | US-06 / BR-09 | Positive | `createPersistsPendingReportForEachTargetAndQueuesNotification(ReportTargetType)[1]` | PASS (13.0 ms) | `backend/src/test/unit/.../ReportServiceTest.java` |
| TC-BE-UNIT-400 | US-06 / BR-09 | Positive | `createPersistsPendingReportForEachTargetAndQueuesNotification(ReportTargetType)[2]` | PASS (12.0 ms) | `backend/src/test/unit/.../ReportServiceTest.java` |
| TC-BE-UNIT-401 | US-06 / BR-09 | Positive | `createPersistsPendingReportForEachTargetAndQueuesNotification(ReportTargetType)[3]` | PASS (10.0 ms) | `backend/src/test/unit/.../ReportServiceTest.java` |
| TC-BE-UNIT-402 | US-06 / BR-09 | Positive | `createPersistsPendingReportForEachTargetAndQueuesNotification(ReportTargetType)[4]` | PASS (3.0 ms) | `backend/src/test/unit/.../ReportServiceTest.java` |
| TC-BE-UNIT-403 | US-06 / BR-09 | Negative | `createRejectsDuplicatePendingReportWithoutSavingOrNotifying(ReportTargetType)[1]` | PASS (3.0 ms) | `backend/src/test/unit/.../ReportServiceTest.java` |
| TC-BE-UNIT-404 | US-06 / BR-09 | Negative | `createRejectsDuplicatePendingReportWithoutSavingOrNotifying(ReportTargetType)[2]` | PASS (4.0 ms) | `backend/src/test/unit/.../ReportServiceTest.java` |
| TC-BE-UNIT-405 | US-06 / BR-09 | Negative | `createRejectsDuplicatePendingReportWithoutSavingOrNotifying(ReportTargetType)[3]` | PASS (3.0 ms) | `backend/src/test/unit/.../ReportServiceTest.java` |
| TC-BE-UNIT-406 | US-06 / BR-09 | Negative | `createRejectsDuplicatePendingReportWithoutSavingOrNotifying(ReportTargetType)[4]` | PASS (6.0 ms) | `backend/src/test/unit/.../ReportServiceTest.java` |
| TC-BE-UNIT-407 | US-06 / BR-09 | Positive | `listMineRestrictsResultsToCurrentReporterAndRequestedStatus(ReportTargetType)[1]` | PASS (6.0 ms) | `backend/src/test/unit/.../ReportServiceTest.java` |
| TC-BE-UNIT-408 | US-06 / BR-09 | Positive | `listMineRestrictsResultsToCurrentReporterAndRequestedStatus(ReportTargetType)[2]` | PASS (1.0 ms) | `backend/src/test/unit/.../ReportServiceTest.java` |
| TC-BE-UNIT-409 | US-06 / BR-09 | Positive | `listMineRestrictsResultsToCurrentReporterAndRequestedStatus(ReportTargetType)[3]` | PASS (3.0 ms) | `backend/src/test/unit/.../ReportServiceTest.java` |
| TC-BE-UNIT-410 | US-06 / BR-09 | Positive | `listMineRestrictsResultsToCurrentReporterAndRequestedStatus(ReportTargetType)[4]` | PASS (1.0 ms) | `backend/src/test/unit/.../ReportServiceTest.java` |
| TC-BE-UNIT-411 | US-02 / BR-02 | Negative | `getByUsernameHandlesMissingProfileWithoutInventingFields` | PASS (8.0 ms) | `backend/src/test/unit/.../PublicUserProfileServiceTest.java` |
| TC-BE-UNIT-412 | US-02 / BR-02 | Positive | `getByUsernameShowsOnlyExplicitlyEnabledPersonalFields` | PASS (9.0 ms) | `backend/src/test/unit/.../PublicUserProfileServiceTest.java` |
| TC-BE-UNIT-413 | US-02 / BR-02 | Negative | `getByIdHidesPersonalFieldsWhenPrivacySettingsAreMissing` | PASS (9.0 ms) | `backend/src/test/unit/.../PublicUserProfileServiceTest.java` |
| TC-BE-UNIT-414 | US-02 / BR-02 | Negative | `followRejectsFollowingYourself` | PASS (9.0 ms) | `backend/src/test/unit/.../UserFollowServiceTest.java` |
| TC-BE-UNIT-415 | US-02 / BR-02 | Positive | `getFollowingCapsPageSizeAtOneHundred` | PASS (5.0 ms) | `backend/src/test/unit/.../UserFollowServiceTest.java` |
| TC-BE-UNIT-416 | US-02 / BR-02 | Positive | `getFollowersReturnsFollowerDetails` | PASS (7.0 ms) | `backend/src/test/unit/.../UserFollowServiceTest.java` |
| TC-BE-UNIT-417 | US-02 / BR-02 | Positive | `followCreatesRelationAndQueuesNotificationWhenNotFollowingYet` | PASS (12.0 ms) | `backend/src/test/unit/.../UserFollowServiceTest.java` |
| TC-BE-UNIT-418 | US-02 / BR-02 | Positive | `unfollowDoesNothingWhenRelationDoesNotExist` | PASS (3.0 ms) | `backend/src/test/unit/.../UserFollowServiceTest.java` |
| TC-BE-UNIT-419 | US-02 / BR-02 | Positive | `unfollowDeletesExistingRelation` | PASS (8.0 ms) | `backend/src/test/unit/.../UserFollowServiceTest.java` |
| TC-BE-UNIT-420 | US-02 / BR-02 | Boundary | `followDoesNotCreateRelationOrNotifyWhenAlreadyFollowing` | PASS (7.0 ms) | `backend/src/test/unit/.../UserFollowServiceTest.java` |
| TC-BE-UNIT-421 | US-02 / BR-02 | Positive | `createDefaultPrivacyCreatesSettingsForGivenAccount` | PASS (9.0 ms) | `backend/src/test/unit/.../UserPrivacyServiceTest.java` |
| TC-BE-UNIT-422 | US-02 / BR-02 | Positive | `partialUpdatePreservesOtherPreference` | PASS (7.0 ms) | `backend/src/test/unit/.../UserPrivacyServiceTest.java` |
| TC-BE-UNIT-423 | US-02 / BR-02 | Boundary | `emptyUpdateReturnsDefaultsWithoutWritingSettings` | PASS (9.0 ms) | `backend/src/test/unit/.../UserPrivacyServiceTest.java` |
| TC-BE-UNIT-424 | US-02 / BR-02 | Negative | `getMyProfileBuildsCurrentAccountResponseWhenOptionalRowsAreMissing` | PASS (8.0 ms) | `backend/src/test/unit/.../UserProfileServiceTest.java` |
| TC-BE-UNIT-425 | US-02 / BR-02 | Negative | `updateMyProfileCreatesMissingProfileAndPrivacyForCurrentUser` | PASS (10.0 ms) | `backend/src/test/unit/.../UserProfileServiceTest.java` |
| TC-BE-UNIT-426 | US-02 / BR-02 | Positive | `createProfileAssociatesDisplayNameWithGivenUser` | PASS (8.0 ms) | `backend/src/test/unit/.../UserProfileServiceTest.java` |
| TC-BE-UNIT-427 | US-02 / BR-02 | Positive | `updateMyProfileAppliesProvidedFieldsAndPreservesOmittedFields` | PASS (8.0 ms) | `backend/src/test/unit/.../UserProfileServiceTest.java` |
| TC-BE-UNIT-428 | US-02 / BR-02 | Negative | `upsertDisplayNameCreatesMissingProfile` | PASS (3.0 ms) | `backend/src/test/unit/.../UserProfileServiceTest.java` |
| TC-BE-UNIT-429 | US-02 / BR-02 | Positive | `upsertDisplayNameUpdatesExistingProfile` | PASS (2.0 ms) | `backend/src/test/unit/.../UserProfileServiceTest.java` |
| TC-BE-UNIT-430 | US-02 / BR-02 | Negative | `createProfileIfAbsentCreatesMissingProfile` | PASS (5.0 ms) | `backend/src/test/unit/.../UserProfileServiceTest.java` |
| TC-BE-UNIT-431 | US-02 / BR-02 | Positive | `createProfileIfAbsentPreservesExistingDisplayName` | PASS (6.0 ms) | `backend/src/test/unit/.../UserProfileServiceTest.java` |
| TC-BE-UNIT-432 | US-02 / BR-02 | Positive | `getThresholdsReturnsAdministratorConfiguredRanks` | PASS (13.0 ms) | `backend/src/test/unit/.../UserReputationServiceTest.java` |
| TC-BE-UNIT-433 | US-02 / BR-02 | Negative | `getThresholdsUsesDefaultRanksWhenSettingsAreMissing` | PASS (3.0 ms) | `backend/src/test/unit/.../UserReputationServiceTest.java` |
| TC-BE-UNIT-434 | US-02 / BR-02 | Positive | `combinesWeightedPostAndCommentVotes` | PASS (8.0 ms) | `backend/src/test/unit/.../UserReputationServiceTest.java` |
| TC-BE-UNIT-435 | US-02 / BR-02 | Positive | `appliesRankAtDefaultBoundaries(long, Rank, boolean)[1]` | PASS (6.0 ms) | `backend/src/test/unit/.../UserReputationServiceTest.java` |
| TC-BE-UNIT-436 | US-02 / BR-02 | Positive | `appliesRankAtDefaultBoundaries(long, Rank, boolean)[2]` | PASS (6.0 ms) | `backend/src/test/unit/.../UserReputationServiceTest.java` |
| TC-BE-UNIT-437 | US-02 / BR-02 | Positive | `appliesRankAtDefaultBoundaries(long, Rank, boolean)[3]` | PASS (5.0 ms) | `backend/src/test/unit/.../UserReputationServiceTest.java` |
| TC-BE-UNIT-438 | US-02 / BR-02 | Positive | `appliesRankAtDefaultBoundaries(long, Rank, boolean)[4]` | PASS (4.0 ms) | `backend/src/test/unit/.../UserReputationServiceTest.java` |
| TC-BE-UNIT-439 | US-02 / BR-02 | Boundary | `searchReturnsEmptyWithoutDatabaseLookupForBlankQuery(String)[1]` | PASS (1.0 ms) | `backend/src/test/unit/.../UserSearchServiceTest.java` |
| TC-BE-UNIT-440 | US-02 / BR-02 | Boundary | `searchReturnsEmptyWithoutDatabaseLookupForBlankQuery(String)[2]` | PASS (1.0 ms) | `backend/src/test/unit/.../UserSearchServiceTest.java` |
| TC-BE-UNIT-441 | US-02 / BR-02 | Boundary | `searchReturnsEmptyWithoutDatabaseLookupForBlankQuery(String)[3]` | PASS (1.0 ms) | `backend/src/test/unit/.../UserSearchServiceTest.java` |
| TC-BE-UNIT-442 | US-02 / BR-02 | Boundary | `searchReturnsEmptyWithoutDatabaseLookupForBlankQuery(String)[4]` | PASS (0.0 ms) | `backend/src/test/unit/.../UserSearchServiceTest.java` |
| TC-BE-UNIT-443 | US-02 / BR-02 | Positive | `searchReturnsProfileDisplayNameBioAndPublicAvatar` | PASS (5.0 ms) | `backend/src/test/unit/.../UserSearchServiceTest.java` |
| TC-BE-UNIT-444 | US-02 / BR-02 | Negative | `searchUsesUsernameWhenProfileIsMissing` | PASS (2.0 ms) | `backend/src/test/unit/.../UserSearchServiceTest.java` |
| TC-BE-UNIT-445 | US-02 / BR-02 | Negative | `getByUsernameRejectsMissingAccount` | PASS (3.0 ms) | `backend/src/test/unit/.../UserServiceTest.java` |
| TC-BE-UNIT-446 | US-02 / BR-02 | Positive | `findForManagementReturnsRequestedPage` | PASS (5.0 ms) | `backend/src/test/unit/.../UserServiceTest.java` |
| TC-BE-UNIT-447 | US-02 / BR-02 | Positive | `getCurrentUserResolvesActiveAuthenticatedAccount` | PASS (3.0 ms) | `backend/src/test/unit/.../UserServiceTest.java` |
| TC-BE-UNIT-448 | US-02 / BR-02 | Positive | `updateStatusChangesAndPersistsAccount` | PASS (3.0 ms) | `backend/src/test/unit/.../UserServiceTest.java` |
| TC-BE-UNIT-449 | US-02 / BR-02 | Positive | `getActiveByUsernameReturnsActiveAccount` | PASS (2.0 ms) | `backend/src/test/unit/.../UserServiceTest.java` |
| TC-BE-UNIT-450 | US-02 / BR-02 | Positive | `countAllReturnsTotalAccountCount` | PASS (4.0 ms) | `backend/src/test/unit/.../UserServiceTest.java` |
| TC-BE-UNIT-451 | US-02 / BR-02 | Positive | `countByStatusReturnsFilteredAccountCount` | PASS (4.0 ms) | `backend/src/test/unit/.../UserServiceTest.java` |
| TC-BE-UNIT-452 | US-02 / BR-02 | Positive | `getByIdReturnsAccount` | PASS (2.0 ms) | `backend/src/test/unit/.../UserServiceTest.java` |
| TC-BE-UNIT-453 | US-02 / BR-02 | Negative | `getCurrentUserRejectsMissingAuthentication` | PASS (2.0 ms) | `backend/src/test/unit/.../UserServiceTest.java` |
| TC-BE-UNIT-454 | US-02 / BR-02 | Negative | `requireStatusRejectsAccountInDifferentState` | PASS (3.0 ms) | `backend/src/test/unit/.../UserServiceTest.java` |
| TC-BE-UNIT-455 | Core | Positive | `shouldAttachMismatchToConfirmationField` | PASS (270.0 ms) | `backend/src/test/unit/.../PasswordMatchesValidatorTest.java` |
| TC-BE-UNIT-456 | Core | Negative | `shouldAcceptMatchingPasswordsOrDeferMissingFieldsToRequiredValidation(String, String)[1]` | PASS (28.0 ms) | `backend/src/test/unit/.../PasswordMatchesValidatorTest.java` |
| TC-BE-UNIT-457 | Core | Negative | `shouldAcceptMatchingPasswordsOrDeferMissingFieldsToRequiredValidation(String, String)[2]` | PASS (16.0 ms) | `backend/src/test/unit/.../PasswordMatchesValidatorTest.java` |
| TC-BE-UNIT-458 | Core | Negative | `shouldAcceptMatchingPasswordsOrDeferMissingFieldsToRequiredValidation(String, String)[3]` | PASS (4.0 ms) | `backend/src/test/unit/.../PasswordMatchesValidatorTest.java` |
| TC-BE-UNIT-459 | Core | Positive | `shouldAllowUsernameWithoutAnActiveAccount` | PASS (6.0 ms) | `backend/src/test/unit/.../UniqueUsernameValidatorTest.java` |
| TC-BE-UNIT-460 | Core | Negative | `shouldDelegateMissingValueValidationWithoutQueryingDatabase(String)[1]` | PASS (6.0 ms) | `backend/src/test/unit/.../UniqueUsernameValidatorTest.java` |
| TC-BE-UNIT-461 | Core | Negative | `shouldDelegateMissingValueValidationWithoutQueryingDatabase(String)[2]` | PASS (0.0 ms) | `backend/src/test/unit/.../UniqueUsernameValidatorTest.java` |
| TC-BE-UNIT-462 | Core | Negative | `shouldDelegateMissingValueValidationWithoutQueryingDatabase(String)[3]` | PASS (2.0 ms) | `backend/src/test/unit/.../UniqueUsernameValidatorTest.java` |
| TC-BE-UNIT-463 | Core | Negative | `shouldDelegateMissingValueValidationWithoutQueryingDatabase(String)[4]` | PASS (5.0 ms) | `backend/src/test/unit/.../UniqueUsernameValidatorTest.java` |
| TC-BE-UNIT-464 | Core | Negative | `shouldRejectActiveUsernameAfterTrimming` | PASS (4.0 ms) | `backend/src/test/unit/.../UniqueUsernameValidatorTest.java` |

## 2. Tầng Frontend Unit & Integration (81 ca)

| ID | Tầng | Loại ca | Mô tả kịch bản | Kết quả thực tế | File |
|---|---|---|---|---|---|
| TC-FE-INT-001 | FE-INT | Positive | updates only the selected profile privacy settings | PASS (71.7 ms) | `frontend/tests/integration/api/api-services.test.mjs` |
| TC-FE-INT-002 | FE-INT | Positive | encodes community names and sends the join approval decision | PASS (27.8 ms) | `frontend/tests/integration/api/api-services.test.mjs` |
| TC-FE-INT-003 | FE-INT | Positive | pins, unpins and removes the vote on a post using the appropriate methods | PASS (17.7 ms) | `frontend/tests/integration/api/api-services.test.mjs` |
| TC-FE-INT-004 | FE-INT | Boundary | sends comment metadata and images as multipart without forcing a content type | PASS (34.0 ms) | `frontend/tests/integration/api/api-services.test.mjs` |
| TC-FE-INT-005 | FE-INT | Negative | rejects invalid report target IDs before sending a request | PASS (4.3 ms) | `frontend/tests/integration/api/api-services.test.mjs` |
| TC-FE-INT-006 | FE-INT | Positive | sends notification actions and accepts responses with no body | PASS (8.5 ms) | `frontend/tests/integration/api/api-services.test.mjs` |
| TC-FE-INT-007 | FE-INT | Positive | uses the admin lock endpoint and surfaces a forbidden result | PASS (8.5 ms) | `frontend/tests/integration/api/api-services.test.mjs` |
| TC-FE-INT-008 | FE-INT | Positive | refreshes an expired session and retries the original request | PASS (8.4 ms) | `frontend/tests/integration/api/api-services.test.mjs` |
| TC-FE-INT-009 | FE-INT | Positive | sends a chat reply and preserves the client id across multipart retries | PASS (27.9 ms) | `frontend/tests/integration/api/api-services.test.mjs` |
| TC-FE-INT-010 | FE-INT | Positive | routes message reports without exposing chat history through the report endpoint | PASS (4.0 ms) | `frontend/tests/integration/api/api-services.test.mjs` |
| TC-FE-INT-011 | FE-INT | Positive | opens My Reports with the matching type and outcome for every reviewed report | PASS (32.6 ms) | `frontend/tests/integration/api/api-services.test.mjs` |
| TC-FE-INT-012 | FE-INT | Positive | preserves comment list, reply, edit, delete and vote API requests | PASS (27.1 ms) | `frontend/tests/integration/api/api-services.test.mjs` |
| TC-FE-INT-013 | FE-INT | Positive | maps chat moderation, reactions, read state, privacy, and attachment URLs to their API routes | PASS (35.2 ms) | `frontend/tests/integration/api/api-services.test.mjs` |
| TC-FE-INT-014 | FE-INT | Positive | redirects an anonymous user to login | PASS (390.1 ms) | `frontend/tests/integration/auth/protected-route.integration.test.tsx` |
| TC-FE-INT-015 | FE-INT | Positive | renders the protected page for an authenticated session | PASS (34.0 ms) | `frontend/tests/integration/auth/protected-route.integration.test.tsx` |
| TC-FE-INT-016 | FE-INT | Positive | waits during session restoration | PASS (63.6 ms) | `frontend/tests/integration/auth/protected-route.integration.test.tsx` |
| TC-FE-INT-017 | FE-INT | Negative | lets the user retry a failed session lookup | PASS (1042.2 ms) | `frontend/tests/integration/auth/protected-route.integration.test.tsx` |
| TC-FE-INT-018 | FE-INT | Positive | maps the saved report response and publishes it to the store | PASS (651.3 ms) | `frontend/tests/integration/report/report-store.integration.test.ts` |
| TC-FE-INT-019 | FE-INT | Negative | retains the previous state when the server rejects a duplicate report | PASS (138.9 ms) | `frontend/tests/integration/report/report-store.integration.test.ts` |
| TC-FE-UNIT-020 | FE-UNIT | Positive | debounces trimmed searches and syncs the input when an external filter changes | PASS (1204.2 ms) | `frontend/tests/unit/components/admin-ui.test.tsx` |
| TC-FE-UNIT-021 | FE-UNIT | Negative | falls back to an initials avatar when the image fails | PASS (96.6 ms) | `frontend/tests/unit/components/admin-ui.test.tsx` |
| TC-FE-UNIT-022 | FE-UNIT | Negative | disables invalid pagination actions and forwards valid page changes | PASS (370.1 ms) | `frontend/tests/unit/components/admin-ui.test.tsx` |
| TC-FE-UNIT-023 | FE-UNIT | Negative | shows failures without closing and reports successful confirmation through toast and callbacks | PASS (468.4 ms) | `frontend/tests/unit/components/admin-ui.test.tsx` |
| TC-FE-UNIT-024 | FE-UNIT | Positive | merges registration drafts and clears them after use | PASS (15.8 ms) | `frontend/tests/unit/stores/auth-store.test.ts` |
| TC-FE-UNIT-025 | FE-UNIT | Positive | skips profile requests when there is no persisted login session | PASS (4.4 ms) | `frontend/tests/unit/stores/auth-store.test.ts` |
| TC-FE-UNIT-026 | FE-UNIT | Positive | restores a persisted session and maps API profile fields | PASS (6.0 ms) | `frontend/tests/unit/stores/auth-store.test.ts` |
| TC-FE-UNIT-027 | FE-UNIT | Positive | clears an expired session but preserves retryability after a temporary error | PASS (4.9 ms) | `frontend/tests/unit/stores/auth-store.test.ts` |
| TC-FE-UNIT-028 | FE-UNIT | Negative | completes login by fetching the profile and leaves failed login state visible | PASS (5.9 ms) | `frontend/tests/unit/stores/auth-store.test.ts` |
| TC-FE-UNIT-029 | FE-UNIT | Positive | tracks open, minimized, targeted, and closed floating chat states | PASS (39.5 ms) | `frontend/tests/unit/stores/chat-store.test.ts` |
| TC-FE-UNIT-030 | FE-UNIT | Negative | rejects sends while disconnected and resolves a send acknowledgement for the matching conversation | PASS (34.9 ms) | `frontend/tests/unit/stores/chat-store.test.ts` |
| TC-FE-UNIT-031 | FE-UNIT | Positive | ignores a stale conversation refresh when a newer request finishes first | PASS (1.9 ms) | `frontend/tests/unit/stores/chat-store.test.ts` |
| TC-FE-UNIT-032 | FE-UNIT | Positive | refreshes the affected conversation when a new-message socket event arrives | PASS (16.6 ms) | `frontend/tests/unit/stores/chat-store.test.ts` |
| TC-FE-UNIT-033 | FE-UNIT | Positive | cleans up the socket and pending send when the chat view disconnects | PASS (4.5 ms) | `frontend/tests/unit/stores/chat-store.test.ts` |
| TC-FE-UNIT-034 | FE-UNIT | Positive | keeps detail owner, rules, banner, and active membership when preview data omits them | PASS (8.3 ms) | `frontend/tests/unit/stores/community-store.test.ts` |
| TC-FE-UNIT-035 | FE-UNIT | Positive | updates membership and member count differently for immediate joins and pending requests | PASS (2.5 ms) | `frontend/tests/unit/stores/community-store.test.ts` |
| TC-FE-UNIT-036 | FE-UNIT | Positive | clears owner state and clamps member count when leaving | PASS (3.3 ms) | `frontend/tests/unit/stores/community-store.test.ts` |
| TC-FE-UNIT-037 | FE-UNIT | Positive | ignores an explore response that began before a membership mutation | PASS (1.2 ms) | `frontend/tests/unit/stores/community-store.test.ts` |
| TC-FE-UNIT-038 | FE-UNIT | Positive | defaults to enabled and isolates preferences between accounts | PASS (10.5 ms) | `frontend/tests/unit/stores/notification-preferences.test.ts` |
| TC-FE-UNIT-039 | FE-UNIT | Negative | retains the current tab preference if storage cannot be written | PASS (5.0 ms) | `frontend/tests/unit/stores/notification-preferences.test.ts` |
| TC-FE-UNIT-040 | FE-UNIT | Boundary | hydrates notification pages, filters excluded categories, and deduplicates IDs | PASS (54.9 ms) | `frontend/tests/unit/stores/notification-store.test.ts` |
| TC-FE-UNIT-041 | FE-UNIT | Positive | ignores an in-flight hydration after the session is cleared | PASS (8.9 ms) | `frontend/tests/unit/stores/notification-store.test.ts` |
| TC-FE-UNIT-042 | FE-UNIT | Positive | marks one notification read, adjusts unread count, and notifies other tabs | PASS (32.4 ms) | `frontend/tests/unit/stores/notification-store.test.ts` |
| TC-FE-UNIT-043 | FE-UNIT | Positive | marks all read and removes read entries through the service actions | PASS (15.4 ms) | `frontend/tests/unit/stores/notification-store.test.ts` |
| TC-FE-UNIT-044 | FE-UNIT | Positive | hydrates the selected feed and retains its pagination state | PASS (106.6 ms) | `frontend/tests/unit/stores/post-store.test.ts` |
| TC-FE-UNIT-045 | FE-UNIT | Positive | ignores an older feed response after a newer hydration starts | PASS (54.8 ms) | `frontend/tests/unit/stores/post-store.test.ts` |
| TC-FE-UNIT-046 | FE-UNIT | Boundary | deduplicates save requests and moves saved posts between lists | PASS (33.2 ms) | `frontend/tests/unit/stores/post-store.test.ts` |
| TC-FE-UNIT-047 | FE-UNIT | Positive | does not mutate posts when delete finishes after the store has been reset | PASS (26.0 ms) | `frontend/tests/unit/stores/post-store.test.ts` |
| TC-FE-UNIT-048 | FE-UNIT | Negative | blocks comment creation for a signed-out visitor | PASS (43.3 ms) | `frontend/tests/unit/stores/post-store.test.ts` |
| TC-FE-UNIT-049 | FE-UNIT | Positive | preserves hydrated feed and entity pagination metadata until reset | PASS (56.4 ms) | `frontend/tests/unit/stores/post-store.test.ts` |
| TC-FE-UNIT-050 | FE-UNIT | Positive | merges realtime post and comment events while preserving current user vote and saved state | PASS (33.8 ms) | `frontend/tests/unit/stores/post-store.test.ts` |
| TC-FE-UNIT-051 | FE-UNIT | Boundary | handles an empty post and a single root | PASS (18.6 ms) | `frontend/tests/unit/utils/comment-threads.test.mjs` |
| TC-FE-UNIT-052 | FE-UNIT | Positive | prioritizes the earliest visible author root even outside the first display batch | PASS (126.2 ms) | `frontend/tests/unit/utils/comment-threads.test.mjs` |
| TC-FE-UNIT-053 | FE-UNIT | Positive | falls back to the earliest valid root and never treats an author reply as a root | PASS (1.1 ms) | `frontend/tests/unit/utils/comment-threads.test.mjs` |
| TC-FE-UNIT-054 | FE-UNIT | Positive | filters hidden nodes and preserves visible descendants and deep-link ancestry | PASS (16.4 ms) | `frontend/tests/unit/utils/comment-threads.test.mjs` |
| TC-FE-UNIT-055 | FE-UNIT | Boundary | displays bounded batches without duplicates and keeps a just-sent comment reachable | PASS (1.3 ms) | `frontend/tests/unit/utils/comment-threads.test.mjs` |
| TC-FE-UNIT-056 | FE-UNIT | Positive | sorts database timestamps with sub-millisecond precision before considering IDs | PASS (9.6 ms) | `frontend/tests/unit/utils/comment-threads.test.mjs` |
| TC-FE-UNIT-057 | FE-UNIT | Positive | parses search scope from   U/ alice  | PASS (22.7 ms) | `frontend/tests/unit/utils/content-input.test.ts` |
| TC-FE-UNIT-058 | FE-UNIT | Positive | parses search scope from c/ java  | PASS (0.9 ms) | `frontend/tests/unit/utils/content-input.test.ts` |
| TC-FE-UNIT-059 | FE-UNIT | Positive | parses search scope from  hello  | PASS (10.5 ms) | `frontend/tests/unit/utils/content-input.test.ts` |
| TC-FE-UNIT-060 | FE-UNIT | Positive | parses search scope from  | PASS (0.9 ms) | `frontend/tests/unit/utils/content-input.test.ts` |
| TC-FE-UNIT-061 | FE-UNIT | Positive | creates canonical safe paths from Vietnamese titles and encoded identifiers | PASS (21.5 ms) | `frontend/tests/unit/utils/content-input.test.ts` |
| TC-FE-UNIT-062 | FE-UNIT | Boundary | includes multipart overhead and metadata in the request size boundary | PASS (32.5 ms) | `frontend/tests/unit/utils/content-input.test.ts` |
| TC-FE-UNIT-063 | FE-UNIT | Negative | translates only string-valued field errors and rejects malformed containers | PASS (45.0 ms) | `frontend/tests/unit/utils/domain-utils.test.ts` |
| TC-FE-UNIT-064 | FE-UNIT | Positive | requires an authenticated user and supports username, numeric ID, and role ownership | PASS (33.3 ms) | `frontend/tests/unit/utils/domain-utils.test.ts` |
| TC-FE-UNIT-065 | FE-UNIT | Positive | allows moderators to edit media but denies non-members and signed-out visitors | PASS (1.1 ms) | `frontend/tests/unit/utils/domain-utils.test.ts` |
| TC-FE-UNIT-066 | FE-UNIT | Positive | matches localized category   CÔNG NGHỆ  | PASS (9.9 ms) | `frontend/tests/unit/utils/domain-utils.test.ts` |
| TC-FE-UNIT-067 | FE-UNIT | Positive | matches localized category Lập trình web | PASS (0.6 ms) | `frontend/tests/unit/utils/domain-utils.test.ts` |
| TC-FE-UNIT-068 | FE-UNIT | Positive | matches localized category Sức khỏe | PASS (0.3 ms) | `frontend/tests/unit/utils/domain-utils.test.ts` |
| TC-FE-UNIT-069 | FE-UNIT | Positive | matches localized category Sưu tầm | PASS (0.3 ms) | `frontend/tests/unit/utils/domain-utils.test.ts` |
| TC-FE-UNIT-070 | FE-UNIT | Positive | uses the fallback for absent and unknown names | PASS (10.6 ms) | `frontend/tests/unit/utils/domain-utils.test.ts` |
| TC-FE-UNIT-071 | FE-UNIT | Positive | formats numbers, dates, relative times, and truncated text at boundaries | PASS (193.1 ms) | `frontend/tests/unit/utils/domain-utils.test.ts` |
| TC-FE-UNIT-072 | FE-UNIT | Boundary | translates must not be blank | PASS (4.8 ms) | `frontend/tests/unit/utils/error-translation.test.ts` |
| TC-FE-UNIT-073 | FE-UNIT | Positive | translates username must be at least 3 characters | PASS (2.0 ms) | `frontend/tests/unit/utils/error-translation.test.ts` |
| TC-FE-UNIT-074 | FE-UNIT | Positive | translates Password must be at most 72 characters | PASS (0.7 ms) | `frontend/tests/unit/utils/error-translation.test.ts` |
| TC-FE-UNIT-075 | FE-UNIT | Positive | translates must be between 2 and 8 | PASS (1.0 ms) | `frontend/tests/unit/utils/error-translation.test.ts` |
| TC-FE-UNIT-076 | FE-UNIT | Negative | translates request validation failed | PASS (1.7 ms) | `frontend/tests/unit/utils/error-translation.test.ts` |
| TC-FE-UNIT-077 | FE-UNIT | Positive | preserves Vietnamese, trims whitespace, and safely handles non-string values and control characters | PASS (1.4 ms) | `frontend/tests/unit/utils/error-translation.test.ts` |
| TC-FE-UNIT-078 | FE-UNIT | Negative | translates string messages while preserving non-string values and invalid containers | PASS (2.3 ms) | `frontend/tests/unit/utils/error-translation.test.ts` |
| TC-FE-UNIT-079 | FE-UNIT | Positive | prefers known error codes, then localized messages, fallback, and HTTP status | PASS (1.5 ms) | `frontend/tests/unit/utils/error-translation.test.ts` |
| TC-FE-UNIT-080 | FE-UNIT | Positive | subscribes once ready, syncs notification events in a batch, and emits post changes | PASS (130.4 ms) | `frontend/tests/unit/utils/notification-events.test.ts` |
| TC-FE-UNIT-081 | FE-UNIT | Positive | reconnects with backoff and restores active subscriptions after the ready handshake | PASS (26.2 ms) | `frontend/tests/unit/utils/notification-events.test.ts` |
