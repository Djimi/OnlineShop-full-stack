# Coupon validation low-level review — cycle 1

Date: 2026-11-01

## Verdict

**REJECTED**

The revision seriously evaluates the earlier feedback and correctly preserves
three consequential decisions for HITL. Two class-level technical defects remain.
They prevent the proposed error and transaction boundaries from being implemented
as written. These defects are independent of the unresolved product decisions.

## Blocking findings

### 1. Coupon error handling has no precedence over global advice

The design proposes a coupon-scoped `CouponExceptionHandler` at
`../coupon-validation-low-level-design.md:215-220`, but does not define its order.
The current unscoped `GlobalExceptionHandler` handles both
`IllegalArgumentException` and generic `Exception`:

- `Items/src/main/java/com/onlineshop/items/web/exception/GlobalExceptionHandler.java:16-17`
- `Items/src/main/java/com/onlineshop/items/web/exception/GlobalExceptionHandler.java:51-64`
- `Items/src/main/java/com/onlineshop/items/web/exception/GlobalExceptionHandler.java:113-128`

The proposed `InvalidCouponCodeException` extends `IllegalArgumentException`.
Unreadable requests and `CouponRepositoryUnavailableException` also match the
global catch-all. Spring MVC evaluates applicable advice beans in order and returns
the first matching handler; it does not select the most specific mapping across all
advice beans. Neither advice has defined precedence.

The global handler can therefore intercept coupon exceptions and return the
existing custom JSON `ErrorResponse` instead of `application/problem+json`.

**Required resolution:** give `CouponExceptionHandler` explicit higher precedence
than `GlobalExceptionHandler`, or define another deterministic isolation mechanism.
Real-HTTP verification must prove coupon exceptions reach the coupon handler,
existing Items errors retain current behavior, the coupon media type is
`application/problem+json`, and submitted coupon codes appear in neither responses
nor logs. Exact Problem Details fields remain a separate human decision.

Framework evidence inspected:

- Spring MVC 7.0.3 `ExceptionHandlerExceptionResolver` iterates the ordered advice
  cache and returns the first resolved mapping.
- Spring Web 7.0.3 `ControllerAdviceBean.findAnnotatedBeans` sorts advice beans with
  `OrderComparator`.

### 2. The declared query has no defined read transaction

The design removes the outer use-case transaction but states that the newly
declared Spring Data method `findByCode(String)` retains a repository read
transaction. It does not annotate the method or repository with
`@Transactional(readOnly = true)`.

Spring Data's inherited CRUD implementation is class-level read-only transactional,
but independently declared query methods do not receive transaction configuration
by default. The existing `searchByDescription(...)` query similarly relies on its
use case's external transaction.

**Required resolution:** either explicitly annotate the declared repository method
or interface as read-only transactional, or intentionally use no explicit
transaction and correct the transaction and exception-classification claims. This
does not justify restoring the outer use-case transaction. Retain the stopped-
PostgreSQL HTTP scenario to establish the real translated exception before claiming
the `503` contract.

Framework and repository evidence inspected:

- Spring Data JPA 4.0.2 `SimpleJpaRepository` is class-level
  `@Transactional(readOnly = true)` for inherited implementation methods.
- `Items/src/main/java/com/onlineshop/items/infrastructure/persistence/repository/SpringDataItemRepository.java:16-19`
- `Items/src/main/java/com/onlineshop/items/application/usecase/SearchItemsUseCase.java:23`

## Nonblocking findings

### Clarify seed normalization

Removing the PostgreSQL uppercase check is sound because database collation and
Java `Locale.ROOT` behavior can differ. SQL seed inserts cannot pass through
`CouponCode`, however. State that approved SQL seed literals are produced or
independently verified with the Java normalization rule before insertion.

This does not authorize seed values, a narrower alphabet, database normalization,
or an update policy.

### Refresh the parent-owned index

`../INDEX.md` still describes the first rejected design and four open decisions.
Only three items are human product or rollout decisions; revision and review were
an action. This stale context is not a class-design blocker.

## HITL decisions, not design defects

The designer correctly preserved these unresolved gates:

1. Exact seed codes, percentages, states, and UTC validity instants.
2. A retained-database rollout mechanism or a fresh-database limit plus a manual,
   non-destructive migration procedure.
3. Exact coupon Problem Details `type`, `title`, safe `detail`, and `instance`
   behavior.

Implementation remains unauthorized until affected decisions are made.

## Feedback challenge assessment

The designer genuinely evaluated the first review rather than applying it
mechanically:

- Removing the outer use-case transaction is sound. Rejecting a broad catch of all
  `DataAccessException` avoids mislabeling mapping, SQL, or programming defects.
- A field-scoped strict deserializer is safer than changing service-wide mapper
  behavior.
- Challenging an unapproved global Items Problem Details migration is correct, but
  the scoped advice still needs deterministic precedence.
- Keeping gateway edge cases in focused tests and one critical assembled journey is
  the correct test-level allocation.
- Removing an unproven PostgreSQL/Java uppercase equivalence is correct.
- Distinguishing rerunnable seed inserts from convergent seed state is correct.

## Verification-level review

- **Unit:** applicable to normalization, boundaries, validity dates, inactive
  coupons, uniform invalid results, and fixed-clock behavior.
- **Integration:** applicable to real HTTP token/body handling, media type, advice
  precedence, real PostgreSQL mapping and constraints, and database unavailability.
- **E2E:** applicable to one authenticated gateway-to-Items-to-PostgreSQL journey.
  Exact seed assertions remain blocked.
- **Contract:** deferred consistently with `docs/TESTING_STRATEGY.md`.

No tests were authored or run. Planned checks are not observed evidence.

## Inspected inputs and evidence

The review inspected the work index, advice, original review, revised design,
cycle-1 record, root/Items/gateway instructions, API and testing guidance, current
Items exception/controller/persistence/configuration/SQL/test sources, current
gateway route/filter/test sources, `docker-compose.yml`, and local Spring MVC 7.0.3
and Spring Data JPA 4.0.2 source artifacts.

Repository inspection confirmed no coupon scaffolding exists, Items uses
`ddl-auto: validate`, database initialization is one-time for a retained volume,
the current global advice catches the proposed coupon exception families, and no
current specification defines coupon behavior.

## Compilation and evidence limits

Compilation and scaffolding checks are not applicable because coupon scaffolding
does not exist. The review role ran no builds, tests, applications, containers, or
database processes. This report is design-consistency evidence, not runtime proof.

The reviewer delegate could not write this report because its runtime edit
permission was denied. The parent saved the returned review content here.

## Next action

Cycle 2 should:

1. Define deterministic coupon-advice precedence.
2. Define a repository transaction boundary matching the interface.
3. Align unavailable-database classification with that boundary.
4. Clarify verification of SQL seed normalization.
5. Preserve all three HITL gates.
6. Add planned integration proof for advice precedence and transaction behavior.
