# Coupon validation low-level design — cycle 2

Date: 2026-11-01

## Scope and outcome

This cycle evaluated both blocking findings and both nonblocking comments in
`reviews/2026-11-01-coupon-validation-low-level-review-cycle-1.md` against the
current repository and local framework sources.

**Outcome:** both technical blockers are accepted and resolved in the design.
The advice now has deterministic precedence, and the declared Spring Data query
has an explicit read-only transaction inside the adapter's translation boundary.
The same three HITL decisions remain unresolved. Implementation is unauthorized.

## Finding dispositions

### 1. Coupon advice lacks precedence — accepted

- **Evidence:** current `GlobalExceptionHandler` is unscoped and maps
  `IllegalArgumentException` plus generic `Exception`. Spring MVC 7.0.3's
  `ExceptionHandlerExceptionResolver` iterates the ordered advice cache and returns
  the first applicable resolved handler. `ControllerAdviceBean` sorts advice using
  `OrderComparator`.
- **Consequence:** scoped applicability alone cannot guarantee that coupon
  exceptions produce `application/problem+json`.
- **Selected remedy:** annotate coupon-scoped advice with
  `@Order(Ordered.HIGHEST_PRECEDENCE)`.
- **Why this remedy:** changing `GlobalExceptionHandler` order changes behavior for
  all Items controllers. Controller-local handlers mix reusable error formatting
  into transport orchestration. A high-priority advice restricted to
  `CouponController` changes only coupon exception resolution and is deterministic.
- **Design changes:** class diagram, web-layer responsibilities, logging rule, and
  real-HTTP verification now cover advice precedence and isolation.
- **Limit:** precedence and media negotiation remain planned, not runtime-proven.

### 2. Declared query has no defined transaction — accepted

- **Evidence:** Spring Data JPA 4.0.2 annotates `SimpleJpaRepository` read-only, but
  its repository transaction attribute source falls back to target implementation
  metadata only where a target method exists. The project similarly wraps its
  declared `searchByDescription` query in a use-case transaction.
- **Consequence:** the design claimed a transaction inherited by a new declared
  query without defining one.
- **Selected remedy:** place `@Transactional(readOnly = true)` directly on
  `SpringDataCouponRepository.findByCode(String)`.
- **Why this remedy:** restoring the use-case transaction recreates the original
  exception-translation hole. Annotating the adapter also places begin/commit
  outside its own method body. The declared-method annotation limits transaction
  scope to one query and keeps its interceptor inside the adapter's `try` boundary.
- **Design changes:** diagram, exact repository signature, transaction rationale,
  and stopped-PostgreSQL HTTP evidence are aligned.
- **Limit:** the concrete stopped-database exception remains a design hypothesis
  until integration verification. The design still rejects catching every
  `DataAccessException`.

### Nonblocking: clarify SQL seed normalization — accepted

- **Evidence:** SQL initialization cannot instantiate Java `CouponCode`. The
  revision-1 statement that seed writes pass through it was inaccurate.
- **Selected remedy:** require canonical SQL literals and independently verify every
  stored seed by applying Java `trim().toUpperCase(Locale.ROOT)`.
- **Why this remedy:** restoring a PostgreSQL `UPPER` check would reintroduce
  unproven collation equivalence. Restricting the coupon alphabet would invent a
  product rule. Verification preserves the approved Java rule without either.
- **Design changes:** database wording and PostgreSQL integration evidence updated.

### Nonblocking: refresh parent-owned index — accepted as stale, challenged as
out of scope

- **Evidence:** `INDEX.md` still summarizes revision 0 and says four open
  decisions. The current design has three HITL decisions; revision/re-review is an
  action, not a product decision.
- **Disposition:** no edit. The user explicitly reserves `INDEX.md` for the parent.
  Stale parent context does not authorize this role to cross that ownership line.
- **Handoff:** parent should refresh the index after this cycle and review result.

## Preserved HITL decisions

No approval was inferred for:

1. Exact seed codes, percentages, states, and UTC validity instants.
2. Existing-database rollout or fresh-database/manual-migration limitation.
3. Exact coupon `400` and `503` Problem Details fields.

## Changed paths

- `test-dir/coupon-validation-low-level-design.md`
- `test-dir/2026-11-01-coupon-low-level-design-cycle-2.md`

`test-dir/INDEX.md`, production code, tests, build configuration, and prior cycle
or review records were not changed.

## Evidence inspected

- `test-dir/INDEX.md`
- Current coupon low-level design and cycle-1 record
- Cycle-1 low-level review
- Current Items global advice, Spring Data repository, and search-use-case sources
- Local Spring MVC 7.0.3 `ExceptionHandlerExceptionResolver` and
  `ControllerAdviceBean` sources
- Local Spring Data JPA/Commons 4.0.2 `SimpleJpaRepository` and
  `TransactionalRepositoryProxyPostProcessor` sources
- Previously loaded repository coding, Java, API, testing, Items, and gateway
  instructions remain applicable.

## Verification and limits

This is design-only work. No Java, SQL, configuration, or test source changed.
No build, compilation, tests, application, container, or database process ran.
Framework-source inspection supports the revised class boundaries but does not
prove runtime advice selection, media negotiation, logging, transaction behavior,
driver exception translation, or seed contents. The design's checks are planned
evidence only.

The worktree contains unrelated modified, deleted, and untracked files. This cycle
does not alter or resolve them.

## Checks performed

- Re-read the revised design and cycle record. Expected: both blockers have exact
  class-level remedies, alternatives are evaluated, and all three HITL gates remain.
  Observed: advice order and repository method transaction are explicit; the three
  gates are unchanged.
- Inspected local Spring MVC 7.0.3 and Spring Data 4.0.2 source archives. Expected:
  advice iteration is ordered and declared repository queries need explicit
  transaction metadata. Observed: source behavior matches both review findings.
- `git diff --check -- test-dir/coupon-validation-low-level-design.md
  test-dir/2026-11-01-coupon-low-level-design-cycle-2.md`. Expected: no whitespace
  errors. Observed: command completed with no output.
- Scoped status check. Expected: this cycle changes only the design and cycle-2
  record; the parent-owned index may remain pre-modified. Observed: exactly those
  two assigned paths changed for this cycle, and `INDEX.md` remains untouched by
  this role.
