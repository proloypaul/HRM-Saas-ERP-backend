# Attendance production readiness report

## Verdict

**Not ready for production or a million-tenant rollout.** The module has a useful domain structure, tenant-qualified repository methods, transactions, audit events, calculation snapshots and some locking. Authorization and payroll integrity gaps are release blockers. Capacity is unmeasured. This is a source review of the current working tree, including uncommitted changes. No production database, deployment settings or load-test results were available.

Java paths below are relative to `backend/src/main/java/com/hrm/saas/` unless noted. Short domain paths such as `attendance/controller/` and `tenant/filter/` refer to `domain/attendance/controller/` and `domain/tenant/filter/` respectively. Configuration and migration paths refer to `backend/src/main/resources/`. Findings describe code behavior; deployed infrastructure may add controls that were not supplied.

## Current request flow

All routes start with `/api/v1/attendance`.

| Route | Current behavior |
| --- | --- |
| POST /check-in | Resolves employee within principal tenant, defaults to the linked employee, checks optional idempotency key and existing open session, resolves tenant-local date and shift assignment, saves daily record, session and event. |
| POST /check-out | Resolves employee, locks an existing open session, closes it using server time, calculates totals and writes a snapshot and event. |
| GET /my-today | Reads the linked employee's record for the tenant-local calendar date. Returns a successful response with null data when absent. |
| GET/POST /adjustments and POST /adjustments/{id}/review | Lists tenant requests, accepts a reason/date and optional employee, and reviews pending requests. Approval edits the first session or creates one and recalculates. |
| GET /periods/{year}/{month}, POST .../lock and .../unlock | Reads or changes a monthly lock. Only adjustment submission and review check the lock. |
| /shifts, /schedules, /assignments | Manages shifts, schedule days and employee assignments. Shift edits create version rows. |
| /holiday-calendars, /holidays, /holiday-assignments, /attendance-policies, /overtime-policies | Manages tenant configuration. Several stored settings are not applied by the punch engine. |

For a normal employee, call check-in and check-out with a tenant-scoped access token. An empty body is accepted. Check-in accepts an optional `idempotencyKey`, source, coordinates and notes. An employee ID can be supplied for a target employee. Do not rely on delegated punches or idempotency in production until the fixes below are verified.

## Release blockers

| Priority | Finding and evidence | Recommended correction |
| --- | --- | --- |
| P0 | Administrative endpoints have no attendance permission checks. `config/SecurityConfig.java:63–66` requires only authentication for these routes. `attendance/controller/HolidayPolicyController.java`, `ShiftScheduleController.java` and `AttendanceAdjustmentController.java:77–108` allow authenticated users to change policies, shifts, assignments and period locks. Adjustment listing is tenant-wide. | Enforce tenant-scoped permissions on every operation, preferably at service boundaries with method security. Separate self, team, tenant administration and payroll privileges. Add deny tests for each route and data scope. |
| P0 | Dynamic RBAC is bypassed in punch delegation and review. `AttendanceController.java:32,50` checks literal `ATTENDANCE_MANAGE`; `AttendanceAdjustmentController.java:65` checks `ATTENDANCE_APPROVE`. Catalog codes are `attendance.create/view/approve` in `rbac/constants/RbacPermissions.java:18–20`. Tenant JWT generation at `auth/security/JwtTokenProvider.java:74–92` includes roles but no authorities. Non-owner permission checks therefore fail for normally issued tenant tokens. Owner shortcut bypasses permission revocations. `rbac/security/PermissionSecurityEvaluator.java` already exposes effective permission checks. | Use the catalog and effective permission evaluator, add distinct manage, delegate and period permissions, and enforce employee/team scope. Test owner overrides and role changes. Avoid trusting stale JWT permissions for authorization. |
| P0 | `AttendanceAdjustmentServiceImpl.java:59–69` accepts any employee ID within the tenant without checking actor ownership or delegation. A user can submit for another employee. `reviewAdjustment:90–101` has no self-approval prohibition or reporting-line scope. | Derive self identity from the authenticated user. Require explicit delegated rights for others, constrain reviewers to authorized scope and prohibit self-approval where required. Scope reads similarly. |
| P0 | Tenant boundary is mostly explicit query filtering. `tenant/filter/TenantResolutionFilter.java:58–65,98–107` resolves host and permits unresolved hosts; `auth/security/JwtAuthenticationFilter.java:66–71` does not compare token tenant to resolved host tenant. No persistence-level tenant filter/RLS was found. Plain repository methods and foreign keys can bypass tenant scoping. Non-tenant tokens are accepted as authenticated by the general rule. | Require tenant-scoped tokens and active membership/tenant for tenant APIs. Bind and compare trusted host, token and request tenant according to deployment policy. Fail closed on mismatch. Add database tenant isolation or scoped access enforcement and composite tenant-aware foreign keys. Test token/host mismatch, suspended tenants and account/platform tokens. |
| P0 | `AttendanceCoreServiceImpl.java:70–86,125–145` checks for an open session before inserting without a lock. Session entity has a nonunique idempotency index and no unique open-session constraint. Two requests can both pass. Catching a save exception does not reliably catch commit-time errors or recover a rollback-only transaction. | Serialize mutations per tenant/employee using a stable locked row or equivalent. Add database uniqueness for one open session and idempotency keys, plus daily record uniqueness. Handle conflicts outside failed transactions and retry safely. Store request fingerprint and replay result; reject key reuse with different payload. Add checkout idempotency. |
| P0 | Period locks are not checked by check-in, checkout, auto-checkout or daily generation. `AttendanceAdjustmentServiceImpl.java:208–220` checks a lock without coordinating with concurrent locking. Payroll can change after lock. | Define the authoritative period state and transaction locking protocol shared by all writers and lock/unlock. Decide how late punches and automation enter a controlled correction workflow. Audit who unlocked and why. |
| P0 | `application-dev.yml` enables Hibernate schema update and disables Flyway. `db/migration/V1__baseline_schema.sql` creates only a system audit table. Entity annotations do not prove deployed constraints exist. Default profile is dev in `application.yml`, with development credentials and a fixed JWT secret fallback. | Create reviewed, versioned migrations for all tables, indexes and constraints. Production must require secrets, explicitly select production config, validate schema, disable automatic DDL and fail startup on unsafe settings. Rotate any deployed default credentials and keys. |

