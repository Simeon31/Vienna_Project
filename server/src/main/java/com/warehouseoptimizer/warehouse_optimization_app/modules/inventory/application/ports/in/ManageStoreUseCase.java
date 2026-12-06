package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.ports.in;

import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.domain.Store;

import java.util.List;
import java.util.Optional;

public interface ManageStoreUseCase {

    Store createStore(String name, String address, String city, String warehouseId,
                      double capacityM3, double latitude, double longitude);

    default Store createStore(String name, String address, String city, String warehouseId, double capacityM3) {
        return createStore(name, address, city, warehouseId, capacityM3, 0, 0);
    }

    List<Store> getAllStores();

    Optional<Store> getStoreById(Long id);

    /** Replaces every field of the store. Throws StoreNotFoundException if it does not exist. */
    Store updateStore(Long id, String name, String address, String city, String warehouseId,
                      double capacityM3, double latitude, double longitude);

    /**
     * Deletes the store for good. Throws StoreNotFoundException if it does not exist,
     * and StoreInUseException if orders still refer to it.
     */
    void deleteStore(Long id);
}
