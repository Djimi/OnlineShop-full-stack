# Coupon validation low-level design — cycle 1

Date: 2026-11-01

## Scope and outcome

This cycle critically evaluated every point in the first low-level review and
revised only the coupon low-level design. Production code, tests, build files,
approval records, and `INDEX.md` were not changed.

**Outcome:** the technical request-typing and database-failure gaps now have
bounded class designs. Three consequential human decisions remain blocked: exact
seed rows, existing-database rollout, and exact coupon Problem Details fields.
Implementation remains unauthorized.

## Review-point disposition

### 1. Required seed behavior is undefined — accepted

- **Evidence:** the approved advice requires initial seed data, while the original
  design specified only insertion mechanics. No current spec or repository file
  defines coupon codes, percentages, states, or UTC instants.
- **Assessment:** exact rows are visible product behavior. An author cannot infer
  them from existing item seeds or create time boundaries safely.
- **Change:** the design now marks seed SQL blocked and asks for exact approved
  values. It does not fabricate sample coupons.
- **Remaining decision:** human approval of each seed row and intended state at an
  explicit reference instant.

### 2. Existing-database rollout has no selected path — accepted

- **Evidence:** `Items/src/main/resources/application.yml` uses
  `ddl-auto: validate`; Compose mounts `Items/init-db` into PostgreSQL's one-time
  initialization directory; retained volumes do not rerun those scripts.
- **Assessment:** editing only `01-schema.sql` can leave retained databases without
  the table and prevent startup. Destructive volume deletion is not an upgrade.
- **Change:** the implementation order now stops before schema work. The design
  states the two bounded decision options without selecting one.
- **Remaining decision:** approve a supported migration mechanism/execution path,
  or a fresh-database limit plus manual non-destructive SQL for retained volumes.

### 3. Database-unavailable response is incomplete — accepted in substance;
proposed remedy refined

- **Evidence:** the original use-case `@Transactional` boundary would surround the
  adapter catch, so transaction start/completion failures could bypass it.
- **Assessment:** the review correctly identifies the gap. A broad catch of every
  `DataAccessException` would overstate availability and could hide mapping or SQL
  defects. One lookup followed by an in-memory clock check does not need an outer
  transaction.
- **Change:** remove the proposed use-case transaction. The adapter surrounds the
  complete Spring Data proxy call and translates only
  `DataAccessResourceFailureException` and `CannotCreateTransactionException`.
  A dedicated unavailable-PostgreSQL HTTP integration scenario must confirm the
  actual runtime exception before claiming the `503` contract.
- **Limit:** no runtime failure was induced. The narrow exception list remains a
  design hypothesis to validate, not observed proof.

### 4. Non-string request rule has no enforcement design — accepted

- **Evidence:** the Items service has no explicit ObjectMapper coercion policy.
  A Java `String` component alone does not document strict JSON token handling.
- **Assessment:** globally disabling coercion would affect existing endpoints and
  exceed this feature. Field-scoped parsing is safer.
- **Change:** add `StrictCouponCodeDeserializer` only to the coupon request field.
  It rejects numeric, boolean, object, and array tokens. Null/missing values reach
  `CouponCode` and raise `InvalidCouponCodeException`; malformed JSON and missing
  bodies use the unreadable-request path.
- **Verification design:** real HTTP cases cover every shape listed by the review.

### 5. RFC 9457 handling conflicts with current behavior — accepted; global
migration challenged

- **Evidence:** `GlobalExceptionHandler` returns custom `ErrorResponse` with normal
  JSON handling. `ErrorResponse` still documents RFC 7807 and example-domain type
  URIs. Current tests assert that existing DTO, not Spring `ProblemDetail`.
- **Assessment:** the review correctly rejects claiming the existing mechanism is
  RFC 9457. Changing all Items errors is not approved and is unnecessary here.
- **Change:** introduce coupon-scoped `CouponExceptionHandler`, returning
  `ProblemDetail` as `application/problem+json`. Existing non-coupon handlers stay
  unchanged.
- **Remaining decision:** exact coupon `type`, `title`, safe `detail`, and
  `instance` behavior for `400` and `503`.

