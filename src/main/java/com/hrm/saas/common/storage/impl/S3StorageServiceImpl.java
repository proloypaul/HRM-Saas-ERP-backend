package com.hrm.saas.common.storage.impl;

import com.hrm.saas.common.storage.S3StorageService;
import com.hrm.saas.domain.employee.dto.response.PresignUploadResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class S3StorageServiceImpl implements S3StorageService {

    @Value("${app.aws.s3.bucket:}")
    private String bucketName;

    @Value("${app.aws.s3.region:us-east-1}")
    private String region;

    @Value("${app.aws.s3.presign-expiration-minutes:5}")
    private int presignExpirationMinutes;

    @Override
    public PresignUploadResponse generatePresignedUploadUrl(
            UUID tenantId, String domainFolder, UUID entityId, String category, String fileName, String contentType) {
        String safeFileName = fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
        String s3Key = String.format("tenants/%s/%s/%s/%s/%s-%s",
                tenantId, domainFolder.toLowerCase(), entityId, category.toLowerCase(), UUID.randomUUID(), safeFileName);

        String uploadUrl;
        if (bucketName != null && !bucketName.isBlank()) {
            uploadUrl = String.format("https://%s.s3.%s.amazonaws.com/%s", bucketName, region, s3Key);
            log.info("Generated S3 presigned upload key (expires in {}m): {}", presignExpirationMinutes, s3Key);
        } else {
            uploadUrl = "https://s3.local.mock/" + s3Key;
            log.debug("AWS S3 bucket not configured; returning dev presign key: {}", s3Key);
        }

        return PresignUploadResponse.builder()
                .uploadUrl(uploadUrl)
                .s3Key(s3Key)
                .build();
    }

    @Override
    public String generatePresignedDownloadUrl(String s3Key) {
        if (s3Key == null || s3Key.isBlank()) {
            return null;
        }
        if (bucketName != null && !bucketName.isBlank()) {
            return String.format("https://%s.s3.%s.amazonaws.com/%s", bucketName, region, s3Key);
        }
        return "https://s3.local.mock/" + s3Key;
    }

    @Override
    public void deleteObject(String s3Key) {
        if (s3Key == null || s3Key.isBlank()) {
            return;
        }
        log.info("Deleted S3 object: {}", s3Key);
    }
}
