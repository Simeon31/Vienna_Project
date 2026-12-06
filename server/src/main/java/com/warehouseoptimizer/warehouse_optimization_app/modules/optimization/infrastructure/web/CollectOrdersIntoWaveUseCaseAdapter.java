package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.web;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.in.CollectOrdersIntoWaveUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.OptimizationWave;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.web.dto.CollectOrdersRequest;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.web.dto.OptimizationWaveResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.exceptions.OrderAlreadyInWaveException;
import org.springframework.dao.DataIntegrityViolationException;
import org.hibernate.exception.ConstraintViolationException;

@RestController
@RequestMapping("/api/optimization/waves")
public class CollectOrdersIntoWaveUseCaseAdapter {

    private final CollectOrdersIntoWaveUseCase collectOrdersIntoWaveUseCase;

    public CollectOrdersIntoWaveUseCaseAdapter(
            CollectOrdersIntoWaveUseCase collectOrdersIntoWaveUseCase) {
        this.collectOrdersIntoWaveUseCase = collectOrdersIntoWaveUseCase;
    }

    @PostMapping
    public ResponseEntity<OptimizationWaveResponse> collectOrders(
            @RequestBody CollectOrdersRequest request) {

        OptimizationWave wave =
                collectOrdersIntoWaveUseCase.collectOrders(request.orderIds());

        OptimizationWaveResponse response = new OptimizationWaveResponse(
                wave.id(),
                wave.status(),
                wave.createdAt(),
                wave.orderIds()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgument(
            IllegalArgumentException ex) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }
    @ExceptionHandler(OrderAlreadyInWaveException.class)
    public ResponseEntity<String> handleOrderAlreadyInWave(
            OrderAlreadyInWaveException ex) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> handleDataIntegrityViolation(
            DataIntegrityViolationException ex) {

        Throwable cause = ex;

        while (cause != null) {
            if (cause instanceof ConstraintViolationException violation
                    && "uq_optimization_wave_order"
                    .equalsIgnoreCase(violation.getConstraintName())) {

                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body("One or more selected orders already belong to an optimization wave");
            }

            cause = cause.getCause();
        }

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("A database integrity error occurred");
    }
}
