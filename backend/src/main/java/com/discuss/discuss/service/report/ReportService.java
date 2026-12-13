package com.discuss.discuss.service.report;

import com.discuss.discuss.dto.chat.ChatReportEvidenceDTO;
import com.discuss.discuss.dto.common.PageResponseDTO;
import com.discuss.discuss.dto.report.*;
import com.discuss.discuss.entity.*;
import com.discuss.discuss.enums.ReportStatus;
import com.discuss.discuss.enums.ReportTargetType;
import com.discuss.discuss.mapper.page.PageMapper;
import com.discuss.discuss.mapper.report.ReportMapper;
import com.discuss.discuss.repository.*;
import com.discuss.discuss.service.chat.ChatReportEvidenceService;
import com.discuss.discuss.service.comment.CommentSupport;
import com.discuss.discuss.service.community.CommunitySupport;
import com.discuss.discuss.service.notification.NotificationEvents;
import com.discuss.discuss.service.post.PostSupport;
import com.discuss.discuss.service.user.UserService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReportService {
    private final UserService userService;
    private final EntityManager entityManager;
    private final ReportSupport reportSupport;
    private final ReportMapper reportMapper;
    private final PostSupport postSupport;
    private final CommunitySupport communitySupport;
    private final CommentSupport commentSupport;
    private final PostReportRepository postReports;
    private final CommentReportRepository commentReports;
    private final CommunityReportRepository communityReports;
    private final NotificationEvents notificationEvents;
    private final PageMapper pageMapper;
    private final ChatMessageReportRepository chatReports;
    private final ChatReportEvidenceService chat;

    @Transactional(readOnly = true)
    public PageResponseDTO<MyReportResponseDTO> listMine(ReportTargetType type, ReportStatus status, Pageable pageable) {
        Long reporterId = userService.getCurrentUser().getId();
        return pageMapper.toResponse(switch (type) {
            case MESSAGE -> chatReports.mine(reporterId, status, pageable).map(reportMapper::toMyReport);
            case POST -> postReports.findMine(reporterId, status, pageable);
            case COMMENT -> commentReports.findMine(reporterId, status, pageable);
            case COMMUNITY -> communityReports.findMine(reporterId, status, pageable);
        });
    }

    @Transactional
    public ReportResponseDTO createReport(CreateReportRequestDTO request) {
        User reporter = userService.getCurrentUser();
        entityManager.lock(reporter, LockModeType.PESSIMISTIC_WRITE);
        String description = reportSupport.normalizeDescription(request.getDescription());

        return switch (request.getTargetType()) {
            case MESSAGE -> createMessageReport(request, reporter, description);
            case POST -> createPostReport(request, reporter, description);
            case COMMENT -> createCommentReport(request, reporter, description);
            case COMMUNITY -> createCommunityReport(request, reporter, description);
        };
    }

    private ReportResponseDTO createMessageReport(CreateReportRequestDTO request, User reporter, String description) {
        ChatReportEvidenceDTO evidence = chat.getMessageReportEvidence(request.getTargetId(), reporter.getId());
        reportSupport.checkDuplicate(chatReports.existsByMessageIdAndReporterIdAndStatus(
                request.getTargetId(), reporter.getId(), ReportStatus.PENDING));
        ChatMessageReport report = chatReports.saveAndFlush(ChatMessageReport.builder()
                .messageId(request.getTargetId()).reporter(reporter).reason(request.getReason().name())
                .senderUsername(evidence.getSenderUsername()).reportedText(evidence.getText()).attachmentCount(evidence.getAttachmentCount())
                .description(description).status(ReportStatus.PENDING).build());
        notificationEvents.enqueueReportSubmittedNotification(reporter.getId(), report.getId(), ReportTargetType.MESSAGE, null);
        return reportMapper.toResponse(report);
    }

    private ReportResponseDTO createPostReport(CreateReportRequestDTO request, User reporter, String description) {
        Post post = postSupport.findPublished(request.getTargetId());
        communitySupport.checkCommunity(post.getCommunity(), reporter);
        reportSupport.checkDuplicate(postReports.existsByPostIdAndUserIdAndStatus(
                post.getId(), reporter.getId(), ReportStatus.PENDING));

        PostReport report = PostReport.builder()
                .post(post)
                .user(reporter)
                .reason(request.getReason().name())
                .description(description)
                .status(ReportStatus.PENDING)
                .build();
        PostReport saved = postReports.saveAndFlush(report);
        notificationEvents.enqueueReportSubmittedNotification(reporter.getId(), saved.getId(), ReportTargetType.POST, post.getCommunity().getId());
        return reportMapper.toResponse(saved);
    }

    private ReportResponseDTO createCommentReport(CreateReportRequestDTO request, User reporter, String description) {
        Comment comment = commentSupport.findComment(request.getTargetId());
        commentSupport.requireAvailablePost(comment.getPost());
        communitySupport.checkCommunity(comment.getPost().getCommunity(), reporter);
        reportSupport.checkDuplicate(commentReports.existsByCommentIdAndReporterIdAndStatus(
                comment.getId(), reporter.getId(), ReportStatus.PENDING));

        CommentReport report = CommentReport.builder()
                .comment(comment)
                .reporter(reporter)
                .reason(request.getReason().name())
                .description(description)
                .status(ReportStatus.PENDING)
                .build();
        CommentReport saved = commentReports.saveAndFlush(report);
        notificationEvents.enqueueReportSubmittedNotification(reporter.getId(), saved.getId(), ReportTargetType.COMMENT,
                comment.getPost().getCommunity().getId());
        return reportMapper.toResponse(saved);
    }

    private ReportResponseDTO createCommunityReport(CreateReportRequestDTO request, User reporter, String description) {
        Community community = communitySupport.getCommunityById(request.getTargetId());
        communitySupport.checkCommunity(community, reporter);
        reportSupport.checkDuplicate(communityReports.existsByCommunityIdAndUserIdAndStatus(
                community.getId(), reporter.getId(), ReportStatus.PENDING));

        CommunityReport report = CommunityReport.builder()
                .community(community)
                .user(reporter)
                .reason(request.getReason().name())
                .description(description)
                .status(ReportStatus.PENDING)
                .build();
        CommunityReport saved = communityReports.saveAndFlush(report);
        notificationEvents.enqueueReportSubmittedNotification(reporter.getId(), saved.getId(), ReportTargetType.COMMUNITY, community.getId());
        return reportMapper.toResponse(saved);
    }

}
