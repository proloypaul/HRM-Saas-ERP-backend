package com.hrm.saas.domain.auth.service;

import com.hrm.saas.common.exception.AppException;
import com.hrm.saas.domain.auth.dto.request.AcceptInvitationRequest;
import com.hrm.saas.domain.auth.dto.response.AuthResponse;
import com.hrm.saas.domain.auth.dto.response.AuthResult;
import com.hrm.saas.domain.auth.dto.response.InvitationDetailsResponse;
import com.hrm.saas.domain.auth.entity.AuthActionToken;
import com.hrm.saas.domain.auth.entity.User;
import com.hrm.saas.domain.auth.enums.ActionTokenType;
import com.hrm.saas.domain.auth.enums.MembershipStatus;
import com.hrm.saas.domain.auth.mapper.AuthMapper;
import com.hrm.saas.domain.auth.repository.AuthActionTokenRepository;
import com.hrm.saas.domain.auth.repository.RefreshTokenRepository;
import com.hrm.saas.domain.auth.repository.TenantMembershipRepository;
import com.hrm.saas.domain.auth.repository.UserRepository;
import com.hrm.saas.domain.auth.security.JwtTokenProvider;
import com.hrm.saas.domain.auth.security.TokenHashUtils;
import com.hrm.saas.domain.auth.service.impl.AuthServiceImpl;
import com.hrm.saas.domain.rbac.repository.RoleRepository;
import com.hrm.saas.domain.tenant.repository.TenantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceInvitationTest {

        @Mock
        private UserRepository userRepository;
        @Mock
        private TenantRepository tenantRepository;
        @Mock
        private TenantMembershipRepository membershipRepository;
        @Mock
        private RoleRepository roleRepository;
        @Mock
        private RefreshTokenRepository refreshTokenRepository;
        @Mock
        private AuthActionTokenRepository actionTokenRepository;
        @Mock
        private PasswordEncoder passwordEncoder;
        @Mock
        private JwtTokenProvider jwtTokenProvider;
        @Mock
        private AuthMapper authMapper;

        @InjectMocks
        private AuthServiceImpl authService;

        @Test
        void getInvitationDetails_validToken_returnsEmailAndFullName() {
                String rawToken = "valid-invite-token";
                User user = User.builder()
                                .email("emp@company.com")
                                .firstName("Jane")
                                .lastName("Doe")
                                .isEmailVerified(false)
                                .build();
                user.setId(UUID.randomUUID());

                AuthActionToken token = AuthActionToken.builder()
                                .user(user)
                                .tokenType(ActionTokenType.EMPLOYEE_INVITATION)
                                .tokenHash(TokenHashUtils.hashToken(rawToken))
                                .expiresAt(Instant.now().plusSeconds(3600))
                                .isUsed(false)
                                .build();

                when(actionTokenRepository.findByTokenHashAndTokenTypeWithUser(
                                TokenHashUtils.hashToken(rawToken), ActionTokenType.EMPLOYEE_INVITATION))
                                .thenReturn(Optional.of(token));

                InvitationDetailsResponse response = authService.getInvitationDetails(rawToken);

                assertThat(response.getEmail()).isEqualTo("emp@company.com");
                assertThat(response.getFullName()).isEqualTo("Jane Doe");
                assertThat(response.isRequiresPasswordSetup()).isTrue();
        }

        @Test
        void acceptInvitation_passwordMismatch_throwsBadRequest() {
                AcceptInvitationRequest request = AcceptInvitationRequest.builder()
                                .token("some-token")
                                .newPassword("password123")
                                .confirmPassword("different123")
                                .build();

                assertThatThrownBy(() -> authService.acceptInvitation(request, "Mozilla", "127.0.0.1"))
                                .isInstanceOf(AppException.class)
                                .hasMessageContaining("Passwords do not match");
        }

        @Test
        void acceptInvitation_expiredOrUsedToken_throwsBadRequest() {
                String rawToken = "used-token";
                User user = User.builder().email("emp@company.com").build();
                AuthActionToken token = AuthActionToken.builder()
                                .user(user)
                                .tokenType(ActionTokenType.EMPLOYEE_INVITATION)
                                .tokenHash(TokenHashUtils.hashToken(rawToken))
                                .expiresAt(Instant.now().plusSeconds(3600))
                                .isUsed(true)
                                .build();

                when(actionTokenRepository.findByTokenHashAndTokenTypeWithUser(
                                TokenHashUtils.hashToken(rawToken), ActionTokenType.EMPLOYEE_INVITATION))
                                .thenReturn(Optional.of(token));

                AcceptInvitationRequest request = AcceptInvitationRequest.builder()
                                .token(rawToken)
                                .newPassword("password123")
                                .confirmPassword("password123")
                                .build();

                assertThatThrownBy(() -> authService.acceptInvitation(request, "Mozilla", "127.0.0.1"))
                                .isInstanceOf(AppException.class);
        }

        @Test
        void acceptInvitation_validToken_setsPasswordVerifiesEmailAndIssuesTokens() {
                String rawToken = "valid-token";
                User user = User.builder()
                                .email("emp@company.com")
                                .firstName("Jane")
                                .lastName("Doe")
                                .isEmailVerified(false)
                                .isActive(true)
                                .build();
                user.setId(UUID.randomUUID());

                AuthActionToken token = AuthActionToken.builder()
                                .user(user)
                                .tokenType(ActionTokenType.EMPLOYEE_INVITATION)
                                .tokenHash(TokenHashUtils.hashToken(rawToken))
                                .expiresAt(Instant.now().plusSeconds(3600))
                                .isUsed(false)
                                .build();

                when(actionTokenRepository.findByTokenHashAndTokenTypeWithUser(
                                TokenHashUtils.hashToken(rawToken), ActionTokenType.EMPLOYEE_INVITATION))
                                .thenReturn(Optional.of(token));
                when(passwordEncoder.encode("password123")).thenReturn("encoded-hash");
                when(membershipRepository.findAllByUserIdAndStatusWithTenant(user.getId(), MembershipStatus.ACTIVE))
                                .thenReturn(List.of());
                when(authMapper.toMembershipResponseList(any())).thenReturn(List.of());

                AcceptInvitationRequest request = AcceptInvitationRequest.builder()
                                .token(rawToken)
                                .newPassword("password123")
                                .confirmPassword("password123")
                                .build();

                AuthResult result = authService.acceptInvitation(request, "Mozilla", "127.0.0.1");

                assertThat(user.getIsEmailVerified()).isTrue();
                assertThat(user.getPasswordHash()).isEqualTo("encoded-hash");
                assertThat(token.getIsUsed()).isTrue();
                assertThat(result.getAuthResponse()).isInstanceOf(AuthResponse.class);
                verify(userRepository).save(user);
                verify(actionTokenRepository).save(token);
        }
}
