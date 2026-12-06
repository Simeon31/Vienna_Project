package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WarehouseCapacityTest {

    @Test
    void shouldCalculateAvailableCapacity() {
        WarehouseCapacity capacity = new WarehouseCapacity(100, 60);

        assertEquals(40.0, capacity.availableCapacity());
    }

    @Test
    void shouldReturnZeroWhenWarehouseIsFull() {
        WarehouseCapacity capacity = new WarehouseCapacity(100, 100);

        assertEquals(0.0, capacity.availableCapacity());
    }

    @Test
    void shouldReturnZeroWhenWarehouseIsOverCapacity() {
        WarehouseCapacity capacity = new WarehouseCapacity(100, 120);

        assertEquals(0.0, capacity.availableCapacity());
    }

    @Test
    void shouldAcceptVolumeThatFits() {
        WarehouseCapacity capacity = new WarehouseCapacity(100, 60);

        assertTrue(capacity.fits(30));
    }

    @Test
    void shouldRejectVolumeThatDoesNotFit() {
        WarehouseCapacity capacity = new WarehouseCapacity(100, 60);

        assertFalse(capacity.fits(50));
    }

    @Test
    void shouldRejectInvalidTotalCapacity() {
        assertThrows(IllegalArgumentException.class,
                () -> new WarehouseCapacity(0, 0));
    }

    @Test
    void shouldRejectNegativeOccupiedCapacity() {
        assertThrows(IllegalArgumentException.class,
                () -> new WarehouseCapacity(100, -10));
    }
}