package com.hrm.saas.domain.platform.dto.response;

import com.hrm.saas.domain.platform.enums.PlatformAdminStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlatformAdminResponse {
    private UUID adminId;
    private UUID userId;
    private String email;
    private String firstName;
    private String lastName;
    private String fullName;
    private String phone;
    private PlatformAdminStatus status;
    private List<String> roles;
    private Set<String> authorities;
    private Instant createdAt;
}
