package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.exceptions;

public class OrderAlreadyInWaveException extends RuntimeException {

    public OrderAlreadyInWaveException(Long orderId) {
        super("Order " + orderId
                + " already belongs to an optimization wave");
    }
}
