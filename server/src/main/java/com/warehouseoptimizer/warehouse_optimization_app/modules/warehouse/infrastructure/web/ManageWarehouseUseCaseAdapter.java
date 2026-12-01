package com.warehouseoptimizer.warehouse_optimization_app.modules.warehouse.infrastructure.web;

import com.warehouseoptimizer.warehouse_optimization_app.modules.warehouse.application.ports.in.ManageWarehouseUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.warehouse.domain.Warehouse;
import com.warehouseoptimizer.warehouse_optimization_app.modules.warehouse.domain.WarehouseNotFoundException;
import com.warehouseoptimizer.warehouse_optimization_app.modules.warehouse.domain.WarehouseHasActiveShipmentException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import com.warehouseoptimizer.warehouse_optimization_app.modules.warehouse.domain.WarehouseStats;
import com.warehouseoptimizer.warehouse_optimization_app.shared.PageResult;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

@RestController
@RequestMapping("/api/warehouses")
public class ManageWarehouseUseCaseAdapter {

    private final ManageWarehouseUseCase manageWarehouseUseCase;

    public ManageWarehouseUseCaseAdapter(ManageWarehouseUseCase manageWarehouseUseCase) {
        this.manageWarehouseUseCase = manageWarehouseUseCase;
    }

    @GetMapping
    public List<WarehouseResponse> getAllWarehouses() {
        return manageWarehouseUseCase.getAllWarehouses().stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/search")
    public PageResponse<WarehouseResponse> searchWarehouses(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResult<WarehouseResponse> result =
                manageWarehouseUseCase.searchWarehouses(search, active, page, size).map(this::toResponse);
        return new PageResponse<>(
                result.items(), result.page(), result.size(), result.totalItems(), result.totalPages());
    }

    @GetMapping("/stats")
    public WarehouseStatsResponse getWarehouseStats() {
        WarehouseStats stats = manageWarehouseUseCase.getWarehouseStats();
        return new WarehouseStatsResponse(stats.total(), stats.active());
    }

    @GetMapping("/{id}")
    public ResponseEntity<WarehouseResponse> getWarehouseById(@PathVariable Long id) {
        return ResponseEntity.ok(toResponse(manageWarehouseUseCase.getWarehouseById(id)));
    }

    @PostMapping
    public ResponseEntity<WarehouseResponse> createWarehouse(@RequestBody CreateWarehouseRequest request) {
        Warehouse created = manageWarehouseUseCase.createWarehouse(
                request.name(),
                request.address(),
                request.latitude(),
                request.longitude(),
                request.capacity());
        return ResponseEntity.ok(toResponse(created));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<WarehouseResponse> activateWarehouse(@PathVariable Long id) {
        Warehouse updated = manageWarehouseUseCase.activateWarehouse(id);
        return ResponseEntity.ok(toResponse(updated));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<WarehouseResponse> deactivateWarehouse(@PathVariable Long id) {
        Warehouse updated = manageWarehouseUseCase.deactivateWarehouse(id);
        return ResponseEntity.ok(toResponse(updated));
    }

    private WarehouseResponse toResponse(Warehouse warehouse) {
        return new WarehouseResponse(
                warehouse.id(),
                warehouse.name(),
                warehouse.address(),
                warehouse.latitude(),
                warehouse.longitude(),
                warehouse.capacity(),
                warehouse.active());
    }

    public record CreateWarehouseRequest(
            String name,
            String address,
            double latitude,
            double longitude,
            double capacity) {
    }

    public record WarehouseResponse(
            Long id,
            String name,
            String address,
            double latitude,
            double longitude,
            double capacity,
            boolean active) {
    }
    @ExceptionHandler(WarehouseNotFoundException.class)
    public ResponseEntity<String> handleNotFound(WarehouseNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    public ResponseEntity<String> handleUnreadable(org.springframework.http.converter.HttpMessageNotReadableException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid request body");
    }

    @PutMapping("/{id}")
    public ResponseEntity<WarehouseResponse> updateWarehouse(
            @PathVariable Long id,
            @RequestBody UpdateWarehouseRequest request) {
        Warehouse updated = manageWarehouseUseCase.updateWarehouse(
                id,
                request.name(),
                request.address(),
                request.latitude(),
                request.longitude(),
                request.capacity());
        return ResponseEntity.ok(toResponse(updated));
    }

    @ExceptionHandler(WarehouseHasActiveShipmentException.class)
    public ResponseEntity<String> handleActiveShipment(WarehouseHasActiveShipmentException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<String> handleInvalidParameter(MethodArgumentTypeMismatchException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid value for parameter " + ex.getName());
    }

    public record UpdateWarehouseRequest(
            String name,
            String address,
            double latitude,
            double longitude,
            double capacity) {
    }

    public record PageResponse<T>(List<T> items, int page, int size, long totalItems, int totalPages) {
    }

    public record WarehouseStatsResponse(long total, long active) {
    }
}