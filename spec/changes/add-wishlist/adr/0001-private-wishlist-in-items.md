---
id: '0001'
status: accepted
---
# ADR-0001: Private account wishlist owned by Items

## Context
Customers need product bookmarks that persist across devices. Service ownership and feature boundaries required human decisions.

## Options
| Option | Benefits | Costs / risks |
|---|---|---|
| One private list per signed-in account, owned by Items | Reuses product access and persistence; small release | Adds customer-specific data to the catalog service |
| Separate Wishlist service | Separate domain and data ownership | Additional deployment, authentication routing, and product resolution |
| Multiple or shareable lists | Organization and collaboration | Additional list management and authorization |
| Guest bookmarks | No login barrier | Browser storage and account-merge rules |

## Recommendation
Start with one private list in Items, available to signed-in accounts. This was an agent recommendation, not an observed requirement.

## Human decision
One private persistent list per signed-in account, owned by Items using the existing stack. Every authenticated account is eligible; there is no new customer role. Bookmark controls appear on product cards and details. A wishlist page allows opening and removing products. Bookmarks survive logout/login and are available across devices.

No sharing, folders, stock reservation, bulk actions, or cart integration. Out-of-stock products remain bookmarkable and visible. Permanently deleting a product removes its bookmarks.

## Approval evidence
In this conversation the human selected: “One private list (Recommended)”, “Signed-in only (Recommended)”, “End-to-end (Recommended)”, “Approve flow (Recommended)”, and “Reuse existing (Recommended)”. After repository exploration the human selected “Items service (Recommended)”, “All signed-in (Recommended)”, and “Remove deleted (Recommended)”. Those selections approve these decisions, not the complete specification or its still-undecided contracts.

## Consequences
Items gains account-owned bookmark storage and operations. Auth remains the identity owner. Frontend gains bookmark controls and a wishlist page. Gateway authentication must cover the wishlist interface. No new service is required. API, security trust boundary, ordering, limits, concurrency, and migration details still require decisions.

## References
- [Wishlist specification](../specification.md)
- Observed: `Items/src/main/java/com/onlineshop/items/web/controller/ItemsController.java:54-70` — catalog reads.
- Observed: `api-gateway/src/main/java/com/onlineshop/gateway/filter/AuthenticationFilter.java:67-117` — existing protected path and derived identity.
- Observed: `Auth/src/main/java/com/onlineshop/auth/entity/User.java:14-29` — account identity.
- Observed: `frontend/src/routes/index.tsx:11-31` — existing routes.
