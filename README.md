# HRM SaaS ERP: Complete System Design

*Architecture Blueprint · Multi-Tenant SaaS · Production-Oriented Design · Version 1.0 · December 2026*

## 1. Product Vision and Scope

The product is one multi-tenant HRM SaaS platform that many companies subscribe to. Each company configures its own organization, roles, workflows and policies, and no company can access another company's data.

**Core principle:** one shared software platform, multiple independent companies, isolated business data, configurable business rules.

| Company (example) | Employees | Modules needed |
| --- | --- | --- |
| ABC Garments | 500 | HR, Attendance, Payroll |
| XYZ Technologies | 100 | HR, Leave, Recruitment |
| Rahman Group | 2,000 | All HRM modules |

Each company manages its own employees, departments, attendance, leave, payroll, recruitment, performance, documents, roles, permissions, API security policies and settings, all through its tenant dashboard.

## 2. Technology Stack

| Layer | Technology | Responsibility |
| --- | --- | --- |
| Frontend | Next.js, React, TypeScript | Company dashboard, platform admin, employee portal |
| UI and forms | Tailwind CSS, shadcn/ui, React Hook Form, Zod | Components and validation |
| Server state | TanStack Query | API state management |
| Backend | Java 21, Spring Boot 3 | Business logic and REST APIs |
| Security | Spring Security | Authentication and authorization |
| Persistence | Spring Data JPA, Hibernate, Flyway | ORM and schema migrations |
| Database | PostgreSQL | Platform and tenant data (with Row-Level Security) |
| Cache | Redis | Permission cache, config cache, rate limits, sessions |
| Storage | AWS S3 | Employee documents, payslips |
| Queue | SQS or RabbitMQ | Async jobs |
| Email and realtime | AWS SES, WebSocket | Notifications |
| Docs | OpenAPI / Swagger | API documentation |
| Infra | Docker, Nginx, GitHub Actions | Packaging, routing, CI/CD |
| Monitoring | Prometheus, Grafana | Metrics and alerts |

**Architecture recommendation:** start with a modular monolith, not microservices. Independent business modules inside one Spring Boot application give simpler transactions, debugging and deployment. Extract services later only if real scaling needs justify it.

## 3. Overall System Architecture

```
Company Users / Platform Admin
        |
   Next.js ERP Application
        |
   Nginx / Load Balancer (TLS, WAF, coarse rate limit)
        |
   Spring Boot API (stateless, N instances)
     |  Middleware / filter chain
     |  1 Tenant Resolver
     |  2 Authentication (JWT / API key)
     |  3 Tenant status and subscription guard
     |  4 Dynamic API policy guard
     |  5 RBAC + ABAC authorizer
     |  6 Rate limiter / IP allowlist
     |  7 Audit logger
     |
     +--> PostgreSQL (shared schema, RLS)
     +--> Redis (permission cache, rate limit)
     +--> S3 (documents)
     +--> Queue --> Background workers --> Email / Reports / Payslips
```

| Layer | Responsibility |
| --- | --- |
| Presentation | Next.js interface |
| API | Versioned REST endpoints |
| Authentication | Login, tokens, sessions, MFA, SSO |
| Tenant resolution | Identify the current company |
| Authorization | Roles, permissions, data scope, field rules |
| Business modules | HRM functionality |
| Persistence | PostgreSQL |
| Infrastructure | Redis, S3, queues, email |
| Observability | Logs, metrics, tracing |

Every request passes tenant resolution and authorization before touching tenant-owned data.

## 4. Multi-Tenant Architecture

### 4.1 Tenancy model

| Model | When to use |
| --- | --- |
| **Pooled**: shared database, shared schema, `tenant_id` column + RLS | Default for all tenants |
| **Schema-per-tenant** | Optional for mid-size tenants wanting more isolation |
| **Database-per-tenant** | Enterprise or regulated tenants; routed through `tenants.db_dsn` |

Start pooled. Hide datasource selection behind a routing abstraction so a large tenant can move to a dedicated database later without rewriting the application.

### 4.2 Tenant resolution

