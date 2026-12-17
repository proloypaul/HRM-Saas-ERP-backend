package com.hrm.saas.domain.auth.security;

import com.hrm.saas.config.JwtProperties;
import com.hrm.saas.domain.auth.enums.TokenType;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    private final JwtProperties jwtProperties;
    private SecretKey secretKey;

    @PostConstruct
    public void init() {
        String secret = jwtProperties.getSecret();
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                    "JWT secret is missing. Check app.jwt.secret configuration.");
        }

        try {
            byte[] keyBytes = Decoders.BASE64.decode(secret);
            this.secretKey = Keys.hmacShaKeyFor(keyBytes);
            log.info("JWT secret successfully initialized.");
        } catch (io.jsonwebtoken.security.WeakKeyException e) {
            throw new IllegalStateException(
                    "JWT secret is too short. HS256 requires at least 256 bits.", e);
        } catch (io.jsonwebtoken.io.DecodingException e) {
            throw new IllegalStateException(
                    "JWT secret must contain a valid Base64-encoded key.", e);
        }
    }

    /**
     * Generates an Account-Scoped access token (used before selecting a tenant or
     * for global actions).
     */
    public String generateAccountScopedToken(UUID userId, String email) {
        Instant now = Instant.now();
        Instant expiry = now.plus(jwtProperties.getAccessTokenExpiration());

        return Jwts.builder()
                .subject(userId.toString())
                .claim("email", email)
                .claim("tokenType", TokenType.ACCOUNT_SCOPED.name())
                .issuer(jwtProperties.getIssuer())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .id(UUID.randomUUID().toString())
                .signWith(secretKey)
                .compact();
    }

    /**
     * Generates a Tenant-Scoped access token (used for all tenant workspace
     * operations).
     */
    public String generateTenantScopedToken(UUID userId, String email, UUID tenantId, String tenantSlug,
            Boolean isOwner, java.util.List<String> roles) {
        Instant now = Instant.now();
        Instant expiry = now.plus(jwtProperties.getAccessTokenExpiration());

        return Jwts.builder()
                .subject(userId.toString())
                .claim("email", email)
                .claim("tid", tenantId.toString())
                .claim("slug", tenantSlug)
                .claim("isOwner", Boolean.TRUE.equals(isOwner))
                .claim("roles", roles != null ? roles : java.util.Collections.emptyList())
                .claim("tokenType", TokenType.TENANT_SCOPED.name())
                .issuer(jwtProperties.getIssuer())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .id(UUID.randomUUID().toString())
                .signWith(secretKey)
                .compact();
    }

    /**
     * Generates a Platform-Scoped access token (used exclusively for SaaS Platform Administrators).
     * tid is strictly null, isOwner is false, and authorities contain platform.* permissions.
     */
    public String generatePlatformScopedToken(UUID userId, String email, java.util.List<String> roles,
            java.util.Collection<String> authorities) {
        Instant now = Instant.now();
        Instant expiry = now.plus(jwtProperties.getAccessTokenExpiration());

        return Jwts.builder()
                .subject(userId.toString())
                .claim("email", email)
                .claim("tid", null)
                .claim("isOwner", false)
                .claim("roles", roles != null ? roles : java.util.Collections.emptyList())
                .claim("authorities", authorities != null ? authorities : java.util.Collections.emptyList())
                .claim("tokenType", TokenType.PLATFORM_SCOPED.name())
                .issuer(jwtProperties.getIssuer())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .id(UUID.randomUUID().toString())
                .signWith(secretKey)
                .compact();
    }

    /**
     * Validates JWT token signature and expiration.
     */
    public boolean validateToken(String token) {
        return validateToken(token, null);
    }

    /**
     * Validates JWT token signature and expiration, attaching error reason to
     * request if provided.
     */
    public boolean validateToken(String token, jakarta.servlet.http.HttpServletRequest request) {
        try {
            Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            log.debug("Expired JWT token: {}", e.getMessage());
            if (request != null) {
                request.setAttribute("jwt_token_error", "JWT expired: " + e.getMessage());
            }
            return false;
        } catch (io.jsonwebtoken.security.SignatureException e) {
            log.debug("Invalid JWT signature: {}", e.getMessage());
            if (request != null) {
                request.setAttribute("jwt_token_error", "Invalid JWT signature");
            }
            return false;
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Invalid JWT token: {}", e.getMessage());
            if (request != null) {
                request.setAttribute("jwt_token_error", "Invalid JWT token: " + e.getMessage());
            }
            return false;
        }
    }

    /**
     * Extracts Claims from signed token.
     */
    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public UUID getUserId(Claims claims) {
        return UUID.fromString(claims.getSubject());
    }

    public String getEmail(Claims claims) {
        return claims.get("email", String.class);
    }

    public UUID getTenantId(Claims claims) {
        String tid = claims.get("tid", String.class);
        return tid != null ? UUID.fromString(tid) : null;
    }

    public String getTenantSlug(Claims claims) {
        return claims.get("slug", String.class);
    }

    @SuppressWarnings("unchecked")
    public java.util.List<String> getRoles(Claims claims) {
        Object rolesObj = claims.get("roles");
        if (rolesObj instanceof java.util.List<?> list) {
            return list.stream().map(Object::toString).toList();
        }
        return java.util.Collections.emptyList();
    }

    @SuppressWarnings("unchecked")
    public java.util.List<String> getAuthorities(Claims claims) {
        Object authObj = claims.get("authorities");
        if (authObj instanceof java.util.List<?> list) {
            return list.stream().map(Object::toString).toList();
        }
        return java.util.Collections.emptyList();
    }

    public Boolean getIsOwner(Claims claims) {
        return claims.get("isOwner", Boolean.class);
    }

    public TokenType getTokenType(Claims claims) {
        String typeStr = claims.get("tokenType", String.class);
        return typeStr != null ? TokenType.valueOf(typeStr) : null;
    }
}
