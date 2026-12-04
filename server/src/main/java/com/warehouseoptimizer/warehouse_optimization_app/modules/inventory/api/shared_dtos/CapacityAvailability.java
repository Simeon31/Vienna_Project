package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.api.shared_dtos;

public record CapacityAvailability(
        Long warehouseId,
        double totalCapacity,
        double occupiedCapacity
) {
    public double availableCapacity() {
        return Math.max(0, totalCapacity - occupiedCapacity);
    }
}