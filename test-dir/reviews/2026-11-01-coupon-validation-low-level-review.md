# Coupon validation low-level review

Date: 2026-11-01

## Verdict

**REJECTED**

The design has unresolved blocking decisions. No implementation or test work is
authorized by this review.

## Blocking findings

### 1. Required seed behavior is undefined

The approved input requires initial seed data, but the design never defines the
seed records. `coupon-validation-low-level-design.md:267-269` describes insertion
mechanics without specifying each code, percentage, active state, `validFrom`, or
`validUntil` value.

An implementer would have to invent visible coupon behavior and time boundaries.
That is a consequential product decision, especially because no administration API
exists to correct the data.

**Required resolution:** define the approved seed records and exact UTC instants.
State which records should be valid, future, expired, and inactive. Database IDs
may remain private implementation details unless another contract uses them.

### 2. Existing-database rollout has no selected path

`coupon-validation-low-level-design.md:271-274` correctly notes that initialization
scripts do not run for existing PostgreSQL volumes. It then leaves migration or
destructive volume recreation as alternatives. The implementation order only says
to edit the initialization scripts.

With `spring.jpa.hibernate.ddl-auto=validate`, adding `CouponJpaEntity` while the
table is absent can prevent Items from starting. Automatic volume recreation is
explicitly forbidden, so this is not an executable rollout design.

**Required resolution:** obtain a human decision and specify one supported path:

- add and execute a non-destructive schema migration for existing databases; or
- explicitly limit delivery to new databases and provide a manual, non-destructive
  migration procedure for retained volumes.

Do not treat deleting the volume as the default upgrade mechanism.

### 3. The promised database-unavailable response is incomplete

The contract promises `503 Service Unavailable` for database unavailability at
`coupon-validation-low-level-design.md:84-86`. The only translation described is
catching `DataAccessException` inside `JpaCouponRepositoryAdapter` at lines 231-234.

The `@Transactional(readOnly = true)` interceptor surrounds the use-case method.
A database failure while beginning or completing that transaction occurs outside
the adapter catch and can reach the generic `500` handler. The stated `503`
contract therefore is not guaranteed.

**Required resolution:** define a safe translation boundary that covers repository
and transaction-level database availability failures without converting unrelated
programming failures into `503`. Add verification for the actual unavailable-
database path.

### 4. The non-string request rule has no enforcement design

The contract says `code` must be a JSON string at
`coupon-validation-low-level-design.md:88-93`. The component design only binds it
to a Java `String`. JSON mappers can allow scalar-to-string coercion, and the design
does not configure strict coercion or provide a request-level validator.

An input such as `{"code":15}` may therefore become `"15"` and return a business
`200` instead of the required malformed-request `400`.

**Required resolution:** specify strict string-token enforcement, or provide
verified mapper behavior proving coercion is disabled. Cover numeric, boolean,
object, array, null, missing, blank, oversized, malformed JSON, and missing-body
requests.

### 5. RFC 9457 response handling conflicts with current behavior

The design requires RFC 9457 Problem Details at lines 84-86 and 320-324, while
saying to reuse the existing error-body mechanism. The current
`Items/.../GlobalExceptionHandler.java` returns the custom `ErrorResponse` through
ordinary JSON response handling. It does not establish the
`application/problem+json` media type. The DTO documentation also still describes
RFC 7807 and uses example-domain type URIs.

The design does not say whether the new handlers alone change media type, or whether
global Items error behavior changes. The latter would alter existing API contracts.

**Required resolution:** define the exact status, media type, safe detail, type URI,
and instance behavior for the new `400` and `503` responses. Keep any broader error
contract migration outside this feature unless separately approved.

## Suggestions

### Clarify seed idempotency wording

`ON CONFLICT DO NOTHING` makes the seed statement rerunnable, but it does not make
seed state convergent. Re-running it will not correct an existing percentage or
validity range. Call this limitation out, or define an update policy if seed changes
must be applied.

### Make verification traceable to the contract

The future-test list names test levels but not all required outcomes. The revised
design should trace tests to date boundaries, uniform invalid responses, strict JSON
typing, schema constraints, database unavailability, protected gateway routing,
authenticated rate limiting, and the `/coupons-malicious` near-prefix case.

## Reviewed inputs

- `test-dir/coupon-validation-low-level-design.md`
- `test-dir/2026-11-01-coupon-endpoint-advice.md`
- `AGENTS.md`
- `docs/CODING_GUIDELINES.md`
- `docs/JAVA_GUIDELINES.md`
- `docs/API_DESIGN.md`
- `docs/TESTING_STRATEGY.md`
- `Items/AGENTS.md`
- `api-gateway/AGENTS.md`
- Current Items controller, exception, persistence, configuration, SQL, test, and
  Maven structure
- Current gateway route, authentication, rate-limit, error, and test structure
- Root `docker-compose.yml`

No current specification defines coupon, promotion, or discount behavior.

## Commands and observed results

- `git status --short` — the worktree already contained unrelated and task-context
  changes; no Items or gateway production change was listed.
- `git diff --name-only -- Items api-gateway` — no output.
- Repository searches for coupon Java production code in Items and the gateway —
  no matches.

## Compilation and evidence limits

No coupon scaffolding exists in Items or the gateway. Compilation is therefore not
applicable and was not run. No tests were run. This review evaluates the proposed
design against approved input, repository guidance, and current code; it is not
implementation or runtime proof.

## Open decisions

1. Approve exact seed records and UTC validity instants.
2. Select the existing-database rollout path.
3. Approve the precise new Problem Details contract.
4. Revise the design to close all blocking findings, then request another review.
