package com.discuss.discuss.service.report;

import com.discuss.discuss.service.report.*;

import com.discuss.discuss.entity.Community;
import com.discuss.discuss.entity.User;
import com.discuss.discuss.entity.Post;
import com.discuss.discuss.entity.PostReport;
import com.discuss.discuss.entity.ChatMessageReport;
import com.discuss.discuss.mapper.report.ReportMapper;
import com.discuss.discuss.mapper.page.PageMapper;
import com.discuss.discuss.service.notification.NotificationEvents;
import com.discuss.discuss.service.audit.ActivityLogService;
import com.discuss.discuss.repository.ChatMessageReportRepository;
import com.discuss.discuss.enums.*;
import com.discuss.discuss.exception.report.*;
import com.discuss.discuss.service.community.*;
import com.discuss.discuss.service.user.UserService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Page;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportReviewServiceTest {
    @Mock EntityManager entities;
    @Mock UserService users;
    @Mock CommunitySupport communities;
    @Mock CommunityAuthorizationService authorization;
    @Mock NotificationEvents events;
    @Mock ActivityLogService audit;
    @Mock ChatMessageReportRepository chatReports;
    @Spy ReportMapper mapper = new ReportMapper();
    @Spy PageMapper pages = new PageMapper();
    @InjectMocks ReportReviewService reviews;

    @Test
    void communityReviewCannotHandleReportsAboutTheCommunityItself() {
        assertThatExceptionOfType(ReportException.class)
                .isThrownBy(() -> reviews.reviewForCommunity("java", ReportTargetType.COMMUNITY, 1L,
                        ReportStatus.RESOLVED, "Reviewed"))
                .extracting(ReportException::getError).isEqualTo(ReportErrorCode.INVALID_COMMUNITY_REPORT_TYPE);
        verifyNoInteractions(users, entities);
    }

    @Test
    void requiresModeratorOrOwnerAndRejectsBlankDecisionNoteBeforeAccessingReport() {
        User owner = User.builder().id(1L).build();
        Community community = Community.builder().id(2L).build();
        when(users.getCurrentUser()).thenReturn(owner);
        when(communities.getCommunityByName("java")).thenReturn(community);

        assertThatExceptionOfType(ReportException.class)
                .isThrownBy(() -> reviews.reviewForCommunity("java", ReportTargetType.POST, 3L,
                        ReportStatus.REJECTED, " "))
                .extracting(ReportException::getError).isEqualTo(ReportErrorCode.INVALID_REVIEW_NOTE);
        verify(authorization).requireModeratorOrOwner(community, owner);
        verifyNoInteractions(entities);
    }

    @ParameterizedTest
    @EnumSource(value = ReportStatus.class, names = {"RESOLVED", "REJECTED"})
    void reviewRecordsDecisionActorAndTrimmedNoteAndNotifiesReporter(ReportStatus status) {
        var report = pendingReport();
        var actor = User.builder().id(1L).username("admin").build();
        when(users.getCurrentUser()).thenReturn(actor);
        when(entities.find(PostReport.class, 3L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(report);
        var result = reviews.review(ReportTargetType.POST, 3L, status, " Decision ", ReportModerationAction.REVIEWED);
        assertThat(result.status()).isEqualTo(status);
        assertThat(result.resolutionNote()).isEqualTo("Decision");
        assertThat(result.resolvedBy()).isEqualTo("admin");
        assertThat(report.getHandledAt()).isNotNull();
        verify(events).enqueueReportReviewedNotification(1L, 3L, ReportTargetType.POST, 2L, status);
    }

    @Test
    void reviewRejectsAlreadyHandledReportWithoutOverwritingDecision() {
        var report = pendingReport();
        report.setStatus(ReportStatus.REJECTED);
        when(users.getCurrentUser()).thenReturn(new User());
        when(entities.find(PostReport.class, 3L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(report);
        assertThatExceptionOfType(ReportException.class)
                .isThrownBy(() -> reviews.review(ReportTargetType.POST, 3L, ReportStatus.RESOLVED, "Decision", ReportModerationAction.REVIEWED))
                .extracting(ReportException::getError).isEqualTo(ReportErrorCode.REPORT_ALREADY_HANDLED);
        assertThat(report.getStatus()).isEqualTo(ReportStatus.REJECTED);
        verifyNoInteractions(events);
    }

    @Test
    void reviewForCommunityRejectsReportFromAnotherCommunity() {
        var report = pendingReport();
        when(users.getCurrentUser()).thenReturn(User.builder().id(1L).build());
        when(communities.getCommunityByName("other")).thenReturn(Community.builder().id(99L).build());
        when(entities.find(PostReport.class, 3L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(report);
        assertThatExceptionOfType(ReportException.class)
                .isThrownBy(() -> reviews.reviewForCommunity("other", ReportTargetType.POST, 3L, ReportStatus.REJECTED, "Decision"))
                .extracting(ReportException::getError).isEqualTo(ReportErrorCode.REPORT_NOT_FOUND);
        assertThat(report.getStatus()).isEqualTo(ReportStatus.PENDING);
        verifyNoInteractions(events, audit);
    }

    @Test
    void reviewForCommunityPersistsStaffDecisionAndRecordsAudit() {
        var report = pendingReport();
        var actor = User.builder().id(1L).username("owner").build();
        when(users.getCurrentUser()).thenReturn(actor);
        when(communities.getCommunityByName("java")).thenReturn(report.getPost().getCommunity());
        when(entities.find(PostReport.class, 3L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(report);
        assertThat(reviews.reviewForCommunity("java", ReportTargetType.POST, 3L, ReportStatus.REJECTED, " Decision ").status())
                .isEqualTo(ReportStatus.REJECTED);
        verify(audit).recordCommunityReportDecision(actor, ReportTargetType.POST, 3L, ReportStatus.REJECTED, "Decision");
    }

    @Test
    void getDetailMapsStoredReportAndTargetIdentity() {
        when(entities.find(PostReport.class, 3L)).thenReturn(pendingReport());
        var result = reviews.getDetail(ReportTargetType.POST, 3L);
        assertThat(result.id()).isEqualTo(3L);
        assertThat(result.targetId()).isEqualTo(10L);
        assertThat(result.reporterUsername()).isEqualTo("reporter");
    }

    @Test
    void getTargetReturnsCapturedMessageEvidenceAndAuditsAccess() {
        var report = ChatMessageReport.builder().messageId(10L).senderUsername("bob")
                .reportedText("Evidence").attachmentCount(2).build();
        when(entities.find(ChatMessageReport.class, 3L)).thenReturn(report);
        var result = reviews.getTarget(ReportTargetType.MESSAGE, 3L);
        assertThat(result.getMessage().getContent()).isEqualTo("Evidence");
        assertThat(result.getMessage().getAttachmentCount()).isEqualTo(2);
        verify(audit).record("VIEW_REPORTED_MESSAGE", "MESSAGE_REPORT", 3L, null);
    }

    @Test
    void listMessagesReturnsEmptyWhenACommunityFilterCannotApplyToMessages() {
        assertThat(reviews.listMessages(ReportStatus.PENDING, "java", PageRequest.of(0, 10)).getContent()).isEmpty();
        verifyNoInteractions(chatReports);
    }

    private PostReport pendingReport() {
        var community = Community.builder().id(4L).name("java").build();
        return PostReport.builder().id(3L).post(Post.builder().id(10L).community(community).build())
                .user(User.builder().id(2L).username("reporter").build()).reason("OTHER").status(ReportStatus.PENDING).build();
    }
}
