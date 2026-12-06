package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain;

import java.time.LocalDateTime;
import java.util.List;

public final class OptimizationWave {

    private final Long id;
    private final WaveStatus status;
    private final LocalDateTime createdAt;
    private final List<Long> orderIds;

    public OptimizationWave(
            Long id,
            WaveStatus status,
            LocalDateTime createdAt,
            List<Long> orderIds) {

        if (status == null) {
            throw new IllegalArgumentException("Wave status is required");
        }

        if (createdAt == null) {
            throw new IllegalArgumentException("Wave creation time is required");
        }

        if (orderIds == null || orderIds.isEmpty()) {
            throw new IllegalArgumentException("Wave must contain at least one order");
        }

        if (orderIds.stream().anyMatch(orderId -> orderId == null || orderId <= 0)) {
            throw new IllegalArgumentException("Wave order IDs must be valid");
        }

        if (orderIds.stream().distinct().count() != orderIds.size()) {
            throw new IllegalArgumentException("Wave cannot contain duplicate orders");
        }

        this.id = id;
        this.status = status;
        this.createdAt = createdAt;
        this.orderIds = List.copyOf(orderIds);
    }

    public Long id() {
        return id;
    }

    public WaveStatus status() {
        return status;
    }

    public LocalDateTime createdAt() {
        return createdAt;
    }

    public List<Long> orderIds() {
        return orderIds;
    }
}
