package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.services;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos.OptimizationPlan;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out.WaveDataProvider;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out.WaveOrder;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.OrderDemand;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.OrderLine;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.StockEntry;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.WarehouseSite;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RunOptimizationServiceTest {

    private static final long MILK = 1L;
    private static final WarehouseSite VIENNA = new WarehouseSite(1L, "Vienna Central", 48.2100, 16.3700);

    @Test
    void plansOrdersWithStoreAndWarehouseNames() {
        FakeWaveData data = new FakeWaveData(
                List.of(new WaveOrder(order(10L, 5), "Store Favoriten")),
                List.of(VIENNA),
                List.of(new StockEntry(VIENNA.warehouseId(), MILK, 10)));

        OptimizationPlan plan = new RunOptimizationService(data, 0.20, 0.10).createPlan();

        assertEquals(1, plan.assignments().size());
        assertEquals("Store Favoriten", plan.assignments().get(0).storeName());
        assertEquals("Vienna Central", plan.assignments().get(0).warehouseName());
        assertEquals("BASELINE", plan.strategy());
        assertTrue(plan.runId().startsWith("RUN-"));
    }

    @Test
    void ordersWithoutStockAreUnmetWithTheirStoreName() {
        FakeWaveData data = new FakeWaveData(
                List.of(new WaveOrder(order(10L, 50), "Store Favoriten")),
                List.of(VIENNA),
                List.of(new StockEntry(VIENNA.warehouseId(), MILK, 10)));

        OptimizationPlan plan = new RunOptimizationService(data, 0.20, 0.10).createPlan();

        assertTrue(plan.assignments().isEmpty());
        assertEquals("Store Favoriten", plan.unmetOrders().get(0).storeName());
    }

    @Test
    void anEmptyWaveDoesNotAskTheInventory() {
        FakeWaveData data = new FakeWaveData(List.of(), List.of(VIENNA), List.of());

        OptimizationPlan plan = new RunOptimizationService(data, 0.20, 0.10).createPlan();

        assertTrue(plan.assignments().isEmpty());
        assertEquals(0, data.stockRequests);
    }

    private static OrderDemand order(long orderId, int quantity) {
        return new OrderDemand(orderId, 100L, 48.2082, 16.3738, List.of(new OrderLine(MILK, quantity, 1.0)));
    }

    /** Stands in for the other modules, so the service can be tested without a database. */
    private static final class FakeWaveData implements WaveDataProvider {
        private final List<WaveOrder> orders;
        private final List<WarehouseSite> warehouses;
        private final List<StockEntry> stock;
        int stockRequests;

        FakeWaveData(List<WaveOrder> orders, List<WarehouseSite> warehouses, List<StockEntry> stock) {
            this.orders = orders;
            this.warehouses = warehouses;
            this.stock = stock;
        }

        @Override
        public List<WaveOrder> pendingOrders() {
            return orders;
        }

        @Override
        public List<WarehouseSite> activeWarehouses() {
            return warehouses;
        }

        @Override
        public List<StockEntry> availableStock(Collection<Long> productIds, Collection<Long> warehouseIds) {
            stockRequests++;
            return stock;
        }
    }
}