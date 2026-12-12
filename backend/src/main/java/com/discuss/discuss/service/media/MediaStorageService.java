package com.discuss.discuss.service.media;

import com.discuss.discuss.dto.media.StoredCommentImageDTO;
import com.discuss.discuss.dto.media.StoredImageDTO;
import com.discuss.discuss.enums.ImageKind;
import com.discuss.discuss.exception.media.MediaErrorCode;
import com.discuss.discuss.exception.media.MediaException;
import com.discuss.discuss.service.media.ImageProcessingService.Processed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ContentDisposition;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
@Slf4j
public class MediaStorageService {

    /** Content type thực tế của byte đầu ra -> phần mở rộng của object key. */
    private static final Map<String, String> EXTENSIONS = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp"
    );

    /** Ảnh comment là private, không cho cache. */
    private static final Map<String, String> PRIVATE_HEADERS = Map.of("Cache-Control", "private, no-store");

    private final ImageProcessingService imageProcessor;
    private final MinioService minioService;

    // ------------------------------------------------------------------ public API

    /** Lưu một ảnh. ownerId là userId / communityId / postId tùy kind. */
    public StoredImageDTO store(ImageKind kind, Object ownerId, MultipartFile file) {
        return upload(file, kind, kind.prefixFor(ownerId), key -> {});
    }

    public StoredImageDTO storePostImage(Long postId, MultipartFile file, Consumer<String> reserve) {
        return upload(file, ImageKind.POST, ImageKind.POST.prefixFor(postId), reserve);
    }

    public StoredImageDTO storePostVideo(Long postId, MultipartFile file, Consumer<String> reserve) {
        byte[] data = readMp4(file);
        String key = ImageKind.POST.prefixFor(postId) + UUID.randomUUID() + ".mp4";
        putObject(key, data, "video/mp4", Map.of(), reserve);
        return new StoredImageDTO(key, minioService.buildFileUrl(key), "video/mp4", 0, 0, data.length);
    }

    private byte[] readMp4(MultipartFile file) {
        validateVideoSize(file);
        if (!"video/mp4".equalsIgnoreCase(file.getContentType())) {
            throw new MediaException(MediaErrorCode.INVALID_VIDEO);
        }

        final byte[] data;
        try {
            data = file.getBytes();
        } catch (IOException ex) {
            throw new MediaException(MediaErrorCode.INVALID_VIDEO);
        }

        // An MP4 starts with an ISO Base Media file type box.
        if (data.length < 16 || data[4] != 'f' || data[5] != 't' || data[6] != 'y' || data[7] != 'p') {
            throw new MediaException(MediaErrorCode.INVALID_VIDEO);
        }
        int boxSize = ByteBuffer.wrap(data).getInt();
        if (boxSize < 16 || boxSize > data.length) throw new MediaException(MediaErrorCode.INVALID_VIDEO);

        return data;
    }

    private void validateVideoSize(MultipartFile file) {
        if (file.isEmpty()) throw new MediaException(MediaErrorCode.EMPTY_FILE);
        if (file.getSize() > 10 * 1024 * 1024) throw new MediaException(MediaErrorCode.FILE_TOO_LARGE);
    }

    public void validateCommentMedia(List<MultipartFile> files) {
        for (MultipartFile file : files) {
            if ("video/mp4".equalsIgnoreCase(file.getContentType())) validateVideoSize(file);
            else imageProcessor.validateCommentImages(List.of(file));
        }
    }

    public StoredCommentImageDTO storeCommentVideo(Long commentId, MultipartFile file, Consumer<String> reserve) {
        byte[] data = readMp4(file);
        String key = "comments/" + commentId + "/" + UUID.randomUUID() + ".mp4";
        putObject(key, data, "video/mp4", PRIVATE_HEADERS, reserve);
        return new StoredCommentImageDTO(key, sanitizeFileName(file.getOriginalFilename()), "video/mp4", data.length);
    }

    /** Lưu ảnh comment. reserve(key) được gọi TRƯỚC khi ghi byte để upload bị gián đoạn vẫn dọn được. */
    public StoredCommentImageDTO storeCommentImage(Long commentId, MultipartFile file, Consumer<String> reserve) {
        Processed processed = imageProcessor.processComment(file);

        String key = "comments/" + commentId + "/" + UUID.randomUUID();
        putObject(key, processed.data(), processed.contentType(), PRIVATE_HEADERS, reserve);

        return new StoredCommentImageDTO(key, sanitizeFileName(file.getOriginalFilename()),
                processed.contentType(), processed.data().length);
    }

    public void safeDelete(String objectKey) {
        try {
            minioService.deleteFile(objectKey);
        } catch (Exception e) {
            log.warn("[MEDIA-ORPHAN] key={} reason={}", objectKey, e.getMessage());
        }
    }

    public ImageService.StoredChatImage storeChatImage(long messageId, byte[] bytes, String detectedType,
                                                String filename, Consumer<String> reserve) {
        Processed processed = imageProcessor.processChatImage(bytes, detectedType);
        if ("image/gif".equals(detectedType)) {
            filename = filename.replaceFirst("(?i)\\.gif$", "") + ".png";
        }
        String key = ImageKind.CHAT_ATTACHMENT.prefixFor(messageId)
                + UUID.randomUUID() + extensionFor(processed.contentType());
        String disposition = ContentDisposition.inline()
                .filename(filename, StandardCharsets.UTF_8).build().toString();
        putObject(key, processed.data(), processed.contentType(),
                Map.of("Cache-Control", "private, no-store", "Content-Disposition", disposition), reserve);
        return new ImageService.StoredChatImage(key, filename, processed.contentType());
    }

    // ------------------------------------------------------------------ internal

    /**
     * Xử lý ảnh trước, rồi mới sinh key, vì phần mở rộng phụ thuộc định dạng đầu ra.
     * Lỗi dữ liệu (MediaException từ process) được giữ nguyên mã lỗi 4xx.
     * Chỉ lỗi khi ghi lên MinIO mới là STORAGE_UPLOAD_FAILED.
     */
    private StoredImageDTO upload(MultipartFile file, ImageKind kind, String prefix, Consumer<String> reserve) {
        Processed processed = imageProcessor.process(file, kind);

        String key = prefix + UUID.randomUUID() + extensionFor(processed.contentType());
        putObject(key, processed.data(), processed.contentType(), Map.of(), reserve);

        return new StoredImageDTO(key, minioService.buildFileUrl(key), processed.contentType(),
                processed.width(), processed.height(), processed.data().length);
    }

    /**
     * Bước chung cho mọi loại ảnh: reserve key TRƯỚC khi ghi byte (upload bị gián đoạn vẫn dọn được),
     * giữ nguyên MediaException, các lỗi còn lại bọc thành STORAGE_UPLOAD_FAILED.
     */
    private void putObject(String key, byte[] data, String contentType,
                           Map<String, String> headers, Consumer<String> reserve) {
        reserve.accept(key);
        try {
            if (headers.isEmpty()) {
                minioService.upload(key, data, contentType);
            } else {
                minioService.upload(key, data, contentType, headers);
            }
        } catch (MediaException e) {
            throw e;
        } catch (Exception e) {
            throw new MediaException(MediaErrorCode.STORAGE_UPLOAD_FAILED, e.getMessage(), e);
        }
    }

    /** Bỏ đường dẫn, ký tự điều khiển; giới hạn 255 ký tự (giữ phần đuôi để không mất extension). */
    private static String sanitizeFileName(String originalName) {
        String name = Optional.ofNullable(originalName).orElse("image.png").replace('\\', '/');
        name = name.substring(name.lastIndexOf('/') + 1).replaceAll("[\\p{Cntrl}]", "_");
        if (name.isBlank()) return "image.png";
        return name.length() > 255 ? name.substring(name.length() - 255) : name;
    }

    private String extensionFor(String contentType) {
        String ext = EXTENSIONS.get(contentType);
        if (ext == null) {
            throw new MediaException(MediaErrorCode.IMAGE_PROCESSING_FAILED,
                    "Unexpected output content type: " + contentType);
        }
        return ext;
    }
}
