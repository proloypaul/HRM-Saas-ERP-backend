package com.hrm.saas.domain.subscription.security;

import com.hrm.saas.domain.auth.security.UserPrincipal;
import com.hrm.saas.domain.subscription.service.EntitlementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * SpEL Security component accessible via `@entitlement.hasFeature('MODULE_PAYROLL')`
 * and `@entitlement.checkLimit('MAX_EMPLOYEES', 1)` in Spring Security annotations.
 */
@Slf4j
@Component("entitlement")
@RequiredArgsConstructor
public class EntitlementSecurityEvaluator {

    private final EntitlementService entitlementService;

    public boolean hasFeature(String featureCode) {
        UUID tenantId = getCurrentTenantId();
        if (tenantId == null) {
            return false;
        }
        return entitlementService.isFeatureEnabled(tenantId, featureCode);
    }

    public boolean checkLimit(String featureCode, long increment) {
        UUID tenantId = getCurrentTenantId();
        if (tenantId == null) {
            return false;
        }
        return entitlementService.canConsume(tenantId, featureCode, increment);
    }

    private UUID getCurrentTenantId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
            return principal.getTenantId();
        }
        return null;
    }
}
