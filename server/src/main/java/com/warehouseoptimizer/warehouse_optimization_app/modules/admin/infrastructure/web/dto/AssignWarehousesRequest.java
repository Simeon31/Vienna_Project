package com.warehouseoptimizer.warehouse_optimization_app.modules.admin.infrastructure.web.dto;

import java.util.List;

public record AssignWarehousesRequest(List<Long> warehouseIds) {
}
