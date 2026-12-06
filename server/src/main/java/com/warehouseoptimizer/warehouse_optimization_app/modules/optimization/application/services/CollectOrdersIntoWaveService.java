package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.services;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.in.CollectOrdersIntoWaveUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out.OptimizationWaveRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.OptimizationWave;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.application.ports.in.GetEligibleOrdersUseCase;
import org.springframework.stereotype.Service;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain.Order;
import java.util.Set;
import java.util.stream.Collectors;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.WaveStatus;
import java.time.LocalDateTime;
import org.springframework.transaction.annotation.Transactional;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.exceptions.OrderAlreadyInWaveException;

import java.util.List;

@Service
public class CollectOrdersIntoWaveService implements CollectOrdersIntoWaveUseCase {

    private final GetEligibleOrdersUseCase getEligibleOrdersUseCase;
    private final OptimizationWaveRepository optimizationWaveRepository;

    public CollectOrdersIntoWaveService(
            GetEligibleOrdersUseCase getEligibleOrdersUseCase,
            OptimizationWaveRepository optimizationWaveRepository) {

        this.getEligibleOrdersUseCase = getEligibleOrdersUseCase;
        this.optimizationWaveRepository = optimizationWaveRepository;
    }

    @Override
    @Transactional
    public OptimizationWave collectOrders(List<Long> orderIds) {

        if (orderIds == null || orderIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one order must be selected");
        }

        if (orderIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new IllegalArgumentException(
                    "Order IDs must be valid");
        }

        if (orderIds.stream().distinct().count() != orderIds.size()) {
            throw new IllegalArgumentException(
                    "Duplicate order IDs are not allowed");
        }

        List<Order> eligibleOrders =
                getEligibleOrdersUseCase.getEligibleOrders();

        Set<Long> eligibleOrderIds = eligibleOrders.stream()
                .map(Order::getId)
                .collect(Collectors.toSet());

        if (!eligibleOrderIds.containsAll(orderIds)) {
            throw new IllegalArgumentException(
                    "One or more selected orders are not eligible");
        }

        for (Long orderId : orderIds) {
            if (optimizationWaveRepository.existsByOrderId(orderId)) {
                throw new OrderAlreadyInWaveException(orderId);
            }
        }

        OptimizationWave wave = new OptimizationWave(
                null,
                WaveStatus.CREATED,
                LocalDateTime.now(),
                orderIds
        );

        return optimizationWaveRepository.save(wave);
    }
}
