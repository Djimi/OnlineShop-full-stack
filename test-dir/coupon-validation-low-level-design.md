# Coupon validation endpoint — low-level design

**Status:** Revision 3, class design approved and all product/rollout decisions
resolved. No production code or tests are authorized by this document.

This revision incorporates the delegated human authority recorded in
[Coupon validation decisions](./2026-11-01-coupon-validation-decisions.md). It
defines seed records, a non-destructive Flyway rollout, and exact feature-local
Problem Details contracts.

## Inputs and scope

This design follows these human decisions:

- Items owns the first coupon implementation.
- Coupons are stored in the Items PostgreSQL database.
- Validation checks normalized code, active state, and validity dates.
- Clients use a protected `POST` endpoint.
- The result contains validity and percentage discount.

Inputs:

- [Coupon endpoint advice](./2026-11-01-coupon-endpoint-advice.md)
- [Coding guidelines](../docs/CODING_GUIDELINES.md)
- [Java guidelines](../docs/JAVA_GUIDELINES.md)
- [API design](../docs/API_DESIGN.md)
- [Items service instructions](../Items/AGENTS.md)
- [Gateway service instructions](../api-gateway/AGENTS.md)

In scope:

- One read-only validation operation.
- Coupon persistence and seed data.
- Protected gateway routing.
- Deterministic UTC time evaluation.
- Safe malformed-input and dependency-failure responses.

Out of scope:

- Coupon creation or administration APIs.
- Redemption, reservation, usage limits, and audit history.
- User-, cart-, product-, or order-specific rules.
- Fixed-amount and free-shipping promotions.
- Caching.

## HTTP contract

### Gateway operation

`POST /coupons/validate`

- Requires the same bearer authentication as `/items/**`.
- Rewrites to the Items operation below.
- Uses the existing authenticated rate-limit bucket.

### Items operation

`POST /api/v1/coupons/validate`

Request:

```json
{
  "code": " welcome15 "
}
```

Valid response — `200 OK`:

```json
{
  "valid": true,
  "discountPercentage": 15
}
```

Invalid business result — `200 OK`:

```json
{
  "valid": false,
  "discountPercentage": null
}
```

Unknown, inactive, future, and expired coupons return the same invalid response.
The API does not reveal the reason.

Malformed requests return RFC 9457 Problem Details with `400 Bad Request`.
Database unavailability returns a safe RFC 9457 response with
`503 Service Unavailable`. Neither response includes the submitted code.

Coupon Problem Details use `application/problem+json` and exactly these public
fields. The optional RFC 9457 `instance` member is omitted because the service
cannot identify the gateway-visible occurrence without exposing an internal path.

| Status | `type` | `title` | `detail` |
|---|---|---|---|
| `400` | `https://api.onlineshop.com/errors/invalid-coupon-request` | `Invalid Coupon Request` | `The coupon validation request is malformed.` |
| `503` | `https://api.onlineshop.com/errors/coupon-validation-unavailable` | `Coupon Validation Unavailable` | `Coupon validation is temporarily unavailable. Try again later.` |

No extension member, submitted code, exception message, database detail, or stack
trace is included. Existing non-coupon error contracts remain unchanged.

Request rules:

- `code` must be a JSON string.
- Trimmed code length must be between 1 and 64 characters.
- Normalize with `trim().toUpperCase(Locale.ROOT)` before lookup.
- A missing, null, blank, or oversized code is malformed.

## Component design

