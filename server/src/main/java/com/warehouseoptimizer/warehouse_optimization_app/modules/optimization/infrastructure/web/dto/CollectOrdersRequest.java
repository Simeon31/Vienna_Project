package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.web.dto;

import java.util.List;

public record CollectOrdersRequest(
        List<Long> orderIds
) {
}
