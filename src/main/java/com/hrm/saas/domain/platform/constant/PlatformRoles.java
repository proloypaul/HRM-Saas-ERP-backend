package com.hrm.saas.domain.platform.constant;

import java.util.Collections;
import java.util.Set;

public final class PlatformRoles {

    private PlatformRoles() {}

    public static final String SUPER_ADMIN = "SUPER_ADMIN";
    public static final String PLATFORM_ADMIN = "PLATFORM_ADMIN";

    // Standard authorities
    public static final String AUTH_TENANT_VIEW = "platform.tenant.view";
    public static final String AUTH_TENANT_CREATE = "platform.tenant.create";
    public static final String AUTH_TENANT_UPDATE = "platform.tenant.update";
    public static final String AUTH_TENANT_SUSPEND = "platform.tenant.suspend";
    public static final String AUTH_TENANT_ACTIVATE = "platform.tenant.activate";
    public static final String AUTH_TENANT_DELETE = "platform.tenant.delete";

    public static final String AUTH_PLAN_MANAGE = "platform.plan.manage";
    public static final String AUTH_SUBSCRIPTION_MANAGE = "platform.subscription.manage";
    public static final String AUTH_ADMIN_MANAGE = "platform.admin.manage";
    public static final String AUTH_AUDIT_VIEW = "platform.audit.view";

    public static final Set<String> SUPER_ADMIN_AUTHORITIES = Set.of(
            AUTH_TENANT_VIEW,
            AUTH_TENANT_CREATE,
            AUTH_TENANT_UPDATE,
            AUTH_TENANT_SUSPEND,
            AUTH_TENANT_ACTIVATE,
            AUTH_TENANT_DELETE,
            AUTH_PLAN_MANAGE,
            AUTH_SUBSCRIPTION_MANAGE,
            AUTH_ADMIN_MANAGE,
            AUTH_AUDIT_VIEW
    );

    public static final Set<String> PLATFORM_ADMIN_AUTHORITIES = Set.of(
            AUTH_TENANT_VIEW,
            AUTH_TENANT_CREATE,
            AUTH_TENANT_UPDATE,
            AUTH_PLAN_MANAGE,
            AUTH_SUBSCRIPTION_MANAGE,
            AUTH_AUDIT_VIEW
    );

    public static Set<String> getAuthoritiesForRole(String roleCode) {
        if (SUPER_ADMIN.equalsIgnoreCase(roleCode)) {
            return SUPER_ADMIN_AUTHORITIES;
        } else if (PLATFORM_ADMIN.equalsIgnoreCase(roleCode)) {
            return PLATFORM_ADMIN_AUTHORITIES;
        }
        return Collections.emptySet();
    }
}