```mermaid
classDiagram
    class CouponController {
        -ValidateCouponUseCase useCase
        +validate(ValidateCouponRequest) ResponseEntity~CouponValidationResponse~
    }
    class ValidateCouponRequest {
        +String code
    }
    class StrictCouponCodeDeserializer {
        +deserialize(JsonParser, DeserializationContext) String
    }
    class CouponValidationResponse {
        +boolean valid
        +Integer discountPercentage
    }
    class ValidateCouponUseCase {
        -CouponRepository repository
        -Clock clock
        +execute(ValidateCouponQuery) CouponValidationResult
    }
    class ValidateCouponQuery {
        +String code
    }
    class CouponValidationResult {
        +boolean valid
        +Integer discountPercentage
    }
    class CouponRepository {
        <<interface>>
        +findByCode(CouponCode) Optional~Coupon~
    }
    class Coupon {
        -UUID id
        -CouponCode code
        -DiscountPercentage discount
        -boolean active
        -Instant validFrom
        -Instant validUntil
        +isValidAt(Instant) boolean
    }
    class CouponCode {
        +String value
    }
    class DiscountPercentage {
        +int value
    }
    class InvalidCouponCodeException
    class CouponRepositoryUnavailableException
    class CouponExceptionHandler {
        <<RestControllerAdvice assignableTypes=CouponController>>
        <<Order HIGHEST_PRECEDENCE>>
        +handleInvalidCouponCode(InvalidCouponCodeException, HttpServletRequest) ResponseEntity~ProblemDetail~
        +handleUnreadableRequest(HttpMessageNotReadableException, HttpServletRequest) ResponseEntity~ProblemDetail~
        +handleRepositoryUnavailable(CouponRepositoryUnavailableException, HttpServletRequest) ResponseEntity~ProblemDetail~
    }
    class JpaCouponRepositoryAdapter {
        -SpringDataCouponRepository repository
        -CouponMapper mapper
        +findByCode(CouponCode) Optional~Coupon~
    }
    class SpringDataCouponRepository {
        <<interface>>
        <<transactional readOnly method>>
        +findByCode(String) Optional~CouponJpaEntity~
    }
    class CouponJpaEntity
    class CouponMapper

    CouponController --> ValidateCouponUseCase
    CouponController ..> ValidateCouponRequest
    CouponController ..> CouponValidationResponse
    ValidateCouponRequest --> StrictCouponCodeDeserializer
    ValidateCouponUseCase ..> ValidateCouponQuery
    ValidateCouponUseCase ..> CouponValidationResult
    ValidateCouponUseCase --> CouponRepository
    ValidateCouponUseCase --> Coupon
    ValidateCouponUseCase --> CouponCode
    Coupon --> CouponCode
    Coupon --> DiscountPercentage
    CouponCode ..> InvalidCouponCodeException
    JpaCouponRepositoryAdapter ..|> CouponRepository
    JpaCouponRepositoryAdapter --> SpringDataCouponRepository
    JpaCouponRepositoryAdapter --> CouponMapper
    SpringDataCouponRepository --> CouponJpaEntity
    CouponMapper --> CouponJpaEntity
    CouponMapper --> Coupon
    JpaCouponRepositoryAdapter ..> CouponRepositoryUnavailableException
    CouponExceptionHandler ..> InvalidCouponCodeException
    CouponExceptionHandler ..> CouponRepositoryUnavailableException
```

### Web layer

`CouponController`

- Owns `/api/v1/coupons` transport mapping.
- Converts `ValidateCouponRequest` into `ValidateCouponQuery`.
- Converts `CouponValidationResult` into `CouponValidationResponse`.
- Contains no normalization, date, or persistence rules.

`ValidateCouponRequest` and `CouponValidationResponse` are public web records.
They are separate from application records and persistence entities. The `code`
component uses a field-scoped `StrictCouponCodeDeserializer`; it accepts only a
JSON string token and reports every numeric, boolean, object, or array token as an
input mismatch. This avoids a service-wide mapper change and therefore does not
change existing Items request coercion. Null and missing `code` values deserialize
to null and are rejected by `CouponCode`. A missing body or malformed JSON raises
`HttpMessageNotReadableException` before controller execution.

`StrictCouponCodeDeserializer` is a public final transport class extending
`JsonDeserializer<String>`. Its public
`deserialize(JsonParser, DeserializationContext)` method returns only a literal
string token and reports every other non-null token through the deserialization
context. It performs no trimming, case conversion, or business validation.

`CouponExceptionHandler` is a public `@RestControllerAdvice` scoped with
`assignableTypes = CouponController.class` and annotated
`@Order(Ordered.HIGHEST_PRECEDENCE)`. It owns only coupon transport errors; it does
not alter existing Items error responses. Explicit highest precedence is required
because Spring MVC walks ordered applicable advice beans and stops at the first
resolved handler. Without it, the existing unscoped `GlobalExceptionHandler`
could consume these exceptions through its `IllegalArgumentException` or generic
`Exception` mappings. Changing the global advice order would affect every Items
controller, while controller-local handlers would mix error serialization into
`CouponController`; scoped higher-priority advice is the narrowest deterministic
choice.

The advice's three public handler methods return `ResponseEntity<ProblemDetail>`
and explicitly set `application/problem+json`. They do not log request bodies,
submitted codes, or exception messages. They populate only the exact public fields
defined by the HTTP contract and omit `instance`.

