package com.warehouseoptimizer.warehouse_optimization_app.modules.product.domain;

/** Figures over all products, counted in the database. */
public record ProductStats(long total, long active, long categories) {
}