package com.warehouseoptimizer.warehouse_optimization_app.modules.order.infrastructure.web;

import com.warehouseoptimizer.warehouse_optimization_app.modules.order.application.ports.in.GetEligibleOrdersUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain.Order;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain.OrderItem;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GetEligibleOrdersUseCaseAdapterTest {

    private GetEligibleOrdersUseCase useCase;
    private GetEligibleOrdersUseCaseAdapter controller;

    @BeforeEach
    void setUp() {
        useCase = mock(GetEligibleOrdersUseCase.class);
        controller = new GetEligibleOrdersUseCaseAdapter(useCase);
    }

    @Test
    void returnsPendingOrders() {
        Order order = new Order(
                101L,
                2L,
                OrderStatus.PENDING,
                LocalDateTime.now(),
                List.of(new OrderItem(5L, 20))
        );

        when(useCase.getEligibleOrders())
                .thenReturn(List.of(order));

        var response = controller.getOrders(OrderStatus.PENDING);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());

        var result = response.getBody().get(0);

        assertEquals(101L, result.id());
        assertEquals(2L, result.storeId());
        assertEquals(OrderStatus.PENDING, result.status());
        assertEquals(5L, result.items().get(0).productId());
        assertEquals(20, result.items().get(0).quantity());
    }

    @Test
    void returnsEmptyListWhenNoPendingOrdersExist() {
        when(useCase.getEligibleOrders()).thenReturn(List.of());

        var response = controller.getOrders(OrderStatus.PENDING);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
    }
}