```
Host: abc.yourerp.com -> find tenant by verified domain -> Tenant ID 101
 -> authenticate user -> validate tenant membership -> set tenant context
 -> execute tenant-scoped API -> clear context
```

- Use subdomains first, custom domains (hr.abc.com) later.
- Never trust a frontend-supplied tenant ID. For API keys, the key itself identifies the tenant.
- Verify the user belongs to the resolved tenant and that the tenant is active.
- Clear tenant context after every request.

### 4.3 Tenant onboarding (idempotent)

```
Registration -> create tenant (trial) -> create admin identity -> create membership
 -> seed default roles, permissions, settings, workflows, leave types
 -> configure organization -> activate subscription -> company dashboard
```

A retry after a mid-way failure must not create duplicate tenants, memberships or roles.

## 5. Database Design

The database has two logical categories: **global platform data** (tenants, users, plans, permission catalog) and **tenant-owned business data** (every row carries `tenant_id`).

### 5.1 SaaS platform tables

| Table | Purpose |
| --- | --- |
| `tenants` | Company record: name, slug, status (trial, active, suspended, cancelled), plan, region, timezone, currency |
| `tenant_domains` | Subdomains and verified custom domains |
| `plans` | Plan definitions and limits (employees, API rpm, storage) |
| `features` / `plan_features` | Feature catalog and plan entitlements |
| `tenant_features` | Per-tenant overrides on top of the plan |
| `subscriptions`, `subscription_invoices` | Billing |
| `users` | Global login identity (email, password hash, MFA secret) |
| `tenant_memberships` | User-to-company link; one user can belong to many companies |
| `platform_settings` | Global configuration |

```sql
CREATE TABLE tenants (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  name VARCHAR(150) NOT NULL,
  slug VARCHAR(100) NOT NULL UNIQUE,
  status VARCHAR(30) NOT NULL,
  plan_id BIGINT, db_dsn TEXT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
```

### 5.2 Identity and dynamic access tables

| Table | Purpose |
| --- | --- |
| `permissions` | Global catalog, owned by the platform and seeded from code (e.g. `employee.view`, `payroll.approve`) |
| `roles` | Per-tenant roles; `is_system` for seeded defaults; optional `parent_role_id` for inheritance |
| `role_permissions` | `effect` (allow/deny), `data_scope`, `conditions` (ABAC JSON), `field_rules` (hide/readonly) |
| `membership_roles` | Role assignment with optional scope (branch/department) and `valid_from` / `valid_to` for delegation |
| `user_permission_overrides` | Per-user exceptions with expiry |

A tenant can compose roles only from existing permissions. It can never invent permission codes, and it can never grant platform-level privileges or permissions beyond its own delegation authority.

### 5.3 Dynamic API security tables

| Table | Purpose |
| --- | --- |
| `api_endpoints` | Registry of every endpoint (method, path, permission code, feature code, default rate limit), auto-synced from code on deploy |
| `tenant_api_policies` | Per-company overrides: enabled, rate limit, require MFA, IP allowlist, allowed hours, extra conditions |
| `tenant_security_settings` | Password policy, MFA policy, session timeout, SSO config, IP allowlist, API access toggle |
| `api_keys` | Hashed keys with prefix, scopes (subset of permissions), IP allowlist, rate limit, expiry, revocation |
| `webhooks` | Outbound webhooks with HMAC secret and event list |

### 5.4 Tenant configuration tables

| Table | Purpose |
| --- | --- |
| `tenant_settings` | Typed key-value settings, validated by JSON Schema (e.g. `attendance.grace_min`, `leave.carry_forward`) |
| `custom_fields` | Company-defined fields on employee, candidate and other entities, with visibility by role |
| `workflows` | Approval chain definitions (versioned JSON: steps, conditions, approvers, SLA, escalation) |
| `workflow_instances`, `workflow_tasks` | Running approvals and their tasks |

### 5.5 Organization, employee and documents

