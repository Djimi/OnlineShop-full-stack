# Wishlist — proposal

Status: APPROVED feature intent; not implemented. Feature ID: UNASSIGNED.

## Why and goal
Let signed-in customers bookmark products and find them later across devices,
without reserving stock or changing checkout. Success means bookmarks persist
across logout/login and are available from another device.

## Scope
- One private persistent wishlist per authenticated account, owned by Items.
- Save/remove from product cards and details; open/remove on a wishlist page.
- Out-of-stock products remain eligible; permanently deleted products disappear.
- No guests, sharing, folders, multiple lists, bulk actions, stock reservation,
  cart integration, new customer roles, price or image feature.
- Reuse the existing stack; no new service. Fresh databases only, without any
  authorization to reset existing data.

Source: approved human choices recorded in [ADR-0001](adr/0001-private-wishlist-in-items.md),
[ADR-0002](adr/0002-wishlist-api-and-access-boundary.md) and
[ADR-0004](adr/0004-wishlist-contract-and-delivery-details.md).

## Read next
- [Change specification and canonical contracts](specification.md)
- [Design and flows](design.md)
- [Implementation and verification plan](plan.md)

## Open issues
None
