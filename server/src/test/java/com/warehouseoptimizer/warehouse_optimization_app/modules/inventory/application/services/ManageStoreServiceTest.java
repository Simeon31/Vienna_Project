package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.services;

import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.ports.out.StoreRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.domain.Store;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.domain.StoreNotFoundException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ManageStoreServiceTest {

    private final InMemoryStoreRepository repository = new InMemoryStoreRepository();
    private final ManageStoreService service = new ManageStoreService(repository);

    @Test
    void updatesEveryFieldOfAnExistingStore() {
        Store created = service.createStore("Central Market", "12 Ringstrasse", "Vienna", "1", 850, 48.2, 16.37);

        Store updated = service.updateStore(created.id(), "Central", "1 Graben", "Wien", "2", 900, 48.21, 16.36);

        assertThat(updated.id()).isEqualTo(created.id());
        assertThat(updated.name()).isEqualTo("Central");
        assertThat(updated.warehouseId()).isEqualTo("2");
        assertThat(updated.capacityM3()).isEqualTo(900);
        assertThat(repository.findAll()).hasSize(1);
    }

    @Test
    void updatingAMissingStoreFails() {
        assertThatThrownBy(() -> service.updateStore(99L, "Name", "Address", "City", "1", 10, 0, 0))
                .isInstanceOf(StoreNotFoundException.class);
    }

    @Test
    void updateKeepsTheDomainValidation() {
        Store created = service.createStore("Central Market", "12 Ringstrasse", "Vienna", "1", 850, 0, 0);

        assertThatThrownBy(() -> service.updateStore(created.id(), " ", "Address", "City", "1", 10, 0, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Store name is required");
    }

    @Test
    void deletesAnExistingStore() {
        Store created = service.createStore("Central Market", "12 Ringstrasse", "Vienna", "1", 850, 0, 0);

        service.deleteStore(created.id());

        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void deletingAMissingStoreFails() {
        assertThatThrownBy(() -> service.deleteStore(99L)).isInstanceOf(StoreNotFoundException.class);
    }

    private static final class InMemoryStoreRepository implements StoreRepository {
        private final Map<Long, Store> stores = new HashMap<>();
        private long nextId = 1;

        @Override
        public Store save(Store store) {
            Long id = store.id() != null ? store.id() : nextId++;
            Store saved = new Store(id, store.name(), store.address(), store.city(), store.warehouseId(),
                    store.capacityM3(), store.latitude(), store.longitude());
            stores.put(id, saved);
            return saved;
        }

        @Override
        public List<Store> findAll() {
            return new ArrayList<>(stores.values());
        }

        @Override
        public Optional<Store> findById(Long id) {
            return Optional.ofNullable(stores.get(id));
        }

        @Override
        public void deleteById(Long id) {
            stores.remove(id);
        }
    }
}