`InvalidCouponCodeException` is a public final domain exception extending
`IllegalArgumentException`. `CouponRepositoryUnavailableException` is a public
final application exception extending `RuntimeException` with a public
cause-preserving constructor. Neither exception message contains submitted input.

### Application layer

`ValidateCouponUseCase` is a public final application class with this operation:

```java
public CouponValidationResult execute(ValidateCouponQuery query);
```

- Uses constructor-injected `CouponRepository` and `Clock`.
- Has no use-case-level transaction. The operation performs one repository read,
  then an in-memory time check; an outer transaction adds no consistency guarantee.
  The Spring Data repository invocation retains its own read transaction.
- Constructs `CouponCode`, which validates and normalizes input.
- Reads one coupon by normalized code.
- Evaluates a found coupon once using `clock.instant()`.
- Returns invalid with a null percentage when absent or invalid.
- Returns the stored percentage only when valid.

`Clock` is exposed as `Clock.systemUTC()` from an infrastructure configuration
bean. Tests can inject `Clock.fixed(...)` without static time mocking.

### Domain layer

`CouponCode` is a public immutable value object. Its public constructor or factory:

- Rejects null, blank, or more than 64 trimmed characters with the dedicated
  `InvalidCouponCodeException`.
- Stores only the `Locale.ROOT` uppercase normalized value.

`DiscountPercentage` is an immutable value object that accepts integers from
1 through 100 inclusive.

`Coupon` owns validity. `isValidAt(now)` returns true only when:

```text
active && !now.isBefore(validFrom) && now.isBefore(validUntil)
```

Therefore `validFrom` is inclusive and `validUntil` is exclusive. Construction
rejects null dates and ranges where `validFrom` is not before `validUntil`.

`CouponRepository` exposes only the lookup required by this use case:

```java
Optional<Coupon> findByCode(CouponCode code);
```

### Persistence layer

`CouponJpaEntity` maps the `coupons` table. It is never exposed outside the
persistence adapter. `CouponMapper` translates between JPA and domain types.

`SpringDataCouponRepository` extends `JpaRepository<CouponJpaEntity, UUID>` and
declares this package-private infrastructure boundary:

```java
@Transactional(readOnly = true)
Optional<CouponJpaEntity> findByCode(String code);
```

The annotation is on the declared query method, not the use case or adapter.
Spring Data does not inherit `SimpleJpaRepository`'s class-level transaction for a
newly declared query method. An adapter-level transaction is also unsuitable:
transaction begin/commit would surround, and therefore escape, the adapter's
availability translation. Method-level repository annotation places the complete
transaction interceptor inside the adapter's `try` boundary and limits the
transaction to the database call.

`JpaCouponRepositoryAdapter` implements the domain repository. It unwraps the
normalized value, performs the lookup, and maps the result. Its public
`findByCode(CouponCode)` method surrounds the complete Spring Data proxy call,
including that call's transaction interceptor. It translates only
`DataAccessResourceFailureException` and `CannotCreateTransactionException` into
`CouponRepositoryUnavailableException`. The cause is preserved, and neither the
message nor logs contain the coupon code. Other data, mapping, and programming
failures remain unexpected `500` failures; they must not be mislabeled `503`.

This narrow translation plus the absence of an outer use-case transaction covers
the designed unavailable-database path without catching every
`DataAccessException`. A real stopped-PostgreSQL integration scenario must verify
the concrete driver/Spring translation before implementation can claim the `503`
contract. If the observed exception falls outside these availability types, revise
the narrow classifier from evidence rather than broadening it speculatively.

## Database design

```mermaid
erDiagram
    COUPONS {
        UUID id PK
        VARCHAR_64 code UK
        SMALLINT discount_percentage
        BOOLEAN active
        TIMESTAMPTZ valid_from
        TIMESTAMPTZ valid_until
    }
```

Proposed table constraints:

```sql
CREATE TABLE coupons (
    id UUID PRIMARY KEY,
    code VARCHAR(64) NOT NULL UNIQUE,
    discount_percentage SMALLINT NOT NULL
        CHECK (discount_percentage BETWEEN 1 AND 100),
    active BOOLEAN NOT NULL,
    valid_from TIMESTAMPTZ NOT NULL,
    valid_until TIMESTAMPTZ NOT NULL,
    CHECK (valid_from < valid_until),
    CHECK (CHAR_LENGTH(BTRIM(code)) BETWEEN 1 AND 64)
);
```

