--liquibase formatted sql

--changeset tdb:006-add-order-cancelled-at
ALTER TABLE prasadam_order ADD COLUMN cancelled_at TIMESTAMP(6) WITH TIME ZONE;
--rollback ALTER TABLE prasadam_order DROP COLUMN cancelled_at;

-- The daily collection report reads one temple's orders for one day of placement.
--changeset tdb:006-index-orders-by-placement-time
CREATE INDEX ix_order_temple_created ON prasadam_order (temple_id, created_at);
--rollback DROP INDEX ix_order_temple_created;
