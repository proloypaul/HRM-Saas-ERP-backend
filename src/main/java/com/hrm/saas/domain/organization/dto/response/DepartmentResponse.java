package com.hrm.saas.domain.organization.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentResponse {
    private UUID id;
    private UUID branchId;
    private String branchName;
    private UUID parentDepartmentId;
    private String parentDepartmentName;
    private String code;
    private String name;
    private String description;
    private String costCenterCode;
    private UUID headEmployeeId;
    private Boolean isActive;
    private Instant createdAt;
    @Builder.Default
    private List<DepartmentResponse> children = new ArrayList<>();
}
