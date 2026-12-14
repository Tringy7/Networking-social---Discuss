package com.discuss.discuss.service.comment;

import com.discuss.discuss.service.comment.*;

import com.discuss.discuss.dto.comment.UpdateCommentRequestDTO;
import com.discuss.discuss.dto.comment.CreateCommentRequestDTO;
import com.discuss.discuss.entity.*;
import com.discuss.discuss.enums.CommentStatus;
import com.discuss.discuss.enums.VoteType;
import com.discuss.discuss.enums.UserRole;
import com.discuss.discuss.exception.comment.*;
import com.discuss.discuss.repository.CommentAttachmentRepository;
import com.discuss.discuss.repository.CommentReportRepository;
import com.discuss.discuss.repository.CommentRepository;
import com.discuss.discuss.repository.CommentVoteRepository;
import com.discuss.discuss.repository.PostRepository;
import com.discuss.discuss.service.post.PostSupport;
import com.discuss.discuss.service.community.CommunityAuthorizationService;
import com.discuss.discuss.service.notification.NotificationEvents;
import com.discuss.discuss.exception.community.*;
import com.discuss.discuss.service.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {
    @Mock UserService users;
    @Mock CommentSupport support;
    @Mock CommentRepository repository;
    @Mock CommentVoteRepository votes;
    @Mock CommentAttachmentRepository attachmentRepository;
    @Mock CommentReportRepository reportRepository;
    @Mock PostRepository posts;
    @Mock PostSupport postSupport;
    @Mock CommentAttachmentService attachments;
    @Mock CommunityAuthorizationService authorization;
    @Mock NotificationEvents events;
    @InjectMocks CommentService comments;

    private final User author = User.builder().id(1L).build();
    private final Comment comment = Comment.builder().id(3L).user(author).post(new Post())
            .status(CommentStatus.VISIBLE).content("Original").build();

    @Test
    void rejectsEditingAnotherUsersComment() {
        when(users.getCurrentUser()).thenReturn(User.builder().id(2L).build());
        when(support.visibleComment(3L)).thenReturn(comment);

        assertThatExceptionOfType(CommentException.class)
                .isThrownBy(() -> comments.updateComment(3L, new UpdateCommentRequestDTO("New")))
                .extracting(CommentException::getError).isEqualTo(CommentErrorCode.COMMENT_EDIT_FORBIDDEN);
        assertThat(comment.getContent()).isEqualTo("Original");
        verifyNoInteractions(repository);
    }

    @Test
    void authorDeleteMarksCommentDeletedAndHidesItsContent() {
        when(users.getCurrentUser()).thenReturn(author);
        when(support.visibleComment(3L)).thenReturn(comment);
        when(repository.findByParentCommentIdIn(List.of(3L))).thenReturn(List.of());

        comments.deleteComment(3L);

        verify(votes).deleteByCommentIdIn(List.of(3L));
        verify(attachmentRepository).deleteByCommentIdIn(List.of(3L));
        verify(reportRepository).deleteByCommentIdIn(List.of(3L));
        verify(repository).deleteAllByIdInBatch(List.of(3L));
    }

    @Test
    void createPersistsTrimmedVisibleCommentAndEnqueuesNotification() {
        createContext();
        var request = new CreateCommentRequestDTO(5L, null, " Hello ");
        comments.createComment(request);
        verify(repository).saveAndFlush(argThat(c -> c.getUser() == author && c.getPost() == comment.getPost()
                && c.getContent().equals("Hello") && c.getStatus() == CommentStatus.VISIBLE
                && c.getParentComment() == null));
        verify(events).enqueueCommentCreatedNotification(any(Comment.class));
        verify(authorization).requireCommentPermission(comment.getPost().getCommunity(), author);
    }

    @Test
    void createReplyKeepsParentFromTheSamePost() {
        createContext();
        when(support.visibleComment(3L)).thenReturn(comment);
        comments.createComment(new CreateCommentRequestDTO(5L, 3L, "Reply"), List.of());
        verify(repository).saveAndFlush(argThat(c -> c.getParentComment() == comment));
    }

    @Test
    void createRejectsParentFromAnotherPostWithoutWriting() {
        createContext();
        var parent = Comment.builder().post(Post.builder().id(99L).build()).build();
        when(support.visibleComment(3L)).thenReturn(parent);
        assertError(() -> comments.createComment(new CreateCommentRequestDTO(5L, 3L, "Reply")),
                CommentErrorCode.PARENT_POST_MISMATCH);
        verifyNoInteractions(repository, events);
    }

    @Test
    void createRejectsBlankCommentWithoutAttachments() {
        assertError(() -> comments.createComment(new CreateCommentRequestDTO(5L, null, " ")),
                CommentErrorCode.EMPTY_COMMENT);
        verifyNoInteractions(repository, users, events);
    }

    @Test
    void createRejectsContentOverTenThousandCharacters() {
        assertError(() -> comments.createComment(new CreateCommentRequestDTO(5L, null, "x".repeat(10001))),
                CommentErrorCode.CONTENT_TOO_LONG);
        verifyNoInteractions(repository, users, events);
    }

    @Test
    void createAcceptsTenThousandCharacterBoundary() {
        createContext();
        comments.createComment(new CreateCommentRequestDTO(5L, null, "x".repeat(10000)));
        verify(repository).saveAndFlush(argThat(c -> c.getContent().length() == 10000));
    }

    @Test
    void createRejectsMissingPost() {
        when(users.getCurrentUser()).thenReturn(author);
        when(support.notFound(CommentErrorCode.POST_NOT_FOUND))
                .thenReturn(new CommentException(CommentErrorCode.POST_NOT_FOUND));
        assertError(() -> comments.createComment(new CreateCommentRequestDTO(5L, null, "Hello")),
                CommentErrorCode.POST_NOT_FOUND);
        verifyNoInteractions(repository, events);
    }

    @Test
    void updateChangesAuthorsContentAfterPermissionCheck() {
        existingContext();
        comments.updateComment(3L, new UpdateCommentRequestDTO(" Updated "));
        assertThat(comment.getContent()).isEqualTo("Updated");
        verify(authorization).requireCommentPermission(comment.getPost().getCommunity(), author);
        verify(repository).flush();
    }

    @ParameterizedTest
    @EnumSource(VoteType.class)
    void voteCreatesCurrentUsersVote(VoteType type) {
        existingContext();
        comments.vote(3L, type);
        verify(votes).save(argThat(v -> v.getUser() == author && v.getComment() == comment && v.getVoteType() == type));
        verify(postSupport).requireRead(comment.getPost(), author);
        verify(votes).flush();
    }

    @Test
    void voteChangesExistingVoteWithoutCreatingAnother() {
        existingContext();
        var existing = CommentVote.builder().voteType(VoteType.UP).build();
        when(votes.findByCommentIdAndUserId(3L, 1L)).thenReturn(Optional.of(existing));
        comments.vote(3L, VoteType.DOWN);
        assertThat(existing.getVoteType()).isEqualTo(VoteType.DOWN);
        verify(votes, never()).save(any());
    }

    @Test
    void voteWithNullRemovesCurrentUsersVote() {
        existingContext();
        var existing = new CommentVote();
        when(votes.findByCommentIdAndUserId(3L, 1L)).thenReturn(Optional.of(existing));
        comments.vote(3L, null);
        verify(votes).delete(existing);
    }

    @Test
    void deleteByNonAuthorRequiresModerationAndPreservesContentOnDenial() {
        when(users.getCurrentUser()).thenReturn(User.builder().id(9L).role(UserRole.USER).build());
        when(support.visibleComment(3L)).thenReturn(comment);
        doThrow(new CommunityException(CommunityErrorCode.MODERATOR_OR_OWNER_REQUIRED))
                .when(authorization).requireModeratorOrOwner(any(), any());
        assertThatThrownBy(() -> comments.deleteComment(3L)).isInstanceOf(CommunityException.class);
        assertThat(comment.getStatus()).isEqualTo(CommentStatus.VISIBLE);
        assertThat(comment.getContent()).isEqualTo("Original");
    }

    @Test
    void deleteForAdminHidesVisibleComment() {
        when(repository.lockById(3L)).thenReturn(Optional.of(comment));
        when(repository.findByParentCommentIdIn(List.of(3L))).thenReturn(List.of());
        assertThat(comments.deleteForAdmin(3L)).isTrue();
        verify(votes).deleteByCommentIdIn(List.of(3L));
        verify(attachmentRepository).deleteByCommentIdIn(List.of(3L));
        verify(reportRepository).deleteByCommentIdIn(List.of(3L));
        verify(repository).deleteAllByIdInBatch(List.of(3L));
    }

    @Test
    void deleteForAdminReturnsFalseForAlreadyDeletedComment() {
        comment.setStatus(CommentStatus.DELETED);
        when(repository.lockById(3L)).thenReturn(Optional.of(comment));
        assertThat(comments.deleteForAdmin(3L)).isFalse();
    }

    @Test
    void countAllReturnsRepositoryCount() {
        when(repository.count()).thenReturn(12L);
        assertThat(comments.countAll()).isEqualTo(12L);
    }

    private void createContext() {
        when(users.getCurrentUser()).thenReturn(author);
        comment.getPost().setId(5L);
        comment.getPost().setCommunity(new Community());
        when(posts.lockById(5L)).thenReturn(Optional.of(comment.getPost()));
    }

    private void existingContext() {
        when(users.getCurrentUser()).thenReturn(author);
        when(support.visibleComment(3L)).thenReturn(comment);
    }

    private void assertError(org.assertj.core.api.ThrowableAssert.ThrowingCallable action, CommentErrorCode error) {
        assertThatExceptionOfType(CommentException.class).isThrownBy(action)
                .extracting(CommentException::getError).isEqualTo(error);
    }
}
