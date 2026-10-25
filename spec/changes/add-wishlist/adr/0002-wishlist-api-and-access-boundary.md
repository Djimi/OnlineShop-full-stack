---
id: '0002'
status: accepted
---
# ADR-0002: Wishlist API, list behavior, and gateway access boundary

## Context
The first-release list needs bounded behavior, retry-safe operations, an API, and a clear account-identity boundary. These decisions extend ADR-0001; they do not approve the full specification.

## Options
| Option | Benefits | Costs / risks |
|---|---|---|
| 100 bookmarks, newest first, whole-list response | Bounded and simple | Explicit capacity ceiling |
| Pagination or unbounded lists | Larger collections | More contract complexity or unbounded resource use |
| Explicit save/remove operations | Safe duplicate requests | Opposite concurrent operations still need ordering |
| Version conflicts or realtime synchronization | Stronger coordination | More API and infrastructure complexity |
| Current product fields | Accurate current catalog information | Not a historical snapshot |
| Saved snapshot or expanded catalog fields | Historical data or richer display | Staleness rules or expanded feature scope |
| API under existing Items gateway prefix | Reuses route structure | Wishlist nested under Items |
| Separate prefix or bookmark metadata | Distinct resource or richer response | Extra routing or schema semantics |
| Gateway-derived identity and private backend access | Reuses current authentication | Trusts the gateway and backend network |
| Items validates tokens, or signed internal identity | Stronger direct-access protection | Extra validation calls or key/protocol management |

## Recommendation
Use a bounded list, explicit writes, current product data, and existing Items routing. Keep Items behind the gateway and replace caller-supplied identity headers. Show clear page loading, empty, and retry states. These were agent recommendations until the human selections below.

## Human decision
- Maximum 100 products per account, newest bookmarks first, without pagination. New additions at capacity are rejected; duplicate saves and removals remain allowed.
- Save twice keeps one bookmark and preserves its original position. Removing twice succeeds. Opposing overlapping actions resolve in database commit order. Other devices refresh on their next page load or refresh; no realtime updates or offline queue.
- Show current product `id`, `name`, `quantity`, and `description`, not saved snapshots. No new price or image feature.
- Gateway API: `GET /items/wishlist`, `PUT /items/wishlist/{itemId}`, `DELETE /items/wishlist/{itemId}`. Items API uses matching `/api/v1/items/wishlist` paths. GET returns a JSON array of current product objects; writes return 204 without a response body. The browser does not supply an account ID as wishlist input.
- Gateway checks the login token, removes caller-supplied identity headers, and adds the real account identity. Items is not publicly reachable: the gateway is its public entrance. This approach does not defend against a compromised trusted backend.
- Wishlist page distinguishes loading, empty (with a shop link), and load failure (with Try again).
- Bookmark-button interactions, expired-session behavior, complete errors, schema, migrations, and remaining contract details are not decided here.

## Approval evidence
In this conversation the human selected “100, newest first (Recommended)”, “Explicit operations (Recommended)”, “Current product data (Recommended)”, and “Approve shape (Recommended)”. The human requested plain-language explanations before approving security and page states. Following that explanation, the human said they agreed, then explicitly selected “Yes, those two (Recommended)” in a confirmation limited to gateway security and the three page states; bookmark-button and expired-login behavior remained undecided.

## Consequences
Capacity enforcement and product-deletion cleanup must remain correct under concurrency; the mechanism is still to be approved. Gateway identity handling and Items reachability need changes. Private backend access is a deployment constraint, not independent authentication by Items. A complete contract and migration plan still need approval before final review.

## References
- [ADR-0001](0001-private-wishlist-in-items.md)
- [Wishlist specification](../specification.md)
- Observed: `api-gateway/src/main/java/com/onlineshop/gateway/filter/AuthenticationFilter.java:73-117,247-278` — token validation and forwarded identity.
- Observed: `api-gateway/src/main/java/com/onlineshop/gateway/config/GatewayConfig.java:36-51` — Items routing.
- Observed: `docker-compose.yml:159-179` — current Items host exposure.
- Observed: `Items/src/main/java/com/onlineshop/items/web/dto/ItemResponse.java:5-10` — current product fields.
