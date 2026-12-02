package com.hrm.saas.domain.organization.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DesignationResponse {
    private UUID id;
    private String code;
    private String title;
    private Integer level;
    private String gradeBand;
    private String description;
    private Boolean isActive;
    private Instant createdAt;
}
