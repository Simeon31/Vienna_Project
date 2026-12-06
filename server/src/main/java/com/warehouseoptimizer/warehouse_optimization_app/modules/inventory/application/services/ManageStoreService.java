package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.services;

import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.ports.in.ManageStoreUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.ports.out.StoreRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.domain.Store;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.domain.StoreNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ManageStoreService implements ManageStoreUseCase {

    private final StoreRepository repository;

    public ManageStoreService(StoreRepository repository) {
        this.repository = repository;
    }

    @Override
    public Store createStore(String name, String address, String city, String warehouseId,
                             double capacityM3, double latitude, double longitude) {
        return repository.save(new Store(null, name, address, city, warehouseId, capacityM3, latitude, longitude));
    }

    @Override
    public List<Store> getAllStores() {
        return repository.findAll();
    }

    @Override
    public Optional<Store> getStoreById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Store updateStore(Long id, String name, String address, String city, String warehouseId,
                             double capacityM3, double latitude, double longitude) {
        if (repository.findById(id).isEmpty()) {
            throw new StoreNotFoundException(id);
        }

        return repository.save(new Store(id, name, address, city, warehouseId, capacityM3, latitude, longitude));
    }

    @Override
    public void deleteStore(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new StoreNotFoundException(id);
        }

        repository.deleteById(id);
    }
}