The unique constraint supplies the lookup index. Seed inserts will use normalized
codes and `ON CONFLICT DO NOTHING` so the insert is safe to rerun. This is not
convergence: rerunning does not update an existing row whose percentage, state, or
validity range changed. No update policy is approved.

The database does not duplicate Java's `Locale.ROOT` uppercase rule with
PostgreSQL `UPPER`; those operations can differ by database collation and Unicode
behavior. Application writes must pass through `CouponCode`. SQL seed literals
cannot pass through that Java object, so each approved literal must be produced in
canonical form and independently verified by applying the Java normalization rule
and comparing it with the stored value. The database still enforces nonblank
length and uniqueness.

Seed state is evaluated at reference instant `2026-11-01T00:00:00Z`:

| Code | Discount | Active | `validFrom` inclusive | `validUntil` exclusive | State at reference |
|---|---:|---|---|---|---|
| `WELCOME15` | 15 | true | `2020-01-01T00:00:00Z` | `2100-01-01T00:00:00Z` | Valid |
| `FUTURE20` | 20 | true | `2100-01-01T00:00:00Z` | `2101-01-01T00:00:00Z` | Future |
| `EXPIRED10` | 10 | true | `2020-01-01T00:00:00Z` | `2021-01-01T00:00:00Z` | Expired |
| `INACTIVE25` | 25 | false | `2020-01-01T00:00:00Z` | `2100-01-01T00:00:00Z` | Inactive |

Database UUIDs are deterministic migration details, not API contracts. The seed
migration uses fixed UUIDs and `INSERT ... ON CONFLICT DO NOTHING`. Later seed
changes require a new migration; editing an applied migration is forbidden.

Flyway becomes the sole Items schema and seed owner. Spring Boot-managed Flyway
runs before Hibernate's existing `ddl-auto: validate` check:

1. `V1__create_items_schema_and_seed.sql` represents the current Items schema and
   seed baseline for empty databases.
2. `V2__create_coupons.sql` creates the constrained coupon table.
3. `V3__seed_coupons.sql` inserts the four approved coupon rows.
4. Remove the Items PostgreSQL `/docker-entrypoint-initdb.d` mount. Do not retain
   two schema owners.

Fresh databases start empty and apply `V1` through `V3` automatically when Items
starts. A retained database follows this non-destructive, serialized upgrade:

1. Back up the Items database and stop Items writes.
2. Verify the existing `items` table and index match the `V1` baseline.
3. Run Flyway `baseline` at version `1` with the same Flyway version managed by the
   Items application. Never enable `baselineOnMigrate` globally.
4. Run Flyway `migrate`, applying `V2` and `V3` in one deployment step.
5. Start Items and require both Flyway validation and Hibernate schema validation.

Any failed baseline pre-check or migration stops deployment. Volume deletion,
automatic repair, and migration checksum edits are forbidden recovery paths.

## Success flow

```mermaid
sequenceDiagram
    actor Client
    participant Gateway
    participant Controller as CouponController
    participant UseCase as ValidateCouponUseCase
    participant Clock
    participant Repository as CouponRepository
    participant DB as PostgreSQL

    Client->>Gateway: POST /coupons/validate + bearer token
    Gateway->>Gateway: Authenticate and rate-limit
    Gateway->>Controller: POST /api/v1/coupons/validate
    Controller->>UseCase: execute(query)
    UseCase->>UseCase: Normalize CouponCode
    UseCase->>Repository: findByCode(code)
    Repository->>DB: SELECT by unique normalized code
    DB-->>Repository: Coupon row
    Repository-->>UseCase: Coupon
    UseCase->>Clock: instant()
    Clock-->>UseCase: now
    UseCase->>UseCase: coupon.isValidAt(now)
    UseCase-->>Controller: valid result + percentage
    Controller-->>Gateway: 200 JSON
    Gateway-->>Client: 200 JSON
```

## Failure and corner-case flows

| Condition | Outcome | State change | Retry |
|---|---|---|---|
| Missing, null, blank, oversized, or non-string code | `400` Problem Details | None | Safe after correction |
| Unknown code | `200`, invalid response | None | Safe |
| Inactive coupon | `200`, invalid response | None | Safe |
| `now < validFrom` | `200`, invalid response | None | Safe |
| `now == validFrom` | `200`, valid response | None | Safe |
| `now == validUntil` | `200`, invalid response | None | Safe |
| PostgreSQL unavailable | `503` Problem Details | None | Safe with bounded caller policy |
| Unexpected implementation failure | Existing safe `500` response | None expected | Caller must not assume success |
| Missing or invalid bearer token at gateway | Existing `401` behavior | None | Safe after authentication |
| Rate limit exhausted | Existing `429` behavior | None | Safe after refill |

