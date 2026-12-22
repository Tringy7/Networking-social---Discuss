package com.discuss.discuss.service.media;

import io.minio.*;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class MinioService {

    private final MinioClient minioClient;

    @Value("${minio.endpoint:http://localhost:9000}")
    private String endpoint;

    @Value("${minio.public-base-url:}")
    private String publicBaseUrl;

    @Value("${minio.access-key:minioadmin}")
    private String accessKey;

    @Value("${minio.secret-key:minioadmin123}")
    private String secretKey;

    @Value("${minio.bucket:discuss-media}")
    private String defaultBucket;

    private volatile MinioClient presignClient;

    /**
     * Delete a file from MinIO by its object key
     */
    public void deleteFile(String objectKey) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(defaultBucket)
                            .object(objectKey)
                            .build()
            );
            log.info("Deleted file from MinIO: {}", objectKey);
        } catch (Exception e) {
            log.error("Failed to delete file from MinIO: {}", e.getMessage(), e);
            throw new RuntimeException("Could not delete file from MinIO: " + e.getMessage(), e);
        }
    }

    /**
     * Generate presigned GET URL with specified expiration in minutes
     */
    public String getPresignedUrl(String objectKey, int expiryMinutes) {
        return getPresignedUrl(objectKey, expiryMinutes, Map.of());
    }

    public String getPresignedUrl(String objectKey, int expiryMinutes, Map<String, String> responseParameters) {
        try {
            return resolvePresignClient().getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(defaultBucket)
                            .object(objectKey)
                            .expiry(expiryMinutes, TimeUnit.MINUTES)
                            .extraQueryParams(responseParameters)
                            .build()
            );
        } catch (Exception e) {
            log.error("Failed to generate presigned URL: {}", e.getMessage(), e);
            throw new RuntimeException("Could not generate presigned URL: " + e.getMessage(), e);
        }
    }

    // Sign presigned URLs against the public origin so S3 v4 Host signatures stay valid outside Docker.
    private MinioClient resolvePresignClient() {
        if (publicBaseUrl == null || publicBaseUrl.isBlank()) {
            return minioClient;
        }
        MinioClient client = presignClient;
        if (client != null) {
            return client;
        }
        synchronized (this) {
            if (presignClient == null) {
                java.net.URI uri = java.net.URI.create(publicBaseUrl.trim());
                String publicOrigin = uri.getScheme() + "://" + uri.getAuthority();
                if (endpoint != null && publicOrigin.equalsIgnoreCase(endpoint.replaceAll("/+$", ""))) {
                    presignClient = minioClient;
                } else {
                    presignClient = MinioClient.builder()
                            .endpoint(publicOrigin)
                            .region("us-east-1")
                            .credentials(accessKey, secretKey)
                            .build();
                }
            }
            return presignClient;
        }
    }

    /**
     * Upload raw bytes to MinIO with default immutable cache header
     */
    public void upload(String key, byte[] data, String contentType) {
        upload(key, data, contentType, java.util.Map.of("Cache-Control", "public, max-age=31536000, immutable"));
    }

    /**
     * Upload raw bytes to MinIO with custom headers
     */
    public void upload(String key, byte[] data, String contentType, java.util.Map<String, String> headers) {
        try (java.io.InputStream in = new java.io.ByteArrayInputStream(data)) {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(defaultBucket)
                            .object(key)
                            .stream(in, data.length, -1)
                            .contentType(contentType)
                            .headers(headers)
                            .build()
            );
            log.info("Uploaded raw bytes to MinIO: key={}, size={} bytes", key, data.length);
        } catch (Exception e) {
            log.error("Failed to upload raw bytes to MinIO: {}", e.getMessage(), e);
            throw new RuntimeException("Could not upload to MinIO: " + e.getMessage(), e);
        }
    }

    public String buildFileUrl(String objectKey) {
        if (objectKey == null || objectKey.isBlank()) {
            return null;
        }

        String base = (publicBaseUrl != null && !publicBaseUrl.isBlank())
                ? publicBaseUrl.replaceAll("/+$", "")
                : endpoint.replaceAll("/+$", "") + "/" + defaultBucket;
        return base + "/" + objectKey.replaceAll("^/+", "");
    }
}