## High-priority correctness and security

- **Night shifts and effective dating.** `AttendanceCoreServiceImpl.java:75–94` uses the local calendar date directly. `engine/AttendanceDateResolver.java` is unused and its end-time-plus-two-hours comparison also needs midnight boundary tests. Checkout finds any open session, but today does not show the previous day's overnight record. Resolve the applicable effective shift and business date, including DST transitions, grace windows and shifts crossing midnight.
- **Schedules and holidays.** The calculation entry point in `engine/AttendanceCalculationService.java:35–44` always passes false for holiday/weekend. The daily job only uses the default holiday calendar, ignoring branch/department assignments, and only examines schedule days for missing records. Punch calculation uses the mutable shift, not its immutable version, and does not resolve work schedule day overrides. Apply effective policy, shift version and scoped calendar consistently to punches, adjustments and jobs.
- **Policy enforcement.** Geolocation and approval flags are stored but not enforced in punch/adjustment flows. `CheckInRequest` and `CheckOutRequest` lack validation and controller bodies lack `@Valid`. Bound coordinates, lengths and source values, require paired coordinates when configured, and treat client source/location as untrusted. Checkout notes are accepted but ignored. Validate policy ranges, threshold ordering and allowed rounding modes. Ensure one active default policy per tenant.
- **Overtime and status.** `engine/DefaultOvertimeCalculator.java` implements daily overtime only despite weekly/type fields. `AttendanceStatusResolver.java` labels short sessions absent and ignores early departure for status. Break minutes are copied from shift configuration, while worked minutes sum full session durations. Define paid/unpaid breaks, weekly calculations, rounding, holidays and payroll rules explicitly. Test against agreed examples.
- **Adjustment integrity.** `AttendanceAdjustmentServiceImpl.java:123–155` edits the first session, clamps negative duration to zero, marks it adjusted even if still open, and may overwrite the wrong session on split days. Concurrent reviews are not explicitly serialized. Validate requested times against date, ordering, overlaps and limits. Preserve original punches and immutable before/after audit history. Reconcile missing-checkout state and use explicit session IDs.
- **Policy/configuration integrity.** `ShiftScheduleServiceImpl.java:268–286` silently drops an unknown or foreign shift ID. Assignment overlap checks and version increments can race. Validate references and duplicate schedule days, use database constraints/locks where applicable, and reject invalid state transitions. `HolidayPolicyServiceImpl.java` does not enforce a unique default policy.
- **Browser security.** `SecurityConfig.java:57` disables CSRF while JWT authentication also accepts cookies. Protect cookie-authenticated mutations with CSRF defenses and secure cookie settings. Restrict CORS, validate trusted proxy headers and avoid trusting raw remote IP as the end-user address. Default dev SQL bind tracing can expose sensitive data.
- **Job activation.** `AttendanceAutomationScheduler.java` declares hourly and daily jobs, but no `@EnableScheduling` was found in source. Verify activation in the deployed application. Once enabled, each replica can run the same jobs. Use durable distributed job claims, per-tenant checkpoints, retries and idempotent writes. Cron uses server timezone by default, not each tenant timezone.
- **Subscription enforcement.** An entitlement evaluator exists, but attendance controllers/services do not invoke it. If attendance is a paid feature, enforce entitlement and suspension at the tenant boundary and define downgrade behavior.

