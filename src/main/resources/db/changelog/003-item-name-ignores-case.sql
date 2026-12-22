--liquibase formatted sql

--changeset tdb:003-item-name-ignores-case
ALTER TABLE prasadam_item ADD COLUMN name_key VARCHAR(100) GENERATED ALWAYS AS (LOWER(name));
ALTER TABLE prasadam_item ADD CONSTRAINT uq_item_temple_name_key UNIQUE (temple_id, name_key);
ALTER TABLE prasadam_item DROP CONSTRAINT uq_item_temple_name;
--rollback ALTER TABLE prasadam_item ADD CONSTRAINT uq_item_temple_name UNIQUE (temple_id, name);
--rollback ALTER TABLE prasadam_item DROP CONSTRAINT uq_item_temple_name_key;
--rollback ALTER TABLE prasadam_item DROP COLUMN name_key;