Use the coupon-scoped `CouponExceptionHandler`, not the existing global handler.
It maps unreadable JSON and `InvalidCouponCodeException` to the coupon `400`, and
`CouponRepositoryUnavailableException` to the coupon `503`. This prevents a
feature-local change from silently migrating all Items errors. All three handlers
must omit the coupon code from response fields and logs. They return the exact
feature-local Problem Details fields defined in the HTTP contract.

## Transaction and concurrency boundaries

The use case has no outer transaction. Its single Spring Data lookup has the
repository's read transaction. It performs no write and publishes no event.
Repeated requests are naturally idempotent.

Validation is advisory. A concurrent administration process can deactivate or
change a coupon immediately after a valid response. A future checkout or
redemption operation must revalidate the coupon inside its own consistency
boundary. This endpoint must not be treated as a reservation or discount lock.

## Gateway changes

```mermaid
flowchart LR
    client[Authenticated client] --> path[POST /coupons/validate]
    path --> auth[AuthenticationFilter]
    auth --> limit[RateLimitFilter]
    limit --> route[GatewayConfig coupons route]
    route --> rewrite[Rewrite to /api/v1/coupons/validate]
    rewrite --> items[Items service]
```

- Add a `couponsRoute()` in `GatewayConfig` using the existing Items service URL.
- Match `/coupons/**` and rewrite `/coupons` to `/api/v1/coupons`.
- Extend `AuthenticationFilter` protected-path matching with an exact `/coupons`
  or `/coupons/` prefix check. Do not use a loose prefix that also matches paths
  such as `/coupons-malicious`.
- Do not add coupon-specific gateway business logic or caching.
- Keep route, authentication, and rate-limit tests aligned with the new path.

## Affected paths

### Items production paths

- `Items/src/main/java/com/onlineshop/items/web/controller/CouponController.java`
- `Items/src/main/java/com/onlineshop/items/web/dto/ValidateCouponRequest.java`
- `Items/src/main/java/com/onlineshop/items/web/dto/CouponValidationResponse.java`
- `Items/src/main/java/com/onlineshop/items/application/query/ValidateCouponQuery.java`
- `Items/src/main/java/com/onlineshop/items/application/dto/CouponValidationResult.java`
- `Items/src/main/java/com/onlineshop/items/application/usecase/ValidateCouponUseCase.java`
- `Items/src/main/java/com/onlineshop/items/application/exception/CouponRepositoryUnavailableException.java`
- `Items/src/main/java/com/onlineshop/items/domain/aggregateroots/Coupon.java`
- `Items/src/main/java/com/onlineshop/items/domain/valueobject/CouponCode.java`
- `Items/src/main/java/com/onlineshop/items/domain/valueobject/DiscountPercentage.java`
- `Items/src/main/java/com/onlineshop/items/domain/exception/InvalidCouponCodeException.java`
- `Items/src/main/java/com/onlineshop/items/domain/repository/CouponRepository.java`
- `Items/src/main/java/com/onlineshop/items/infrastructure/config/TimeConfig.java`
- `Items/src/main/java/com/onlineshop/items/infrastructure/persistence/entity/CouponJpaEntity.java`
- `Items/src/main/java/com/onlineshop/items/infrastructure/persistence/entity/CouponMapper.java`
- `Items/src/main/java/com/onlineshop/items/infrastructure/persistence/repository/SpringDataCouponRepository.java`
- `Items/src/main/java/com/onlineshop/items/infrastructure/persistence/repository/JpaCouponRepositoryAdapter.java`
- `Items/src/main/java/com/onlineshop/items/web/exception/CouponExceptionHandler.java`
- `Items/src/main/java/com/onlineshop/items/web/json/StrictCouponCodeDeserializer.java`
- `Items/pom.xml`
- `Items/src/main/resources/application.yml`
- `Items/src/main/resources/db/migration/V1__create_items_schema_and_seed.sql`
- `Items/src/main/resources/db/migration/V2__create_coupons.sql`
- `Items/src/main/resources/db/migration/V3__seed_coupons.sql`
- `Items/init-db/01-schema.sql` (remove after migration ownership transfers)
- `Items/init-db/02-data.sql` (remove after migration ownership transfers)
- `docker-compose.yml` (remove the Items init-script mount)

