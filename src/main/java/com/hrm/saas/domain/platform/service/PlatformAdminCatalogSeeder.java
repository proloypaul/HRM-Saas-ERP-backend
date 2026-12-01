package com.hrm.saas.domain.platform.service;

import com.hrm.saas.domain.auth.entity.User;
import com.hrm.saas.domain.auth.repository.UserRepository;
import com.hrm.saas.domain.platform.constant.PlatformRoles;
import com.hrm.saas.domain.platform.entity.PlatformAdmin;
import com.hrm.saas.domain.platform.entity.PlatformRole;
import com.hrm.saas.domain.platform.enums.PlatformAdminStatus;
import com.hrm.saas.domain.platform.repository.PlatformAdminRepository;
import com.hrm.saas.domain.platform.repository.PlatformRoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class PlatformAdminCatalogSeeder {

        private final PlatformRoleRepository platformRoleRepository;
        private final PlatformAdminRepository platformAdminRepository;
        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;

        @Value("${app.platform.root-email}")
        private String rootEmail;

        @Value("${app.platform.root-password}")
        private String rootPassword;

        @Value("${app.platform.root-first-name}")
        private String rootFirstName;

        @Value("${app.platform.root-last-name}")
        private String rootLastName;

        @EventListener(ApplicationReadyEvent.class)
        @Transactional
        public void seedPlatformRolesAndRootSuperAdmin() {
                // 1. Seed Platform Roles
                PlatformRole superAdminRole = platformRoleRepository.findByCodeIgnoreCase(PlatformRoles.SUPER_ADMIN)
                                .orElseGet(() -> platformRoleRepository.save(
                                                PlatformRole.builder()
                                                                .code(PlatformRoles.SUPER_ADMIN)
                                                                .name("Super Administrator")
                                                                .description("Full unrestricted platform infrastructure and governance")
                                                                .build()));

                platformRoleRepository.findByCodeIgnoreCase(PlatformRoles.PLATFORM_ADMIN)
                                .orElseGet(() -> platformRoleRepository.save(
                                                PlatformRole.builder()
                                                                .code(PlatformRoles.PLATFORM_ADMIN)
                                                                .name("Platform Administrator")
                                                                .description("Operational administration of tenants and subscriptions")
                                                                .build()));

                // 2. Check and Seed Root Super Admin
                String targetEmail = rootEmail.trim().toLowerCase();
                if (platformAdminRepository.findByUserEmailWithRoles(targetEmail).isEmpty()) {
                        log.info("Bootstrapping initial Root Super Admin '{}'...", targetEmail);

                        User rootUser = userRepository.findByEmailIgnoreCaseAndIsDeletedFalse(targetEmail)
                                        .orElseGet(() -> userRepository.save(
                                                        User.builder()
                                                                        .email(targetEmail)
                                                                        .passwordHash(passwordEncoder
                                                                                        .encode(rootPassword))
                                                                        .firstName(rootFirstName)
                                                                        .lastName(rootLastName)
                                                                        .isEmailVerified(true)
                                                                        .isActive(true)
                                                                        .build()));

                        PlatformAdmin rootAdmin = PlatformAdmin.builder()
                                        .user(rootUser)
                                        .status(PlatformAdminStatus.ACTIVE)
                                        .roles(new HashSet<>(Set.of(superAdminRole)))
                                        .build();

                        platformAdminRepository.save(rootAdmin);
                        log.info("Root Super Admin '{}' provisioned successfully with role '{}'.",
                                        targetEmail, PlatformRoles.SUPER_ADMIN);
                }
        }
}
