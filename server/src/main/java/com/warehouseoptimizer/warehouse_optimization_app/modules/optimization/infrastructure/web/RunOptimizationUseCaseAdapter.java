package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.web;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos.OptimizationPlan;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.in.RunOptimizationUseCase;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/optimization")
public class RunOptimizationUseCaseAdapter {

    private final RunOptimizationUseCase runOptimizationUseCase;

    public RunOptimizationUseCaseAdapter(RunOptimizationUseCase runOptimizationUseCase) {
        this.runOptimizationUseCase = runOptimizationUseCase;
    }

    /** Calculates a plan for all orders that currently wait for a warehouse. */
    @PostMapping("/plan")
    public OptimizationPlan createPlan() {
        return runOptimizationUseCase.createPlan();
    }
}