## Capacity and scaling

No measured requests/second or maximum tenant count can be inferred from source. The dev Hikari pool is 10 connections per application instance. A connection is held during each transactional punch, and requests perform multiple queries and writes. Checkout also calculates and stores a snapshot. Pool size alone is not a throughput guarantee.

Illustrative sizing only, assuming 1,000,000 companies, 100 employees each and 20% punching in a 15-minute window:

- 100 million employees; 20 million check-ins / 900 seconds = about **22,222 check-ins/second** before retries.
- Two punches per employee per day = 200 million punches/day, about 2,315/second averaged over 24 hours. Peak and checkout traffic must be modeled separately.
- At a hypothetical 100 ms connection hold time, 10 connections permit at most about 100 requests/second per instance under ideal conditions. Measure actual hold times and database saturation before sizing. Adding replicas can overload PostgreSQL.

The current automation loads all tenants, then all employees or open sessions per tenant and processes them in long transactions. Daily generation queries assignments per employee and potentially schedule days per employee (`attendance/automation/AttendanceAutomationService.java:109–168`). This is unbounded memory and N+1 work. Synchronous sequential tenant iteration also delays later tenants. Replace with keyset-paginated batches, bounded transactions, bulk lookups/inserts and partitioned durable work queues with per-tenant fairness. Use selective queries for overdue sessions. Avoid one global transaction per tenant.

### Validation plan

1. Establish SLOs with product owners. Example targets for testing are p95 under 300 ms, p99 under 1 s and error rate below 0.1% at the agreed peak. These are proposed targets.
2. Run against production-like PostgreSQL, Redis, connection limits and data volume. Use realistic tenant skew, employee counts, split shifts, retries, simultaneous punches and background jobs.
3. Test ramp, spike, sustained soak, hot tenant, one noisy tenant and dependency failure. Measure latency percentiles, successful throughput, pool wait, DB CPU/I/O, locks, deadlocks, queue lag, errors and tenant fairness.
4. Verify invariants after every run. At most one open session per employee, one daily record per date, no duplicate events on replay, no cross-tenant reads, locked periods unchanged, and payroll totals reproducible.
5. Profile query plans with production-scale distributions. Index tenant/employee/status/date access, evaluate partial indexes and retention/partitioning for large event tables. Use measured bottlenecks to decide tenant sharding and dedicated capacity for large tenants.
6. Add dashboards and alerts for punch errors, duplicate conflicts, connection saturation, job backlog and calculation failures. Include trace IDs and tenant-safe dimensions without putting unbounded tenant IDs into metric labels.

## Engineering and tests

The controller/service/repository separation and DTO mapping are useful foundations. Services directly use employee, tenant and organization repositories, contrary to the project's cross-domain service boundary. Introduce narrow domain interfaces. Split punch orchestration, policy resolution and calculation into testable units. Prefer an injected clock for deterministic tests. Avoid silent JSON serialization fallback in `AttendanceCalculationService.java` because it can store non-JSON snapshots.

No attendance tests were found under `src/test`. Prioritize Spring Security integration tests for every permission and scope, PostgreSQL integration tests for constraints and concurrent requests, and deterministic unit tests for calculation and overnight cases. Add tests for role revocation/cache invalidation, period-lock races, automatic job duplication, timezone boundaries, multiple defaults and malformed input. Verify migration from an empty database and an existing deployment.

