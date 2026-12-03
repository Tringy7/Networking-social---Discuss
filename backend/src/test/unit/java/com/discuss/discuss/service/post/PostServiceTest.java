package com.discuss.discuss.service.post;

import com.discuss.discuss.service.post.*;

import com.discuss.discuss.entity.*;
import com.discuss.discuss.dto.post.*;
import com.discuss.discuss.enums.*;
import com.discuss.discuss.exception.post.*;
import com.discuss.discuss.repository.*;
import com.discuss.discuss.mapper.post.PostMapper;
import com.discuss.discuss.service.community.CommunitySupport;
import com.discuss.discuss.service.notification.NotificationEvents;
import com.discuss.discuss.exception.community.*;
import com.discuss.discuss.service.community.CommunityAuthorizationService;
import com.discuss.discuss.service.user.UserService;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.time.LocalDateTime;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {
    @Mock UserService users;
    @Mock PostSupport postSupport;
    @Mock CommunityAuthorizationService authorization;
    @Mock PostRepository repository;
    @Mock PostSaveRepository saves;
    @Mock PostVoteRepository votes;
    @Mock PostContentRepository contents;
    @Mock PostAttachmentService attachments;
    @Mock CommunitySupport communities;
    @Mock NotificationEvents events;
    @Mock PostMapper mapper;
    @InjectMocks PostService posts;

    private final User user = User.builder().id(1L).role(UserRole.USER).build();
    private final Community community = Community.builder().id(2L).status(CommunityStatus.ACTIVE).build();
    private final Post post = Post.builder().id(3L).user(user).community(community)
            .status(PostStatus.PUBLISHED).type(PostType.TEXT).isPinned(false).build();

    void loadPublishedPost() {
        when(users.getCurrentUser()).thenReturn(user);
        when(postSupport.lockPublished(3L)).thenReturn(post);
    }

    @Test
    void pinsAndUnpinsAfterCheckingReadAndModerationPermissions() {
        loadPublishedPost();
        posts.setPinned(3L, true);
        assertThat(post.getIsPinned()).isTrue();
        posts.setPinned(3L, false);
        assertThat(post.getIsPinned()).isFalse();

        var calls = inOrder(postSupport, authorization);
        calls.verify(postSupport).requireRead(post, user);
        calls.verify(authorization).requireModeratorOrOwner(community, user);
        calls.verify(postSupport).requireRead(post, user);
        calls.verify(authorization).requireModeratorOrOwner(community, user);
    }

    @Test
    void deniedModeratorPermissionLeavesPostUnchanged() {
        loadPublishedPost();
        doThrow(new CommunityException(CommunityErrorCode.MODERATOR_OR_OWNER_REQUIRED))
                .when(authorization).requireModeratorOrOwner(community, user);

        assertThatThrownBy(() -> posts.setPinned(3L, true)).isInstanceOf(CommunityException.class);
        assertThat(post.getIsPinned()).isFalse();
    }

    @Test
    void createPostPublishesTrimmedTitleAndQueuesNotification() {
        var request = request();
        when(users.getCurrentUser()).thenReturn(user);
        when(communities.getCommunityByNameAndStatusActive("java")).thenReturn(community);
        when(repository.saveAndFlush(any())).thenReturn(post);
        when(attachments.saveAttachments(post, request)).thenReturn(List.of());
        var response = mock(PostResponseDTO.class);
        when(mapper.toResponse(eq(post), any(PostContent.class), eq(List.of()), eq(0L), eq(0L), isNull(), isNull()))
                .thenReturn(response);

        assertThat(posts.createPost(request, List.of())).isSameAs(response);

        verify(authorization).requireMembership(community, user);
        verify(contents).save(argThat(c -> c.getPost() == post && c.getTitle().equals("Title")
                && c.getContent().equals("Body")));
        verify(events).enqueuePostCreatedNotification(post);
    }

    @Test
    void createPostRejectsEmptyContentBeforeWriting() {
        var request = request();
        request.setContent(" ");
        assertError(() -> posts.createPost(request, List.of()), PostErrorCode.EMPTY_POST);
        verifyNoInteractions(repository, contents, events, users);
    }

    @ParameterizedTest
    @EnumSource(value = PostType.class, mode = EnumSource.Mode.EXCLUDE, names = "TEXT")
    void createPostRejectsUnsupportedTypes(PostType type) {
        var request = request();
        request.setType(type);
        assertError(() -> posts.createPost(request, List.of()), PostErrorCode.UNSUPPORTED_POST_TYPE);
        verifyNoInteractions(repository, events);
    }

    @Test
    void createPostStopsBeforeSavingWhenMembershipIsDenied() {
        when(users.getCurrentUser()).thenReturn(user);
        when(communities.getCommunityByNameAndStatusActive("java")).thenReturn(community);
        doThrow(new CommunityException(CommunityErrorCode.ACTIVE_MEMBERSHIP_REQUIRED))
                .when(authorization).requireMembership(community, user);
        assertThatThrownBy(() -> posts.createPost(request(), List.of())).isInstanceOf(CommunityException.class);
        verifyNoInteractions(repository, contents, attachments, events);
    }

    @Test
    void updatePostPreservesCommunityAndUpdatesContentAndAttachments() {
        var request = request();
        var content = PostContent.builder().post(post).title("Old").content("Old").build();
        when(users.getCurrentUser()).thenReturn(user);
        when(postSupport.findPublished(3L)).thenReturn(post);
        when(communities.getCommunityByNameAndStatusActive("java")).thenReturn(community);
        when(attachments.findAttachments(3L)).thenReturn(List.of());
        when(postSupport.findContent(post)).thenReturn(content);
        when(attachments.replaceAttachments(post, request, List.of())).thenReturn(List.of());
        posts.updatePost(3L, request, List.of());
        assertThat(content.getTitle()).isEqualTo("Title");
        assertThat(content.getContent()).isEqualTo("Body");
        assertThat(post.getUpdatedAt()).isNotNull();
        verify(postSupport).requireAuthor(post, user);
        verify(authorization).requireMembership(community, user);
        verifyNoInteractions(events);
    }

    @Test
    void updatePostRejectsCommunityChangeBeforeTouchingAttachments() {
        when(users.getCurrentUser()).thenReturn(user);
        when(postSupport.findPublished(3L)).thenReturn(post);
        when(communities.getCommunityByNameAndStatusActive("java"))
                .thenReturn(Community.builder().id(99L).build());
        assertError(() -> posts.updatePost(3L, request(), List.of()), PostErrorCode.COMMUNITY_CHANGE_NOT_ALLOWED);
        verifyNoInteractions(attachments, contents, events);
        assertThat(post.getCommunity()).isSameAs(community);
    }

    @Test
    void deletePostByAuthorCreatesPersonalTrashEntry() {
        loadPublishedPost();
        posts.deletePost(3L);
        assertThat(post.getStatus()).isEqualTo(PostStatus.DELETED);
        assertThat(post.getDeletedByUserId()).isEqualTo(1L);
        assertThat(post.getDeletedAt()).isNotNull();
        assertThat(post.getStatusBeforeModerationRemoval()).isNull();
        verifyNoInteractions(authorization);
    }

    @Test
    void deletePostByModeratorRecordsThePreviousStatus() {
        loadPublishedPost();
        post.setUser(User.builder().id(9L).build());
        posts.deletePost(3L);
        assertThat(post.getStatusBeforeModerationRemoval()).isEqualTo(PostStatus.PUBLISHED);
        assertThat(post.getStatus()).isEqualTo(PostStatus.DELETED);
        verify(authorization).requireModeratorOrOwner(community, user);
    }

    @Test
    void deletePostDeniedModeratorPermissionLeavesPublishedPostUnchanged() {
        loadPublishedPost();
        post.setUser(User.builder().id(9L).build());
        doThrow(new CommunityException(CommunityErrorCode.MODERATOR_OR_OWNER_REQUIRED))
                .when(authorization).requireModeratorOrOwner(community, user);
        assertThatThrownBy(() -> posts.deletePost(3L)).isInstanceOf(CommunityException.class);
        assertThat(post.getStatus()).isEqualTo(PostStatus.PUBLISHED);
        assertThat(post.getDeletedAt()).isNull();
    }

    @Test
    void restorePostRestoresEligibleAuthorsTrashAndClearsDeletionMetadata() {
        when(users.getCurrentUser()).thenReturn(user);
        post.setStatus(PostStatus.DELETED);
        post.setDeletedAt(LocalDateTime.now());
        post.setDeletedByUserId(1L);
        when(repository.lockById(3L)).thenReturn(Optional.of(post));
        when(postSupport.canRestore(post, user)).thenReturn(true);
        posts.restorePost(3L);
        assertThat(post.getStatus()).isEqualTo(PostStatus.PUBLISHED);
        assertThat(post.getDeletedAt()).isNull();
        assertThat(post.getDeletedByUserId()).isNull();
        verify(authorization).requireMembership(community, user);
    }

    @Test
    void restorePostRejectsIneligibleUserWithoutChangingTrash() {
        when(users.getCurrentUser()).thenReturn(user);
        post.setStatus(PostStatus.DELETED);
        when(repository.lockById(3L)).thenReturn(Optional.of(post));
        when(postSupport.notFound()).thenReturn(new PostException(PostErrorCode.POST_NOT_FOUND));
        assertError(() -> posts.restorePost(3L), PostErrorCode.POST_NOT_FOUND);
        assertThat(post.getStatus()).isEqualTo(PostStatus.DELETED);
        verifyNoInteractions(authorization);
    }

    @Test
    void deleteForAdminMarksModerationRemoval() {
        when(users.getCurrentUser()).thenReturn(user);
        when(repository.lockById(3L)).thenReturn(Optional.of(post));
        posts.deleteForAdmin(3L);
        assertThat(post.getStatus()).isEqualTo(PostStatus.DELETED);
        assertThat(post.getStatusBeforeModerationRemoval()).isEqualTo(PostStatus.PUBLISHED);
        assertThat(post.getDeletedByUserId()).isEqualTo(1L);
    }

    @Test
    void deleteForAdminDoesNotOverwriteExistingTrashMetadata() {
        when(users.getCurrentUser()).thenReturn(user);
        post.setStatus(PostStatus.DELETED);
        post.setDeletedByUserId(9L);
        when(repository.lockById(3L)).thenReturn(Optional.of(post));
        posts.deleteForAdmin(3L);
        assertThat(post.getDeletedByUserId()).isEqualTo(9L);
    }

    @Test
    void restoreForAdminRestoresTheStateBeforeModerationRemoval() {
        when(repository.lockById(3L)).thenReturn(Optional.of(post));
        post.setStatus(PostStatus.DELETED);
        post.setStatusBeforeModerationRemoval(PostStatus.PUBLISHED);
        post.setDeletedByUserId(99L);
        when(users.getCurrentUser()).thenReturn(user);
        posts.restoreForAdmin(3L);
        assertThat(post.getStatus()).isEqualTo(PostStatus.PUBLISHED);
        assertThat(post.getStatusBeforeModerationRemoval()).isNull();
        assertThat(post.getDeletedByUserId()).isNull();
    }

    @Test
    void restoreForAdminRejectsRemovalFromInactiveCommunity() {
        when(repository.lockById(3L)).thenReturn(Optional.of(post));
        post.setStatus(PostStatus.DELETED);
        post.setStatusBeforeModerationRemoval(PostStatus.PUBLISHED);
        community.setStatus(CommunityStatus.BANED);
        assertError(() -> posts.restoreForAdmin(3L), PostErrorCode.POST_RESTORE_COMMUNITY_INACTIVE);
        assertThat(post.getStatus()).isEqualTo(PostStatus.DELETED);
    }

    @Test
    void restoreForAdminRejectsOrdinaryPublishedPost() {
        when(repository.lockById(3L)).thenReturn(Optional.of(post));
        assertError(() -> posts.restoreForAdmin(3L), PostErrorCode.POST_RESTORE_NOT_ALLOWED);
    }

    @ParameterizedTest
    @EnumSource(VoteType.class)
    void voteCreatesCurrentUsersFirstVote(VoteType type) {
        loadPublishedPost();
        posts.vote(3L, type);
        verify(votes).save(argThat(v -> v.getUser() == user && v.getPost() == post && v.getVoteType() == type));
        verify(postSupport).requireRead(post, user);
        verify(votes).flush();
    }

    @Test
    void voteChangesExistingVoteWithoutInsertingDuplicate() {
        loadPublishedPost();
        var existing = PostVote.builder().voteType(VoteType.UP).build();
        when(votes.findByPostIdAndUserId(3L, 1L)).thenReturn(Optional.of(existing));
        posts.vote(3L, VoteType.DOWN);
        assertThat(existing.getVoteType()).isEqualTo(VoteType.DOWN);
        verify(votes, never()).save(any());
    }

    @Test
    void voteWithNullDeletesExistingVote() {
        loadPublishedPost();
        var existing = new PostVote();
        when(votes.findByPostIdAndUserId(3L, 1L)).thenReturn(Optional.of(existing));
        posts.vote(3L, null);
        verify(votes).delete(existing);
        verify(votes, never()).save(any());
    }

    @Test
    void voteWithNullIsIdempotentWhenNoVoteExists() {
        loadPublishedPost();
        posts.vote(3L, null);
        verify(votes, never()).delete(any());
        verify(votes, never()).save(any());
        verify(votes).flush();
    }

    @Test
    void savePostCreatesSavedEntryForCurrentUser() {
        loadPublishedPost();
        posts.savePost(3L, true);
        verify(saves).save(argThat(s -> s.getUser() == user && s.getPost() == post));
        verify(saves).flush();
    }

    @Test
    void savePostDoesNotDuplicateExistingSavedEntry() {
        loadPublishedPost();
        when(saves.findByPostIdAndUserId(3L, 1L)).thenReturn(Optional.of(new PostSave()));
        posts.savePost(3L, true);
        verify(saves, never()).save(any());
        verify(saves, never()).delete(any());
    }

    @Test
    void savePostFalseRemovesExistingSavedEntry() {
        loadPublishedPost();
        var existing = new PostSave();
        when(saves.findByPostIdAndUserId(3L, 1L)).thenReturn(Optional.of(existing));
        posts.savePost(3L, false);
        verify(saves).delete(existing);
    }

    private CreatePostRequestDTO request() {
        var request = new CreatePostRequestDTO();
        request.setCommunityName("java");
        request.setTitle(" Title ");
        request.setContent("Body");
        request.setType(PostType.TEXT);
        return request;
    }

    private void assertError(org.assertj.core.api.ThrowableAssert.ThrowingCallable action, PostErrorCode error) {
        assertThatExceptionOfType(PostException.class).isThrownBy(action)
                .extracting(PostException::getError).isEqualTo(error);
    }
}
