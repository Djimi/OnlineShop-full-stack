# Coupon validation decisions

Date: 2026-11-01

## Authority and status

The user explicitly authorized the agent to take and document the three remaining
coupon decisions. All three decisions are **approved**. This resolves the design
gates but does not authorize production or test implementation.

The canonical implementation contract is
[Coupon validation low-level design](./coupon-validation-low-level-design.md).

## Decision 1: deterministic seed scenarios

Provide four percentage coupons. They cover one valid row and each uniform invalid
business state: future, expired, and inactive. The reference instant is
`2026-11-01T00:00:00Z`.

- `WELCOME15`: 15%, active, valid from 2020 through 2099.
- `FUTURE20`: 20%, active, valid during 2100.
- `EXPIRED10`: 10%, active, valid during 2020.
- `INACTIVE25`: 25%, inactive, otherwise valid from 2020 through 2099.

Exact inclusive and exclusive instants are defined in the design's database
section. IDs remain private deterministic migration details.

### Rationale

- The code suffix matches the percentage and keeps fixtures readable.
- Long validity windows prevent near-term test decay.
- Separate rows prove invalid outcomes stay externally indistinguishable.
- Four rows are sufficient; more seed data would add maintenance without coverage.

## Decision 2: Flyway owns database evolution

Adopt Flyway as the sole Items schema and seed owner. Replace PostgreSQL entrypoint
initialization with versioned application migrations.

```mermaid
flowchart TD
    start{Database state}
    fresh[Empty database]
    retained[Retained Items database]
    verify[Back up and verify V1 schema]
    baseline[Explicit Flyway baseline at V1]
    migrate[Apply V2 coupon schema and V3 seeds]
    validate[Flyway and Hibernate validate]
    run[Start Items]

    start -->|Fresh| fresh
    start -->|Retained| retained
    fresh --> migrate
    retained --> verify
    verify --> baseline
    baseline --> migrate
    migrate --> validate
    validate --> run
```

Fresh databases apply `V1` through `V3`. Retained databases require a backup,
schema pre-check, explicit version-1 baseline, then `V2` and `V3`. The Flyway CLI
or container must match the application-managed Flyway version.

Never enable global `baselineOnMigrate`. Never delete the volume, edit migration
checksums, or run automatic repair as an upgrade shortcut.

### Rationale

- Editing Docker initialization scripts cannot upgrade retained volumes.
- A migration ledger makes applied changes observable and repeatable.
- Explicit baselining keeps Flyway's wrong-database safety check intact.
- One schema owner avoids drift between entrypoint SQL and application startup.

### Rejected alternatives

- **Delete retained volumes:** destructive and unacceptable as migration.
- **Keep init scripts plus manual coupon SQL:** creates two schema owners and no
  durable migration history.
- **Enable `baselineOnMigrate`:** convenient but can silently baseline the wrong or
  unexpected non-empty schema.

## Decision 3: feature-local Problem Details

Coupon errors use `application/problem+json` with only `type`, `title`, `status`,
and `detail`. The optional `instance` field is omitted.

| Status | Type | Title | Safe detail |
|---|---|---|---|
| `400` | `https://api.onlineshop.com/errors/invalid-coupon-request` | `Invalid Coupon Request` | `The coupon validation request is malformed.` |
| `503` | `https://api.onlineshop.com/errors/coupon-validation-unavailable` | `Coupon Validation Unavailable` | `Coupon validation is temporarily unavailable. Try again later.` |

No response includes a coupon code, exception message, database detail, stack
trace, or extension member. Existing non-coupon Items errors remain unchanged.

### Rationale

- Stable type URIs follow the project error namespace.
- Generic details avoid coupon enumeration and infrastructure disclosure.
- Omitting `instance` avoids exposing the internal Items path when clients called
  the gateway path.
- Feature-local handling avoids an unapproved migration of all Items errors.

## Consequences and next step

The low-level design now has no unresolved product or rollout gate. Implementation
still requires a separate command. Delivery must verify fresh and retained database
paths, exact seed state, Problem Details fields, error-handler isolation, and the
actual stopped-PostgreSQL exception translation.
