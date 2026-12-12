package com.discuss.discuss.service.admin;

import com.discuss.discuss.service.admin.*;

import com.discuss.discuss.enums.ReportModerationAction;
import com.discuss.discuss.enums.ReportStatus;
import com.discuss.discuss.enums.ReportTargetType;
import com.discuss.discuss.exception.report.ReportErrorCode;
import com.discuss.discuss.exception.report.ReportException;
import com.discuss.discuss.dto.report.*;
import com.discuss.discuss.dto.common.PageResponseDTO;
import com.discuss.discuss.service.audit.ActivityLogService;
import com.discuss.discuss.service.comment.CommentService;
import com.discuss.discuss.service.report.CommentReportQueryService;
import com.discuss.discuss.service.report.CommunityReportQueryService;
import com.discuss.discuss.service.report.PostReportQueryService;
import com.discuss.discuss.service.report.ReportReviewService;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class AdminReportServiceTest {
    private final ReportReviewService review = mock(ReportReviewService.class);
    private final ActivityLogService audit = mock(ActivityLogService.class);
    private final PostReportQueryService postReports = mock(PostReportQueryService.class);
    private final CommentReportQueryService commentReports = mock(CommentReportQueryService.class);
    private final CommunityReportQueryService communityReports = mock(CommunityReportQueryService.class);
    private final AdminPostService posts = mock(AdminPostService.class);
    private final AdminCommunityService communities = mock(AdminCommunityService.class);
    private final CommentService comments = mock(CommentService.class);
    private final AdminReportService reports = new AdminReportService(postReports, commentReports, communityReports,
            review, audit, posts, communities, comments);

    @ParameterizedTest
    @CsvSource({"POST, REJECTED, REMOVE_POST", "POST, RESOLVED, REMOVE_COMMENT", "COMMENT, RESOLVED, LOCK_COMMUNITY"})
    void rejectsInvalidModerationActionsBeforeChangingAnything(
            ReportTargetType target, ReportStatus status, ReportModerationAction action) {
        assertThatExceptionOfType(ReportException.class)
                .isThrownBy(() -> reports.review(target, 1L, status, "Reviewed", action))
                .extracting(ReportException::getError).isEqualTo(ReportErrorCode.INVALID_MODERATION_ACTION);
        verifyNoInteractions(review, audit);
    }

    @ParameterizedTest
    @EnumSource(ReportTargetType.class)
    void listRoutesTargetTypeToItsQueryService(ReportTargetType type) {
        var page = PageRequest.of(0, 10);
        var response = new PageResponseDTO<ReportResponseDTO>();
        switch (type) {
            case POST -> when(postReports.listPostReports(ReportStatus.PENDING, "java", page)).thenReturn(response);
            case COMMENT -> when(commentReports.listCommentReports(ReportStatus.PENDING, "java", page)).thenReturn(response);
            case COMMUNITY -> when(communityReports.listCommunityReports(ReportStatus.PENDING, "java", page)).thenReturn(response);
            case MESSAGE -> when(review.listMessages(ReportStatus.PENDING, "java", page)).thenReturn(response);
        }
        assertThat(reports.listReports(type, ReportStatus.PENDING, "java", page)).isSameAs(response);
    }

    @Test
    void getDetailReturnsReviewedTargetDetails() {
        var response = mock(ReportResponseDTO.class);
        when(review.getDetail(ReportTargetType.POST, 1L)).thenReturn(response);
        assertThat(reports.getDetail(ReportTargetType.POST, 1L)).isSameAs(response);
    }

    @Test
    void getTargetReturnsModerationEvidence() {
        var response = new AdminReportTargetDTO();
        when(review.getTarget(ReportTargetType.MESSAGE, 1L)).thenReturn(response);
        assertThat(reports.getTarget(ReportTargetType.MESSAGE, 1L)).isSameAs(response);
    }

    @ParameterizedTest
    @CsvSource({"POST, REMOVE_POST", "COMMENT, REMOVE_COMMENT", "COMMUNITY, LOCK_COMMUNITY"})
    void reviewAppliesTargetSpecificActionAndAuditsDecision(ReportTargetType type, ReportModerationAction action) {
        var response = mock(ReportResponseDTO.class);
        when(response.targetId()).thenReturn(9L);
        when(review.review(type, 1L, ReportStatus.RESOLVED, " Decision ", action)).thenReturn(response);
        if (type == ReportTargetType.COMMENT) when(comments.deleteForAdmin(9L)).thenReturn(true);
        assertThat(reports.review(type, 1L, ReportStatus.RESOLVED, " Decision ", action)).isSameAs(response);
        switch (type) {
            case POST -> verify(posts).deletePost(9L);
            case COMMENT -> {
                verify(comments).deleteForAdmin(9L);
                verify(audit).record("DELETE_COMMENT", "COMMENT", 9L, null);
            }
            case COMMUNITY -> verify(communities).lockCommunity(9L);
            default -> throw new AssertionError("Unexpected target");
        }
        verify(audit).record("RESOLVE_REPORT", type.name() + "_REPORT", 1L, "Decision");
    }

    @Test
    void reviewDefaultsToReviewedWithoutRemovingContent() {
        var response = mock(ReportResponseDTO.class);
        when(review.review(ReportTargetType.POST, 1L, ReportStatus.REJECTED, "Decision", ReportModerationAction.REVIEWED))
                .thenReturn(response);
        assertThat(reports.review(ReportTargetType.POST, 1L, ReportStatus.REJECTED, "Decision", null)).isSameAs(response);
        verifyNoInteractions(posts, comments, communities);
        verify(audit).record("REJECT_REPORT", "POST_REPORT", 1L, "Decision");
    }
}
