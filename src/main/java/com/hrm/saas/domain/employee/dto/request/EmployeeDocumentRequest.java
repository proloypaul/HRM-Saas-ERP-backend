package com.hrm.saas.domain.employee.dto.request;

import com.hrm.saas.domain.employee.enums.DocumentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDocumentRequest {
    @NotNull(message = "Document type is required")
    private DocumentType documentType;

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "File name is required")
    private String fileName;

    @NotBlank(message = "S3 key is required")
    private String s3Key;

    private String fileUrl;
    private String mimeType;
    private Long fileSizeBytes;
    private LocalDate issuedDate;
    private LocalDate expiryDate;
}
