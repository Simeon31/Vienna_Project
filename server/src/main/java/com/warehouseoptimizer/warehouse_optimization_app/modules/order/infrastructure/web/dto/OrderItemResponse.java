package com.warehouseoptimizer.warehouse_optimization_app.modules.order.infrastructure.web.dto;

public record OrderItemResponse(
        Long productId,
        int quantity
) {
}
