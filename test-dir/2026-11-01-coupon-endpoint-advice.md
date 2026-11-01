# Coupon endpoint advice

Date: 2026-11-01

## Scope

Advice only. No product specification, plan, implementation, or verification was
authorized.

## Human decisions

- Keep the first version in the Items service.
- Validate the normalized code, active state, and validity dates.
- Persist coupons in PostgreSQL and provide initial seed data.
- Use a `POST` validation operation.

## Recommended contract

Expose `POST /api/v1/coupons/validate` in Items. Route a protected
`POST /coupons/validate` gateway operation to it if clients only access services
through the gateway.

Request:

```json
{"code":"WELCOME15"}
```

Valid response:

```json
{"valid":true,"discountPercentage":15}
```

Invalid response:

```json
{"valid":false,"discountPercentage":null}
```

Return `200` for unknown, inactive, not-yet-valid, and expired coupons because
these are validation outcomes. Return `400` only for malformed requests. Do not
reveal the invalidity reason publicly because that helps coupon enumeration.

## Recommended rules

- Trim and uppercase codes with `Locale.ROOT` before lookup and storage.
- Store only normalized codes under a unique database constraint.
- Accept percentage values from 1 through 100.
- Treat `validFrom` as inclusive and `validUntil` as exclusive.
- Inject `Clock` into validation logic so date behavior is deterministic in tests.
- Never log coupon codes or use them as metric tags.
- Keep the application flow read-only; no usage redemption is implied.

## Design warning

Coupons are pricing rules, while Items currently owns inventory and search.
Keeping coupons there is acceptable for a small learning MVP, but creates a
boundary that should be reconsidered when checkout, redemption, usage limits,
product targeting, or multiple promotion types appear.

## Workflow observation

The user later authorized documentation changes supporting both delivery modes.
Direct delivery is now the default. Specification-driven delivery is opt-in when
the user explicitly selects it or explicitly continues an existing change package.
Approved contracts remain protected in both modes.

Updated documentation:

- [`../AGENTS.md`](../AGENTS.md) defines project-wide mode selection.
- [`../spec/README.md`](../spec/README.md) scopes specification approval gates.
- [`../docs/agent/workflow/README.md`](../docs/agent/workflow/README.md) scopes the
  skills-first workflow usage guide.
- [`../docs/agent/workflow/specification.md`](../docs/agent/workflow/specification.md)
  records the workflow's applicability without changing its gates.

## Documentation verification

- Read each changed delivery-mode section after editing.
- Confirmed all new relative links resolve to existing files.
- `git diff --check` completed successfully with no whitespace errors.
- No application behavior or tests changed. Coupon implementation remains out of scope.
