package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.dtos;

public record StockView(
        Long productId,
        Long warehouseId,
        Float demandInUnits,
        int onHand,
        int reserved,
        int availableQuantity
) {
}