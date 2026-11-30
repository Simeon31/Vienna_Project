package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation;

import java.util.List;

/** Everything a strategy needs to plan one wave. Pure data: no database, no Spring. */
public record AllocationInput(
        List<OrderDemand> orders,
        List<WarehouseSite> warehouses,
        List<StockEntry> stock,
        double costPerTonneKm) {

    public AllocationInput {
        orders = List.copyOf(orders);
        warehouses = List.copyOf(warehouses);
        stock = List.copyOf(stock);
        if (costPerTonneKm < 0) {
            throw new IllegalArgumentException("Cost per tonne-km must not be negative");
        }
    }

    /** An order of the wave: where it goes and what it contains. */
    public record OrderDemand(Long orderId, Long storeId, double latitude, double longitude, List<OrderLine> lines) {

        public OrderDemand {
            if (orderId == null) {
                throw new IllegalArgumentException("Order id is required");
            }
            if (lines == null || lines.isEmpty()) {
                throw new IllegalArgumentException("Order " + orderId + " must contain at least one line");
            }
            lines = List.copyOf(lines);
        }

        /** Total weight of the order in kg, used for the transport cost. */
        public double totalWeightKg() {
            return lines.stream().mapToDouble(OrderLine::totalWeightKg).sum();
        }
    }

    /** One product of an order, with the weight per unit from the product catalogue. */
    public record OrderLine(Long productId, int quantity, double unitWeightKg) {

        public OrderLine {
            if (productId == null) {
                throw new IllegalArgumentException("Product id is required");
            }
            if (quantity <= 0) {
                throw new IllegalArgumentException("Quantity must be greater than 0");
            }
            if (unitWeightKg <= 0) {
                throw new IllegalArgumentException("Unit weight must be greater than 0");
            }
        }

        public double totalWeightKg() {
            return quantity * unitWeightKg;
        }
    }

    /** A warehouse that can supply orders. Only active warehouses belong in the input. */
    public record WarehouseSite(Long warehouseId, String name, double latitude, double longitude) {

        public WarehouseSite {
            if (warehouseId == null) {
                throw new IllegalArgumentException("Warehouse id is required");
            }
        }
    }

    /** Units of one product a warehouse can still ship (on hand minus reserved). */
    public record StockEntry(Long warehouseId, Long productId, int available) {

        public StockEntry {
            if (available < 0) {
                throw new IllegalArgumentException("Available stock must not be negative");
            }
        }
    }
}