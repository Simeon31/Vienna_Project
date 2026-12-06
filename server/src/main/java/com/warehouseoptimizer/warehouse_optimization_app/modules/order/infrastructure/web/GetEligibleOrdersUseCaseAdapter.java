package com.warehouseoptimizer.warehouse_optimization_app.modules.order.infrastructure.web;

import com.warehouseoptimizer.warehouse_optimization_app.modules.order.application.ports.in.GetEligibleOrdersUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain.Order;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain.OrderStatus;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.infrastructure.web.dto.OrderResponse;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.infrastructure.web.dto.OrderItemResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class GetEligibleOrdersUseCaseAdapter {

    private final GetEligibleOrdersUseCase getEligibleOrdersUseCase;

    public GetEligibleOrdersUseCaseAdapter(
            GetEligibleOrdersUseCase getEligibleOrdersUseCase) {

        this.getEligibleOrdersUseCase = getEligibleOrdersUseCase;
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getOrders(
            @RequestParam("status") OrderStatus status) {

        if (status != OrderStatus.PENDING) {
            return ResponseEntity.badRequest().build();
        }

        List<OrderResponse> response =
                getEligibleOrdersUseCase.getEligibleOrders()
                        .stream()
                        .map(this::toResponse)
                        .toList();

        return ResponseEntity.ok(response);
    }

    private OrderResponse toResponse(Order order) {

        return new OrderResponse(
                order.getId(),
                order.getStoreId(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getItems()
                        .stream()
                        .map(item -> new OrderItemResponse(
                                item.getProductId(),
                                item.getQuantity()
                        ))
                        .toList()
        );
    }
}
