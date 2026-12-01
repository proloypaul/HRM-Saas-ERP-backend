package com.hrm.saas.domain.platform.controller;

import com.hrm.saas.common.constants.ApiRoutes;
import com.hrm.saas.common.response.ApiResponse;
import com.hrm.saas.common.util.CookieUtils;
import com.hrm.saas.domain.auth.security.UserPrincipal;
import com.hrm.saas.domain.platform.dto.request.CreatePlatformAdminRequest;
import com.hrm.saas.domain.platform.dto.request.PlatformLoginRequest;
import com.hrm.saas.domain.platform.dto.response.PlatformAdminResponse;
import com.hrm.saas.domain.platform.dto.response.PlatformAuthResponse;
import com.hrm.saas.domain.platform.dto.response.PlatformAuthResult;
import com.hrm.saas.domain.platform.enums.PlatformAdminStatus;
import com.hrm.saas.domain.platform.service.PlatformAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(ApiRoutes.Platform.Auth.BASE)
@RequiredArgsConstructor
@Tag(name = "Platform Administration Auth", description = "Dedicated authentication, sessions, and administrator governance for SaaS Super Admins & Platform Admins")
public class PlatformAuthController {

    private final PlatformAuthService platformAuthService;
    private final CookieUtils cookieUtils;

    @PostMapping(ApiRoutes.Platform.Auth.LOGIN)
    @Operation(summary = "Authenticate platform administrator and issue dedicated cookies")
    public ResponseEntity<ApiResponse<PlatformAuthResponse>> login(
            @Valid @RequestBody PlatformLoginRequest request,
            HttpServletRequest servletRequest) {
        String userAgent = servletRequest.getHeader("User-Agent");
        String ipAddress = servletRequest.getRemoteAddr();

        PlatformAuthResult result = platformAuthService.login(request, userAgent, ipAddress);

        ResponseCookie refreshCookie = cookieUtils.createPlatformRefreshTokenCookie(result.getRawRefreshToken());
        ResponseCookie accessCookie = cookieUtils.createPlatformAccessTokenCookie(result.getResponse().getAccessToken());

        PlatformAuthResponse responseBody = result.getResponse();
        // Access token is held in HttpOnly cookie; remove raw value from payload
        responseBody.setAccessToken(null);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                .header(HttpHeaders.SET_COOKIE, accessCookie.toString())
                .body(ApiResponse.success(responseBody, "Platform administrator authenticated successfully"));
    }

    @PostMapping(ApiRoutes.Platform.Auth.REFRESH)
    @Operation(summary = "Rotate platform admin access and refresh tokens via dedicated cookie")
    public ResponseEntity<ApiResponse<PlatformAuthResponse>> refresh(HttpServletRequest servletRequest) {
        String rawRefreshToken = extractPlatformRefreshTokenFromCookie(servletRequest);
        String userAgent = servletRequest.getHeader("User-Agent");
        String ipAddress = servletRequest.getRemoteAddr();

        PlatformAuthResult result = platformAuthService.refresh(rawRefreshToken, userAgent, ipAddress);

        ResponseCookie refreshCookie = cookieUtils.createPlatformRefreshTokenCookie(result.getRawRefreshToken());
        ResponseCookie accessCookie = cookieUtils.createPlatformAccessTokenCookie(result.getResponse().getAccessToken());

        PlatformAuthResponse responseBody = result.getResponse();
        responseBody.setAccessToken(null);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                .header(HttpHeaders.SET_COOKIE, accessCookie.toString())
                .body(ApiResponse.success(responseBody, "Platform token refreshed successfully"));
    }

    @PostMapping(ApiRoutes.Platform.Auth.LOGOUT)
    @Operation(summary = "Logout platform administrator and clear dedicated cookies")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletRequest servletRequest) {
        String rawRefreshToken = extractPlatformRefreshTokenFromCookie(servletRequest);
        platformAuthService.logout(rawRefreshToken);

        ResponseCookie cleanRefresh = cookieUtils.createCleanPlatformRefreshLogoutCookie();
        ResponseCookie cleanAccess = cookieUtils.createCleanPlatformAccessLogoutCookie();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cleanRefresh.toString())
                .header(HttpHeaders.SET_COOKIE, cleanAccess.toString())
                .body(ApiResponse.success(null, "Platform session terminated successfully"));
    }

    @GetMapping(ApiRoutes.Platform.Auth.ME)
    @Operation(summary = "Get current authenticated platform administrator profile and authorities")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse<PlatformAdminResponse>> getMe(
            @AuthenticationPrincipal UserPrincipal principal) {
        PlatformAdminResponse me = platformAuthService.getMe(principal);
        return ResponseEntity.ok(ApiResponse.success(me));
    }

    @PostMapping(ApiRoutes.Platform.Auth.REGISTER_ADMIN)
    @Operation(summary = "Register a new platform administrator or super admin (Super Admin only)")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('platform.admin.manage')")
    public ResponseEntity<ApiResponse<PlatformAdminResponse>> registerAdmin(
            @Valid @RequestBody CreatePlatformAdminRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        UUID creatorId = principal != null ? principal.getUserId() : null;
        PlatformAdminResponse response = platformAuthService.registerPlatformAdmin(request, creatorId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Platform administrator registered successfully"));
    }

    @GetMapping(ApiRoutes.Platform.Auth.ADMINS)
    @Operation(summary = "List all platform administrators (Super Admin only)")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('platform.admin.manage')")
    public ResponseEntity<ApiResponse<List<PlatformAdminResponse>>> listAdmins() {
        List<PlatformAdminResponse> admins = platformAuthService.listPlatformAdmins();
        return ResponseEntity.ok(ApiResponse.success(admins));
    }

    @PatchMapping(ApiRoutes.Platform.Auth.ADMIN_STATUS)
    @Operation(summary = "Update platform admin status: ACTIVE, SUSPENDED, REVOKED (Super Admin only)")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasAuthority('platform.admin.manage')")
    public ResponseEntity<ApiResponse<PlatformAdminResponse>> updateAdminStatus(
            @PathVariable UUID id,
            @RequestParam PlatformAdminStatus status) {
        PlatformAdminResponse updated = platformAuthService.updatePlatformAdminStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success(updated, "Platform administrator status updated"));
    }

    private String extractPlatformRefreshTokenFromCookie(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return null;
        }
        return Arrays.stream(request.getCookies())
                .filter(c -> cookieUtils.getPlatformRefreshTokenCookieName().equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);
    }
}