### Gateway production paths

- `api-gateway/src/main/java/com/onlineshop/gateway/config/GatewayConfig.java`
- `api-gateway/src/main/java/com/onlineshop/gateway/filter/AuthenticationFilter.java`

### Future verification design

| Contract or risk | Fastest reliable level | Required evidence |
|---|---|---|
| Code normalization, null/blank/length boundaries, percentage range | Unit | Value-object outcomes and exact 64/65-character edges |
| Inclusive `validFrom`, exclusive `validUntil`, inactive state | Unit | Fixed instants immediately before, at, and after each boundary |
| Unknown and every business-invalid state have one uniform result | Unit | Use-case results with fixed clock; no invalidity reason |
| Strict JSON token type and all malformed request shapes | Items HTTP integration | Real random-port HTTP covers numeric, boolean, object, array, null, missing, blank, oversized, malformed JSON, and missing body |
| `200` valid/invalid response shape and approved Problem Details contract | Items HTTP integration | Status, media type, all approved fields, and absence of submitted code |
| Coupon advice precedence and error isolation | Items HTTP integration | Coupon malformed/outage requests use `application/problem+json`; an existing Items error still uses its current JSON body; captured logs contain no submitted coupon code |
| Normalized lookup and every schema constraint | PostgreSQL integration | PostgreSQL 18 Testcontainer queries and rejected invalid rows |
| Approved SQL seeds are canonically normalized | PostgreSQL integration | After applying `V3`, all four rows and states match the approved table, and every stored code equals Java `trim().toUpperCase(Locale.ROOT)` |
| Repository transaction and PostgreSQL unavailable translation | Items HTTP integration | Dedicated random-port scenario stops its PostgreSQL container after startup and observes `503` through the annotated declared query; unrelated failures remain `500`; no mocked repository exception is sufficient |
| Coupon route rewrite and protected-path boundary | Gateway focused tests | `/coupons/validate` rewrites correctly; `/coupons-malicious` is not treated as protected coupon traffic |
| Authentication and authenticated rate-limit identity | Gateway focused tests | Coupon path requires bearer auth; successful auth supplies the user key consumed by rate limiting |
| Flyway fresh and retained-database paths | PostgreSQL integration | Empty database applies `V1`-`V3`; a verified `V1` retained schema baselines then applies `V2`-`V3`; Flyway and Hibernate validation succeed |
| Public assembled journey | Assembled E2E | Through gateway: `WELCOME15` is valid; `FUTURE20`, `EXPIRED10`, and `INACTIVE25` return the uniform invalid response |

The Items HTTP and persistence checks use real PostgreSQL 18 Testcontainers, not
H2. Gateway tests should reuse existing filter/route facilities and avoid a full
assembled test for cases already proven there. One assembled journey is justified
because gateway authentication, rewrite, Items HTTP binding, and PostgreSQL must
work together. Contract-test tooling remains deferred.

Exact test filenames should follow the existing module layout when test authoring
is authorized. No test or production scaffolding is created by this design task.

## Implementation order

1. Transfer Items schema ownership to Flyway and verify both fresh and retained-
   database paths.
2. Add the approved coupon schema and seed migrations.
3. Add domain value objects, coupon aggregate, and repository contract.
4. Add JPA entity, mapper, Spring Data repository, and adapter.
5. Add the UTC clock bean and validation use case.
6. Add web DTOs, strict deserializer, controller, and scoped exception mappings.
7. Add gateway routing and protected-path handling.
8. Update service/API documentation after behavior is verified.

## Resolved decisions

The user explicitly delegated these choices on 2026-11-01. The rationale and
decision source are recorded in
[Coupon validation decisions](./2026-11-01-coupon-validation-decisions.md).

1. Four deterministic seed rows cover valid, future, expired, and inactive states.
2. Flyway owns fresh and retained Items database evolution; retained databases use
   an explicit verified baseline, never automatic baselining or volume deletion.
3. Coupon `400` and `503` responses use the exact feature-local Problem Details
   contract above and omit `instance`.

## Verification boundary

This invocation produced a design revision only. It changed no Java, SQL,
configuration, or test source. Per the low-level-design boundary, no build,
compilation, test, application, or database process was run. The verification
table is planned evidence, not observed evidence.
