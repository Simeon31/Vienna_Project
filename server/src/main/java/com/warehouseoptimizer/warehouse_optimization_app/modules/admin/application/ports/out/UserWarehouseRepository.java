package com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out;

import java.util.List;

public interface UserWarehouseRepository {

    void replaceWarehouses(Integer userId, List<Long> warehouseIds);

    List<Long> findWarehouseIds(Integer userId);

    boolean warehouseExists(Long warehouseId);

    boolean isWarehouseActive(Long warehouseId);
}