package com.hrm.saas.domain.platform.dto.response;

import com.hrm.saas.domain.auth.enums.TokenType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlatformAuthResponse {
    private String accessToken;
    private TokenType tokenType;
    private long expiresIn;
    private PlatformAdminResponse admin;
}
