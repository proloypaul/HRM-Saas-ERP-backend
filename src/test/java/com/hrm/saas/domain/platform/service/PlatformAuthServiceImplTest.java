package com.hrm.saas.domain.platform.service;

import com.hrm.saas.common.exception.AppException;
import com.hrm.saas.config.JwtProperties;
import com.hrm.saas.domain.auth.entity.RefreshToken;
import com.hrm.saas.domain.auth.entity.User;
import com.hrm.saas.domain.auth.enums.TokenType;
import com.hrm.saas.domain.auth.repository.RefreshTokenRepository;
import com.hrm.saas.domain.auth.repository.UserRepository;
import com.hrm.saas.domain.auth.security.JwtTokenProvider;
import com.hrm.saas.domain.auth.security.UserPrincipal;
import com.hrm.saas.domain.platform.constant.PlatformRoles;
import com.hrm.saas.domain.platform.dto.request.CreatePlatformAdminRequest;
import com.hrm.saas.domain.platform.dto.request.PlatformLoginRequest;
import com.hrm.saas.domain.platform.dto.response.PlatformAdminResponse;
import com.hrm.saas.domain.platform.dto.response.PlatformAuthResult;
import com.hrm.saas.domain.platform.entity.PlatformAdmin;
import com.hrm.saas.domain.platform.entity.PlatformRole;
import com.hrm.saas.domain.platform.enums.PlatformAdminStatus;
import com.hrm.saas.domain.platform.repository.PlatformAdminRepository;
import com.hrm.saas.domain.platform.repository.PlatformRoleRepository;
import com.hrm.saas.domain.platform.service.impl.PlatformAuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Duration;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PlatformAuthServiceImpl — Dedicated Platform Admin Authentication Tests")
class PlatformAuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PlatformAdminRepository platformAdminRepository;

    @Mock
    private PlatformRoleRepository platformRoleRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private JwtProperties jwtProperties;

    @Spy
    private com.hrm.saas.domain.platform.mapper.PlatformMapper platformMapper = new com.hrm.saas.domain.platform.mapper.PlatformMapper();

    @InjectMocks
    private PlatformAuthServiceImpl platformAuthService;

    private User rootUser;
    private PlatformRole superAdminRole;
    private PlatformRole platformAdminRole;
    private PlatformAdmin rootAdmin;

    @BeforeEach
    void setUp() {
        lenient().when(jwtProperties.getAccessTokenExpiration()).thenReturn(Duration.ofMinutes(15));
        lenient().when(jwtProperties.getRefreshTokenExpiration()).thenReturn(Duration.ofDays(7));

        rootUser = User.builder()
                .id(UUID.randomUUID())
                .email("superadmin@hrmsaas.com")
                .passwordHash("$2a$12$hashedPassword")
                .firstName("Root")
                .lastName("SuperAdmin")
                .isActive(true)
                .isEmailVerified(true)
                .build();

        superAdminRole = PlatformRole.builder()
                .id(UUID.randomUUID())
                .code(PlatformRoles.SUPER_ADMIN)
                .name("Super Administrator")
                .build();

        platformAdminRole = PlatformRole.builder()
                .id(UUID.randomUUID())
                .code(PlatformRoles.PLATFORM_ADMIN)
                .name("Platform Administrator")
                .build();

        rootAdmin = PlatformAdmin.builder()
                .id(UUID.randomUUID())
                .user(rootUser)
                .status(PlatformAdminStatus.ACTIVE)
                .roles(new HashSet<>(Set.of(superAdminRole)))
                .build();
    }

    @Test
    @DisplayName("Should successfully authenticate Super Admin and return PLATFORM_SCOPED token")
    void shouldLoginSuperAdminSuccessfully() {
        PlatformLoginRequest request = new PlatformLoginRequest("superadmin@hrmsaas.com", "Password123!");

        when(userRepository.findByEmailIgnoreCaseAndIsDeletedFalse("superadmin@hrmsaas.com"))
                .thenReturn(Optional.of(rootUser));
        when(passwordEncoder.matches("Password123!", rootUser.getPasswordHash())).thenReturn(true);
        when(platformAdminRepository.findByUserIdWithRoles(rootUser.getId()))
                .thenReturn(Optional.of(rootAdmin));
        when(jwtTokenProvider.generatePlatformScopedToken(eq(rootUser.getId()), eq(rootUser.getEmail()), any(), any()))
                .thenReturn("mocked.jwt.token");

        PlatformAuthResult result = platformAuthService.login(request, "Mozilla/5.0", "127.0.0.1");

        assertThat(result).isNotNull();
        assertThat(result.getResponse().getTokenType()).isEqualTo(TokenType.PLATFORM_SCOPED);
        assertThat(result.getResponse().getAdmin().getEmail()).isEqualTo("superadmin@hrmsaas.com");
        assertThat(result.getResponse().getAdmin().getRoles()).contains(PlatformRoles.SUPER_ADMIN);
        assertThat(result.getResponse().getAdmin().getAuthorities())
                .contains(PlatformRoles.AUTH_TENANT_SUSPEND, PlatformRoles.AUTH_ADMIN_MANAGE);
        assertThat(result.getRawRefreshToken()).isNotBlank();

        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    @DisplayName("Should reject login if credentials belong to regular tenant user with no platform admin record")
    void shouldRejectRegularTenantUserFromPlatformLogin() {
        User tenantUser = User.builder()
                .id(UUID.randomUUID())
                .email("hr@acme.com")
                .passwordHash("$2a$12$hashedPassword")
                .isActive(true)
                .build();

        PlatformLoginRequest request = new PlatformLoginRequest("hr@acme.com", "Password123!");

        when(userRepository.findByEmailIgnoreCaseAndIsDeletedFalse("hr@acme.com"))
                .thenReturn(Optional.of(tenantUser));
        when(passwordEncoder.matches("Password123!", tenantUser.getPasswordHash())).thenReturn(true);
        when(platformAdminRepository.findByUserIdWithRoles(tenantUser.getId()))
                .thenReturn(Optional.empty()); // Not in platform_admins table!

        assertThatThrownBy(() -> platformAuthService.login(request, "Mozilla/5.0", "127.0.0.1"))
                .isInstanceOf(AppException.class)
                .satisfies(ex -> {
                    AppException appEx = (AppException) ex;
                    assertThat(appEx.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
                    assertThat(appEx.getMessage()).contains("Not a platform administrator");
                });
    }

    @Test
    @DisplayName("Should reject login if platform admin account is SUSPENDED")
    void shouldRejectSuspendedPlatformAdmin() {
        rootAdmin.setStatus(PlatformAdminStatus.SUSPENDED);
        PlatformLoginRequest request = new PlatformLoginRequest("superadmin@hrmsaas.com", "Password123!");

        when(userRepository.findByEmailIgnoreCaseAndIsDeletedFalse("superadmin@hrmsaas.com"))
                .thenReturn(Optional.of(rootUser));
        when(passwordEncoder.matches("Password123!", rootUser.getPasswordHash())).thenReturn(true);
        when(platformAdminRepository.findByUserIdWithRoles(rootUser.getId()))
                .thenReturn(Optional.of(rootAdmin));

        assertThatThrownBy(() -> platformAuthService.login(request, "Mozilla/5.0", "127.0.0.1"))
                .isInstanceOf(AppException.class)
                .satisfies(ex -> {
                    AppException appEx = (AppException) ex;
                    assertThat(appEx.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
                    assertThat(appEx.getMessage()).contains("suspended");
                });
    }

    @Test
    @DisplayName("Super Admin can register a new Platform Admin")
    void shouldRegisterNewPlatformAdmin() {
        CreatePlatformAdminRequest request = CreatePlatformAdminRequest.builder()
                .email("ops@hrmsaas.com")
                .password("OpsAdminPass123!")
                .firstName("Ops")
                .lastName("Operator")
                .roleCode(PlatformRoles.PLATFORM_ADMIN)
                .build();

        when(userRepository.findByEmailIgnoreCaseAndIsDeletedFalse("ops@hrmsaas.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("OpsAdminPass123!")).thenReturn("$2a$12$encodedOpsPass");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(UUID.randomUUID());
            return u;
        });
        when(platformAdminRepository.existsByUserId(any())).thenReturn(false);
        when(platformRoleRepository.findByCodeIgnoreCase(PlatformRoles.PLATFORM_ADMIN))
                .thenReturn(Optional.of(platformAdminRole));
        when(platformAdminRepository.save(any(PlatformAdmin.class))).thenAnswer(inv -> {
            PlatformAdmin pa = inv.getArgument(0);
            pa.setId(UUID.randomUUID());
            return pa;
        });

        PlatformAdminResponse response = platformAuthService.registerPlatformAdmin(request, rootUser.getId());

        assertThat(response).isNotNull();
        assertThat(response.getEmail()).isEqualTo("ops@hrmsaas.com");
        assertThat(response.getRoles()).contains(PlatformRoles.PLATFORM_ADMIN);
        // Platform admin has tenant view, plan manage, but NOT admin manage or tenant suspend!
        assertThat(response.getAuthorities()).contains(PlatformRoles.AUTH_TENANT_VIEW, PlatformRoles.AUTH_PLAN_MANAGE);
        assertThat(response.getAuthorities()).doesNotContain(PlatformRoles.AUTH_TENANT_SUSPEND, PlatformRoles.AUTH_ADMIN_MANAGE);
    }
}
