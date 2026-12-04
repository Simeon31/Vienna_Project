package com.warehouseoptimizer.warehouse_optimization_app.modules.order.infrastructure.persistence;

import com.warehouseoptimizer.warehouse_optimization_app.modules.order.application.ports.out.OrderRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain.Order;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain.OrderItem;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain.OrderStatus;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public class OrderRepositoryAdapter implements OrderRepository {

    private final OrderJpaRepository orderJpaRepository;

    public OrderRepositoryAdapter(OrderJpaRepository orderJpaRepository) {
        this.orderJpaRepository = orderJpaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findByStatus(OrderStatus status) {
        return orderJpaRepository.findByStatus(status)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    private Order toDomain(OrderEntity entity) {

        List<OrderItem> items = entity.getItems()
                .stream()
                .map(item -> new OrderItem(
                        item.getProductId(),
                        item.getQuantity()
                ))
                .toList();

        return new Order(
                entity.getId(),
                entity.getStoreId(),
                entity.getStatus(),
                entity.getCreatedAt(),
                items
        );
    }
}