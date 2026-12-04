package com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    private final LocalDateTime createdAt = LocalDateTime.now();
    private final List<OrderItem> items =
            List.of(new OrderItem(10L, 5));

    @Test
    void shouldCreateValidOrder() {
        Order order = new Order(
                1L, 2L, OrderStatus.PENDING, createdAt, items
        );

        assertEquals(1L, order.getId());
        assertEquals(2L, order.getStoreId());
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(createdAt, order.getCreatedAt());
        assertEquals(1, order.getItems().size());
        assertEquals(10L, order.getItems().get(0).getProductId());
        assertEquals(5, order.getItems().get(0).getQuantity());
    }

    @Test
    void shouldRejectNullStatus() {
        assertThrows(IllegalArgumentException.class, () ->
                new Order(1L, 2L, null, createdAt, items)
        );
    }

    @Test
    void shouldRejectNullStoreId() {
        assertThrows(IllegalArgumentException.class, () ->
                new Order(1L, null, OrderStatus.PENDING,
                        createdAt, items)
        );
    }

    @Test
    void shouldRejectEmptyItems() {
        assertThrows(IllegalArgumentException.class, () ->
                new Order(1L, 2L, OrderStatus.PENDING,
                        createdAt, List.of())
        );
    }

    @Test
    void shouldRejectNullItems() {
        assertThrows(IllegalArgumentException.class, () ->
                new Order(1L, 2L, OrderStatus.PENDING,
                        createdAt, null)
        );
    }

    @Test
    void shouldReturnTrueWhenOrderIsPending() {
        Order order = new Order(
                1L, 2L, OrderStatus.PENDING, createdAt, items
        );

        assertTrue(order.isPending());
    }

    @Test
    void shouldProtectOrderItemsFromModification() {
        Order order = new Order(
                1L, 2L, OrderStatus.PENDING, createdAt, items
        );

        assertThrows(UnsupportedOperationException.class, () ->
                order.getItems().add(new OrderItem(20L, 3))
        );
    }
}