package com.hrm.saas.domain.platform.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlatformAuthResult {
    private PlatformAuthResponse response;
    private String rawRefreshToken;
}
