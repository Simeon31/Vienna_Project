package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.allocation;

/** A way to assign the orders of a wave to warehouses. The baseline and the MILP implement it. */
public interface AllocationStrategy {

    /** Short name shown with the result, e.g. "BASELINE" or "MILP". */
    String name();

    /** Plans the whole wave. Never returns null; orders that cannot be supplied go into unmet. */
    AllocationResult allocate(AllocationInput input);
}