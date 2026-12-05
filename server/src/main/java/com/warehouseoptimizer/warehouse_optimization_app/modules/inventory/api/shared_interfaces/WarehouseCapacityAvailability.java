package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.api.shared_interfaces;

import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.api.shared_dtos.CapacityAvailability;

import java.util.Optional;

public interface WarehouseCapacityAvailability {

    Optional<CapacityAvailability> findCapacity(Long warehouseId);
}