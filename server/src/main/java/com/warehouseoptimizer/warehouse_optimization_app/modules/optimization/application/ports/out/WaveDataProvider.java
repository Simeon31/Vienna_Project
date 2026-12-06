package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.StockEntry;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.WarehouseSite;

import java.util.Collection;
import java.util.List;

/** Output port: everything the optimizer needs from the other modules for one wave. */
public interface WaveDataProvider {

    /** Orders that still wait for a warehouse, with their store's location and the weight of each line. */
    List<WaveOrder> pendingOrders();

    /** Warehouses that can currently supply orders. */
    List<WarehouseSite> activeWarehouses();

    /** Available quantity (on hand minus reserved) of the given products in the given warehouses. */
    List<StockEntry> availableStock(Collection<Long> productIds, Collection<Long> warehouseIds);
}