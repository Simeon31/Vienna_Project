package com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.in;

import java.util.List;

public interface AssignWarehousesUseCase {

    void assignWarehouses(Integer accountId, List<Long> warehouseIds);

    List<Long> getAssignedWarehouses(Integer accountId);
}
