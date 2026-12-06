package com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.infrastructure.web;

import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.dtos.CreateStoreRequest;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.dtos.StockView;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.dtos.StoreResponse;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.ports.in.FindInventoryStockUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.application.ports.in.ManageStoreUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.domain.StoreInUseException;
import com.warehouseoptimizer.warehouse_optimization_app.modules.inventory.domain.StoreNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryUseCaseRepositoryAdapter {

    private final ManageStoreUseCase manageStoreUseCase;
    private final FindInventoryStockUseCase findInventoryStockUseCase;
    private final StoreResponseMapper responseMapper;

    public InventoryUseCaseRepositoryAdapter(
            ManageStoreUseCase manageStoreUseCase,
            FindInventoryStockUseCase findInventoryStockUseCase,
            StoreResponseMapper responseMapper) {
        this.manageStoreUseCase = manageStoreUseCase;
        this.findInventoryStockUseCase = findInventoryStockUseCase;
        this.responseMapper = responseMapper;
    }

    @GetMapping
    public List<StoreResponse> getAllInventory() {
        return manageStoreUseCase.getAllStores().stream()
                .map(responseMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<StoreResponse> getInventoryById(@PathVariable Long id) {
        return manageStoreUseCase.getStoreById(id)
                .map(responseMapper::toResponse)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<StoreResponse> createInventory(@RequestBody CreateStoreRequest request) {
        StoreResponse response = responseMapper.toResponse(manageStoreUseCase.createStore(
                request.name(),
                request.address(),
                request.city(),
                request.warehouseId(),
                request.capacityM3(),
                request.latitude(),
                request.longitude()));

        return ResponseEntity
                .created(ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(response.id())
                        .toUri())
                .body(response);
    }

    @PutMapping("/{id}")
    public StoreResponse updateInventory(@PathVariable Long id, @RequestBody CreateStoreRequest request) {
        return responseMapper.toResponse(manageStoreUseCase.updateStore(
                id,
                request.name(),
                request.address(),
                request.city(),
                request.warehouseId(),
                request.capacityM3(),
                request.latitude(),
                request.longitude()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInventory(@PathVariable Long id) {
        manageStoreUseCase.deleteStore(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(StoreNotFoundException.class)
    public ResponseEntity<String> handleNotFound(StoreNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(StoreInUseException.class)
    public ResponseEntity<String> handleInUse(StoreInUseException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }

    /** The Store domain rejects invalid input with a message meant for the user, e.g. "Store name is required". */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> handleUnreadable(HttpMessageNotReadableException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid request body");
    }

    @GetMapping("/warehouses/{warehouseId}/products/{productId}")
    public ResponseEntity<StockView> findStock(
            @PathVariable Long warehouseId,
            @PathVariable Long productId) {
        return ResponseEntity.of(
                findInventoryStockUseCase.findStock(productId, warehouseId));
    }
}
