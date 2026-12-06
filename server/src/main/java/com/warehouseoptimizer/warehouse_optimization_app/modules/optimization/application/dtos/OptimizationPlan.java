package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos;

import java.util.List;

/** A calculated plan for one wave, with names, ready to be shown on the review page. */
public record OptimizationPlan(
        String runId,
        String strategy,
        double baselineCost,
        double optimizedCost,
        double costPerKm,
        double costPerTonneKm,
        List<PlannedAssignment> assignments,
        List<PlannedUnmet> unmetOrders) {

    public OptimizationPlan {
        assignments = List.copyOf(assignments);
        unmetOrders = List.copyOf(unmetOrders);
    }

    public record PlannedAssignment(
            Long orderId,
            String storeName,
            Long warehouseId,
            String warehouseName,
            double distanceKm,
            double weightKg,
            double distanceCost,
            double weightCost,
            double transportCost) {
    }

    public record PlannedUnmet(Long orderId, String storeName, String reason) {
    }
}