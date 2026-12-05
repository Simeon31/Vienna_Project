CREATE TABLE user_warehouse (
                                user_id INTEGER NOT NULL,
                                warehouse_id BIGINT NOT NULL,

                                PRIMARY KEY (user_id, warehouse_id),

                                CONSTRAINT fk_user_warehouse_user
                                    FOREIGN KEY (user_id)
                                        REFERENCES "user"(user_id)
                                        ON DELETE CASCADE,

                                CONSTRAINT fk_user_warehouse_warehouse
                                    FOREIGN KEY (warehouse_id)
                                        REFERENCES warehouse(id)
                                        ON DELETE CASCADE
);
