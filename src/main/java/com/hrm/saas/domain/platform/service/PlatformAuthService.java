package com.hrm.saas.domain.platform.service;

import com.hrm.saas.domain.auth.security.UserPrincipal;
import com.hrm.saas.domain.platform.dto.request.CreatePlatformAdminRequest;
import com.hrm.saas.domain.platform.dto.request.PlatformLoginRequest;
import com.hrm.saas.domain.platform.dto.response.PlatformAdminResponse;
import com.hrm.saas.domain.platform.dto.response.PlatformAuthResult;
import com.hrm.saas.domain.platform.enums.PlatformAdminStatus;

import java.util.List;
import java.util.UUID;

public interface PlatformAuthService {

    PlatformAuthResult login(PlatformLoginRequest request, String userAgent, String ipAddress);

    PlatformAuthResult refresh(String rawRefreshToken, String userAgent, String ipAddress);

    void logout(String rawRefreshToken);

    PlatformAdminResponse getMe(UserPrincipal principal);

    PlatformAdminResponse registerPlatformAdmin(CreatePlatformAdminRequest request, UUID createdByUserId);

    List<PlatformAdminResponse> listPlatformAdmins();

    PlatformAdminResponse updatePlatformAdminStatus(UUID adminId, PlatformAdminStatus status);
}
