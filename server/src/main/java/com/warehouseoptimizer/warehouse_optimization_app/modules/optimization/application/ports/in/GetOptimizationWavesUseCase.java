package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.in;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.OptimizationWave;

import java.util.List;
import java.util.Optional;

public interface GetOptimizationWavesUseCase {

    List<OptimizationWave> getAllWaves();

    Optional<OptimizationWave> getWaveById(Long id);
}
