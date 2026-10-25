---
id: '0003'
status: accepted
---
# ADR-0003: Wishlist persistence design

Historical feedback record, retained for existing approval references. These were
revisions to an unapproved proposal, not a separate architectural change. They
are incorporated into the final initial design in [ADR-0004](0004-wishlist-contract-and-delivery-details.md).
New proposal-feedback checkpoints must not create separate ADRs.

## Context
The human reviewed the proposed detail package and challenged unnecessary indexing, product locking, and username requirements. The package as a whole was not approved.

## Options
| Option | Benefits | Costs / risks |
|---|---|---|
| Primary-key account lookup, sort at most 100 rows, FK with deletion-race handling | Fewer indexes and explicit locks; preserves integrity | Must translate the specific product-FK race to 404 after rollback |
| Additional read-order index and explicit FOR KEY SHARE | Preordered reads and product existence held through insertion | Extra index maintenance and explicit locking for a bounded list |
| Remove account lock or product-deletion index too | Fewer mechanisms | Loses approved serialization or efficient cross-account deletion lookup |

## Recommendation
Remove the extra read-order index and explicit product lock; retain the account advisory lock and item_id index because they solve different problems. Do not require username data for wishlist ownership.

## Human decision
Use the primary-key index `(user_id, item_id)` to find account bookmarks, then sort the bounded result. Remove the proposed `(user_id, saved_at DESC, item_id ASC)` index. Keep the `(item_id)` index for product deletion.

Do not explicitly query the product with FOR KEY SHARE. Retain the product foreign key and atomic cascade; handle an insertion losing a race with product deletion by rolling back and returning 404. Keep per-account advisory locking and user-ID spoofing protection. Remove username handling as a wishlist requirement; existing unrelated gateway username behavior is not changed by this decision. Keep 204 write responses. Replace ambiguous “all three” wording with named endpoints.

## Approval evidence
After questioning the proposed package, the human asked to remove redundant things. A clarification listed these exact simplifications and the mechanisms to retain. The human selected “Yes, simplify (Recommended)”; that option explicitly preserved prior approved behavior and left the full package unapproved.

## Consequences
Account reads sort no more than 100 results. A specific product-FK insertion race needs safe error mapping and transaction rollback; unrelated constraint failures cannot be treated as product-not-found. PostgreSQL still uses its normal implicit FK locks; this decision removes the explicit application product-lock query, not database integrity enforcement. Capacity and same-account writes still use the previously approved advisory-lock approach.

## References
- [ADR-0001](0001-private-wishlist-in-items.md)
- [ADR-0002](0002-wishlist-api-and-access-boundary.md)
- [Final initial design and preserved approval evidence](0004-wishlist-contract-and-delivery-details.md)
- [Canonical contracts](../specification.md#contracts)
