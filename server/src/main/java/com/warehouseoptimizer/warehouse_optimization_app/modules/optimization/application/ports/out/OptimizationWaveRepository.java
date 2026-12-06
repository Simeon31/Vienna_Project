package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.OptimizationWave;

import java.util.List;
import java.util.Optional;

public interface OptimizationWaveRepository {

    OptimizationWave save(OptimizationWave wave);

    Optional<OptimizationWave> findById(Long id);

    List<OptimizationWave> findAll();

    boolean existsByOrderId(Long orderId);
}