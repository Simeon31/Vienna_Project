package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.services;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos.OptimizationPlan;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos.OptimizationPlan.PlannedAssignment;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.dtos.OptimizationPlan.PlannedUnmet;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.in.RunOptimizationUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out.WaveDataProvider;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out.WaveOrder;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.OrderLine;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.StockEntry;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.WarehouseSite;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationResult;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationStrategy;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.BaselineStrategy;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.TransportRates;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class RunOptimizationService implements RunOptimizationUseCase {

    private static final DateTimeFormatter RUN_ID_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private final WaveDataProvider waveData;
    private final TransportRates rates;
    private final AllocationStrategy baseline = new BaselineStrategy();

    public RunOptimizationService(
            WaveDataProvider waveData,
            @Value("${app.optimization.cost-per-km:0.20}") double costPerKm,
            @Value("${app.optimization.cost-per-tonne-km:0.10}") double costPerTonneKm) {
        this.waveData = waveData;
        this.rates = new TransportRates(costPerKm, costPerTonneKm);
    }

    @Override
    public OptimizationPlan createPlan() {
        List<WaveOrder> orders = waveData.pendingOrders();
        List<WarehouseSite> warehouses = waveData.activeWarehouses();

        Set<Long> productIds = orders.stream()
                .flatMap(order -> order.demand().lines().stream())
                .map(OrderLine::productId)
                .collect(Collectors.toSet());
        List<Long> warehouseIds = warehouses.stream().map(WarehouseSite::warehouseId).toList();

        // Without orders or warehouses there is nothing to ask the inventory for
        List<StockEntry> stock = productIds.isEmpty() || warehouseIds.isEmpty()
                ? List.of()
                : waveData.availableStock(productIds, warehouseIds);

        AllocationInput input = new AllocationInput(
                orders.stream().map(WaveOrder::demand).toList(), warehouses, stock, rates);
        AllocationResult result = baseline.allocate(input);

        return toPlan(result, orders, warehouses);
    }

    private OptimizationPlan toPlan(AllocationResult result, List<WaveOrder> orders, List<WarehouseSite> warehouses) {
        Map<Long, String> storeNameByOrder = orders.stream()
                .collect(Collectors.toMap(order -> order.demand().orderId(), WaveOrder::storeName));        Map<Long, WarehouseSite> warehouseById = warehouses.stream()
                .collect(Collectors.toMap(WarehouseSite::warehouseId, Function.identity()));

        List<PlannedAssignment> assignments = result.allocations().stream()
                .map(allocation -> new PlannedAssignment(
                        allocation.orderId(),
                        storeNameByOrder.get(allocation.orderId()),
                        allocation.warehouseId(),
                        warehouseById.get(allocation.warehouseId()).name(),
                        allocation.distanceKm(),
                        allocation.weightKg(),
                        allocation.distanceCost(),
                        allocation.weightCost(),
                        allocation.transportCost()))
                .toList();

        List<PlannedUnmet> unmet = result.unmet().stream()
                .map(demand -> new PlannedUnmet(
                        demand.orderId(), storeNameByOrder.get(demand.orderId()), demand.reason()))
                .toList();

        // Until the MILP exists, the baseline is also the plan that is shown
        double cost = result.totalCost();
        String runId = "RUN-" + LocalDateTime.now().format(RUN_ID_FORMAT);

        return new OptimizationPlan(runId, result.strategy(), cost, cost, rates.costPerKm(), rates.costPerTonneKm(), assignments, unmet);
    }
}