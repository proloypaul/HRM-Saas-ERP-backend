package com.hrm.saas.domain.platform.service.impl;

import com.hrm.saas.common.exception.AppException;
import com.hrm.saas.config.JwtProperties;
import com.hrm.saas.domain.auth.entity.RefreshToken;
import com.hrm.saas.domain.auth.entity.User;
import com.hrm.saas.domain.auth.enums.TokenType;
import com.hrm.saas.domain.auth.repository.RefreshTokenRepository;
import com.hrm.saas.domain.auth.repository.UserRepository;
import com.hrm.saas.domain.auth.security.JwtTokenProvider;
import com.hrm.saas.domain.auth.security.TokenHashUtils;
import com.hrm.saas.domain.auth.security.UserPrincipal;
import com.hrm.saas.domain.platform.dto.request.CreatePlatformAdminRequest;
import com.hrm.saas.domain.platform.dto.request.PlatformLoginRequest;
import com.hrm.saas.domain.platform.dto.response.PlatformAdminResponse;
import com.hrm.saas.domain.platform.dto.response.PlatformAuthResponse;
import com.hrm.saas.domain.platform.dto.response.PlatformAuthResult;
import com.hrm.saas.domain.platform.entity.PlatformAdmin;
import com.hrm.saas.domain.platform.entity.PlatformRole;
import com.hrm.saas.domain.platform.enums.PlatformAdminStatus;
import com.hrm.saas.domain.platform.mapper.PlatformMapper;
import com.hrm.saas.domain.platform.repository.PlatformAdminRepository;
import com.hrm.saas.domain.platform.repository.PlatformRoleRepository;
import com.hrm.saas.domain.platform.service.PlatformAuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlatformAuthServiceImpl implements PlatformAuthService {

    private final UserRepository userRepository;
    private final PlatformAdminRepository platformAdminRepository;
    private final PlatformRoleRepository platformRoleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;
    private final PlatformMapper platformMapper;

    @Override
    @Transactional
    public PlatformAuthResult login(PlatformLoginRequest request, String userAgent, String ipAddress) {
        String email = request.getEmail().trim().toLowerCase();

        User user = userRepository.findByEmailIgnoreCaseAndIsDeletedFalse(email)
                .orElseThrow(() -> new AppException("Invalid platform credentials", HttpStatus.UNAUTHORIZED));

        if (user.isAccountLocked()) {
            throw new AppException("Account is temporarily locked. Please try again later.", HttpStatus.LOCKED);
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            user.incrementFailedAttempts();
            userRepository.save(user);
            throw new AppException("Invalid platform credentials", HttpStatus.UNAUTHORIZED);
        }

        // Must be an active platform admin
        PlatformAdmin admin = platformAdminRepository.findByUserIdWithRoles(user.getId())
                .orElseThrow(() -> new AppException("Access denied: Not a platform administrator", HttpStatus.FORBIDDEN));

        if (!admin.isActive()) {
            throw new AppException("Platform administrator account is " + admin.getStatus().name().toLowerCase(),
                    HttpStatus.FORBIDDEN);
        }

        user.resetFailedAttempts();
        user.setLastLoginAt(Instant.now());
        userRepository.save(user);

        // Generate Refresh Token (tenant is null for platform admins)
        UUID familyId = UUID.randomUUID();
        String rawRefreshToken = createRefreshToken(user, familyId, userAgent, ipAddress);

        PlatformAdminResponse adminResponse = platformMapper.toResponse(admin);
        List<String> roleCodes = adminResponse.getRoles();
        Set<String> authorities = adminResponse.getAuthorities();

        String accessToken = jwtTokenProvider.generatePlatformScopedToken(
                user.getId(),
                user.getEmail(),
                roleCodes,
                authorities
        );

        PlatformAuthResponse authResponse = PlatformAuthResponse.builder()
                .accessToken(accessToken)
                .tokenType(TokenType.PLATFORM_SCOPED)
                .expiresIn(jwtProperties.getAccessTokenExpiration().toSeconds())
                .admin(adminResponse)
                .build();

        return PlatformAuthResult.builder()
                .response(authResponse)
                .rawRefreshToken(rawRefreshToken)
                .build();
    }

    @Override
    @Transactional
    public PlatformAuthResult refresh(String rawRefreshToken, String userAgent, String ipAddress) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new AppException("Refresh token missing", HttpStatus.UNAUTHORIZED);
        }

        String tokenHash = TokenHashUtils.hashToken(rawRefreshToken);
        RefreshToken existingToken = refreshTokenRepository.findByTokenHashWithUserAndTenant(tokenHash)
                .orElseThrow(() -> new AppException("Invalid refresh token", HttpStatus.UNAUTHORIZED));

        if (Boolean.TRUE.equals(existingToken.getIsRevoked())) {
            throw new AppException("Refresh token has been revoked", HttpStatus.UNAUTHORIZED);
        }

        // RTR Breach Detection
        if (Boolean.TRUE.equals(existingToken.getIsUsed())) {
            log.warn("Reused refresh token detected for platform family: {}. Revoking all family tokens!",
                    existingToken.getFamilyId());
            refreshTokenRepository.revokeFamily(existingToken.getFamilyId());
            throw new AppException("Invalid refresh token (re-use detected). Session terminated.", HttpStatus.UNAUTHORIZED);
        }

        if (existingToken.isExpired()) {
            throw new AppException("Refresh token expired", HttpStatus.UNAUTHORIZED);
        }

        existingToken.setIsUsed(true);
        refreshTokenRepository.save(existingToken);

        User user = existingToken.getUser();
        PlatformAdmin admin = platformAdminRepository.findByUserIdWithRoles(user.getId())
                .orElseThrow(() -> new AppException("Access denied: Not a platform administrator", HttpStatus.FORBIDDEN));

        if (!admin.isActive()) {
            throw new AppException("Platform administrator account is " + admin.getStatus().name().toLowerCase(),
                    HttpStatus.FORBIDDEN);
        }

        String newRawRefreshToken = createRefreshToken(user, existingToken.getFamilyId(), userAgent, ipAddress);
        PlatformAdminResponse adminResponse = platformMapper.toResponse(admin);

        String accessToken = jwtTokenProvider.generatePlatformScopedToken(
                user.getId(),
                user.getEmail(),
                adminResponse.getRoles(),
                adminResponse.getAuthorities()
        );

        PlatformAuthResponse authResponse = PlatformAuthResponse.builder()
                .accessToken(accessToken)
                .tokenType(TokenType.PLATFORM_SCOPED)
                .expiresIn(jwtProperties.getAccessTokenExpiration().toSeconds())
                .admin(adminResponse)
                .build();

        return PlatformAuthResult.builder()
                .response(authResponse)
                .rawRefreshToken(newRawRefreshToken)
                .build();
    }

    @Override
    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken != null && !rawRefreshToken.isBlank()) {
            String tokenHash = TokenHashUtils.hashToken(rawRefreshToken);
            refreshTokenRepository.findByTokenHashWithUserAndTenant(tokenHash)
                    .ifPresent(token -> {
                        token.setIsRevoked(true);
                        refreshTokenRepository.save(token);
                        refreshTokenRepository.revokeFamily(token.getFamilyId());
                    });
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PlatformAdminResponse getMe(UserPrincipal principal) {
        if (principal == null || principal.getUserId() == null) {
            throw new AppException("Unauthenticated", HttpStatus.UNAUTHORIZED);
        }

        PlatformAdmin admin = platformAdminRepository.findByUserIdWithRoles(principal.getUserId())
                .orElseThrow(() -> new AppException("Platform admin record not found", HttpStatus.NOT_FOUND));

        return platformMapper.toResponse(admin);
    }

    @Override
    @Transactional
    public PlatformAdminResponse registerPlatformAdmin(CreatePlatformAdminRequest request, UUID createdByUserId) {
        String email = request.getEmail().trim().toLowerCase();

        // 1. Check or create User
        User user = userRepository.findByEmailIgnoreCaseAndIsDeletedFalse(email).orElse(null);
        if (user == null) {
            user = User.builder()
                    .email(email)
                    .passwordHash(passwordEncoder.encode(request.getPassword()))
                    .firstName(request.getFirstName().trim())
                    .lastName(request.getLastName().trim())
                    .phone(request.getPhone())
                    .isEmailVerified(true)
                    .isActive(true)
                    .build();
            user = userRepository.save(user);
        }

        // 2. Ensure not already platform admin
        if (platformAdminRepository.existsByUserId(user.getId())) {
            throw new AppException("User is already registered as a platform administrator", HttpStatus.CONFLICT);
        }

        // 3. Resolve role
        PlatformRole role = platformRoleRepository.findByCodeIgnoreCase(request.getRoleCode())
                .orElseThrow(() -> new AppException("Platform role '" + request.getRoleCode() + "' does not exist",
                        HttpStatus.BAD_REQUEST));

        Set<PlatformRole> roles = new HashSet<>();
        roles.add(role);

        PlatformAdmin admin = PlatformAdmin.builder()
                .user(user)
                .status(PlatformAdminStatus.ACTIVE)
                .roles(roles)
                .build();

        PlatformAdmin savedAdmin = platformAdminRepository.save(admin);
        log.info("Registered new platform admin '{}' with role '{}' by user {}",
                email, role.getCode(), createdByUserId);

        return platformMapper.toResponse(savedAdmin);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlatformAdminResponse> listPlatformAdmins() {
        return platformMapper.toResponseList(platformAdminRepository.findAllWithUserAndRoles());
    }

    @Override
    @Transactional
    public PlatformAdminResponse updatePlatformAdminStatus(UUID adminId, PlatformAdminStatus status) {
        PlatformAdmin admin = platformAdminRepository.findById(adminId)
                .orElseThrow(() -> new AppException("Platform admin not found", HttpStatus.NOT_FOUND));

        admin.setStatus(status);
        PlatformAdmin updated = platformAdminRepository.save(admin);
        log.info("Updated platform admin '{}' status to {}", admin.getUser().getEmail(), status);
        return platformMapper.toResponse(updated);
    }

    private String createRefreshToken(User user, UUID familyId, String userAgent, String ipAddress) {
        String rawToken = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
        String tokenHash = TokenHashUtils.hashToken(rawToken);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .tenant(null) // tenant is strictly null for platform sessions!
                .familyId(familyId)
                .tokenHash(tokenHash)
                .expiresAt(Instant.now().plus(jwtProperties.getRefreshTokenExpiration()))
                .userAgent(userAgent)
                .ipAddress(ipAddress)
                .isRevoked(false)
                .isUsed(false)
                .build();

        refreshTokenRepository.save(refreshToken);
        return rawToken;
    }
}
