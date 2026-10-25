# Storage and installation — DATA-01

Status: APPROVED specification; final human approval recorded in specification.md. Normative source: [ADR-0004 P3](adr/0004-wishlist-contract-and-delivery-details.md) and [ADR-0003](adr/0003-wishlist-persistence-design.md). No executable migration or application code is included here.

Concurrent product-deletion outcomes are corrected by [ADR-0005](adr/0005-wishlist-review-corrections.md).

## Schema
[Complete changed schema](contracts/database.sql) is canonical. Existing product
and Auth tables are unchanged and not duplicated here. The SQL is a specification
artifact, not an installed migration. Account lifecycle cleanup/reuse remains deferred.

## Transactions and consistency
```text
PUT/DELETE → begin transaction → acquire account advisory lock
  PUT: read product → existing bookmark? → capacity? → insert if needed
  DELETE: remove account/product pair if present
→ commit → 204
```

- Use transaction-scoped `pg_advisory_xact_lock(user_id)`. Reserve Items' single-BIGINT advisory-key space for wishlist account locks, avoiding collisions with other application lock uses. Different IDs have independent locks; same ID coordinates across application instances.
- Five-second maximum lock wait; failure rolls back and returns 503. No application automatic transaction retry. Transaction end releases the advisory lock.
- PUT checks existence before capacity; duplicate saves keep position and bypass full-list rejection. Check count and insert within the same account lock/transaction. This ensures two concurrent last-slot requests cannot produce 101 bookmarks.
- No explicit product-row `FOR KEY SHARE` query. FK enforcement supplies integrity. If product deletion wins after existence check but before insert, roll back the failed insertion transaction and return 404 only for that product-FK violation. Do not misclassify unrelated constraint failures.
- Product hard deletion and cascade are atomic. A new insert either commits before deletion and is later removed, or loses the product-FK race and rolls back with 404. A duplicate save may read an existing bookmark, then return 204 after deletion has committed and cascaded it. This explicitly permitted overlap does not leave orphans or promise survival of concurrent deletion; the next read excludes the product. No asynchronous cleanup/event dependency or explicit product lock. Source: ADR-0005.
- GET uses one joined statement scoped to the account, providing a committed statement snapshot; it need not block on pending advisory-locked writes.

## Fresh installation, compatibility and rollback
Source: ADR-0004 P3/P6.
- Extend Items initialization schema, preserving product seeds, with initially zero bookmarks. No wishlist backfill or demo seed is added.
- Fresh databases only. Existing volumes are unsupported; no Flyway/Liquibase adoption or upgrade migration is included. Operators must not assume restarting Compose upgrades an existing database.
- No database/volume deletion is authorized by this specification. Provisioning a separate fresh environment is distinct from resetting an existing environment.
- Rollback stops new application instances, then deploys previous code; leave the additive table and its data. Optional dropping of wishlist data is destructive and requires separate explicit operator authorization. Product CRUD data remains unchanged by application rollback.
- Test fresh schema using real PostgreSQL matching Compose and validate mappings/constraints; schema generation in existing tests alone is not proof initialization scripts work.

## Observed basis
- `Items/init-db/01-schema.sql:1-10`: current full product schema and name index.
- `Items/src/main/resources/application.yml:15-22`: schema validation rather than automatic production creation.
- `docker-compose.yml:5-15`: PostgreSQL initialization mount; startup scripts are for fresh databases.
- `Auth/src/main/java/com/onlineshop/auth/entity/User.java:21-29`: Long account IDs.

Acceptance: AC-04 through AC-08 and AC-16.
