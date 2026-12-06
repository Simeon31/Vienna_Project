package com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain;

import java.time.LocalDateTime;
import java.util.List;

public class Order {

    private final Long id;
    private final Long storeId;
    private OrderStatus status;
    private final LocalDateTime createdAt;
    private final List<OrderItem> items;

    public Order(Long id, Long storeId, OrderStatus status,
                 LocalDateTime createdAt, List<OrderItem> items) {

        if (status == null) {
            throw new IllegalArgumentException("Order status cannot be null");
        }

        if (storeId == null) {
            throw new IllegalArgumentException("Store ID cannot be null");
        }

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order must contain items");
        }

        this.id = id;
        this.storeId = storeId;
        this.status = status;
        this.createdAt = createdAt;
        this.items = List.copyOf(items);
    }

    public Long getId() {
        return id;
    }

    public Long getStoreId() {
        return storeId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public boolean isPending() {
        return status == OrderStatus.PENDING;
    }
}