package com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderItemTest {

    @Test
    void shouldCreateValidOrderItem() {
        OrderItem item = new OrderItem(10L, 5);

        assertEquals(10L, item.getProductId());
        assertEquals(5, item.getQuantity());
    }

    @Test
    void shouldRejectNullProductId() {
        assertThrows(IllegalArgumentException.class, () ->
                new OrderItem(null, 5)
        );
    }

    @Test
    void shouldRejectZeroQuantity() {
        assertThrows(IllegalArgumentException.class, () ->
                new OrderItem(10L, 0)
        );
    }

    @Test
    void shouldRejectNegativeQuantity() {
        assertThrows(IllegalArgumentException.class, () ->
                new OrderItem(10L, -5)
        );
    }
}