| Area | Tables |
| --- | --- |
| Organization | `organizations`, `branches`, `departments`, `designations`, `job_positions`, `work_locations`, `reporting_relationships` |
| Employee | `employees`, `employee_profiles`, `employee_addresses`, `employee_contacts`, `employee_emergency_contacts`, `employee_educations`, `employee_experiences`, `employee_bank_accounts` (encrypted), `employee_status_histories`, `employee_employment_histories` |
| Documents | `employee_documents`, `document_categories`, `document_access_policies` (files in S3; DB stores key, name, type, size, uploader) |

**Key distinction:** a user is an authentication identity; an employee is an HR business record. A user may link to an employee, and an employee may exist without a login.

### 5.6 Attendance and leave

| Area | Tables |
| --- | --- |
| Attendance | `shifts`, `shift_assignments`, `attendance_records`, `attendance_adjustment_requests`, `holidays`, `holiday_assignments`, `work_schedules`, `attendance_policies` |
| Leave | `leave_types`, `leave_policies`, `leave_policy_assignments`, `leave_balances`, `leave_requests`, `leave_approval_steps`, `leave_transactions` |

- Attendance uniqueness: tenant + employee + work date + shift, not a naive one-record-per-day rule.
- Leave balances are ledger-based: store accruals, usage, adjustments and reversals in `leave_transactions` rather than editing a balance directly.

### 5.7 Payroll

`salary_structures`, `salary_components`, `employee_salary_assignments` (effective-dated), `payroll_runs`, `payroll_items`, `payroll_item_components`, `payroll_adjustments`, `payslips`, `tax_rules`.

```
Basic 30,000 + House 10,000 + Medical 5,000 = Gross 45,000
Gross 45,000 - Tax 2,000 - Other deductions 1,000 = Net 42,000
```

Salary components and formulas are configurable per company, evaluated in a sandboxed expression engine (e.g. `BASIC * 0.5`) with deterministic results and no arbitrary code execution. Payroll data needs stricter access than ordinary employee data: `employee.view` must never imply salary visibility.

### 5.8 Recruitment, performance, notifications, audit

| Area | Tables |
| --- | --- |
| Recruitment | `job_postings`, `candidates`, `candidate_applications`, `recruitment_stages`, `interviews`, `interview_feedback`, `job_offers` |
| Performance | `performance_cycles`, `performance_goals`, `performance_reviews`, `performance_feedback`, `performance_ratings` |
| Notifications | `notifications`, `notification_preferences`, `notification_templates`, `notification_delivery_logs` |
| Audit | `audit_logs` (tenant, actor, action, module, entity, old/new values, IP, user agent, timestamp); append-only, partitioned monthly |

Candidates stay separate from employees until hired.

### 5.9 Tenant isolation in the database

- Every tenant-owned table has `tenant_id BIGINT NOT NULL`.
- Composite uniqueness and foreign keys prevent cross-tenant relationships: `UNIQUE (tenant_id, id)` and `FOREIGN KEY (tenant_id, department_id) REFERENCES departments (tenant_id, id)`.
- PostgreSQL Row-Level Security as defense in depth:

```sql
ALTER TABLE employees ENABLE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON employees
  USING (tenant_id = current_setting('app.current_tenant')::BIGINT);
```

The application sets `SET LOCAL app.current_tenant` at the start of each transaction, uses a non-superuser role without `BYPASSRLS`, and must guarantee connection-pool reuse cannot leak tenant context. RLS complements, and never replaces, service-layer authorization.

## 6. Module Architecture

| Module | Depends on | Provides |
| --- | --- | --- |
| SaaS Core | none | Tenant, plans, subscription |
| Identity and Access | SaaS Core | Users, memberships, roles, permissions |
| Tenant Configuration | SaaS Core | Settings, custom fields, workflows |
| Organization | SaaS Core | Branches, departments, designations |
| Employee | Organization, Identity | Employee records |
| Attendance | Employee, Organization | Attendance data |
| Leave | Employee, Organization, Workflow | Leave data |
| Payroll | Employee, Attendance, Leave | Salary processing |
| Recruitment | Organization | Candidates and hiring |
| Performance | Employee | Reviews |
| Documents | Employee | Employee documents |
| Notifications, Reports | Multiple modules | Delivery and HR reports |

**Dependency rule:** modules never use another module's repositories directly. They call application services or interfaces. For example, Payroll asks the Attendance service for an approved attendance summary.

