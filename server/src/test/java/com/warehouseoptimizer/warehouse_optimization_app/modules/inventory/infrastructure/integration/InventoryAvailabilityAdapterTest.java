package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.infrastructure.integration;

import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.api.shared_dtos.StockAvailability;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.dtos.StockView;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.ports.in.FindInventoryStockUseCase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InventoryAvailabilityAdapterTest {

    private FindInventoryStockUseCase useCase;
    private InventoryAvailabilityAdapter adapter;

    @BeforeEach
    void setUp() {
        useCase = mock(FindInventoryStockUseCase.class);
        adapter = new InventoryAvailabilityAdapter(useCase);
    }

    @Test
    void shouldReturnStockAvailability() {
        StockView stock = new StockView(
                1L, 2L, 0F, 100, 25, 75);

        when(useCase.findStock(1L, 2L))
                .thenReturn(Optional.of(stock));

        StockAvailability result =
                adapter.findAvailability(1L, 2L).orElseThrow();

        assertEquals(1L, result.productId());
        assertEquals(2L, result.warehouseId());
        assertEquals(75, result.availableQuantity());
    }

    @Test
    void shouldReturnEmptyWhenStockDoesNotExist() {
        when(useCase.findStock(1L, 2L))
                .thenReturn(Optional.empty());

        assertTrue(adapter.findAvailability(1L, 2L).isEmpty());
    }
}