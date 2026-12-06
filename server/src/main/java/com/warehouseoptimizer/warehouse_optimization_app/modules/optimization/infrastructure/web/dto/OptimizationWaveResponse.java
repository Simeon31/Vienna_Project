package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.web.dto;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.WaveStatus;

import java.time.LocalDateTime;
import java.util.List;

public record OptimizationWaveResponse(
        Long id,
        WaveStatus status,
        LocalDateTime createdAt,
        List<Long> orderIds
) {
}