## 7. Authentication

```
Login -> validate credentials -> validate tenant membership -> access token (15 min)
 -> rotating refresh token in Secure HttpOnly SameSite cookie -> return user info
```

- Argon2id or BCrypt hashing, login throttling and lockout, breached-password check.
- Short-lived JWT carrying only `sub`, `tenant_id`, `member_id`, `session_id` and a permission version; the permission set is **not** stored in the token, so role changes apply immediately.
- Refresh-token rotation with reuse detection; reuse revokes the whole session family.
- Per-tenant MFA (TOTP / WebAuthn) and SSO (SAML / OIDC) with optional enforcement.
- A user in several companies selects a company context (`GET /auth/tenants`, `POST /auth/switch-tenant`); the active tenant is validated against membership on every request.

## 8. Dynamic Authorization (RBAC + ABAC)

Authorization checks permissions, never role names:

```java
@PreAuthorize("hasAuthority('employee.view')")
@GetMapping
public Page<EmployeeResponse> list(Pageable p) { return service.list(p); }
```

### 8.1 Role model

Role = permissions + data scope + optional ABAC conditions + field rules. Default roles seeded per tenant (editable): Tenant Admin, HR Manager, Manager, Employee. Companies can create unlimited custom roles such as Payroll Officer, Recruitment Manager or Branch HR.

### 8.2 Data scopes

| Scope | Meaning | Filter produced |
| --- | --- | --- |
| OWN | Own records | `employee_id = :me` |
| DIRECT\_REPORTS | Direct reports (or subtree) | `manager_id = :me` |
| DEPARTMENT | Own department(s) | `department_id IN (:mine)` |
| BRANCH | Own branch(es) | `branch_id IN (:mine)` |
| TENANT | All company records | tenant filter only |
| CUSTOM | Compiled from conditions JSON | generated |

Release 1 implements OWN, DEPARTMENT and TENANT; add the others as workflows require.

### 8.3 ABAC conditions (evaluated at runtime)

```json
{ "all": [
  {"attr": "resource.department_id", "op": "in", "value": "$subject.managed_department_ids"},
  {"attr": "resource.status", "op": "!=", "value": "terminated"},
  {"attr": "env.time", "op": "between", "value": ["08:00", "20:00"]}
]}
```

### 8.4 Decision algorithm

```
authorize(subject, permission, resource):
 1. Load permission set (Redis, else build from roles + parents + overrides)
 2. Any explicit DENY -> reject (deny wins)
 3. No ALLOW -> reject
 4. Merge scopes: widest allowed data scope
 5. Evaluate ABAC conditions against subject / resource / environment
 6. Return { allowed, scopeFilter, fieldRules }
```

**Cache invalidation:** any change to roles, permissions, assignments or overrides publishes an invalidate event over Redis pub/sub; a 10-minute TTL is the safety net. Cache keys are always tenant-prefixed, e.g. `tenant:101:permissions:member:50`.

### 8.5 Field-level security

A response serializer strips or masks fields (salary, bank account, national ID) according to `field_rules`; on writes, the same rules reject changes to read-only fields.

## 9. Dynamic API Security Pipeline

Every request runs this pipeline. The policies are data, so each company configures its own API security from its dashboard without redeploying.

| Step | Check |
| --- | --- |
| 1. Tenant resolver | Host or key to tenant; reject unknown (404) or suspended (402/403) |
| 2. Authentication | JWT or API key; session valid in Redis; token tenant equals resolved tenant |
| 3. Endpoint lookup | Match method + path in `api_endpoints` to find permission and feature code |
| 4. Feature gate | Plan and tenant feature entitlement includes the feature |
| 5. Tenant API policy | Endpoint enabled, IP allowlist, allowed hours, MFA-verified session if required |
| 6. Rate limit | Token bucket in Redis keyed by tenant, member and endpoint; limit = policy, else plan, else default |
| 7. Authorization | Permission check returning scope filter and field rules |
| 8. Service layer | Scope filter injected into queries |
| 9. Response serializer | Field masking |
| 10. Audit logger | Asynchronous record of who, what, before/after, IP |

