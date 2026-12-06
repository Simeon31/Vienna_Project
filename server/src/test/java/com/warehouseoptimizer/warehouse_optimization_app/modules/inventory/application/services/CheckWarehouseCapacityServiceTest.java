package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.services;

import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.ports.out.InventoryRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.domain.InventoryItem;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.domain.WarehouseCapacity;
import com.warehouseoptimizer.warehouse_optimization_app.modules.product.application.ports.out.ProductRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.product.domain.Product;
import com.warehouseoptimizer.warehouse_optimization_app.modules.warehouse.application.ports.out.WarehouseRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.warehouse.domain.Warehouse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CheckWarehouseCapacityServiceTest {

    private WarehouseRepository warehouseRepository;
    private InventoryRepository inventoryRepository;
    private ProductRepository productRepository;
    private CheckWarehouseCapacityService service;

    @BeforeEach
    void setUp() {
        warehouseRepository = mock(WarehouseRepository.class);
        inventoryRepository = mock(InventoryRepository.class);
        productRepository = mock(ProductRepository.class);

        service = new CheckWarehouseCapacityService(
                warehouseRepository,
                inventoryRepository,
                productRepository
        );
    }

    @Test
    void shouldCalculateWarehouseCapacity() {
        Warehouse warehouse = mock(Warehouse.class);
        Product product = mock(Product.class);

        InventoryItem item =
                new InventoryItem(1L, 1L, 0F, 100, 25);

        when(warehouseRepository.findById(1L))
                .thenReturn(Optional.of(warehouse));

        when(warehouse.capacity()).thenReturn(100.0);

        when(inventoryRepository.findByWarehouseId(1L))
                .thenReturn(List.of(item));

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(product.volumeM3()).thenReturn(0.5);

        WarehouseCapacity result =
                service.checkCapacity(1L).orElseThrow();

        assertEquals(100.0, result.totalCapacity());
        assertEquals(50.0, result.occupiedCapacity());
        assertEquals(50.0, result.availableCapacity());
    }

    @Test
    void shouldReturnEmptyWhenWarehouseDoesNotExist() {
        when(warehouseRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertTrue(service.checkCapacity(1L).isEmpty());

        verifyNoInteractions(
                inventoryRepository, productRepository);
    }

    @Test
    void shouldReturnFullCapacityWhenWarehouseIsEmpty() {
        Warehouse warehouse = mock(Warehouse.class);

        when(warehouseRepository.findById(1L))
                .thenReturn(Optional.of(warehouse));

        when(warehouse.capacity()).thenReturn(100.0);

        when(inventoryRepository.findByWarehouseId(1L))
                .thenReturn(List.of());

        WarehouseCapacity result =
                service.checkCapacity(1L).orElseThrow();

        assertEquals(0.0, result.occupiedCapacity());
        assertEquals(100.0, result.availableCapacity());
    }
}