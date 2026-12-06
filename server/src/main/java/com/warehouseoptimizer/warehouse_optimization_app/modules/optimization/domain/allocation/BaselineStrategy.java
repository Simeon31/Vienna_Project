package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.OrderDemand;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.OrderLine;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.StockEntry;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.WarehouseSite;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationResult.Allocation;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationResult.UnmetDemand;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Greedy baseline: handles the orders one by one and gives each the nearest warehouse that can still
 * supply all of its products. Simple and fast, but short-sighted: an early order may use up stock that
 * a later order needed more. Serves as the reference the MILP has to beat.
 */
public final class BaselineStrategy implements AllocationStrategy {

    static final String NO_STOCK_REASON = "Not enough stock in any active warehouse";

    @Override
    public String name() {
        return "BASELINE";
    }

    @Override
    public AllocationResult allocate(AllocationInput input) {
        // Working copy of the stock; every allocation takes its quantities out of it
        Map<StockKey, Integer> remaining = new HashMap<>();
        for (StockEntry entry : input.stock()) {
            remaining.merge(new StockKey(entry.warehouseId(), entry.productId()), entry.available(), Integer::sum);
        }

        List<Allocation> allocations = new ArrayList<>();
        List<UnmetDemand> unmet = new ArrayList<>();

        for (OrderDemand order : input.orders()) {
            Map<Long, Integer> needed = quantitiesPerProduct(order);

            Optional<WarehouseSite> nearest = input.warehouses().stream()
                    .filter(warehouse -> canSupply(warehouse, needed, remaining))
                    .min(Comparator.comparingDouble((WarehouseSite warehouse) -> TransportCost.distanceKm(warehouse, order))
                            .thenComparing(WarehouseSite::warehouseId));

            if (nearest.isEmpty()) {
                unmet.add(new UnmetDemand(order.orderId(), NO_STOCK_REASON));
                continue;
            }

            WarehouseSite warehouse = nearest.get();
            needed.forEach((productId, quantity) ->
                    remaining.merge(new StockKey(warehouse.warehouseId(), productId), -quantity, Integer::sum));

            double distance = TransportCost.distanceKm(warehouse, order);
            double weightKg = order.totalWeightKg();
            allocations.add(new Allocation(
                    order.orderId(),
                    warehouse.warehouseId(),
                    distance,
                    weightKg,
                    TransportCost.distanceCost(distance, input.rates()),
                    TransportCost.weightCost(distance, weightKg, input.rates())));
        }

        return new AllocationResult(name(), allocations, unmet);
    }

    private static boolean canSupply(WarehouseSite warehouse, Map<Long, Integer> needed, Map<StockKey, Integer> remaining) {
        return needed.entrySet().stream().allMatch(entry ->
                remaining.getOrDefault(new StockKey(warehouse.warehouseId(), entry.getKey()), 0) >= entry.getValue());
    }

    // The same product can appear in several lines of an order, so the quantities are added up first
    private static Map<Long, Integer> quantitiesPerProduct(OrderDemand order) {
        Map<Long, Integer> totals = new HashMap<>();
        for (OrderLine line : order.lines()) {
            totals.merge(line.productId(), line.quantity(), Integer::sum);
        }
        return totals;
    }

    private record StockKey(Long warehouseId, Long productId) {
    }
}