### Suggestion: clarify seed idempotency — accepted

- **Evidence:** `ON CONFLICT DO NOTHING` prevents duplicate inserts but cannot
  update stale existing rows.
- **Change:** wording now distinguishes safe reruns from convergence. No unapproved
  update policy was added.

### Suggestion: trace verification to contract — accepted with level corrections

- **Evidence:** the original list named levels but did not trace outcomes. The
  repository strategy requires the fastest reliable level, real PostgreSQL for
  persistence/HTTP integration, and public protocols for assembled E2E.
- **Change:** add a contract-to-level table covering date boundaries, uniform
  invalid responses, JSON shapes, schema constraints, real database outage,
  gateway protection/rewrite/rate-limit identity, near-prefix handling, and one
  assembled journey.
- **Challenge:** not every gateway edge belongs in assembled E2E. Focused gateway
  tests are faster and more diagnostic; assembled E2E remains one critical path.

### Additional design correction: database normalization — corrected

- **Evidence:** the approved normalization algorithm is Java
  `toUpperCase(Locale.ROOT)`. PostgreSQL `UPPER` follows database collation and is
  not guaranteed to match Java for every Unicode input.
- **Change:** remove the proposed `code = UPPER(BTRIM(code))` database check rather
  than claim equivalent behavior. Application and seed writes use `CouponCode`;
  PostgreSQL retains nonblank length and unique constraints.
- **Limit:** this does not authorize a narrower coupon alphabet. Adding one would
  be a separate product decision.

## Additional observations

- The review contains five blocking findings but lists three human product/rollout
  decisions plus revision/re-review as an action. The design therefore reports
  three unresolved HITL decisions, not four invented decisions.
- The current `AuthenticationFilter` uses loose `/items` prefix matching. The
  coupon design retains an exact-or-slash boundary requirement and explicitly
  verifies `/coupons-malicious`; it does not expand scope to repair Items routing.
- No specification currently defines coupon behavior. The endpoint advice remains
  the only human-approved coupon input found.

## Changed paths

- `test-dir/coupon-validation-low-level-design.md`
- `test-dir/2026-11-01-coupon-low-level-design-cycle-1.md`

## Inspected evidence

- `test-dir/INDEX.md`
- `test-dir/2026-11-01-coupon-endpoint-advice.md`
- `test-dir/coupon-validation-low-level-design.md`
- `test-dir/reviews/2026-11-01-coupon-validation-low-level-review.md`
- Root, Items, and gateway `AGENTS.md`
- `docs/CODING_GUIDELINES.md`, `docs/JAVA_GUIDELINES.md`,
  `docs/API_DESIGN.md`, and `docs/TESTING_STRATEGY.md`
- Current Items exception, DTO, controller, transaction, configuration, SQL,
  Maven, and HTTP-test sources
- Current gateway route, authentication, rate-limit, Maven, and filter-test sources
- Root `docker-compose.yml` and coupon-spec search

## Verification and evidence limits

No Java, SQL, production configuration, or tests were edited. No build,
compilation, test, application, container, or database process was run, as required
for this design-only role. Repository inspection supports design consistency only;
it does not prove Jackson, transaction translation, media negotiation, gateway, or
PostgreSQL runtime behavior. All table entries in the design are planned checks.

The worktree already contained unrelated modified, deleted, and untracked files.
This cycle did not alter or resolve them. `INDEX.md` was read but not edited.

## Checks performed

- Read the revised design and cycle record after editing. Expected: every review
  point has a disposition and unresolved product decisions remain explicit.
  Observed: all five blockers and both suggestions are covered; three HITL
  decisions remain.
- `git diff --check -- test-dir/coupon-validation-low-level-design.md
  test-dir/2026-11-01-coupon-low-level-design-cycle-1.md`. Expected: no whitespace
  errors. Observed: command completed with no output.
- `git status --short --` for both assigned paths and `test-dir/INDEX.md`.
  Expected: only the two assigned paths belong to this cycle; `INDEX.md` may show
  a pre-existing parent-owned modification. Observed: both assigned paths were
  untracked before commit, while `INDEX.md` remained modified and untouched.