```java
@Component
public class DynamicSecurityFilter extends OncePerRequestFilter {
  protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) {
    Endpoint ep = registry.match(req.getMethod(), req.getRequestURI()); // cached
    if (!ep.isPublic()) {
      features.assertEnabled(tenant(), ep.featureCode());
      policies.assertAllowed(tenant(), ep, clientIp(req), Instant.now(), mfaVerified());
      rateLimiter.consume(tenant(), member(), ep);
      Decision d = authz.check(subject(), ep.permissionCode(), req);
      if (!d.allowed()) throw new AccessDeniedException("Forbidden");
      ScopeContext.set(d.scopeFilter(), d.fieldRules());
    }
    chain.doFilter(req, res);
  }
}
```

Controllers only declare the required permission. A startup job syncs these declarations into `api_endpoints`, so the registry always matches the code.

**API keys:** shown once, stored as a SHA-256 hash with a visible prefix (`hrm_live_ab12...`); scopes are a subset of the creator's permissions; per-key IP allowlist, rate limit, expiry and rotation. Outbound webhooks are signed with HMAC-SHA256.

## 10. Tenant Configuration and Company Dashboard

### 10.1 Configuration resolution

```
user preference -> tenant_settings -> plan default -> platform default
```

Every setting has a JSON Schema in a platform registry, so the dashboard renders and validates forms automatically. Settings are cached in Redis per tenant and invalidated on update.

### 10.2 What each company can configure

| Area | Options |
| --- | --- |
| Organization | Branches, departments, designations, grades, holidays, work week |
| Leave | Types, accrual, carry forward, encashment, approval workflow |
| Attendance | Shifts, grace time, geo-fence, IP/device rules, overtime |
| Payroll | Cycle, components and formulas, tax slabs, bank file format, payslip template |
| Custom fields | On employee, candidate and other entities |
| Workflows | Approval chains with conditions, SLA and escalation |
| Security | Roles and permissions, MFA, SSO, IP allowlist, session rules, per-endpoint API policies |
| Branding | Logo, colors, custom domain, email templates |
| Integrations | API keys, webhooks, biometric devices, accounting export |

### 10.3 Company dashboard sections

| Section | Screens | Permission |
| --- | --- | --- |
| Overview | Headcount, attendance today, pending leave, payroll status, alerts | `dashboard.view` |
| People | Employee list and profile, org chart, documents | `employee.*` |
| Access Control | Role matrix editor (permission x scope x field rules), user role assignment, delegations | `iam.role.manage` |
| Security Center | Password and MFA policy, SSO, IP allowlist, API policy editor, sessions, audit log | `security.manage` |
| API and Integrations | API keys, webhooks, delivery logs | `integration.manage` |
| Configuration | Settings, custom fields, workflow designer, leave/shift/payroll setup | `config.manage` |
| Subscription | Plan, usage, invoices | `billing.manage` |

The role editor groups permissions by module, with allow/deny, a data-scope selector, an optional condition builder and a field-visibility picker, plus a "preview as role" mode.

## 11. Backend Design (Spring Boot)

```
com.yourerp
 ├─ common/        config, exception, response, validation, audit
 ├─ security/      jwt, authentication, authorization engine, api-policy, rate-limit, field-filter
 ├─ tenancy/       context, resolver, filter, service
 ├─ platform/      tenant, plan, subscription, domain, billing
 ├─ identity/      user, membership
 ├─ access/        role, permission, rolepermission, membershiprole
 ├─ config/        settings, custom-fields, workflows
 ├─ organization/  branch, department, designation, worklocation
 ├─ employee/ attendance/ leave/ payroll/ recruitment/ performance/
 ├─ document/ notification/ reporting/
 └─ infrastructure/ redis, s3, messaging, email, scheduler
```

Each feature module contains `controller`, `service`, `repository`, `entity`, `dto` (request/response), `mapper`, `specification`, `projection` and `enums`.

**Rules:** controllers handle HTTP only; services own business rules and transactions; repositories handle persistence; DTOs define API contracts; tenant context is resolved centrally; tenant-owned queries must never bypass tenant isolation; cross-module calls go through services, never foreign repositories.

