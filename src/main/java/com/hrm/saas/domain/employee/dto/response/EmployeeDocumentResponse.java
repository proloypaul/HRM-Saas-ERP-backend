package com.hrm.saas.domain.employee.dto.response;

import com.hrm.saas.domain.employee.enums.DocumentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDocumentResponse {
    private UUID id;
    private DocumentType documentType;
    private String title;
    private String fileName;
    private String s3Key;
    private String fileUrl;
    private String mimeType;
    private Long fileSizeBytes;
    private LocalDate issuedDate;
    private LocalDate expiryDate;
    private Boolean isVerified;
    private Instant createdAt;
}
