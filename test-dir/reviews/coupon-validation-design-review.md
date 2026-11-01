# Coupon validation low-level design review

## Current verdict

**REJECTED — round 1.** The design is directionally sound, but contract authority,
database rollout, failure classification, and test-first delivery remain unresolved.

This review occurred in the same session that authored the design. It is a
self-review and does not satisfy an independent-review requirement.

## Scope and inputs

- **Role:** design reviewer
- **Slice:** coupon validation endpoint low-level design
- **Design:** [coupon-validation-low-level-design.md](../coupon-validation-low-level-design.md)
- **Intent record:** [2026-11-01-coupon-endpoint-advice.md](../2026-11-01-coupon-endpoint-advice.md)
- **Instructions:** root and service `AGENTS.md` files
- **Guidance:** `docs/CODING_GUIDELINES.md`, `docs/JAVA_GUIDELINES.md`,
  `docs/API_DESIGN.md`, and `docs/TESTING_STRATEGY.md`
- **Actual code inspected:** Items controller, use-case, repository, persistence,
  error, schema and configuration patterns; gateway routing, authentication and tests

No production implementation or test result was in scope.

## Round 1 findings

### 1. Blocking — the design promotes unapproved contract choices

The design calls protected gateway access a human decision at
`coupon-validation-low-level-design.md:8-14`. The intent record shows human choices
for Items ownership, active/date validation, PostgreSQL seed data, and POST. It
records protected `/coupons/**` routing only as advice, not a human decision.

The response shape, invalid-result semantics, maximum code length, gateway path,
authentication requirement, and `503` contract are also proposed details rather
than approved inputs.

**Consequence:** implementation could publish security and HTTP behavior that the
human never selected.

**Required resolution:** obtain one explicit decision approving the complete HTTP
contract and protected gateway exposure. Alternatively, mark every undecided item
as proposed and keep implementation blocked at those boundaries.

### 2. High — database rollout has no selected executable path

The design correctly observes at lines 271-274 that initialization scripts run
only for fresh PostgreSQL volumes. It then leaves migration versus destructive
volume recreation undecided. Items uses `ddl-auto: validate`, so an existing
database without `coupons` can prevent service startup.

**Consequence:** the feature may work on a clean environment but break an existing
environment before the endpoint can serve traffic.

**Required resolution:** choose and document a non-destructive migration procedure,
or explicitly constrain delivery to disposable development databases and define
the manual reset gate. Never automate volume deletion.

### 3. High — implementation order violates repository test-first rules

Lines 396-404 add schema and production layers before tests. Lines 385-394 defer
all tests as future work. `docs/TESTING_STRATEGY.md` requires an observed behavioral
red before corresponding production implementation.

**Consequence:** the proposed increments cannot follow the repository's mandatory
red-green workflow and provide no stop condition when behavior differs.

**Required resolution:** restructure delivery into bounded test-first increments:

1. Domain and use-case unit tests, then minimal domain/application behavior.
2. PostgreSQL 18 Testcontainers persistence and HTTP integration tests, then
   persistence/controller behavior.
3. Gateway route and authentication-filter tests, then gateway behavior.
4. One public gateway E2E journey, then final assembled verification.

Each increment must name its expected behavioral red and final green command.

### 4. Medium — all Spring data failures become retriable `503` responses

Lines 231-234 wrap every `DataAccessException` as
`CouponValidationUnavailableException`. This hierarchy also includes bad SQL,
mapping defects, and incorrect schema usage, which are implementation failures.

**Consequence:** clients may retry deterministic defects while operators receive a
misleading availability signal.

**Required resolution:** translate only transient connection, resource, and timeout
failures to a neutral repository-unavailable exception. Preserve unexpected query,
schema, and mapping failures as safe `500` responses.

### 5. Medium — RFC 9457 behavior is asserted but not designed against current code

Lines 84-86 and 320-324 promise RFC 9457 responses. Items currently returns its
custom `ErrorResponse`, whose documentation references RFC 7807, and the handlers
do not explicitly select `application/problem+json`.

**Consequence:** the implementation can match the JSON fields while still missing
the documented Problem Details media type and current standard behavior.

**Required resolution:** specify whether the endpoint uses Spring `ProblemDetail`
or the existing DTO. If retaining the DTO, define status, fields, problem type URI,
instance, and `application/problem+json` production explicitly.

### 6. Medium — verification coverage is listed but not traceable

The future-test list does not map tests to malformed input, inactive/unknown
indistinguishability, both time boundaries, database unavailability, gateway
authentication, rate limiting, route rewriting, or the `/coupons-malicious`
prefix case.

**Consequence:** important security and boundary behavior can be omitted while every
listed test category still exists.

**Required resolution:** add a requirement-to-test matrix. Use unit tests for value
and time rules, PostgreSQL integration tests for schema/query/error translation,
real-HTTP Items tests for `200/400/503`, gateway tests for route/authentication, and
one assembled public-protocol E2E journey. Keep contract testing deferred.

### 7. Low — Java and database normalization can diverge

Java uses `Locale.ROOT` uppercasing while PostgreSQL enforces database-collation
`UPPER(...)`. The accepted character grammar is otherwise unrestricted.

**Consequence:** uncommon Unicode input can normalize differently between the
application and database constraint.

**Required resolution:** either approve a small ASCII coupon-code grammar and
enforce it in both layers, or remove the database uppercase transformation check
and define another single normalization authority.

## Requirement traceability

| Intent or significant element | Design location | Review status |
|---|---|---|
| Items owns coupons | Components and affected paths | Satisfied, with recorded boundary debt |
| Active and date-aware validation | Domain validity rule | Satisfied; test traceability missing |
| PostgreSQL with seed data | Database design | Gap: existing-volume rollout unresolved |
| POST validation operation | HTTP contract | Satisfied at service level |
| Validity and percentage result | Response records | Proposed shape needs explicit approval |
| Protected gateway access | Gateway flow | Gap: not an approved human decision |
| Safe malformed/dependency failures | Failure table | Gap: RFC behavior and failure classification |
| Read-only/idempotent operation | Transaction section | Satisfied |
| Concurrent deactivation caveat | Transaction section | Satisfied |
| Unit, integration, gateway and E2E proof | Future-test section | Gap: no traceable test-first increments |

## Checks and evidence

- Read the complete design and intent record.
- Inspected actual Items and gateway code paths named above.
- Compared the proposed test levels with the repository testing strategy.
- No build or tests were run because this review changed only its report and the
  design contains no implementation or scaffolding.

## Feedback disposition and next handoff

No prior reviewer feedback existed. No design fixes were made because reviewers
must not rewrite the reviewed artifact.

The designer should address findings 1-6, record the human contract and rollout
decisions, and return the revised artifact for round 2. A distinct reviewer session
is required if independent approval is expected.

## Limits

- No implementation exists, so compile, runtime, schema, and test claims remain unverified.
- No workflow/session retrieval reference was supplied for this manual review.
- Runtime model and thinking settings were inherited from the current session; no
  separate reviewer execution was observed.
