package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.domain;

public record WarehouseCapacity(
        double totalCapacity,
        double occupiedCapacity
) {

    public WarehouseCapacity {
        if (!Double.isFinite(totalCapacity) || totalCapacity <= 0) {
            throw new IllegalArgumentException(
                    "Total capacity must be positive and finite");
        }

        if (!Double.isFinite(occupiedCapacity) || occupiedCapacity < 0) {
            throw new IllegalArgumentException(
                    "Occupied capacity must be non-negative and finite");
        }
    }

    public double availableCapacity() {
        return Math.max(0, totalCapacity - occupiedCapacity);
    }

    public boolean fits(double requiredVolume) {
        if (!Double.isFinite(requiredVolume) || requiredVolume < 0) {
            throw new IllegalArgumentException(
                    "Required volume must be non-negative and finite");
        }

        return requiredVolume <= availableCapacity();
    }
}