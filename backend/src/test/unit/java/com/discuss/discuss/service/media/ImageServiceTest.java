package com.discuss.discuss.service.media;

import com.discuss.discuss.dto.media.StoredImageDTO;
import com.discuss.discuss.dto.media.StoredCommentImageDTO;
import com.discuss.discuss.exception.media.*;
import com.discuss.discuss.entity.*;
import com.discuss.discuss.enums.ImageKind;
import com.discuss.discuss.repository.*;
import com.discuss.discuss.service.media.*;
import com.discuss.discuss.service.community.CommunitySupport;
import com.discuss.discuss.service.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.util.Optional;
import java.util.List;
import java.util.function.Consumer;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class ImageServiceTest {
    private final MediaStorageService storage = mock(MediaStorageService.class);
    private final UserService users = mock(UserService.class);
    private final CommunitySupport communities = mock(CommunitySupport.class);
    private final UserProfileRepository profiles = mock(UserProfileRepository.class);
    private final CommunityInfoRepository info = mock(CommunityInfoRepository.class);
    private final ImageService service = new ImageService(storage, users, communities, profiles, info);
    private final MockMultipartFile file = new MockMultipartFile("file", new byte[]{1});
    private final User user = User.builder().id(1L).build();
    private final UserProfile profile = UserProfile.builder().user(user).build();
    private final CommunityInfo details = new CommunityInfo();

    @BeforeEach
    void beginSynchronization() { TransactionSynchronizationManager.initSynchronization(); }

    @AfterEach
    void clearSynchronization() { TransactionSynchronizationManager.clearSynchronization(); }

    @ParameterizedTest
    @EnumSource(value = ImageKind.class, names = {"AVATAR", "PROFILE_BANNER", "COMMUNITY_AVATAR", "COMMUNITY_BANNER"})
    void replacingImageKeepsOldObjectUntilCommitAndThenDeletesIt(ImageKind kind) {
        var prefix = kind.prefixFor(1L);
        replace(kind, prefix + "old.png", prefix + "new.png");
        verify(storage, never()).safeDelete(anyString());
        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
        verify(storage).safeDelete(prefix + "old.png");
        verify(storage, never()).safeDelete(prefix + "new.png");
    }

    @ParameterizedTest
    @EnumSource(value = ImageKind.class, names = {"AVATAR", "PROFILE_BANNER", "COMMUNITY_AVATAR", "COMMUNITY_BANNER"})
    void replacingImageDeletesNewObjectOnRollbackAndPreservesOldObject(ImageKind kind) {
        var prefix = kind.prefixFor(1L);
        replace(kind, prefix + "old.png", prefix + "new.png");
        TransactionSynchronizationManager.getSynchronizations()
                .forEach(s -> s.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));
        verify(storage).safeDelete(prefix + "new.png");
        verify(storage, never()).safeDelete(prefix + "old.png");
    }

    @Test
    void deletePostImageAfterCommitDefersObjectDeletionUntilCommitCallback() {
        service.deletePostImageAfterCommit("posts/1/image.png");
        verifyNoInteractions(storage);
        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
        verify(storage).safeDelete("posts/1/image.png");
    }

    @Test
    void storePostImageRegistersCleanupForAnUncommittedUpload() {
        var stored = new StoredImageDTO("posts/3/new.png", "url", "image/png", 1, 1, 1);
        when(storage.storePostImage(eq(3L), same(file), any())).thenAnswer(call -> {
            Consumer<String> reserve = call.getArgument(2);
            reserve.accept(stored.getObjectKey());
            return stored;
        });
        assertThat(service.storePostImage(3L, file)).isSameAs(stored);
        rollback();
        verify(storage).safeDelete("posts/3/new.png");
    }

    @Test
    void storePostVideoRegistersCleanupForAnUncommittedUpload() {
        var stored = new StoredImageDTO("posts/3/new.mp4", "url", "video/mp4", 0, 0, 1);
        when(storage.storePostVideo(eq(3L), same(file), any())).thenAnswer(call -> {
            Consumer<String> reserve = call.getArgument(2);
            reserve.accept(stored.getObjectKey());
            return stored;
        });
        assertThat(service.storePostVideo(3L, file)).isSameAs(stored);
        rollback();
        verify(storage).safeDelete("posts/3/new.mp4");
    }

    @Test
    void storeCommentImageRegistersCleanupForAnUncommittedUpload() {
        var stored = new StoredCommentImageDTO("comments/3/new", "photo.png", "image/png", 1);
        when(storage.storeCommentImage(eq(3L), same(file), any())).thenAnswer(call -> {
            Consumer<String> reserve = call.getArgument(2);
            reserve.accept(stored.getObjectKey());
            return stored;
        });
        assertThat(service.storeCommentImage(3L, file)).isSameAs(stored);
        rollback();
        verify(storage).safeDelete("comments/3/new");
    }

    @Test
    void storeCommentVideoRegistersCleanupForAnUncommittedUpload() {
        var stored = new StoredCommentImageDTO("comments/3/new.mp4", "clip.mp4", "video/mp4", 1);
        when(storage.storeCommentVideo(eq(3L), same(file), any())).thenAnswer(call -> {
            Consumer<String> reserve = call.getArgument(2);
            reserve.accept(stored.getObjectKey());
            return stored;
        });
        assertThat(service.storeCommentVideo(3L, file)).isSameAs(stored);
        rollback();
        verify(storage).safeDelete("comments/3/new.mp4");
    }

    @Test
    void storeChatImageRegistersCleanupForAnUncommittedUpload() {
        byte[] bytes = {1};
        var stored = new ImageService.StoredChatImage("chat/3/new.png", "photo.png", "image/png");
        when(storage.storeChatImage(eq(3L), same(bytes), eq("image/png"), eq("photo.png"), any())).thenAnswer(call -> {
            Consumer<String> reserve = call.getArgument(4);
            reserve.accept(stored.objectKey());
            return stored;
        });
        assertThat(service.storeChatImage(3L, bytes, "image/png", "photo.png")).isSameAs(stored);
        rollback();
        verify(storage).safeDelete("chat/3/new.png");
    }

    @Test
    void validateCommentMediaPreservesValidationErrorWithoutRegisteringCleanup() {
        var files = List.<org.springframework.web.multipart.MultipartFile>of(file);
        doThrow(new MediaException(MediaErrorCode.INVALID_IMAGE)).when(storage).validateCommentMedia(files);
        assertThatExceptionOfType(MediaException.class).isThrownBy(() -> service.validateCommentMedia(files))
                .extracting(MediaException::getError).isEqualTo(MediaErrorCode.INVALID_IMAGE);
        assertThat(TransactionSynchronizationManager.getSynchronizations()).isEmpty();
        verify(storage, never()).safeDelete(anyString());
    }

    private void rollback() {
        verify(storage, never()).safeDelete(anyString());
        TransactionSynchronizationManager.getSynchronizations()
                .forEach(s -> s.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));
    }

    private void replace(ImageKind kind, String oldKey, String newKey) {
        when(storage.store(kind, 1L, file)).thenReturn(new StoredImageDTO(newKey, "url", "image/png", 1, 1, 1));
        if (kind == ImageKind.AVATAR || kind == ImageKind.PROFILE_BANNER) {
            profile.setAvatar(oldKey);
            profile.setBanner(oldKey);
            when(users.getCurrentUser()).thenReturn(user);
            when(profiles.findByUser(user)).thenReturn(Optional.of(profile));
            if (kind == ImageKind.AVATAR) service.setAvatarForUser(file); else service.setBannerForUser(file);
            assertThat(kind == ImageKind.AVATAR ? profile.getAvatar() : profile.getBanner()).isEqualTo(newKey);
            verify(profiles).save(profile);
        } else {
            details.setAvatar(oldKey);
            details.setBanner(oldKey);
            when(communities.getCommunityByNameAndStatusActive("java"))
                    .thenReturn(Community.builder().id(1L).info(details).build());
            if (kind == ImageKind.COMMUNITY_AVATAR) service.setAvatarForCommunity("java", file);
            else service.setBannerForCommunity("java", file);
            assertThat(kind == ImageKind.COMMUNITY_AVATAR ? details.getAvatar() : details.getBanner()).isEqualTo(newKey);
            verify(info).save(details);
        }
    }
}
