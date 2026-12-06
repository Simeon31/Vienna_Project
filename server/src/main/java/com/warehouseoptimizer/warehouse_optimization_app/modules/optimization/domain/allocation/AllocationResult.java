package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation;

import java.util.List;

/** The plan a strategy produces: which warehouse supplies which order, and what is left over. */
public record AllocationResult(String strategy, List<Allocation> allocations, List<UnmetDemand> unmet) {

    public AllocationResult {
        allocations = List.copyOf(allocations);
        unmet = List.copyOf(unmet);
    }

    /** Sum of the transport costs of all allocations. Calculated, not stored. */
    public double totalCost() {
        return TransportCost.toCents(allocations.stream().mapToDouble(Allocation::transportCost).sum());
    }

    /** One whole order supplied by one warehouse, with its transport cost split into its two parts. */
    public record Allocation(
            Long orderId,
            Long warehouseId,
            double distanceKm,
            double weightKg,
            double distanceCost,
            double weightCost) {

        /** Distance cost plus weight cost. */
        public double transportCost() {
            return TransportCost.toCents(distanceCost + weightCost);
        }
    }

    /** An order no warehouse can supply in this wave. It stays pending for the next one. */
    public record UnmetDemand(Long orderId, String reason) {
    }
}