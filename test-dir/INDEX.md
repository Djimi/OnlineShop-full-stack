# Coupon validation endpoint

## Issue

Define a new Items endpoint that accepts a coupon code and returns whether it is
valid and its percentage discount. The first version uses active state, validity
dates, PostgreSQL storage, seed data, and a POST validation operation.

## Coupon endpoint

- [Coupon endpoint advice](./2026-11-01-coupon-endpoint-advice.md) — selected
  endpoint shape, validation rules, boundary warning, and workflow observation.
- [Coupon validation low-level design](./coupon-validation-low-level-design.md) —
  approved revision 3 components, contracts, Flyway rollout, seed data, flows,
  failures, and verification boundaries.
- [Coupon validation decisions](./2026-11-01-coupon-validation-decisions.md) —
  delegated human decisions for seed records, database migration, and feature-local
  Problem Details.
- [Low-level design cycle 1](./2026-11-01-coupon-low-level-design-cycle-1.md) —
  assessed the original review, resolved request typing and database-failure design,
  and preserved three human gates.
- [Low-level design cycle 2](./2026-11-01-coupon-low-level-design-cycle-2.md) —
  challenged and resolved advice-precedence, transaction-boundary, and seed-
  normalization feedback.

### Reviews

- [Original low-level review](./reviews/2026-11-01-coupon-validation-low-level-review.md) —
  rejected revision 0 for five contract, rollout, and technical gaps.
- [Cycle 1 low-level review](./reviews/2026-11-01-coupon-validation-low-level-review-cycle-1.md) —
  rejected revision 1 for missing exception-advice precedence and an undefined
  declared-query transaction.
- [Cycle 2 low-level review](./reviews/2026-11-01-coupon-validation-low-level-review-cycle-2.md) —
  approved revision 2 at the class-design level while preserving three HITL gates.

## Agent tooling

- [Low-level skill migration](./2026-11-01-low-level-skill-migration.md) — rename
  and replacement decisions, affected adapters, and verification evidence.
- [OpenCode subagent depth](./2026-11-01-opencode-subagent-depth.md) — user-level
  two-level delegation configuration and project override removal.

## Status

Advice completed. The user selected Items ownership, date-aware database-backed
coupons, and a POST validation operation. After two revision/review cycles, revision
2 is approved at the class-design level. The designer challenged alternatives
rather than applying review comments mechanically.

The user delegated and approved all three remaining decisions. Revision 3 defines
four deterministic seed scenarios, Flyway migration ownership with explicit
retained-database baselining, and exact feature-local Problem Details. No product or
rollout gate remains.

Implementation remains unauthorized because this request covered decisions and
documentation only. No coupon scaffolding exists, so compilation and runtime
verification did not apply. Project documentation supports default direct delivery
and opt-in specification-driven delivery. The low-level design/review skill rename
is implemented.
