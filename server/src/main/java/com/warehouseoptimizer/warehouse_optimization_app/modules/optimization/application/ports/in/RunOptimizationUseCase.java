package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.in;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos.OptimizationPlan;

/** Input port: calculate a plan for all orders that currently wait for a warehouse. */
public interface RunOptimizationUseCase {

    OptimizationPlan createPlan();
}