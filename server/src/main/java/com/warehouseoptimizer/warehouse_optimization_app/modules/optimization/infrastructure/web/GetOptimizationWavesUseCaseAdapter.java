package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.web;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.in.GetOptimizationWavesUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.OptimizationWave;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.web.dto.OptimizationWaveResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/optimization/waves")
public class GetOptimizationWavesUseCaseAdapter {

    private final GetOptimizationWavesUseCase getOptimizationWavesUseCase;

    public GetOptimizationWavesUseCaseAdapter(
            GetOptimizationWavesUseCase getOptimizationWavesUseCase) {

        this.getOptimizationWavesUseCase = getOptimizationWavesUseCase;
    }

    @GetMapping
    public ResponseEntity<List<OptimizationWaveResponse>> getAllWaves() {

        List<OptimizationWaveResponse> response =
                getOptimizationWavesUseCase.getAllWaves()
                        .stream()
                        .map(this::toResponse)
                        .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OptimizationWaveResponse> getWaveById(
            @PathVariable("id") Long id) {

        return getOptimizationWavesUseCase.getWaveById(id)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private OptimizationWaveResponse toResponse(OptimizationWave wave) {

        return new OptimizationWaveResponse(
                wave.id(),
                wave.status(),
                wave.createdAt(),
                wave.orderIds()
        );
    }
}