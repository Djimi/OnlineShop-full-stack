---
id: '0004'
status: accepted
---
# ADR-0004: Wishlist contract, interaction and delivery design

## Context
The accepted feature boundary needed HTTP, persistence, UI, failure, installation and verification design. The human reviewed a proposal grouped as P1–P6 and simplified its indexing/product locking/username scope before approving the initial design. ADR-0003 prematurely separated that feedback; its evidence is retained, with the final initial design recorded here. Current contract artifacts are linked, not copied into this approval history.

## Options
| Option | Benefits | Costs / risks |
|---|---|---|
| Minimal persistence, per-account advisory serialization, existing stack | Bounded list without a new service, parent-list table or extra read index | Requires correct transaction/FK-race handling |
| Extra read-order index and explicit product lock | Preordered reads and stronger product check/insert coordination | Extra maintenance/locking for at most 100 bookmarks; rejected as redundant |
| Optimistic UI, live synchronization or versioned conflict handling | Faster feedback or stronger coordination | More reconciliation/infrastructure than the initial bookmark feature needs |
| Existing-database SQL upgrades or Flyway adoption | Supports persistent installations | Larger delivery scope; human chose fresh-database-only instead |
| Browser-test framework added now | Automated UI verification | Extra tooling/CI scope; human chose backend automation plus manual UI acceptance |

## Recommendation
Use the bounded existing-stack design, minimal indexes, FK integrity, explicit retry-safe operations and server-confirmed UI. An explicit SQL upgrade was initially recommended for existing installations, but the human selected fresh databases only. Recommendations were not approval.

## Human decision
Accept the revised initial design, including the ADR-0003 simplifications: bounded lookup/sort without an extra read-order index, no explicit product-row lock, FK deletion-race handling, and no wishlist username dependency. Keep account serialization and the product-deletion index. The original P1–P6 labels remain provenance identifiers:

| Approval group | Approved subject | Canonical current artifact |
|---|---|---|
| P1 | HTTP representation and protocol details | [OpenAPI](../contracts/http.openapi.yaml) |
| P2 | Identity validation, errors and security boundary | [OpenAPI](../contracts/http.openapi.yaml) |
| P3 | Schema, transactions, fresh installation and rollback | [Schema](../contracts/database.sql), [data flows](../data.md) |
| P4 | Customer interactions, shared state and failures | [Frontend contract](../contracts/frontend.md) |
| P5 | Preserve affected product DELETE, adding cascade | [OpenAPI](../contracts/http.openapi.yaml) |
| P6 | Automated backend/manual UI verification and documentation | [Acceptance](../acceptance.md) |

These links identify current contracts, not frozen copies of the original approval. ADR-0005 records what changed later; its original-versus-revised decisions are preserved below.

In earlier checkpoints the human also approved: wait-for-success buttons; login-and-return with no failed-action replay; navbar navigation; API error cases and strict body/query validation; shared wishlist state; storage fields and deterministic ordering; same-account transaction-scoped PostgreSQL advisory locking; fresh-database-only delivery; deferred account cleanup; API/backend automation plus manual UI verification. Following evidence of existing behavior, the human approved preserving gateway 400/401/429/502/503/504 distinctions and keeping sessions on wishlist 429 responses. Those refined the earlier simplified failure proposal.

## Approval evidence
In this conversation, after the proposal was presented, the human challenged redundant indexing, explicit product locking and username scope. The human selected “Yes, simplify (Recommended)” for the exact simplifications recorded in ADR-0003. After those edits the human instructed: “Approve the package”, accepting P1–P6. This was initial-design approval, not implementation or final full-spec approval. The proposal document was later removed at the human's request to avoid a second evolving contract source; this evidence and the approval-group mapping remain.

## Consequences
The approved initial design is the provenance baseline; editorial reformatting does not authorize additional behavior. Existing databases are unsupported; no reset is authorized. Account deletion/retention cleanup and catalog authorization remain outside this feature. Wishlist-only error-envelope and 429-client changes must not unintentionally alter other interfaces. At the time of this decision, independent review and full-spec approval were still pending; their subsequent evidence is in the review record.

Subsequent correction: [ADR-0005](0005-wishlist-review-corrections.md) superseded four original rules. The initial design promised Save commits before product deletion or returns 404, required an error body for every error despite unsupported HEAD, invalidated reads only on newer mutation/refresh initiation, and relied on the existing 401 interceptor while ignoring old-session responses later in state handling. ADR-0005 permits duplicate-save/deletion overlap, makes HEAD bodyless, defers reads during writes, and checks session before authentication side effects. These historical originals explain the correction; only the canonical artifacts define current behavior.

## References
- [ADR-0001](0001-private-wishlist-in-items.md)
- [ADR-0002](0002-wishlist-api-and-access-boundary.md)
- [ADR-0003](0003-wishlist-persistence-design.md)
- [Canonical contract links](../specification.md#contracts)
- [Review and final approval record](../review.md)
- [Specification entry point](../specification.md)