## Delivery sequence

1. **Before release** — close authorization, tenant binding, migration, concurrency and period-lock blockers. Add security and concurrency regression tests.
2. **Before payroll use** — correct effective-dated scheduling, holiday/weekly rules, adjustments and policy enforcement. Obtain payroll acceptance examples.
3. **Before scaling** — implement bounded jobs, observability, resilience and load tests. Set a capacity budget per database shard from measured results.
4. **Roll out gradually** — use a pilot tenant cohort, monitor correctness and latency, then expand only after load and recovery criteria pass.

## Proposed authorization contract

The codes below are proposed additions unless identified as existing. Enforce these through the dynamic permission evaluator and a resource-scope check. A permission alone does not establish which employees a manager may access.

| Operation | Permission and scope |
| --- | --- |
| Self check-in/out, submit own adjustment | Existing `attendance.create`, linked employee only |
| View own attendance and adjustments | Existing `attendance.view`, linked employee only |
| View team or tenant attendance | Separate team/tenant view permissions, authorized reporting scope |
| Punch or submit on behalf of another employee | New `attendance.manage` or dedicated delegation permission, explicit target scope and audit |
| Review adjustments | Existing `attendance.approve`, authorized employees and separation of duties |
| Change shifts, schedules, calendars and policies | New `attendance.configure`, tenant administrator scope |
| Lock or unlock payroll periods | New `attendance.period.lock` and `attendance.period.unlock`, payroll scope |

For example, use `@PreAuthorize("@perm.has('attendance.create')")` on a secured service entry point, then resolve the employee from the principal and check delegation separately. Define how owners receive effective permissions without bypassing explicit revocations. Check membership and tenant status on cache misses and ensure revocation takes effect promptly. RBAC role updates currently evict caches inside transactions; an in-flight read can repopulate old permissions before commit. Use after-commit invalidation or permission versions and test this race. Tenant-wide eviction currently loads memberships and loops through them, which also needs a bounded strategy.

## Suggested punch contract

A normal client sends `POST /api/v1/attendance/check-in` with a tenant-scoped bearer token and a unique idempotency key per action, for example

```json
{"idempotencyKey":"client-generated-unique-value","source":"WEB"}
```

The existing endpoint accepts this shape. A retry currently returns the record as it exists at retry time, not necessarily the original response. The existing checkout DTO has no idempotency key. The proposed contract should support keys on both actions, define a retention window, return the original outcome on matching retries and return 409 on conflicting reuse. Use server-generated timestamps for ordinary punches. Define explicit 403 responses for insufficient rights, 409 for conflicting state, and 400 for invalid inputs. Keep event records append-only and redact location/IP data from logs.

## Additional integrity checks

- `ShiftAssignmentRepository.findActiveAssignmentForDate` returns an Optional from an ordered query without a limit. Overlapping assignments can cause a non-unique result error. Prevent overlaps atomically and make resolution deterministic.
- Multiple active default attendance or overtime policies can also break single-result queries. Enforce uniqueness in the database and switch defaults atomically.
- The snapshot captures policy IDs and the current shift version, but policies are mutable and the actual versioned policy values are not captured. Store immutable effective inputs and calculation algorithm version for reproducible payroll.
- The daily missing-attendance job selects yesterday at its server-time invocation. Across time zones it can run before a tenant's day has ended, and it has no durable catch-up cursor. Explicitly process completed local business dates and retry missed dates.
- Auto-checkout reads open sessions without the checkout path's lock. Coordinate auto-close with manual checkout and period locking to avoid competing updates and duplicate events.
- Tenant IDs on related entities do not by themselves guarantee that a session's employee and record belong to the same tenant. Enforce relationship consistency in migrations and test forged references.

## Verification performed

- A fresh offline Maven compile of a temporary source copy succeeded with Java 21 (371 source files).
- Reviewed source, configuration, entity constraints, migration and tests. No attendance-specific tests were found.
- An offline Maven test run with a JVM instrumentation agent completed with 115 tests, 0 assertion failures and 5 errors. Four errors came from Spring context integration tests unable to connect to PostgreSQL in the sandbox. One invitation test raised a null `JwtProperties` reference. The first run without the agent also hit Mockito self-attachment restrictions.
- No production database, actual deployment, concurrency test or load test was exercised. Database constraints and throughput remain unverified until tested against PostgreSQL.
