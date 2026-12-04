package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.services;

import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.ports.in.CheckWarehouseCapacityUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.ports.out.InventoryRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.domain.WarehouseCapacity;
import com.warehouseoptimizer.warehouse_optimization_app.modules.product.application.ports.out.ProductRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.warehouse.application.ports.out.WarehouseRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CheckWarehouseCapacityService implements CheckWarehouseCapacityUseCase {

    private final WarehouseRepository warehouseRepository;
    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;

    public CheckWarehouseCapacityService(
            WarehouseRepository warehouseRepository,
            InventoryRepository inventoryRepository,
            ProductRepository productRepository) {

        this.warehouseRepository = warehouseRepository;
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    public Optional<WarehouseCapacity> checkCapacity(Long warehouseId) {
        return warehouseRepository.findById(warehouseId)
                .map(warehouse -> new WarehouseCapacity(
                        warehouse.capacity(),
                        calculateOccupiedCapacity(warehouseId)
                ));
    }

    private double calculateOccupiedCapacity(Long warehouseId) {
        return inventoryRepository.findByWarehouseId(warehouseId)
                .stream()
                .mapToDouble(item -> {
                    var product = productRepository.findById(item.productId())
                            .orElseThrow(() -> new IllegalStateException(
                                    "Product not found: " + item.productId()));

                    return product.volumeM3() * item.onHand();
                })
                .sum();
    }
}