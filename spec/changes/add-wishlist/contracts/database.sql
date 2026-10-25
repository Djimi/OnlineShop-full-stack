-- DATA-01: Canonical complete new table definition, PostgreSQL.
-- Specification artifact only; not a migration and not executed by the application.
-- Sources: ADR-0003, ADR-0004 P3; ADR-0005 refines concurrent deletion outcomes.
-- Necessary unchanged prerequisite: Items owns items(id UUID PRIMARY KEY).
-- No unrelated tables, Auth schema, copied product data or account personal data.

CREATE TABLE wishlist_bookmarks (
    user_id BIGINT NOT NULL CHECK (user_id > 0),
    item_id UUID NOT NULL REFERENCES items(id) ON DELETE CASCADE,
    saved_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp(),
    PRIMARY KEY (user_id, item_id)
);

-- PK supports account lookup; sort at most 100 rows after lookup.
-- No additional read-order index. This index supports cross-account deletion.
CREATE INDEX idx_wishlist_bookmarks_item_id ON wishlist_bookmarks(item_id);

-- No cross-database account FK. Timestamp assigned on insertion after acquiring
-- the account lock; duplicate saves do not update it. Capacity and transaction
-- rules are application invariants, not additional schema constraints.
-- See ../data.md for locking, races, fresh installation and rollback.
