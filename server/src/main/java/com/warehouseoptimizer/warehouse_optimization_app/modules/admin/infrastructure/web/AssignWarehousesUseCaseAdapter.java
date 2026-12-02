package com.warehouseoptimizer.warehouse_optimization_app.modules.admin.infrastructure.web;

import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.in.AssignWarehousesUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.domain.Account;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.infrastructure.web.dto.AssignWarehousesRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/accounts")
public class AssignWarehousesUseCaseAdapter {

    private final AssignWarehousesUseCase assignWarehousesUseCase;

    public AssignWarehousesUseCaseAdapter(AssignWarehousesUseCase assignWarehousesUseCase) {
        this.assignWarehousesUseCase = assignWarehousesUseCase;
    }

    @GetMapping("/{id}/warehouses")
    public ResponseEntity<List<Long>> getWarehouses(@PathVariable Integer id) {
        return ResponseEntity.ok(assignWarehousesUseCase.getAssignedWarehouses(id));
    }

    @PutMapping("/{id}/warehouses")
    public ResponseEntity<Void> assignWarehouses(
            @PathVariable Integer id,
            @RequestBody AssignWarehousesRequest request) {

        assignWarehousesUseCase.assignWarehouses(id, request.warehouseIds());

        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(Account.AccountNotFoundException.class)
    public ResponseEntity<String> handleNotFound(Account.AccountNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler({Account.RoleNotFoundException.class, IllegalArgumentException.class})
    public ResponseEntity<String> handleBadRequest(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
}
