package com.warehouseoptimizer.warehouse_optimization_app.modules.order.infrastructure.web.dto;

import com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        Long storeId,
        OrderStatus status,
        LocalDateTime createdAt,
        List<OrderItemResponse> items
) {
}
