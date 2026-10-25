# Wishlist requirements

Status: APPROVED; final human approval recorded in specification.md. All requirements below describe the planned final feature, not current code.

## Customer behavior
| ID | Requirement | Source | Acceptance |
|---|---|---|---|
| FR-01 | Every authenticated account has one private wishlist, persistent across logout/login, browser restarts and devices. No new customer role. | ADR-0001 | AC-01, AC-02 |
| FR-02 | Save/remove products from catalog cards and details; open/remove products on a protected wishlist page. | ADR-0001 | AC-01, AC-12 |
| FR-03 | Bookmarking does not reserve or change stock. Out-of-stock products remain eligible and visible. | ADR-0001 | AC-03 |
| FR-04 | Permanently deleting a product removes all its bookmarks atomically; a duplicate save overlapping deletion may still return 204, without promising survival. | ADR-0001; ADR-0004 P3/P5; ADR-0005 | AC-08 |
| FR-05 | At most 100 distinct products per account, returned without pagination, newest saved first; break saved-time ties by ascending product UUID. | ADR-0002; ADR-0004 P3 | AC-04, AC-05 |
| FR-06 | Save/remove are explicit and idempotent: repeated saves preserve position; absent removals succeed; removing and saving again creates a new saved time. | ADR-0002; ADR-0004 P3 | AC-05 |
| FR-07 | Show current product ID, name, quantity and description, not saved snapshots. No price/image additions. Reads describe their committed snapshot, not live subsequent changes. | ADR-0002; ADR-0004 P1/P3 | AC-03 |
| FR-08 | Same-account writes serialize across Items instances; opposing writes resolve in commit order. No realtime synchronization or offline action queue. | ADR-0002; ADR-0004 P3 | AC-06, AC-07 |

## Security, interaction and delivery
| ID | Requirement | Source | Acceptance |
|---|---|---|---|
| SEC-01 | Account identity comes from validated gateway login, never a browser-supplied account ID. Items wishlist checks the single positive account-ID header and scopes every read/write to it. | ADR-0002; ADR-0004 P2 | AC-02, AC-09 |
| SEC-02 | Gateway replaces caller account-ID headers case-insensitively. Items is private behind the gateway, without its direct Compose host port; a compromised trusted backend is outside this trust model. | ADR-0002; ADR-0004 P2/P5 | AC-09, AC-16 |
| UX-01 | Protected `/wishlist` is linked from the signed-in navbar, without a count badge; distinguish loading, empty and load-error/retry states. | ADR-0002; ADR-0004 P4 | AC-12 |
| UX-02 | Buttons wait for server success; disable same-product controls while pending; report failures without claiming an unconfirmed change. Specific 404 and ambiguous-network handling follows the UI contract. | ADR-0004 P4 | AC-13 |
| UX-03 | Shared in-memory state uses approved load/refresh rules; defer reads while writes are pending, invalidate earlier reads, and check response session before all side effects. Current-session wishlist 401 redirects to login-and-return without action replay; wishlist 429 does not log out. | ADR-0004 P4; ADR-0005 | AC-14, AC-15 |
| UX-04 | Bookmark actions are keyboard accessible, product-labeled, visibly focusable, and announce state/feedback; preserve responsive/reduced-motion conventions. | ADR-0004 P4/P6 | AC-12 |
| DEL-01 | Deliver for fresh databases only. No migration, backfill, new service, or new migration/state/browser-test framework. No deletion of existing volumes is authorized. | ADR-0001; ADR-0004 P3/P4/P6 | AC-16 |
| DEL-02 | Automate Items, database, gateway and API E2E acceptance; manually verify UI. No new quantitative latency/availability target or performance benchmark. | ADR-0004 P6 | acceptance.md |

## Explicit exclusions and limitations
Source: ADR-0001 and ADR-0004 P3–P6.
- No guests, sharing, named lists, folders, bulk actions, cart integration, filtering/sorting controls, or stock reservation.
- Account deletion, account-ID reuse and retention cleanup are not implemented here. No cross-database FK or account-event integration.
- Preserve existing broad authenticated catalog-delete access; fixing catalog authorization is a separate concern, not an implicit prerequisite.
- Backend token validation caches and configured limits/timeouts remain; no promise of immediate revocation beyond existing gateway behavior.

## Contract requirement IDs
- API-01: complete [wishlist HTTP operations in OpenAPI](contracts/http.openapi.yaml), source ADR-0004 P1/P2 and ADR-0005 HEAD/race corrections.
- API-02: complete [affected product DELETE in OpenAPI](contracts/http.openapi.yaml), source ADR-0004 P5.
- UI-01: complete [customer interaction/state contract](contracts/frontend.md), source ADR-0004 P4 and ADR-0005 response safeguards.
- DATA-01: complete [database schema](contracts/database.sql) and [transaction/installation flows](data.md), source ADR-0003, ADR-0004 P3 and ADR-0005 deletion-overlap correction.

ADR links: [0001](adr/0001-private-wishlist-in-items.md), [0002](adr/0002-wishlist-api-and-access-boundary.md), [0003](adr/0003-wishlist-persistence-design.md), [0004](adr/0004-wishlist-contract-and-delivery-details.md).
Review correction: [0005](adr/0005-wishlist-review-corrections.md).
