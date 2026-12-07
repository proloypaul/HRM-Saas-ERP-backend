package com.hrm.saas.common.constants;

/**
 * Centralized API route definitions and version management.
 * All controllers, security matchers, and client contracts reference these routes.
 */
public final class ApiRoutes {

    private ApiRoutes() {
        // Prevent instantiation
    }

    public static final String API_PREFIX = "/api";
    public static final String V1 = API_PREFIX + "/v1";
    public static final String V2 = API_PREFIX + "/v2";

    /**
     * System & health check endpoints
     */
    public static final class System {
        private System() {}

        public static final String BASE = V1 + "/system";
        public static final String STATUS = "/status";
        public static final String ECHO = "/echo";
    }

    /**
     * Authentication, Identity & Tenant Membership endpoints
     */
    public static final class Auth {
        private Auth() {}

        public static final String BASE = V1 + "/auth";
        public static final String REGISTER = "/register";
        public static final String LOGIN = "/login";
        public static final String LOGOUT = "/logout";
        public static final String REFRESH = "/refresh";
        public static final String FORGOT_PASSWORD = "/forgot-password";
        public static final String RESET_PASSWORD = "/reset-password";
        public static final String VERIFY_EMAIL = "/verify-email";
        public static final String ME = "/me";
        public static final String TENANTS = "/tenants";
        public static final String SWITCH_TENANT = "/switch-tenant";
    }

    /**
     * Platform administration & tenant lifecycle endpoints
     */
    public static final class Platform {
        private Platform() {}

        public static final String BASE = V1 + "/platform";

        public static final class Auth {
            private Auth() {}

            public static final String BASE = Platform.BASE + "/auth";
            public static final String LOGIN = "/login";
            public static final String REFRESH = "/refresh";
            public static final String LOGOUT = "/logout";
            public static final String ME = "/me";
            public static final String REGISTER_ADMIN = "/register-admin";
            public static final String ADMINS = "/admins";
            public static final String ADMIN_STATUS = "/admins/{id}/status";
        }

        public static final class Plans {
            private Plans() {}

            public static final String BASE = Platform.BASE + "/plans";
            public static final String BY_ID = "/{id}";
        }

        public static final class Tenants {
            private Tenants() {}

            public static final String BASE = Platform.BASE + "/tenants";
            public static final String BY_ID = "/{id}";
            public static final String BY_SLUG = "/slug/{slug}";
            public static final String SUSPEND = "/{id}/suspend";
            public static final String ACTIVATE = "/{id}/activate";

            public static final class Domains {
                private Domains() {}

                public static final String BASE = Tenants.BASE + "/{tenantId}/domains";
                public static final String BY_ID = "/{domainId}";
                public static final String VERIFY = "/{domainId}/verify";
            }
        }
    }

    /**
     * RBAC, Role & Permission Management endpoints
     */
    public static final class Rbac {
        private Rbac() {}

        public static final String PERMISSIONS = V1 + "/permissions";
        public static final String ROLES = V1 + "/roles";
        public static final String ROLE_BY_ID = "/{id}";
        public static final String ROLE_CLONE = "/{id}/clone";

        public static final String MEMBERSHIPS = V1 + "/memberships";
        public static final String MEMBERSHIP_ROLES = "/{id}/roles";

        public static final String ME_PERMISSIONS = Auth.BASE + "/me/permissions";
    }

    /**
     * Subscription & Feature Management endpoints
     */
    public static final class Subscription {
        private Subscription() {}

        public static final String PLANS = V1 + "/plans";
        public static final String PLAN_BY_ID = "/{id}";
        public static final String PLAN_BY_CODE = "/code/{code}";

        public static final String PLATFORM_SUBSCRIPTIONS = Platform.BASE + "/subscriptions";
        public static final String TENANT_SUBSCRIPTION = V1 + "/subscription";
        public static final String CHANGE_PLAN = "/change-plan";
        public static final String CANCEL = "/cancel";
        public static final String INVOICES = "/invoices";
        public static final String USAGES = "/usages";
        public static final String ENTITLEMENTS = "/entitlements";
    }

    /**
     * Organization Management endpoints
     */
    public static final class Organization {
        private Organization() {}

        public static final String BASE = V1 + "/organization";
        public static final String PROFILE = "/profile";
        public static final String BRANCHES = "/branches";
        public static final String LOCATIONS = "/locations";
        public static final String DEPARTMENTS = "/departments";
        public static final String DEPARTMENTS_TREE = "/departments/tree";
        public static final String DESIGNATIONS = "/designations";
        public static final String POSITIONS = "/positions";
        public static final String REPORTING_RELATIONSHIPS = "/reporting-relationships";
        public static final String STRUCTURE = "/structure";
        public static final String BY_ID = "/{id}";
    }

    /**
     * Employee Management endpoints
     */
    public static final class Employee {
        private Employee() {}

        public static final String BASE = V1 + "/employees";
        public static final String BY_ID = "/{id}";
        public static final String PROFILE = "/{id}/profile";
        public static final String ADDRESSES = "/{id}/addresses";
        public static final String CONTACTS = "/{id}/contacts";
        public static final String EMERGENCY_CONTACTS = "/{id}/emergency-contacts";
        public static final String EDUCATIONS = "/{id}/educations";
        public static final String EXPERIENCES = "/{id}/experiences";
        public static final String BANK_ACCOUNTS = "/{id}/bank-accounts";
        public static final String DOCUMENTS = "/{id}/documents";
        public static final String STATUS = "/{id}/status";
        public static final String TERMINATE = "/{id}/terminate";
        public static final String REJOIN = "/{id}/rejoin";
        public static final String HISTORY = "/{id}/history";
        public static final String INVITE = "/{id}/invite";
        public static final String PRESIGN_UPLOAD = "/{id}/storage/presign-upload";
        public static final String SUB_BY_ID = "/{subId}";
    }
}
