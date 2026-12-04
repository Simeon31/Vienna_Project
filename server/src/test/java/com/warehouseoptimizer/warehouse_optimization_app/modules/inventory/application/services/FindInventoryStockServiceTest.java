package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.services;

import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.dtos.StockView;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.ports.out.InventoryRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.domain.InventoryItem;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FindInventoryStockServiceTest {

    private InventoryRepository repository;
    private FindInventoryStockService service;

    @BeforeEach
    void setUp() {
        repository = mock(InventoryRepository.class);
        service = new FindInventoryStockService(repository);
    }

    @Test
    void shouldReturnAvailableStock() {
        InventoryItem item =
                new InventoryItem(1L, 2L, 0F, 100, 25);

        when(repository.findByProductIdAndWarehouseId(1L, 2L))
                .thenReturn(Optional.of(item));

        StockView result = service.findStock(1L, 2L)
                .orElseThrow();

        assertEquals(1L, result.productId());
        assertEquals(2L, result.warehouseId());
        assertEquals(100, result.onHand());
        assertEquals(25, result.reserved());
        assertEquals(75, result.availableQuantity());
    }

    @Test
    void shouldReturnZeroWhenAllStockIsReserved() {
        InventoryItem item =
                new InventoryItem(1L, 2L, 0F, 100, 100);

        when(repository.findByProductIdAndWarehouseId(1L, 2L))
                .thenReturn(Optional.of(item));

        StockView result = service.findStock(1L, 2L)
                .orElseThrow();

        assertEquals(0, result.availableQuantity());
    }

    @Test
    void shouldReturnEmptyWhenInventoryDoesNotExist() {
        when(repository.findByProductIdAndWarehouseId(1L, 2L))
                .thenReturn(Optional.empty());

        assertTrue(service.findStock(1L, 2L).isEmpty());
    }
}