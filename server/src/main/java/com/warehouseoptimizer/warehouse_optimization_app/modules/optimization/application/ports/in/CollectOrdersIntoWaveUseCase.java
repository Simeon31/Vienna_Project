package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.in;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.OptimizationWave;
import java.util.List;

public interface CollectOrdersIntoWaveUseCase {

    OptimizationWave collectOrders(List<Long> orderIds);
}
