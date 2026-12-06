package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.services;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.in.GetOptimizationWavesUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out.OptimizationWaveRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.OptimizationWave;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class GetOptimizationWavesService
        implements GetOptimizationWavesUseCase {

    private final OptimizationWaveRepository optimizationWaveRepository;

    public GetOptimizationWavesService(
            OptimizationWaveRepository optimizationWaveRepository) {

        this.optimizationWaveRepository = optimizationWaveRepository;
    }

    @Override
    public List<OptimizationWave> getAllWaves() {
        return optimizationWaveRepository.findAll();
    }

    @Override
    public Optional<OptimizationWave> getWaveById(Long id) {
        return optimizationWaveRepository.findById(id);
    }
}
