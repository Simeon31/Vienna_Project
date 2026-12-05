package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.infrastructure.persistence;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.sql.DriverManager;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Testcontainers
class InventoryMigrationTest {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine");

    @Test
    void shouldMigratePartiallyModifiedInventorySchema() throws Exception {

        // Apply the original migrations up to V15
        Flyway.configure()
                .dataSource(
                        postgres.getJdbcUrl(),
                        postgres.getUsername(),
                        postgres.getPassword())
                .target("15")
                .load()
                .migrate();

        // Simulate the manual changes made to the shared database
        try (var connection = DriverManager.getConnection(
                postgres.getJdbcUrl(),
                postgres.getUsername(),
                postgres.getPassword());
             var statement = connection.createStatement()) {

            statement.executeUpdate("""
                    DELETE FROM inventory_item
                    WHERE warehouse_id = 'WH-AMS'
                    AND sku IN ('SKU-001', 'SKU-002')
                    """);

            statement.execute("""
                    ALTER TABLE inventory_item
                    DROP CONSTRAINT inventory_item_sku_warehouse_key
                    """);

            statement.execute("""
                    ALTER TABLE inventory_item
                    DROP COLUMN sku
                    """);
        }

        // Apply the remaining migrations
        Flyway.configure()
                .dataSource(
                        postgres.getJdbcUrl(),
                        postgres.getUsername(),
                        postgres.getPassword())
                .load()
                .migrate();

        // Verify the final warehouse ID type
        try (var connection = DriverManager.getConnection(
                postgres.getJdbcUrl(),
                postgres.getUsername(),
                postgres.getPassword());
             var statement = connection.createStatement();
             var result = statement.executeQuery("""
                     SELECT data_type
                     FROM information_schema.columns
                     WHERE table_schema = 'public'
                     AND table_name = 'inventory_item'
                     AND column_name = 'warehouse_id'
                     """)) {

            result.next();

            assertEquals("bigint", result.getString("data_type"));
        }
    }
}