package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.infrastructure.integration;

import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.api.shared_dtos.CapacityAvailability;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.api.shared_interfaces.WarehouseCapacityAvailability;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.ports.in.CheckWarehouseCapacityUseCase;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class WarehouseCapacityAvailabilityAdapter
        implements WarehouseCapacityAvailability {

    private final CheckWarehouseCapacityUseCase checkWarehouseCapacityUseCase;

    public WarehouseCapacityAvailabilityAdapter(
            CheckWarehouseCapacityUseCase checkWarehouseCapacityUseCase) {
        this.checkWarehouseCapacityUseCase = checkWarehouseCapacityUseCase;
    }

    @Override
    public Optional<CapacityAvailability> findCapacity(Long warehouseId) {
        return checkWarehouseCapacityUseCase.checkCapacity(warehouseId)
                .map(capacity -> new CapacityAvailability(
                        warehouseId,
                        capacity.totalCapacity(),
                        capacity.occupiedCapacity(),
                        capacity.availableCapacity()
                ));
    }
}