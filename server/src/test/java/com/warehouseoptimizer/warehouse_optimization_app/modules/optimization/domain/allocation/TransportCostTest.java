package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.OrderDemand;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.OrderLine;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.WarehouseSite;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TransportCostTest {

    private static final double PRECISION = 1e-9;

    @Test
    void costIsDistanceTimesTonnesTimesRate() {
        // 100 km × 2 t × 0.10 €/tkm = 20 €
        assertEquals(20.0, TransportCost.of(100, 2000, 0.10), PRECISION);
    }

    @Test
    void doubleTheWeightCostsDoubleAsMuch() {
        double light = TransportCost.of(50, 500, 0.10);
        double heavy = TransportCost.of(50, 1000, 0.10);

        assertEquals(2 * light, heavy, PRECISION);
    }

    @Test
    void distanceBetweenViennaAndGrazIsAbout145Km() {
        WarehouseSite vienna = new WarehouseSite(1L, "Vienna", 48.2082, 16.3738);
        OrderDemand grazOrder = orderAt(47.0707, 15.4395);

        // Straight-line distance, so a bit shorter than by road (about 200 km)
        assertEquals(145, TransportCost.distanceKm(vienna, grazOrder), 5);
    }

    @Test
    void sameLocationHasNoDistance() {
        WarehouseSite vienna = new WarehouseSite(1L, "Vienna", 48.2082, 16.3738);
        OrderDemand viennaOrder = orderAt(48.2082, 16.3738);

        assertEquals(0, TransportCost.distanceKm(vienna, viennaOrder), PRECISION);
    }

    private static OrderDemand orderAt(double latitude, double longitude) {
        return new OrderDemand(10L, 20L, latitude, longitude, List.of(new OrderLine(1L, 1, 1.0)));
    }
}