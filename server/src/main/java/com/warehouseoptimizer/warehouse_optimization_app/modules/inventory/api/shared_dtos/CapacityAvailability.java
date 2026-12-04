package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.api.shared_dtos;

public record CapacityAvailability(
        Long warehouseId,
        double totalCapacity,
        double occupiedCapacity,
        double availableCapacity
) {
}