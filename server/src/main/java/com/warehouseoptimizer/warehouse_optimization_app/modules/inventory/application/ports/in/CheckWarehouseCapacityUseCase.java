package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.ports.in;

import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.domain.WarehouseCapacity;

import java.util.Optional;

public interface CheckWarehouseCapacityUseCase {

    Optional<WarehouseCapacity> checkCapacity(Long warehouseId);
}