# Coupon validation low-level review — cycle 2

Date: 2026-11-01

## Verdict

**APPROVED**

Revision 2 resolves both cycle-1 technical blockers. Advice precedence,
repository transaction placement, exception translation, seed normalization
wording, and verification traceability are internally consistent.

The designer evaluated alternatives instead of blindly applying feedback. Three
product and rollout decisions remain explicit HITL gates. This approval covers the
class-level design only. It neither authorizes implementation nor resolves those
gates.

## Blocking findings

None.

## Cycle-1 blocker resolution

### Coupon exception advice has deterministic precedence

Revision 2 defines `CouponExceptionHandler` as controller-scoped, ordered with
`@Order(Ordered.HIGHEST_PRECEDENCE)`, and limited to expected coupon mappings:

- Class diagram: `../coupon-validation-low-level-design.md:151-157`
- Responsibilities and rationale: `../coupon-validation-low-level-design.md:218-233`
- Failure mapping: `../coupon-validation-low-level-design.md:421-426`

This matches Spring MVC 7.0.3's ordered advice iteration. Scoping the high-priority
advice to `CouponController` avoids changing other Items controllers. The design
also requires `application/problem+json`, no request-body or coupon-code logging,
and preservation of existing non-coupon behavior.

Real-HTTP verification traces malformed and outage requests to the coupon handler,
checks an existing Items error remains unchanged, and captures logs to prove coupon
codes are absent. Exact public Problem Details fields remain pending HITL.

**Assessment:** resolved.

### The declared query has an explicit transaction boundary

Revision 2 defines:

```java
@Transactional(readOnly = true)
Optional<CouponJpaEntity> findByCode(String code);
```

Evidence:

- Class diagram: `../coupon-validation-low-level-design.md:163-167`
- Exact signature: `../coupon-validation-low-level-design.md:292-298`
- Placement rationale: `../coupon-validation-low-level-design.md:300-306`
- Adapter translation boundary: `../coupon-validation-low-level-design.md:308-322`

Placing the annotation on the declared repository method keeps transaction begin,
query execution, and completion inside the adapter's proxied call and `try`
boundary. The adapter translates only `DataAccessResourceFailureException` and
`CannotCreateTransactionException`; mapping, data, and programming failures remain
unexpected `500` responses.

The design correctly treats this exception list as a hypothesis. A stopped-
PostgreSQL HTTP scenario must establish the actual translated exception before the
`503` classifier is finalized.

**Assessment:** resolved.

## Seed normalization

Revision 2 now distinguishes application and SQL seed writes:

- Application writes pass through `CouponCode`.
- SQL seed literals are produced in canonical form.
- Stored seeds are independently verified with Java
  `trim().toUpperCase(Locale.ROOT)`.
- PostgreSQL `UPPER` is not claimed equivalent.

Evidence: `../coupon-validation-low-level-design.md:354-365` and the verification
entry at lines 500-502. This avoids both an unproven database equivalence and an
unapproved restricted alphabet.

**Assessment:** resolved.

## Verification traceability

The matrix at `../coupon-validation-low-level-design.md:490-511` assigns:

- Unit checks to normalization, value boundaries, validity dates, uniform invalid
  outcomes, and fixed-clock behavior.
- Real HTTP and PostgreSQL integration to strict JSON, advice precedence, media
  type, log redaction, transaction behavior, schema constraints, seeds, and outage
  translation.
- Focused gateway checks to rewrite, authentication, rate-limit identity, exact
  path boundaries, and `/coupons-malicious`.
- One assembled E2E journey to authenticated gateway-to-Items-to-PostgreSQL flow.
- Contract-test tooling remains deferred under `docs/TESTING_STRATEGY.md`.

Exact seeded E2E assertions correctly wait for the seed decision.

## Preserved HITL gates

The following remain unresolved at
`../coupon-validation-low-level-design.md:527-542`:

1. Exact seed codes, percentages, states, and UTC validity instants.
2. A supported existing-database migration path, or a fresh-database limit plus an
   approved manual non-destructive procedure.
3. Exact coupon Problem Details `type`, `title`, safe `detail`, and `instance`.

No values or approvals were inferred. Volume deletion remains rejected as a
migration plan. Implementation remains unauthorized.

## Feedback challenge assessment

The cycle-2 record shows independent evaluation:

- It rejected changing global advice order and controller-local serialization in
  favor of narrower controller-scoped advice.
- It rejected outer use-case and adapter transactions because their interceptors
  would sit outside the adapter catch boundary.
- It retained narrow availability classification instead of catching every
  `DataAccessException`.
- It rejected PostgreSQL `UPPER` equivalence and an unapproved alphabet restriction.
- It respected the parent ownership boundary for `INDEX.md`.

Evidence: `../2026-11-01-coupon-low-level-design-cycle-2.md:18-76`.

## Nonblocking findings

`../INDEX.md` remained stale during delegated work. The parent must refresh it to
record revision 2, approval, and the three remaining gates. This is a context
maintenance item, not a class-design defect.

## Inspected evidence

The review re-read the work index, current design, cycle-2 record, cycle-1 review,
current Items global advice and repository structure, Items transaction and JPA
configuration, Compose PostgreSQL configuration, and local Spring MVC 7.0.3 and
Spring Data JPA/Commons 4.0.2 sources. Previously inspected project instructions,
API/testing guidance, SQL, Items HTTP/error/persistence sources, and gateway
route/filter/test sources remained applicable.

No current specification defines coupon behavior. The endpoint advice remains the
only human-approved coupon input.

## Compilation and evidence limits

Compilation and scaffolding checks are not applicable because no coupon production
or test scaffolding exists. The review ran no builds, tests, applications,
containers, or database processes.

Approval is design-consistency evidence only. It is not runtime proof of advice
selection, media negotiation, log redaction, transaction behavior, driver exception
translation, seed contents, gateway behavior, or assembled-system behavior.

The reviewer delegate returned this report to the parent because the review role
did not have file-edit permission. The parent saved it without changing the
reviewer's verdict.

## Next action

1. Obtain explicit human decisions for all three HITL gates.
2. Keep implementation blocked until the affected decisions are approved.
3. After approval, use the documented unit, integration, gateway, and E2E checks.
4. Verify the stopped-PostgreSQL exception before finalizing the `503` classifier.

No further low-level revision is needed unless a HITL decision changes class
boundaries or runtime evidence invalidates the design.
