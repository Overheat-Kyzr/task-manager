--liquibase formatted sql

--changeset task-manager:004-add-user-role
CREATE TYPE user_role AS ENUM ('USER', 'ADMIN');

ALTER TABLE users
  ADD COLUMN role user_role NOT NULL DEFAULT 'USER';

--rollback ALTER TABLE users DROP COLUMN role;
--rollback DROP TYPE user_role;
