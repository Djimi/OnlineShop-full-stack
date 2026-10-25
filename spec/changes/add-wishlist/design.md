# Wishlist — design and flows

Status: APPROVED design; final human approval recorded in specification.md. Planned architecture source: [ADR-0001](adr/0001-private-wishlist-in-items.md), [ADR-0002](adr/0002-wishlist-api-and-access-boundary.md), and [ADR-0004 P2–P6](adr/0004-wishlist-contract-and-delivery-details.md).

## Observed current flow
```text
Browser → Gateway (/items/**, validates login) → Items → Items PostgreSQL
              └─ token validation caches → Auth → Auth PostgreSQL
```

- Gateway rewrite: `api-gateway/src/main/java/com/onlineshop/gateway/config/GatewayConfig.java:36-51`.
- Gateway authentication/forwarded identity: `api-gateway/src/main/java/com/onlineshop/gateway/filter/AuthenticationFilter.java:73-117,247-278`.
- Items catalog routes: `Items/src/main/java/com/onlineshop/items/web/controller/ItemsController.java:28-88`.
- Existing direct Items host binding: `docker-compose.yml:159-179`; this needs changing for the approved private-backend boundary.
- Frontend routes: `frontend/src/routes/index.tsx:11-31`; currently no wishlist interface.

These observations do not authorize new behavior.

## Planned ownership and trust
```text
Browser → Gateway: verify Bearer token, replace caller account-ID header
                → private Items: validate ID, scope all wishlist operations
                             → Items database: products + bookmarks
```

Items owns wishlist domain/use cases and persistence alongside catalog products. Auth stays identity/session owner; no new Auth API, shared database or wishlist service. Existing API gateway route rewrite carries the literal wishlist paths. Frontend owns only an in-memory projection, not persistent bookmark truth.

The public entrance to Items is the gateway. Remove the Items direct host-port publication in the supported Compose deployment; keep Items behind the backend network. Host/local test or development processes are privileged trusted callers, not a supported browser ingress. This is network trust, not service-to-service cryptographic authentication: a compromised trusted backend could forge identity. No independent Items token validation or signed assertion protocol is introduced.

Shared account-ID header replacement must be case-insensitive and cover header enumeration/multiple values, not just one accessor. Wishlist does not depend on username headers. Invalid verified-account identity must not be forwarded. [OpenAPI](contracts/http.openapi.yaml) defines the complete public/private HTTP boundary.

## Customer save/read/remove flow
```text
Catalog/detail entry → load shared wishlist → render bookmark state
Save → PUT → account transaction lock → existence/duplicate/capacity checks
     → persist → commit → 204 → update shared membership
Navbar Wishlist → GET → join current products → order ≤100 rows → render
Remove → DELETE → account transaction lock → remove own bookmark → commit
```

No frontend fan-out request per saved product and no new batch-product API: Items can join its own bookmarks/products. Errors, loading, retry, auth transitions and stale-response protection are specified in [UI-01](contracts/frontend.md).

## Product deletion flow
```text
Existing DELETE product → existing transactional hard delete
                        → same-transaction FK cascade of all bookmarks
                        → commit → existing 204
```

No distributed event or post-commit cleanup flow. Explicit application product-row locking is omitted per the simplifications recorded in ADR-0003 and incorporated in ADR-0004; FK insertion races map to 404 after rollback. See [OpenAPI](contracts/http.openapi.yaml), [database schema](contracts/database.sql) and [transaction flows](data.md). ADR-0005's duplicate-save overlap remains permitted.

## Delivery and verification impact
- Fresh Items database initialization only; no upgrade of existing volumes. Application rollback leaves additive bookmark storage intact. No reset authorization.
- Items: new wishlist use cases/controllers/repository/mapping and init schema; preserve independent service module boundaries and existing product contract.
- Gateway: trusted account-header replacement and wishlist-specific error representation; preserve existing route/auth/cache/rate/timeout semantics.
- Frontend: Axios service integration, in-memory shared state, bookmark controls and protected route; wishlist-only 429 handling.
- Verification: backend/gateway/API automation plus manual browser checklist. No production implementation or new framework is part of this specification-writing change.
- Documentation: keep planned behavior in this change folder; no feature announcements in AGENTS or implemented service guides. Deployment and API/service references are updated when implementation is verified, not to falsely claim delivery now. Source: subsequent explicit human documentation-scope correction recorded in review.md.

Full testable expectations: [acceptance](acceptance.md).