## 12. Frontend Design (Next.js)

```
src/
 ├─ app/ (auth) login, register, forgot/reset password
 │       (platform) platform-admin
 │       (tenant) dashboard: employees, organization, attendance, leave, payroll,
 │                recruitment, performance, documents, reports, notifications,
 │                settings: company, users, roles, permissions, security, subscription
 ├─ components/ ui, layout, tables, forms, shared
 ├─ features/   employee, attendance, leave, payroll, recruitment, access-control, organization
 └─ hooks, lib, services, stores, types, config, middleware.ts
```

The app calls `GET /me/access` once after login to receive menus, permissions and field rules, then drives the UI through a `usePermissions()` hook, a `<PermissionGuard permission="employee.create">` component and a permission-filtered sidebar. **Frontend checks are UX only; the backend is the security boundary.**

## 13. API Design

Base URL: `https://api.yourerp.com/api/v1`. Conventions: cursor pagination, `?fields=` selection, `Idempotency-Key` on POST, `Retry-After` on 429, and a standard envelope:

```json
{ "success": true, "message": "Employee created", "data": { "id": 1001 } }
{ "success": false, "code": "FORBIDDEN", "message": "You do not have permission", "traceId": "..." }
```

| Group | Key endpoints |
| --- | --- |
| Auth | `POST /auth/register, /login, /refresh, /logout, /forgot-password, /reset-password, /mfa/verify`; `GET /auth/me, /auth/tenants`; `POST /auth/switch-tenant`; `GET /me/access` |
| Platform (super admin only) | `/platform/tenants` CRUD, `/platform/tenants/{id}/status`, `/platform/plans`, `/platform/subscriptions`, `/platform/domains` |
| Access (IAM) | `GET /access/permissions`; `/access/roles` CRUD; `PUT /access/roles/{id}/permissions`; `POST/DELETE /access/memberships/{id}/roles`; `GET /access/me/permissions` |
| Security | `GET/PUT /security/settings, /security/api-policies`; `/security/api-keys`; `/security/sessions`; `GET /audit-logs` |
| Configuration | `/config/settings/{key}`, `/config/custom-fields`, `/config/workflows`, `/config/features` |
| Organization | `/organization/departments, /branches, /designations` CRUD |
| Employee | `/employees` CRUD, `/employees/{id}/profile, /documents, /history`, `/employees/import` |
| Attendance | `POST /attendance/check-in, /check-out`; `GET /attendance/me, /attendance`; `/attendance/adjustments` and approve; `/attendance/reports` |
| Leave | `/leave/types`, `/leave/requests` plus approve/reject, `/leave/balances/me`, `/leave/balances/{employeeId}` |
| Payroll | `/payroll/salary-structures`; `/payroll/runs` plus `calculate, approve, finalize`; `/payroll/payslips/me, /payroll/payslips/{id}` |
| Recruitment, Performance | `/jobs, /candidates, /interviews, /offers`; `/performance/cycles, /goals, /reviews` |
| Workflow and reports | `/workflows/tasks` (my approvals), `/reports/{code}` |

Status codes: 200, 201, 204, 400 validation, 401 unauthenticated, 403 unauthorized, 404 not found or intentionally concealed, 409 conflict, 429 rate limited, 500 unexpected.

## 14. Key Business Workflows

**Employee onboarding:** HR creates employee, system validates and checks code uniqueness, saves, uploads documents, optionally invites a user account and assigns a tenant role, sends a welcome notification. Employee creation and user invitation are separable.

**Leave approval (configurable):** employee applies, system validates policy and balance, workflow engine creates step-1 task, approver acts (permission plus scope checked), conditions decide the next step (for example HR approval only above 5 days), a leave transaction updates the balance, employee is notified, audit entry and webhook fire. Approval steps come from the tenant's workflow definition, never hardcoded.

```json
{ "steps": [
  {"order": 1, "approver": {"type": "line_manager"}, "sla_hours": 24},
  {"order": 2, "approver": {"type": "role", "role": "HR Manager"},
   "when": {"field": "days", "op": ">", "value": 5}}
], "on_timeout": "escalate_next" }
```

