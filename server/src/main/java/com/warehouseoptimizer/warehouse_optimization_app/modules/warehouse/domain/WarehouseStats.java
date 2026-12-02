package com.warehouseoptimizer.warehouse_optimization_app.modules.warehouse.domain;

/** Figures over all warehouses, counted in the database. */
public record WarehouseStats(long total, long active) {
}