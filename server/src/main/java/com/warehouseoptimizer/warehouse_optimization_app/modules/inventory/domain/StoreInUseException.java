package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.domain;

/** Thrown when a store cannot be deleted because other records, such as orders, still refer to it. */
public class StoreInUseException extends RuntimeException {
    public StoreInUseException(Long id) {
        super("Store " + id + " cannot be deleted because it still has orders.");
    }
}