**Role change takes effect instantly:** admin saves permissions, transaction commits, audit logged, invalidate event published, all instances drop the cache, the next request rebuilds permissions.

**Payroll state machine:**

```
DRAFT -> CALCULATING -> REVIEW -> APPROVED -> FINALIZED   (plus REJECTED / CANCELLED, audited)
```

Calculation loads eligible employees, salary assignments, attendance summary and leave adjustments, applies tenant formulas, and validates totals. Finalization locks the run and triggers payslip generation. Finalized records are immutable; corrections go through adjustment or reversal entries in a later run. Calculate, approve and finalize are separate permissions.

## 15. Security Architecture

| Risk | Protection |
| --- | --- |
| Cross-tenant access | Tenant scoping, composite FKs, RLS, cross-tenant test suite |
| Broken access control | Backend permission enforcement on every endpoint, deny-wins evaluation |
| Privilege escalation | Delegation limits; tenants cannot create permissions or grant platform roles |
| SQL injection | Parameterized queries only |
| XSS / CSRF | Output encoding, CSP, cookie protections and CSRF tokens for cookie flows |
| Brute force | Rate limiting, login throttling, lockout |
| Token theft | Short-lived tokens, refresh rotation with reuse detection |
| Sensitive data | AES-256-GCM column encryption for national ID, bank and salary; per-tenant data keys wrapped by KMS |
| File access | Tenant-prefixed S3 paths, short-lived signed URLs after permission check |
| Payroll tampering | Approval states, immutability after finalization, audit history |
| Audit | Append-only logs, restricted access, tenant-viewable with export |

Payment and payroll endpoints use idempotency keys. CORS is strict per tenant domain, with standard security headers.

## 16. Background Jobs and Notifications

Long work never runs inside an HTTP request: payroll processing, payslip PDFs, email, attendance processing, leave accrual, reports and document validation all run on workers.

**Transactional outbox:** when payroll is finalized, update the status and insert an outbox event in the same database transaction; a publisher reads pending events and sends them to the queue; a worker generates payslips; the event is marked processed. Workers must be idempotent so retries never create duplicate payslips, emails or transactions. Per-tenant queue concurrency caps stop one large tenant starving the others.

## 17. Infrastructure and Deployment

| Component | Initial deployment |
| --- | --- |
| Frontend | Next.js on VPS or managed hosting |
| Backend | Spring Boot Docker containers behind Nginx |
| Database | Managed PostgreSQL, multi-AZ, PITR backups |
| Redis | Managed or private instance |
| Storage / Queue | AWS S3 / AWS SQS |
| SSL | Let's Encrypt or managed certificates |
| CI/CD / Monitoring | GitHub Actions / Prometheus + Grafana |

Kubernetes is not needed for the first production release. For staging, Docker Compose with backend, frontend, PostgreSQL and Redis is enough. In production use secrets management, health checks, resource limits and private networking, and never expose PostgreSQL or Redis publicly.

## 18. Scalability and Performance

- **Indexing:** composite indexes lead with `tenant_id`, e.g. `(tenant_id, department_id)`, `(tenant_id, employee_id, attendance_date)`; tune with `EXPLAIN ANALYZE`.
- **Partitioning:** `attendance_records` and `audit_logs` by month; hash by tenant for the largest tenants.
- **Caching:** tenant config, permission sets, entitlements, reference data and dashboard summaries, always under tenant-prefixed keys.
- **Growth path:** (1) shared schema with strong isolation, (2) indexes, partitions, read replicas, pool tuning, (3) dedicated databases for large or regulated tenants.
- **Noisy neighbor control:** per-tenant rate limits and queue caps.

## 19. Subscription and Feature Management

| Feature | Starter | Professional | Enterprise |
| --- | --- | --- | --- |
| Employee limit | 50 | 500 | Custom |
| Employee, Attendance, Leave | Yes | Yes | Yes |
| Payroll, Recruitment, Performance | No | Yes | Yes |
| Advanced reports | No | Yes | Yes |
| Custom roles | Basic | Yes | Yes |
| API access and policy editor | No | Limited | Full |
| Dedicated database | No | Optional | Optional |

