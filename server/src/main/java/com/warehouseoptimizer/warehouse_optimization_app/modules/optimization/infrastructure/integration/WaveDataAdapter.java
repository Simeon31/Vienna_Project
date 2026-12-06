package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.integration;

import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.ports.out.StoreRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.domain.Store;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out.WaveDataProvider;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out.WaveOrder;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.OrderDemand;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.OrderLine;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.StockEntry;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.WarehouseSite;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.application.ports.in.GetEligibleOrdersUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain.Order;
import com.warehouseoptimizer.warehouse_optimization_app.modules.order.domain.OrderItem;
import com.warehouseoptimizer.warehouse_optimization_app.modules.product.application.ports.out.ProductRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.product.domain.Product;
import com.warehouseoptimizer.warehouse_optimization_app.modules.warehouse.application.ports.out.WarehouseRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.warehouse.domain.Warehouse;
import org.springframework.stereotype.Component;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.api.shared_interfaces.InventoryAvailability;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Collects the data for one wave from the other modules: pending orders, their stores, product weights,
 * active warehouses and stock. Like FindNearestWarehousesService, it uses their repositories directly.
 */
@Component
public class WaveDataAdapter implements WaveDataProvider {

    private final GetEligibleOrdersUseCase eligibleOrders;
    private final StoreRepository storeRepository;
    private final WarehouseRepository warehouseRepository;
    private final ProductRepository productRepository;
    private final InventoryAvailability inventoryAvailability;

    public WaveDataAdapter(GetEligibleOrdersUseCase eligibleOrders,
                           StoreRepository storeRepository,
                           WarehouseRepository warehouseRepository,
                           ProductRepository productRepository,
                           InventoryAvailability inventoryAvailability) {
        this.eligibleOrders = eligibleOrders;
        this.storeRepository = storeRepository;
        this.warehouseRepository = warehouseRepository;
        this.productRepository = productRepository;
        this.inventoryAvailability = inventoryAvailability;
    }

    @Override
    public List<WaveOrder> pendingOrders() {
        List<Order> orders = eligibleOrders.getEligibleOrders();
        if (orders.isEmpty()) {
            return List.of();
        }

        // Loaded once for the whole wave instead of once per order
        Map<Long, Store> storeById = storeRepository.findAll().stream()
                .collect(Collectors.toMap(Store::id, Function.identity()));
        Map<Long, Double> weightByProduct = productRepository.findAll().stream()
                .collect(Collectors.toMap(Product::id, Product::weightKg));

        return orders.stream()
                .map(order -> toWaveOrder(order, storeById, weightByProduct))
                .toList();
    }

    @Override
    public List<WarehouseSite> activeWarehouses() {
        return warehouseRepository.findAll().stream()
                .filter(Warehouse::active)
                .map(warehouse -> new WarehouseSite(
                        warehouse.id(), warehouse.name(), warehouse.latitude(), warehouse.longitude()))
                .toList();
    }

    @Override
    public List<StockEntry> availableStock(Collection<Long> productIds, Collection<Long> warehouseIds) {
        // One query per product and warehouse, because the inventory module only offers single lookups so far.
        // Fine for the demo; a list query in the inventory module would replace this loop.
        List<StockEntry> stock = new ArrayList<>();
        for (Long productId : productIds) {
            for (Long warehouseId : warehouseIds) {
                inventoryAvailability.findAvailability(productId, warehouseId)
                        .filter(availability -> availability.availableQuantity() > 0)
                        .ifPresent(availability -> stock.add(new StockEntry(
                                availability.warehouseId(),
                                availability.productId(),
                                availability.availableQuantity())));
            }
        }
        return stock;
    }

    private static WaveOrder toWaveOrder(Order order, Map<Long, Store> storeById, Map<Long, Double> weightByProduct) {
        Store store = storeById.get(order.getStoreId());
        if (store == null) {
            throw new IllegalStateException("Store " + order.getStoreId() + " of order " + order.getId() + " not found");
        }

        List<OrderLine> lines = order.getItems().stream()
                .map(item -> toLine(item, weightByProduct))
                .toList();

        OrderDemand demand = new OrderDemand(order.getId(), store.id(), store.latitude(), store.longitude(), lines);
        return new WaveOrder(demand, store.name());
    }

    private static OrderLine toLine(OrderItem item, Map<Long, Double> weightByProduct) {
        Double weightKg = weightByProduct.get(item.getProductId());
        if (weightKg == null) {
            throw new IllegalStateException("Product " + item.getProductId() + " not found");
        }
        return new OrderLine(item.getProductId(), item.getQuantity(), weightKg);
    }
}