# Wishlist — change specification

Status: APPROVED; canonical contract conversion independently reviewed. Not implemented.

## Summary
Let signed-in customers bookmark products and find them later across devices,
without reserving stock or changing checkout. Approved behavior is unchanged by
this layout migration.

## Delta
| Area | Change | Details |
|---|---|---|
| Items | ADDED | Account-owned bookmarks; [HTTP contract](contracts/http.openapi.yaml) and [database schema](contracts/database.sql) |
| Frontend | ADDED | Bookmark controls and protected page; [complete interaction contract](contracts/frontend.md) |
| Gateway | MODIFIED | Trusted account-ID replacement and wishlist error envelopes; [HTTP contract](contracts/http.openapi.yaml) |
| Product deletion | MODIFIED | Atomic bookmark cascade; [complete DELETE contract](contracts/http.openapi.yaml) |
| Deployment | MODIFIED | Fresh Items databases only; no direct Items host port; [flows and boundary](design.md) |

Source for planned delta: ADR-0001 through ADR-0005. This is not a description of implemented functionality.

## Current specs affected
- [Current architecture](../../architecture/spec.md) is NOT BASELINED.
- No Items/wishlist/frontend domain baseline exists yet. Coverage is incomplete;
  consult the implemented evidence below and [migration workflow](../../README.md).
- This change remains approved intent, not a current-domain contract or delivered feature.

## Affected components
- Observed: Items catalog reads: `Items/src/main/java/com/onlineshop/items/web/controller/ItemsController.java:54-70`.
- Observed: Items hard deletion: `Items/src/main/java/com/onlineshop/items/application/usecase/DeleteItemUseCase.java:30-40`.
- Observed: gateway authentication and identity forwarding: `api-gateway/src/main/java/com/onlineshop/gateway/filter/AuthenticationFilter.java:67-117`.
- Observed: frontend product card: `frontend/src/components/features/ItemCard.tsx:19-60`; detail: `frontend/src/pages/ItemDetail.tsx:106-189`; routes: `frontend/src/routes/index.tsx:11-31`.

## Decisions
- [ADR-0001: Private account wishlist owned by Items](adr/0001-private-wishlist-in-items.md) — accepted feature boundary, ownership, eligibility and product lifecycle.
- [ADR-0002: Wishlist API and access boundary](adr/0002-wishlist-api-and-access-boundary.md) — accepted list behavior, API shape, gateway trust boundary and page loading/empty/retry states.
- [ADR-0004: Contract and delivery details](adr/0004-wishlist-contract-and-delivery-details.md) — final initial design, including the simplifications historically recorded in ADR-0003.
- [ADR-0005: Review corrections](adr/0005-wishlist-review-corrections.md) — approved refresh/session safeguards, bodyless HEAD errors and duplicate-save deletion overlap.

## Contracts
- [HTTP — OpenAPI](contracts/http.openapi.yaml): wishlist operations and changed product DELETE only.
- [Database — complete changed schema](contracts/database.sql).
- [Frontend interaction/state contract](contracts/frontend.md).

No message, gRPC or logging contract changes; no artifacts added for them. Source: approved feature boundary and human instruction to document changed operations/resources only.

## Read next
- [Requirements and traceability](requirements.md)
- [Design and flows](design.md)
- [Implementation and verification plan](plan.md)
- [Data, fresh installation and rollback](data.md)
- [Acceptance criteria](acceptance.md)
- [Independent review record](review.md)

## Open issues
None

## Accepted risks and limits
Source: ADR-0004 P3–P6.
- Existing databases are unsupported; no automatic reset or permission to delete data.
- Gateway/private-network trust does not defend against a compromised trusted backend. Existing token-cache semantics remain.
- Account deletion, ID reuse and retention cleanup are deferred.
- Existing broad authenticated catalog-delete permission is preserved; authorization redesign is outside scope.
- No realtime refresh, automated browser framework or quantitative performance/availability target. Shared state can be stale until an approved refresh trigger.

## Approval state
The human approved the design after independent PASS. Later instructions authorize changed-only formal contract artifacts and removal of the duplicate package, without changing behavior. [Approval and review evidence](review.md). No implementation or acceptance-test execution occurred.

## Traceability
[Requirements](requirements.md) map stable IDs to ADR-0001–0005 and acceptance criteria. Artifacts cite their approved sources. Repository references describe observations, not additional requirements.
