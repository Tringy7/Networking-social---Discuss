package com.discuss.discuss.service.post;

import com.discuss.discuss.service.post.*;

import com.discuss.discuss.dto.post.CreatePostRequestDTO;
import com.discuss.discuss.dto.post.PostMediaDTO;
import com.discuss.discuss.dto.media.StoredImageDTO;
import com.discuss.discuss.entity.Post;
import com.discuss.discuss.entity.PostMedia;
import com.discuss.discuss.enums.MediaType;
import com.discuss.discuss.exception.post.PostErrorCode;
import com.discuss.discuss.exception.post.PostException;
import com.discuss.discuss.repository.PostMediaRepository;
import com.discuss.discuss.service.media.ImageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class PostAttachmentServiceTest {
    private final PostMediaRepository repository = mock(PostMediaRepository.class);
    private final ImageService images = mock(ImageService.class);
    private final PostAttachmentService attachments = new PostAttachmentService(repository, images);

    @Test
    void acceptsOwnedPhotoReferencesAndTheirMarkdownTokens() {
        attachments.validateMedia(request("![photo](post-image:posts/1/a.png)", image("posts/1/a.png", null)),
                List.of(), Set.of("posts/1/a.png"));
    }

    @Test
    void rejectsAnExistingPhotoFromAnotherPost() {
        assertThatExceptionOfType(PostException.class)
                .isThrownBy(() -> attachments.validateMedia(request("", image("posts/2/a.png", null)),
                        List.of(), Set.of("posts/1/a.png")))
                .extracting(PostException::getError).isEqualTo(PostErrorCode.INVALID_MEDIA);
    }

    @Test
    void rejectsUnmappedMarkdownImageAndDuplicateFileIndex() {
        assertThatExceptionOfType(PostException.class)
                .isThrownBy(() -> attachments.validateMedia(request("post-image:local/missing"), List.of(), Set.of()))
                .extracting(PostException::getError).isEqualTo(PostErrorCode.MARKDOWN_MEDIA_MISSING);

        var file = new MockMultipartFile("files", new byte[]{1});
        assertThatExceptionOfType(PostException.class)
                .isThrownBy(() -> attachments.validateMedia(
                        request("", image("local/first", 0), image("local/second", 0)), List.of(file), Set.of()))
                .extracting(PostException::getError).isEqualTo(PostErrorCode.INVALID_MEDIA);
    }

    @Test
    void findAttachmentsReturnsRepositoryDisplayOrder() {
        var media = PostMedia.builder().objectKey("posts/1/a.png").build();
        when(repository.findByPostIdOrderByDisplayOrderAsc(1L)).thenReturn(List.of(media));
        assertThat(attachments.findAttachments(1L)).containsExactly(media);
    }

    @ParameterizedTest
    @EnumSource(value = MediaType.class, names = {"IMAGE", "VIDEO"})
    void storeNewImagesReplacesLocalMediaReferenceWithStoredKey(MediaType type) {
        var post = Post.builder().id(1L).build();
        var media = image("local/file", 0);
        media.setType(type);
        var request = request("post-image:local/file", media);
        var file = new MockMultipartFile("files", new byte[]{1});
        var stored = new StoredImageDTO("posts/1/file", "url", "type", 1, 1, 1);
        if (type == MediaType.IMAGE) when(images.storePostImage(1L, file)).thenReturn(stored);
        else when(images.storePostVideo(1L, file)).thenReturn(stored);
        attachments.storeNewImages(post, request, List.of(file));
        assertThat(media.getObjectKey()).isEqualTo("posts/1/file");
        assertThat(media.getFileIndex()).isNull();
        assertThat(request.getContent()).isEqualTo("post-image:posts/1/file");
    }

    @Test
    void saveAttachmentsPersistsRequestOrderAndCaptions() {
        var first = image("posts/1/a", null);
        first.setCaption("First");
        var second = image("posts/1/b", null);
        var post = Post.builder().id(1L).build();
        when(repository.saveAll(any())).thenAnswer(c -> c.getArgument(0));
        var result = attachments.saveAttachments(post, request("", first, second));
        assertThat(result).extracting(PostMedia::getObjectKey).containsExactly("posts/1/a", "posts/1/b");
        assertThat(result).extracting(PostMedia::getDisplayOrder).containsExactly(0, 1);
        assertThat(result.get(0).getCaption()).isEqualTo("First");
        assertThat(result.get(0).getPost()).isSameAs(post);
    }

    @Test
    void saveAttachmentsRejectsObjectAlreadyReferencedByAnotherAttachment() {
        when(repository.existsByObjectKey("posts/2/a")).thenReturn(true);
        assertThatExceptionOfType(PostException.class)
                .isThrownBy(() -> attachments.saveAttachments(new Post(), request("", image("posts/2/a", null))))
                .extracting(PostException::getError).isEqualTo(PostErrorCode.DUPLICATE_MEDIA);
        verify(repository, never()).saveAll(any());
    }

    @Test
    void replaceAttachmentsSchedulesDeletionOnlyForRemovedObjects() {
        var post = Post.builder().id(1L).build();
        var previous = List.of(PostMedia.builder().objectKey("posts/1/keep").build(),
                PostMedia.builder().objectKey("posts/1/remove").build());
        when(repository.saveAll(any())).thenAnswer(c -> c.getArgument(0));
        var result = attachments.replaceAttachments(post, request("", image("posts/1/keep", null)), previous);
        assertThat(result).singleElement().satisfies(m -> assertThat(m.getObjectKey()).isEqualTo("posts/1/keep"));
        verify(repository).deleteByPostId(1L);
        verify(images).deletePostImageAfterCommit("posts/1/remove");
        verify(images, never()).deletePostImageAfterCommit("posts/1/keep");
    }

    private static CreatePostRequestDTO request(String content, PostMediaDTO... media) {
        var request = new CreatePostRequestDTO();
        request.setContent(content);
        request.setMedia(List.of(media));
        return request;
    }

    private static PostMediaDTO image(String key, Integer fileIndex) {
        var image = new PostMediaDTO();
        image.setType(MediaType.IMAGE);
        image.setObjectKey(key);
        image.setFileIndex(fileIndex);
        return image;
    }
}
