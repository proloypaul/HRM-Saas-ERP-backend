package com.hrm.saas.common.util;

import com.hrm.saas.config.AuthCookieProperties;
import com.hrm.saas.config.PlatformCookieProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CookieUtils {

    private final AuthCookieProperties cookieProperties;
    private final PlatformCookieProperties platformCookieProperties;

    /**
     * Creates the HttpOnly Refresh Token Cookie (scoped to tenant auth paths).
     */
    public ResponseCookie createRefreshTokenCookie(String tokenValue) {
        String path = cookieProperties.getRefreshPath() != null ? cookieProperties.getRefreshPath()
                : cookieProperties.getPath();
        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(cookieProperties.getName(), tokenValue)
                .httpOnly(cookieProperties.isHttpOnly())
                .secure(cookieProperties.isSecure())
                .path(path)
                .maxAge(cookieProperties.getMaxAge())
                .sameSite(cookieProperties.getSameSite());

        if (cookieProperties.getDomain() != null && !cookieProperties.getDomain().isBlank()) {
            builder.domain(cookieProperties.getDomain());
        }

        return builder.build();
    }

    /**
     * Creates the HttpOnly Access Token Cookie (scoped to tenant API endpoints).
     */
    public ResponseCookie createAccessTokenCookie(String tokenValue) {
        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie
                .from(cookieProperties.getAccessCookieName(), tokenValue)
                .httpOnly(cookieProperties.isHttpOnly())
                .secure(cookieProperties.isSecure())
                .path(cookieProperties.getPath())
                .maxAge(cookieProperties.getMaxAge())
                .sameSite(cookieProperties.getSameSite());

        if (cookieProperties.getDomain() != null && !cookieProperties.getDomain().isBlank()) {
            builder.domain(cookieProperties.getDomain());
        }

        return builder.build();
    }

    /**
     * Creates the HttpOnly Refresh Token Cookie for Platform Admin.
     */
    public ResponseCookie createPlatformRefreshTokenCookie(String tokenValue) {
        String path = platformCookieProperties.getRefreshPath() != null
                ? platformCookieProperties.getRefreshPath()
                : platformCookieProperties.getPath();
        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(platformCookieProperties.getName(), tokenValue)
                .httpOnly(platformCookieProperties.isHttpOnly())
                .secure(platformCookieProperties.isSecure())
                .path(path)
                .maxAge(platformCookieProperties.getMaxAge())
                .sameSite(platformCookieProperties.getSameSite());

        if (platformCookieProperties.getDomain() != null && !platformCookieProperties.getDomain().isBlank()) {
            builder.domain(platformCookieProperties.getDomain());
        }

        return builder.build();
    }

    /**
     * Creates the HttpOnly Access Token Cookie for Platform Admin (scoped to /api/v1/platform).
     */
    public ResponseCookie createPlatformAccessTokenCookie(String tokenValue) {
        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie
                .from(platformCookieProperties.getAccessCookieName(), tokenValue)
                .httpOnly(platformCookieProperties.isHttpOnly())
                .secure(platformCookieProperties.isSecure())
                .path(platformCookieProperties.getPath())
                .maxAge(platformCookieProperties.getMaxAge())
                .sameSite(platformCookieProperties.getSameSite());

        if (platformCookieProperties.getDomain() != null && !platformCookieProperties.getDomain().isBlank()) {
            builder.domain(platformCookieProperties.getDomain());
        }

        return builder.build();
    }

    /**
     * Evicts the Refresh Token cookie on tenant logout.
     */
    public ResponseCookie createCleanRefreshLogoutCookie() {
        String path = cookieProperties.getRefreshPath() != null ? cookieProperties.getRefreshPath()
                : cookieProperties.getPath();
        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(cookieProperties.getName(), "")
                .httpOnly(cookieProperties.isHttpOnly())
                .secure(cookieProperties.isSecure())
                .path(path)
                .maxAge(0)
                .sameSite(cookieProperties.getSameSite());

        if (cookieProperties.getDomain() != null && !cookieProperties.getDomain().isBlank()) {
            builder.domain(cookieProperties.getDomain());
        }

        return builder.build();
    }

    /**
     * Evicts the Access Token cookie on tenant logout.
     */
    public ResponseCookie createCleanAccessLogoutCookie() {
        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(cookieProperties.getAccessCookieName(), "")
                .httpOnly(cookieProperties.isHttpOnly())
                .secure(cookieProperties.isSecure())
                .path(cookieProperties.getPath())
                .maxAge(0)
                .sameSite(cookieProperties.getSameSite());

        if (cookieProperties.getDomain() != null && !cookieProperties.getDomain().isBlank()) {
            builder.domain(cookieProperties.getDomain());
        }

        return builder.build();
    }

    /**
     * Evicts the Refresh Token cookie on platform logout.
     */
    public ResponseCookie createCleanPlatformRefreshLogoutCookie() {
        String path = platformCookieProperties.getRefreshPath() != null
                ? platformCookieProperties.getRefreshPath()
                : platformCookieProperties.getPath();
        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(platformCookieProperties.getName(), "")
                .httpOnly(platformCookieProperties.isHttpOnly())
                .secure(platformCookieProperties.isSecure())
                .path(path)
                .maxAge(0)
                .sameSite(platformCookieProperties.getSameSite());

        if (platformCookieProperties.getDomain() != null && !platformCookieProperties.getDomain().isBlank()) {
            builder.domain(platformCookieProperties.getDomain());
        }

        return builder.build();
    }

    /**
     * Evicts the Access Token cookie on platform logout.
     */
    public ResponseCookie createCleanPlatformAccessLogoutCookie() {
        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(platformCookieProperties.getAccessCookieName(), "")
                .httpOnly(platformCookieProperties.isHttpOnly())
                .secure(platformCookieProperties.isSecure())
                .path(platformCookieProperties.getPath())
                .maxAge(0)
                .sameSite(platformCookieProperties.getSameSite());

        if (platformCookieProperties.getDomain() != null && !platformCookieProperties.getDomain().isBlank()) {
            builder.domain(platformCookieProperties.getDomain());
        }

        return builder.build();
    }

    public ResponseCookie createCleanLogoutCookie() {
        return createCleanRefreshLogoutCookie();
    }

    public String getRefreshTokenCookieName() {
        return cookieProperties.getName();
    }

    public String getAccessTokenCookieName() {
        return cookieProperties.getAccessCookieName();
    }

    public String getPlatformRefreshTokenCookieName() {
        return platformCookieProperties.getName();
    }

    public String getPlatformAccessCookieName() {
        return platformCookieProperties.getAccessCookieName();
    }
}
