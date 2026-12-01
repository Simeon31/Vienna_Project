package com.warehouseoptimizer.warehouse_optimization_app.modules.warehouse.application.ports.out;

import com.warehouseoptimizer.warehouse_optimization_app.modules.warehouse.domain.Warehouse;
import com.warehouseoptimizer.warehouse_optimization_app.shared.PageResult;

import java.util.List;
import java.util.Optional;

/** Output port: the storage capability the warehouse use cases need. */
public interface WarehouseRepository {

    Warehouse save(Warehouse warehouse);

    List<Warehouse> findAll();

    Optional<Warehouse> findById(Long id);

    Optional<Warehouse> findByIdForUpdate(Long id);

    PageResult<Warehouse> search(String search, Boolean active, int page, int size);

    long count();

    long countActive();
}