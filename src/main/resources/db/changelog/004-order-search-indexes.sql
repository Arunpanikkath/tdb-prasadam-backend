--liquibase formatted sql

-- One index per common search. Each ends in id, so a page is read in order without sorting.

--changeset tdb:004-index-orders-by-phone
CREATE INDEX ix_order_temple_phone ON prasadam_order (temple_id, phone, id);
--rollback DROP INDEX ix_order_temple_phone;

--changeset tdb:004-index-orders-by-date
CREATE INDEX ix_order_temple_date ON prasadam_order (temple_id, collection_date, id);
--rollback DROP INDEX ix_order_temple_date;

--changeset tdb:004-index-orders-by-date-and-status
CREATE INDEX ix_order_temple_date_status ON prasadam_order (temple_id, collection_date, status, id);
--rollback DROP INDEX ix_order_temple_date_status;

--changeset tdb:004-index-orders-by-status
CREATE INDEX ix_order_temple_status ON prasadam_order (temple_id, status, id);
--rollback DROP INDEX ix_order_temple_status;
