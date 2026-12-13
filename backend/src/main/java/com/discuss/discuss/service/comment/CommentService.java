package com.discuss.discuss.service.comment;

import com.discuss.discuss.dto.comment.*;
import com.discuss.discuss.entity.*;
import com.discuss.discuss.enums.*;
import com.discuss.discuss.exception.comment.CommentErrorCode;
import com.discuss.discuss.exception.comment.CommentException;
import com.discuss.discuss.repository.*;
import com.discuss.discuss.service.community.CommunityAuthorizationService;
import com.discuss.discuss.service.notification.NotificationEvents;
import com.discuss.discuss.service.post.PostSupport;
import com.discuss.discuss.service.user.UserService;
import com.discuss.discuss.utils.annotation.auth.HasRole;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
@Service
@RequiredArgsConstructor
@Transactional
public class CommentService {
    private final CommentSupport commentSupport;
    private final CommentRepository commentRepository;
    private final CommentVoteRepository voteRepository;
    private final CommentAttachmentRepository attachmentRepository;
    private final CommentReportRepository reportRepository;
    private final PostSupport postSupport;
    private final PostRepository postRepository;

    private final CommentAttachmentService attachmentService;
    private final UserService userService;
    private final CommunityAuthorizationService authorization;
    private final NotificationEvents notificationEvents;

    public CommentResponseDTO createComment(CreateCommentRequestDTO request) {
        return createComment(request, List.of());
    }

    public CommentResponseDTO createComment(CreateCommentRequestDTO request,
            List<MultipartFile> files) {
        attachmentService.validate(files);
        if ((request.content() == null || request.content().isBlank()) && files.isEmpty()) {
            throw new CommentException(CommentErrorCode.EMPTY_COMMENT);
        }
        if (request.content() != null && request.content().length() > 10000) {
            throw new CommentException(CommentErrorCode.CONTENT_TOO_LONG);
        }

        User user = userService.getCurrentUser();
        Post post = postRepository.lockById(request.postId())
                .orElseThrow(() -> commentSupport.notFound(CommentErrorCode.POST_NOT_FOUND));
        commentSupport.requireAvailablePost(post);
        authorization.requireCommentPermission(post.getCommunity(), user);

        Comment parent = null;
        if (request.parentId() != null) {
            parent = commentSupport.visibleComment(request.parentId());
            if (!Objects.equals(parent.getPost().getId(), post.getId())) {
                throw new CommentException(CommentErrorCode.PARENT_POST_MISMATCH);
            }
        }

        Comment comment = Comment.builder()
                .post(post)
                .user(user)
                .parentComment(parent)
                .content(request.content() == null ? "" : request.content().strip())
                .status(CommentStatus.VISIBLE).build();
        commentRepository.saveAndFlush(comment);
        attachmentService.store(comment, files);
        notificationEvents.enqueueCommentCreatedNotification(comment);
        CommentResponseDTO response = commentSupport.toResponse(comment, user);
        if (response != null) {
            long commentCount = postRepository.countComments(post.getId());
            notificationEvents.publishCommentCreated(post, commentCount, sanitizeForBroadcast(response));
        }
        return response;
    }
    public CommentResponseDTO updateComment(Long id, UpdateCommentRequestDTO request) {
        User user = userService.getCurrentUser();
        Comment comment = commentSupport.visibleComment(id);
        commentSupport.requireAvailablePost(comment.getPost());
        if (!Objects.equals(comment.getUser().getId(), user.getId())) {
            throw new CommentException(CommentErrorCode.COMMENT_EDIT_FORBIDDEN);
        }

        authorization.requireCommentPermission(comment.getPost().getCommunity(), user);

        if (request.removeAttachmentIds() != null && !request.removeAttachmentIds().isEmpty()) {
            attachmentRepository.deleteByCommentIdAndIdIn(comment.getId(), request.removeAttachmentIds());
            attachmentRepository.flush();
        }

        String content = request.content() == null ? "" : request.content().strip();
        if (content.isEmpty() && attachmentRepository.countByCommentId(comment.getId()) == 0) {
            throw new CommentException(CommentErrorCode.EMPTY_COMMENT);
        }

        comment.setContent(content);
        commentRepository.flush();
        CommentResponseDTO response = commentSupport.toResponse(comment, user);
        if (response != null) {
            long commentCount = postRepository.countComments(comment.getPost().getId());
            notificationEvents.publishCommentUpdated(comment.getPost(), commentCount, sanitizeForBroadcast(response));
        }
        return response;
    }
    /** Serializes vote changes on the comment, keeping PUT and DELETE idempotent. */
    public CommentResponseDTO vote(Long id, VoteType type) {
        User user = userService.getCurrentUser();

        Comment comment = commentSupport.visibleComment(id);
        commentSupport.requireAvailablePost(comment.getPost());
        postSupport.requireRead(comment.getPost(), user);
        CommentVote existing = voteRepository.findByCommentIdAndUserId(id, user.getId()).orElse(null);
        if (type == null) {
            if (existing != null) voteRepository.delete(existing);
        } else if (existing == null) {
            voteRepository.save(CommentVote.builder().comment(comment).user(user).voteType(type).build());
        } else {
            existing.setVoteType(type);
        }
        voteRepository.flush();
        CommentResponseDTO response = commentSupport.toResponse(comment, user);
        if (response != null) {
            notificationEvents.publishCommentVoted(comment.getPost(), comment.getId(), response.getVoteScore());
        }
        return response;
    }

