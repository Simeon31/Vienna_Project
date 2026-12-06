package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.ports.in;

import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.dtos.StockView;

import java.util.Optional;

public interface FindInventoryStockUseCase {

    Optional<StockView> findStock(Long productId, Long warehouseId);
}