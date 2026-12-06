package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.domain;

public class StoreNotFoundException extends RuntimeException {
    public StoreNotFoundException(Long id) {
        super("Store with id " + id + " not found");
    }
}