    public void deleteComment(Long id) {
        User user = userService.getCurrentUser();
        Comment comment = commentSupport.visibleComment(id);
        if (!Objects.equals(comment.getUser().getId(), user.getId()) && user.getRole() != UserRole.ADMIN) {
            authorization.requireModeratorOrOwner(comment.getPost().getCommunity(), user);
        }
        markDeleted(comment);
    }

    @HasRole("ADMIN")
    public boolean deleteForAdmin(Long id) {
        Comment comment = commentRepository.lockById(id)
                .orElseThrow(() -> commentSupport.notFound(CommentErrorCode.COMMENT_NOT_FOUND));
        if (comment.getStatus() == CommentStatus.DELETED) return false;
        markDeleted(comment);
        return true;
    }

    private void markDeleted(Comment comment) {
        Post post = comment.getPost();
        Long rootId = comment.getId();

        List<List<Long>> levels = new ArrayList<>();
        List<Long> currentLevel = List.of(rootId);
        List<Long> allIds = new ArrayList<>();
        while (!currentLevel.isEmpty()) {
            levels.add(currentLevel);
            allIds.addAll(currentLevel);
            currentLevel = commentRepository.findByParentCommentIdIn(currentLevel).stream()
                    .map(Comment::getId)
                    .toList();
        }

        voteRepository.deleteByCommentIdIn(allIds);
        attachmentRepository.deleteByCommentIdIn(allIds);
        reportRepository.deleteByCommentIdIn(allIds);
        attachmentRepository.flush();

        Collections.reverse(levels);
        for (List<Long> levelIds : levels) {
            commentRepository.deleteAllByIdInBatch(levelIds);
        }
        commentRepository.flush();

        long commentCount = postRepository.countComments(post.getId());
        notificationEvents.publishCommentDeleted(post, rootId, commentCount);
    }

    private CommentResponseDTO sanitizeForBroadcast(CommentResponseDTO response) {
        return new CommentResponseDTO(
                response.getId(), response.getPostId(), response.getAuthorId(), response.getParentId(),
                response.getContent(), response.getStatus(), response.getCreatedAt(), response.getUpdatedAt(),
                response.getAuthor(), response.getAttachments(), response.getVoteScore(), null);
    }


    @Transactional(readOnly = true)
    @HasRole("ADMIN")
    public long countAll() {
        return commentRepository.count();
    }
}