Subscription entitlement decides whether a tenant may use a feature; user permission decides whether a person may perform an action inside it. **Both checks are required**, and both are enforced in the backend, not only by hiding menus.

## 20. Non-Functional Requirements

| Category | Initial target |
| --- | --- |
| Tenant isolation | Zero cross-tenant data access |
| API performance | p95 under 500 ms for ordinary reads at expected load |
| Availability | 99.5% initial service target; RPO 5 min, RTO 1 h |
| Backup | Automated backups with tested restoration and per-tenant export |
| Compliance | Data residency by region, GDPR export and erasure, retention policies |
| Observability | Structured logs with tenant and trace IDs, per-tenant metrics, alerts on latency and errors |
| Maintainability | Modular architecture, versioned migrations, versioned workflow and setting definitions |

These are design targets to be validated through load testing.

## 21. Testing Strategy

| Test type | Focus |
| --- | --- |
| Unit | Calculations, validation, formula engine |
| Integration | Services and repositories on PostgreSQL (Testcontainers) |
| API contract | Request/response shapes and permission mapping for every endpoint |
| Security | Authentication, authorization, privilege escalation |
| **Tenant isolation** | User of Tenant A requests Tenant B's employee: must be denied at API, service and database levels; runs in CI |
| Workflow | Leave and payroll approvals and state transitions |
| Load | Concurrent users, payroll batch size (k6) |
| Frontend | Forms, navigation, permission guards (Playwright) |

Tooling: JUnit 5, Mockito, Spring Boot Test, Testcontainers, Playwright, k6.

## 22. Development Roadmap

| Phase | Scope |
| --- | --- |
| 1. SaaS Foundation | Tenant registration and resolution, authentication, memberships, default roles and permissions, plans, isolation, RLS |
| 2. Organization and Employee | Branches, departments, designations, employee CRUD and profiles, documents, invitations |
| 3. Access Control and Security | Dynamic roles, permission assignment, data scopes, API policy engine, audit logs, dynamic navigation |
| 4. Configuration | Settings engine, custom fields, workflow designer |
| 5. Attendance | Shifts, check-in/out, adjustments, holidays, reports |
| 6. Leave | Types, policies, ledger balances, applications, approvals |
| 7. Payroll | Structures, components, formula engine, runs, approval, payslips |
| 8. Recruitment | Postings, candidates, interviews, offers, conversion to employee |
| 9. Performance | Cycles, goals, reviews, feedback |
| 10. Reporting and Notifications | Dashboards, exports, email and realtime notifications |
| 11. Production Readiness | Subscription enforcement, billing, custom domains, backup and restore, monitoring, security and load testing, SSO, dedicated-database option |

**First milestones:** (1) database and backend foundation: schema, Flyway, tenant and user entities, tenant resolution, Spring Security, tenant-aware repositories; (2) authentication and access control: registration, login, tenant selection, default roles, permission catalog, role and user-role management; (3) frontend foundation: login, tenant layout, company switcher, permission-based sidebar, role and user management UI.

## 23. Key Design Decisions

| Decision | Choice |
| --- | --- |
| Architecture | Modular monolith |
| Database | PostgreSQL, shared schema with `tenant_id` + RLS |
| Tenant identification | Subdomain first, custom domain later |
| Authentication | Global user + tenant memberships, JWT + rotating refresh |
| Authorization | Dynamic RBAC + ABAC + data scope + field rules |
| API security | Registry-driven, per-tenant policies, configurable from the dashboard |
| Frontend / Backend | Next.js modular app / Spring Boot feature-based modules |
| Migrations | Flyway |
| Jobs | SQS or RabbitMQ with transactional outbox |
| Documents | S3 with signed URLs |
| Deployment | Docker + Nginx, managed PostgreSQL |

**Guiding principle:** build tenant resolution, authentication, authorization, subscription checks, auditing and common infrastructure once and centrally. Each HRM module then focuses only on its own business rules, so Attendance, Leave, Payroll and later modules never reimplement tenant security.