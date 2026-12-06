package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.OrderDemand;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.OrderLine;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.StockEntry;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.WarehouseSite;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationResult.Allocation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BaselineStrategyTest {

    private static final TransportRates RATES = new TransportRates(0.20, 0.10);
    private static final long MILK = 1L;
    private static final long WATER = 2L;

    // Store in Vienna; one warehouse in Vienna (near), one in Linz (far)
    private static final double STORE_LAT = 48.2082;
    private static final double STORE_LON = 16.3738;
    private static final WarehouseSite VIENNA = new WarehouseSite(1L, "Vienna", 48.2100, 16.3700);
    private static final WarehouseSite LINZ = new WarehouseSite(2L, "Linz", 48.3069, 14.2858);

    private final BaselineStrategy baseline = new BaselineStrategy();

    @Test
    void choosesTheNearestWarehouseWithEnoughStock() {
        AllocationResult result = baseline.allocate(input(
                List.of(order(10L, line(MILK, 5))),
                List.of(stock(VIENNA, MILK, 10), stock(LINZ, MILK, 10))));

        assertEquals(1, result.allocations().size());
        assertEquals(VIENNA.warehouseId(), result.allocations().get(0).warehouseId());
        assertTrue(result.unmet().isEmpty());
    }

    @Test
    void skipsTheNearestWarehouseIfItHasTooLittleStock() {
        AllocationResult result = baseline.allocate(input(
                List.of(order(10L, line(MILK, 5))),
                List.of(stock(VIENNA, MILK, 3), stock(LINZ, MILK, 10))));

        assertEquals(LINZ.warehouseId(), result.allocations().get(0).warehouseId());
    }

    @Test
    void anEarlierOrderUsesUpTheStockOfTheNearestWarehouse() {
        // Short-sighted on purpose: the first order takes Vienna's stock, the second has to go to Linz
        AllocationResult result = baseline.allocate(input(
                List.of(order(10L, line(MILK, 8)), order(11L, line(MILK, 8))),
                List.of(stock(VIENNA, MILK, 10), stock(LINZ, MILK, 10))));

        assertEquals(VIENNA.warehouseId(), result.allocations().get(0).warehouseId());
        assertEquals(LINZ.warehouseId(), result.allocations().get(1).warehouseId());
    }

    @Test
    void aWholeOrderComesFromOneWarehouse() {
        // Vienna only has milk, Linz has both: the order goes to Linz although Vienna is nearer
        AllocationResult result = baseline.allocate(input(
                List.of(order(10L, line(MILK, 2), line(WATER, 2))),
                List.of(stock(VIENNA, MILK, 10), stock(LINZ, MILK, 10), stock(LINZ, WATER, 10))));

        assertEquals(LINZ.warehouseId(), result.allocations().get(0).warehouseId());
    }

    @Test
    void linesWithTheSameProductAreAddedUp() {
        // 6 + 6 = 12 milk is more than Vienna's 10
        AllocationResult result = baseline.allocate(input(
                List.of(order(10L, line(MILK, 6), line(MILK, 6))),
                List.of(stock(VIENNA, MILK, 10), stock(LINZ, MILK, 20))));

        assertEquals(LINZ.warehouseId(), result.allocations().get(0).warehouseId());
    }

    @Test
    void anOrderNoWarehouseCanSupplyIsUnmet() {
        AllocationResult result = baseline.allocate(input(
                List.of(order(10L, line(MILK, 50))),
                List.of(stock(VIENNA, MILK, 10), stock(LINZ, MILK, 10))));

        assertTrue(result.allocations().isEmpty());
        assertEquals(1, result.unmet().size());
        assertEquals(10L, result.unmet().get(0).orderId());
        assertEquals(BaselineStrategy.NO_STOCK_REASON, result.unmet().get(0).reason());
    }

    @Test
    void costIsSplitIntoDistanceCostAndWeightCost() {
        OrderDemand order = order(10L, line(MILK, 5));
        AllocationResult result = baseline.allocate(input(List.of(order), List.of(stock(LINZ, MILK, 10))));

        Allocation allocation = result.allocations().get(0);
        double distance = allocation.distanceKm();
        assertEquals(order.totalWeightKg(), allocation.weightKg(), 1e-9);
        assertEquals(TransportCost.distanceCost(distance, RATES), allocation.distanceCost(), 1e-9);
        assertEquals(TransportCost.weightCost(distance, order.totalWeightKg(), RATES), allocation.weightCost(), 1e-9);
        assertEquals(allocation.distanceCost() + allocation.weightCost(), allocation.transportCost(), 1e-9);
        assertEquals(allocation.transportCost(), result.totalCost(), 1e-9);
    }

    @Test
    void anEmptyWaveGivesAnEmptyPlan() {
        AllocationResult result = baseline.allocate(input(List.of(), List.of(stock(VIENNA, MILK, 10))));

        assertTrue(result.allocations().isEmpty());
        assertTrue(result.unmet().isEmpty());
        assertEquals("BASELINE", result.strategy());
    }

    // --- Small helpers, so the tests read like the scenario they describe ---

    private static AllocationInput input(List<OrderDemand> orders, List<StockEntry> stock) {
        return new AllocationInput(orders, List.of(VIENNA, LINZ), stock, RATES);
    }

    private static OrderDemand order(long orderId, OrderLine... lines) {
        return new OrderDemand(orderId, 100L, STORE_LAT, STORE_LON, List.of(lines));
    }

    private static OrderLine line(long productId, int quantity) {
        return new OrderLine(productId, quantity, 1.0);
    }

    private static StockEntry stock(WarehouseSite warehouse, long productId, int available) {
        return new StockEntry(warehouse.warehouseId(), productId, available);
    }
}