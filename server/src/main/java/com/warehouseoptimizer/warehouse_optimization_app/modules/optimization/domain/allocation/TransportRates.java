package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation;

/**
 * Prices of transport, in euros.
 *
 * @param costPerKm      what driving one kilometre costs, whatever the load (fuel, driver, tolls)
 * @param costPerTonneKm what moving one tonne over one kilometre costs on top of that
 */
public record TransportRates(double costPerKm, double costPerTonneKm) {

    public TransportRates {
        if (costPerKm < 0) {
            throw new IllegalArgumentException("Cost per km must not be negative");
        }
        if (costPerTonneKm < 0) {
            throw new IllegalArgumentException("Cost per tonne-km must not be negative");
        }
    }
}
