package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.GeoDistance;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.OrderDemand;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.WarehouseSite;

/** Transport cost in tonne-kilometres: distance × weight in tonnes × cost per tonne-km. */
public final class TransportCost {

    private TransportCost() {
    }

    /** Straight-line distance between a warehouse and the store of an order. */
    public static double distanceKm(WarehouseSite warehouse, OrderDemand order) {
        return GeoDistance.haversineKm(
                warehouse.latitude(), warehouse.longitude(),
                order.latitude(), order.longitude());
    }

    /** Cost of moving the given weight over the given distance. */
    public static double of(double distanceKm, double weightKg, double costPerTonneKm) {
        return distanceKm * (weightKg / 1000.0) * costPerTonneKm;
    }
}