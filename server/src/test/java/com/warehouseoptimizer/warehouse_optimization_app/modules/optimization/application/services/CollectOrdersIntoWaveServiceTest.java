package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.services;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out.OptimizationWaveRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.OptimizationWave;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain.Order;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain.OrderItem;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain.OrderStatus;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.exceptions.OrderAlreadyInWaveException;

import java.time.LocalDateTime;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.WaveStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CollectOrdersIntoWaveServiceTest {

    private final CollectOrdersIntoWaveService service =
            new CollectOrdersIntoWaveService(
                    () -> List.of(),
                    new InMemoryOptimizationWaveRepository()
            );

    @Test
    void rejectsEmptyOrderList() {
        assertThrows(IllegalArgumentException.class,
                () -> service.collectOrders(List.of()));
    }

    @Test
    void rejectsNullOrderList() {
        assertThrows(IllegalArgumentException.class,
                () -> service.collectOrders(null));
    }

    @Test
    void rejectsDuplicateOrderIds() {
        assertThrows(IllegalArgumentException.class,
                () -> service.collectOrders(List.of(1L, 1L)));
    }
    @Test
    void rejectsNegativeOrderId() {
        assertThrows(IllegalArgumentException.class,
                () -> service.collectOrders(List.of(-1L)));
    }

    @Test
    void rejectsZeroOrderId() {
        assertThrows(IllegalArgumentException.class,
                () -> service.collectOrders(List.of(0L)));
    }

    @Test
    void rejectsNullOrderId() {
        assertThrows(IllegalArgumentException.class,
                () -> service.collectOrders(
                        java.util.Arrays.asList(1L, null)));
    }

    @Test
    void rejectsIneligibleOrders() {
        assertThrows(IllegalArgumentException.class,
                () -> service.collectOrders(List.of(99L)));
    }
    @Test
    void rejectsOrderAlreadyInWave() {
        Order order = createPendingOrder(1L);

        OptimizationWaveRepository repository =
                new InMemoryOptimizationWaveRepository() {
                    @Override
                    public boolean existsByOrderId(Long orderId) {
                        return true;
                    }
                };

        CollectOrdersIntoWaveService service =
                new CollectOrdersIntoWaveService(
                        () -> List.of(order),
                        repository
                );

        assertThrows(OrderAlreadyInWaveException.class,
                () -> service.collectOrders(List.of(1L)));
    }
    private Order createPendingOrder(Long orderId) {
        return new Order(
                orderId,
                1L,
                OrderStatus.PENDING,
                LocalDateTime.now(),
                List.of(new OrderItem(1L, 10))
        );
    }
    @Test
    void successfullyCreatesWaveWithEligibleOrders() {
        Order firstOrder = createPendingOrder(1L);
        Order secondOrder = createPendingOrder(2L);

        OptimizationWaveRepository repository =
                new InMemoryOptimizationWaveRepository() {
                    @Override
                    public OptimizationWave save(OptimizationWave wave) {
                        assertEquals(WaveStatus.CREATED, wave.status());
                        assertEquals(List.of(1L, 2L), wave.orderIds());
                        assertNotNull(wave.createdAt());

                        return new OptimizationWave(
                                100L,
                                wave.status(),
                                wave.createdAt(),
                                wave.orderIds()
                        );
                    }
                };

        CollectOrdersIntoWaveService service =
                new CollectOrdersIntoWaveService(
                        () -> List.of(firstOrder, secondOrder),
                        repository
                );

        OptimizationWave result =
                service.collectOrders(List.of(1L, 2L));

        assertEquals(100L, result.id());
        assertEquals(WaveStatus.CREATED, result.status());
        assertEquals(List.of(1L, 2L), result.orderIds());
        assertNotNull(result.createdAt());
    }

    private static class InMemoryOptimizationWaveRepository
            implements OptimizationWaveRepository {

        @Override
        public OptimizationWave save(OptimizationWave wave) {
            throw new AssertionError("Invalid waves must not be saved");
        }
        @Override
        public List<OptimizationWave> findAll() {
            return List.of();
        }

        @Override
        public Optional<OptimizationWave> findById(Long id) {
            return Optional.empty();
        }

        @Override
        public boolean existsByOrderId(Long orderId) {
            return false;
        }
    }
}
