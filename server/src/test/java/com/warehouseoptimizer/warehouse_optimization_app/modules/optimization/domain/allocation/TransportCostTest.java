package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.OrderDemand;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.OrderLine;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation.AllocationInput.WarehouseSite;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransportCostTest {

    private static final double PRECISION = 1e-9;
    private static final TransportRates RATES = new TransportRates(0.20, 0.10);

    @Test
    void distanceCostIsDistanceTimesRatePerKm() {
        // 100 km × 0.20 €/km = 20 €
        assertEquals(20.0, TransportCost.distanceCost(100, RATES), PRECISION);
    }

    @Test
    void weightCostIsDistanceTimesTonnesTimesRate() {
        // 100 km × 2 t × 0.10 €/tkm = 20 €
        assertEquals(20.0, TransportCost.weightCost(100, 2000, RATES), PRECISION);
    }

    @Test
    void costIsDistanceCostPlusWeightCost() {
        // 100 km × 0.20 €/km + 100 km × 2 t × 0.10 €/tkm = 20 € + 20 €
        assertEquals(40.0, TransportCost.of(100, 2000, RATES), PRECISION);
    }

    @Test
    void aLightOrderStillPaysForTheDistance() {
        // 861.9 km with 11.6 kg: 172.38 € + 1.00 € (rounded to cents)
        assertEquals(172.38, TransportCost.distanceCost(861.9, RATES), PRECISION);
        assertEquals(1.00, TransportCost.weightCost(861.9, 11.6, RATES), PRECISION);
        assertEquals(173.38, TransportCost.of(861.9, 11.6, RATES), PRECISION);
    }

    @Test
    void doubleTheWeightDoublesOnlyTheWeightCost() {
        double light = TransportCost.weightCost(50, 500, RATES);
        double heavy = TransportCost.weightCost(50, 1000, RATES);

        assertEquals(2 * light, heavy, PRECISION);
        assertEquals(TransportCost.distanceCost(50, RATES), TransportCost.of(50, 1000, RATES) - heavy, PRECISION);
    }

    @Test
    void negativeRatesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new TransportRates(-0.01, 0.10));
        assertThrows(IllegalArgumentException.class, () -> new TransportRates(0.20, -0.01));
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