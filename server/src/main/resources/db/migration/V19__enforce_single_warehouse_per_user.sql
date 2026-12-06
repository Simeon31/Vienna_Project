ALTER TABLE user_warehouse
    ADD CONSTRAINT uq_user_warehouse_user_id UNIQUE (user_id);