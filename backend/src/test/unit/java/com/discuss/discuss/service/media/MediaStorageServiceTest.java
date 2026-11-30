package com.discuss.discuss.service.media;

import com.discuss.discuss.service.media.*;

import com.discuss.discuss.enums.ImageKind;
import com.discuss.discuss.exception.media.*;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.function.Consumer;
import java.util.List;
import java.nio.ByteBuffer;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class MediaStorageServiceTest {
    private final ImageProcessingService processor = new ImageProcessingService(10485760, 40000000, 0.85f, 0.8f, 1);
    private final MinioService minio = mock(MinioService.class);
    private final MediaStorageService media = new MediaStorageService(processor, minio);

    @Test
    void rejectsVideoWithoutMp4HeaderBeforeUploading() {
        var invalid = new MockMultipartFile("files", "invalid.mp4", "video/mp4", new byte[]{1, 2, 3});

        assertThatThrownBy(() -> media.storePostVideo(1L, invalid, key -> {}))
                .isInstanceOf(MediaException.class)
                .extracting(error -> ((MediaException) error).getError())
                .isEqualTo(MediaErrorCode.INVALID_VIDEO);
        verifyNoInteractions(minio);
    }

    @Test
    void resizesAvatarAndUsesRealImageFormatForObjectKey() throws IOException {
        var image = media.store(ImageKind.AVATAR, 1L, png("photo.jpg", 512, 300));

        assertThat(image.getObjectKey()).startsWith("profiles/1/avatar/").endsWith(".png");
        assertThat(image.getContentType()).isEqualTo("image/png");
        assertThat(image.getWidth()).isEqualTo(256);
        assertThat(image.getHeight()).isEqualTo(256);
        verify(minio).upload(eq(image.getObjectKey()), any(byte[].class), eq("image/png"));
    }

    @Test
    void reservesCommentObjectBeforeUploadAndMarksItPrivate() throws IOException {
        @SuppressWarnings("unchecked")
        Consumer<String> reserve = mock(Consumer.class);

        var image = media.storeCommentImage(7L, png("../photo.png", 32, 16), reserve);

        assertThat(image.getFileName()).isEqualTo("photo.png");
        assertThat(image.getObjectKey()).startsWith("comments/7/");
        var calls = inOrder(reserve, minio);
        calls.verify(reserve).accept(image.getObjectKey());
        calls.verify(minio).upload(eq(image.getObjectKey()), any(byte[].class), eq("image/png"),
                eq(Map.of("Cache-Control", "private, no-store")));
    }

    @Test
    void rejectsCorruptImageBeforeCallingStorage() {
        var invalid = new MockMultipartFile("file", "fake.png", "image/png", new byte[]{1, 2, 3});
        assertThatExceptionOfType(MediaException.class)
                .isThrownBy(() -> media.storeCommentImage(7L, invalid, key -> {}))
                .extracting(MediaException::getError).isEqualTo(MediaErrorCode.INVALID_IMAGE);
        verifyNoInteractions(minio);
    }

    @Test
    void storePostImageReservesObjectBeforeUploadAndUsesPostPrefix() throws IOException {
        @SuppressWarnings("unchecked")
        Consumer<String> reserve = mock(Consumer.class);
        var stored = media.storePostImage(7L, png("photo.png", 32, 16), reserve);
        assertThat(stored.getObjectKey()).startsWith("posts/7/").endsWith(".png");
        var order = inOrder(reserve, minio);
        order.verify(reserve).accept(stored.getObjectKey());
        order.verify(minio).upload(eq(stored.getObjectKey()), any(byte[].class), eq("image/png"));
    }

    @Test
    void validateCommentMediaRejectsEmptyVideoWithoutCallingStorage() {
        var empty = new MockMultipartFile("files", "empty.mp4", "video/mp4", new byte[0]);
        assertThatExceptionOfType(MediaException.class).isThrownBy(() -> media.validateCommentMedia(List.of(empty)))
                .extracting(MediaException::getError).isEqualTo(MediaErrorCode.EMPTY_FILE);
        verifyNoInteractions(minio);
    }

    @Test
    void storeCommentVideoAcceptsFileTypeBoxAndUsesPrivateHeaders() {
        byte[] header = ByteBuffer.allocate(16).putInt(16).put(new byte[]{'f', 't', 'y', 'p'}).putLong(0).array();
        var file = new MockMultipartFile("files", "../clip.mp4", "video/mp4", header);
        var stored = media.storeCommentVideo(7L, file, key -> {});
        assertThat(stored.getObjectKey()).startsWith("comments/7/").endsWith(".mp4");
        assertThat(stored.getFileName()).isEqualTo("clip.mp4");
        assertThat(stored.getContentType()).isEqualTo("video/mp4");
        verify(minio).upload(stored.getObjectKey(), header, "video/mp4", Map.of("Cache-Control", "private, no-store"));
    }

    @Test
    void storeChatImageUsesPrivateCacheAndInlineContentDisposition() throws IOException {
        var file = png("photo.png", 32, 16);
        var result = media.storeChatImage(7L, file.getBytes(), "image/png", "photo.png", key -> {});
        assertThat(result.objectKey()).endsWith(".png");
        assertThat(result.filename()).isEqualTo("photo.png");
        verify(minio).upload(eq(result.objectKey()), any(byte[].class), eq("image/png"),
                argThat(headers -> headers.get("Cache-Control").equals("private, no-store")
                        && headers.get("Content-Disposition").startsWith("inline;")));
    }

    @Test
    void safeDeleteAttemptsObjectRemovalAndToleratesStorageFailure() {
        doThrow(new IllegalStateException("storage offline")).when(minio).deleteFile("old-key");
        assertThatCode(() -> media.safeDelete("old-key")).doesNotThrowAnyException();
        verify(minio).deleteFile("old-key");
    }

    @Test
    void storePostImageTranslatesUploadFailureAfterReservingObject() throws IOException {
        @SuppressWarnings("unchecked")
        Consumer<String> reserve = mock(Consumer.class);
        doThrow(new IllegalStateException("storage offline")).when(minio).upload(anyString(), any(byte[].class), anyString());
        var file = png("photo.png", 32, 16);
        assertThatExceptionOfType(MediaException.class).isThrownBy(() -> media.storePostImage(7L, file, reserve))
                .extracting(MediaException::getError).isEqualTo(MediaErrorCode.STORAGE_UPLOAD_FAILED);
        verify(reserve).accept(startsWith("posts/7/"));
    }

    private static MockMultipartFile png(String filename, int width, int height) throws IOException {
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB), "png", bytes);
        return new MockMultipartFile("file", filename, "image/png", bytes.toByteArray());
    }
}
