
package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain;

import java.time.LocalDateTime;

public final class OptimizationWave {

    private final Long id;
    private final Long warehouseId;
    private final WaveStatus status;
    private final LocalDateTime createdAt;

    public OptimizationWave(
            Long id,
            Long warehouseId,
            WaveStatus status,
            LocalDateTime createdAt) {

        if (warehouseId == null) {
            throw new IllegalArgumentException("Wave warehouse is required");
        }

        if (status == null) {
            throw new IllegalArgumentException("Wave status is required");
        }

        if (createdAt == null) {
            throw new IllegalArgumentException("Wave creation time is required");
        }

        this.id = id;
        this.warehouseId = warehouseId;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long id() {
        return id;
    }

    public Long warehouseId() {
        return warehouseId;
    }

    public WaveStatus status() {
        return status;
    }

    public LocalDateTime createdAt() {
        return createdAt;
    }
}
