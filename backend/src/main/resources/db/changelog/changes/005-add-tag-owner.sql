--liquibase formatted sql

--changeset task-manager:005-add-tag-owner
ALTER TABLE tags
  ADD COLUMN owner_user_id BIGINT,
  ADD CONSTRAINT fk_tags_owner_user
    FOREIGN KEY (owner_user_id) REFERENCES users (id) ON DELETE CASCADE;

ALTER TABLE tags DROP CONSTRAINT tags_name_key;

CREATE UNIQUE INDEX uq_tags_shared_name
  ON tags (LOWER(BTRIM(name)))
  WHERE owner_user_id IS NULL;

CREATE UNIQUE INDEX uq_tags_owner_name
  ON tags (owner_user_id, LOWER(BTRIM(name)))
  WHERE owner_user_id IS NOT NULL;

--rollback ALTER TABLE tags ADD CONSTRAINT tags_name_key UNIQUE (name);
--rollback DROP INDEX uq_tags_owner_name;
--rollback DROP INDEX uq_tags_shared_name;
--rollback ALTER TABLE tags DROP CONSTRAINT fk_tags_owner_user;
--rollback ALTER TABLE tags DROP COLUMN owner_user_id;
