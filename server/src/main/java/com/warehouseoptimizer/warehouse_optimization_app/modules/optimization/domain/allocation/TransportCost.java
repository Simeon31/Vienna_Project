package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.GeoDistance;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.OrderDemand;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.WarehouseSite;

/**
 * Transport cost of one order, in two parts:
 * <ul>
 *     <li>distance cost: distance × cost per km, paid whatever the load</li>
 *     <li>weight cost: distance × weight in tonnes × cost per tonne-km</li>
 * </ul>
 * Both parts are rounded to cents, so the parts shown on the page add up to the total.
 */
public final class TransportCost {

    private TransportCost() {
    }

    /** Straight-line distance between a warehouse and the store of an order. */
    public static double distanceKm(WarehouseSite warehouse, OrderDemand order) {
        return GeoDistance.haversineKm(
                warehouse.latitude(), warehouse.longitude(),
                order.latitude(), order.longitude());
    }

    /** Cost of driving the distance, whatever the load. */
    public static double distanceCost(double distanceKm, TransportRates rates) {
        return toCents(distanceKm * rates.costPerKm());
    }

    /** Cost of moving the given weight over the distance. */
    public static double weightCost(double distanceKm, double weightKg, TransportRates rates) {
        return toCents(distanceKm * (weightKg / 1000.0) * rates.costPerTonneKm());
    }

    /** Distance cost plus weight cost. */
    public static double of(double distanceKm, double weightKg, TransportRates rates) {
        return toCents(distanceCost(distanceKm, rates) + weightCost(distanceKm, weightKg, rates));
    }

    static double toCents(double amount) {
        return Math.round(amount * 100) / 100.0;
    }
}
