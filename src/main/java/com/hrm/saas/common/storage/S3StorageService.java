package com.hrm.saas.common.storage;

import com.hrm.saas.domain.employee.dto.response.PresignUploadResponse;

import java.util.UUID;

public interface S3StorageService {
    PresignUploadResponse generatePresignedUploadUrl(
            UUID tenantId, String domainFolder, UUID entityId, String category, String fileName, String contentType);
    String generatePresignedDownloadUrl(String s3Key);
    void deleteObject(String s3Key);
}
