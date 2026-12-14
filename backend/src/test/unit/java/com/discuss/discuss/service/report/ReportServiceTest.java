package com.discuss.discuss.service.report;

import com.discuss.discuss.dto.report.*;
import com.discuss.discuss.dto.chat.ChatReportEvidenceDTO;
import com.discuss.discuss.entity.*;
import com.discuss.discuss.enums.*;
import com.discuss.discuss.exception.report.*;
import com.discuss.discuss.mapper.report.ReportMapper;
import com.discuss.discuss.mapper.page.PageMapper;
import com.discuss.discuss.repository.*;
import com.discuss.discuss.service.report.*;
import com.discuss.discuss.service.comment.CommentSupport;
import com.discuss.discuss.service.community.CommunitySupport;
import com.discuss.discuss.service.post.PostSupport;
import com.discuss.discuss.service.chat.ChatReportEvidenceService;
import com.discuss.discuss.service.user.UserService;
import com.discuss.discuss.service.notification.NotificationEvents;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.data.domain.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReportServiceTest {
    private final UserService users = mock(UserService.class);
    private final EntityManager entities = mock(EntityManager.class);
    private final PostSupport posts = mock(PostSupport.class);
    private final CommunitySupport communities = mock(CommunitySupport.class);
    private final CommentSupport comments = mock(CommentSupport.class);
    private final PostReportRepository postReports = mock(PostReportRepository.class);
    private final CommentReportRepository commentReports = mock(CommentReportRepository.class);
    private final CommunityReportRepository communityReports = mock(CommunityReportRepository.class);
    private final ChatMessageReportRepository chatReports = mock(ChatMessageReportRepository.class);
    private final ChatReportEvidenceService chat = mock(ChatReportEvidenceService.class);
    private final NotificationEvents events = mock(NotificationEvents.class);
    private final ReportService service = new ReportService(users, entities, new ReportSupport(), new ReportMapper(),
            posts, communities, comments, postReports, commentReports, communityReports, events, new PageMapper(), chatReports, chat);
    private final User reporter = User.builder().id(1L).username("alice").build();
    private final Community community = Community.builder().id(10L).name("java").build();
    private final Post post = Post.builder().id(10L).community(community).build();
    private final Comment comment = Comment.builder().id(10L).post(post).build();

    @ParameterizedTest
    @EnumSource(ReportTargetType.class)
    void createPersistsPendingReportForEachTargetAndQueuesNotification(ReportTargetType type) {
        prepareTarget(type, false);
        switch (type) {
            case POST -> when(postReports.saveAndFlush(any())).thenAnswer(c -> { PostReport r=c.getArgument(0); r.setId(20L); return r; });
            case COMMENT -> when(commentReports.saveAndFlush(any())).thenAnswer(c -> { CommentReport r=c.getArgument(0); r.setId(20L); return r; });
            case COMMUNITY -> when(communityReports.saveAndFlush(any())).thenAnswer(c -> { CommunityReport r=c.getArgument(0); r.setId(20L); return r; });
            case MESSAGE -> when(chatReports.saveAndFlush(any())).thenAnswer(c -> { ChatMessageReport r=c.getArgument(0); r.setId(20L); return r; });
        }
        var result = service.createReport(request(type));
        assertThat(result.targetType()).isEqualTo(type);
        assertThat(result.targetId()).isEqualTo(10L);
        assertThat(result.reporterUsername()).isEqualTo("alice");
        assertThat(result.status()).isEqualTo(ReportStatus.PENDING);
        assertThat(result.description()).isEqualTo("Details");
        verify(entities).lock(reporter, LockModeType.PESSIMISTIC_WRITE);
        verify(events).enqueueReportSubmittedNotification(1L, 20L, type, type == ReportTargetType.MESSAGE ? null : 10L);
    }

    @ParameterizedTest
    @EnumSource(ReportTargetType.class)
    void createRejectsDuplicatePendingReportWithoutSavingOrNotifying(ReportTargetType type) {
        prepareTarget(type, true);
        assertThatExceptionOfType(ReportException.class).isThrownBy(() -> service.createReport(request(type)))
                .extracting(ReportException::getError).isEqualTo(ReportErrorCode.DUPLICATE_PENDING_REPORT);
        verify(postReports, never()).saveAndFlush(any());
        verify(commentReports, never()).saveAndFlush(any());
        verify(communityReports, never()).saveAndFlush(any());
        verify(chatReports, never()).saveAndFlush(any());
        verifyNoInteractions(events);
    }

    @ParameterizedTest
    @EnumSource(ReportTargetType.class)
    void listMineRestrictsResultsToCurrentReporterAndRequestedStatus(ReportTargetType type) {
        when(users.getCurrentUser()).thenReturn(reporter);
        var pageable = PageRequest.of(0, 5);
        switch (type) {
            case POST -> when(postReports.findMine(1L, ReportStatus.PENDING, pageable)).thenReturn(Page.empty(pageable));
            case COMMENT -> when(commentReports.findMine(1L, ReportStatus.PENDING, pageable)).thenReturn(Page.empty(pageable));
            case COMMUNITY -> when(communityReports.findMine(1L, ReportStatus.PENDING, pageable)).thenReturn(Page.empty(pageable));
            case MESSAGE -> when(chatReports.mine(1L, ReportStatus.PENDING, pageable)).thenReturn(Page.empty(pageable));
        }
        var result = service.listMine(type, ReportStatus.PENDING, pageable);
        assertThat(result.getContent()).isEmpty();
        assertThat(result.getSize()).isEqualTo(5);
        assertThat(result.getTotalElements()).isZero();
    }

    private CreateReportRequestDTO request(ReportTargetType type) {
        return new CreateReportRequestDTO(type, 10L, ReportReason.OTHER, " Details ");
    }

    private void prepareTarget(ReportTargetType type, boolean duplicate) {
        when(users.getCurrentUser()).thenReturn(reporter);
        switch (type) {
            case POST -> {
                when(posts.findPublished(10L)).thenReturn(post);
                when(postReports.existsByPostIdAndUserIdAndStatus(10L, 1L, ReportStatus.PENDING)).thenReturn(duplicate);
            }
            case COMMENT -> {
                when(comments.findComment(10L)).thenReturn(comment);
                when(commentReports.existsByCommentIdAndReporterIdAndStatus(10L, 1L, ReportStatus.PENDING)).thenReturn(duplicate);
            }
            case COMMUNITY -> {
                when(communities.getCommunityById(10L)).thenReturn(community);
                when(communityReports.existsByCommunityIdAndUserIdAndStatus(10L, 1L, ReportStatus.PENDING)).thenReturn(duplicate);
            }
            case MESSAGE -> {
                when(chat.getMessageReportEvidence(10L, 1L)).thenReturn(new ChatReportEvidenceDTO("bob", "Evidence", 2));
                when(chatReports.existsByMessageIdAndReporterIdAndStatus(10L, 1L, ReportStatus.PENDING)).thenReturn(duplicate);
            }
        }
    }
}
