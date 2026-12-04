package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.OrderDemand;

/** An order of the wave together with the name of its store, so the plan can show it. */
public record WaveOrder(OrderDemand demand, String storeName) {
}