package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.infrastructure.integration;

import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.api.shared_dtos.StockAvailability;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.api.shared_interfaces.InventoryAvailability;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.ports.in.FindInventoryStockUseCase;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class InventoryAvailabilityAdapter implements InventoryAvailability {

    private final FindInventoryStockUseCase findInventoryStockUseCase;

    public InventoryAvailabilityAdapter(
            FindInventoryStockUseCase findInventoryStockUseCase) {
        this.findInventoryStockUseCase = findInventoryStockUseCase;
    }

    @Override
    public Optional<StockAvailability> findAvailability(
            Long productId, Long warehouseId) {

        return findInventoryStockUseCase
                .findStock(productId, warehouseId)
                .map(stock -> new StockAvailability(
                        stock.productId(),
                        stock.warehouseId(),
                        stock.availableQuantity()
                ));
    }
}