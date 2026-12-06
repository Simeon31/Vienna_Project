package com.warehouseoptimizer.warehouse_optimization_app.modules.admin.infrastructure.web;

import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.in.ManageAccountUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.domain.Account;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.infrastructure.web.dto.AccountResponse;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.infrastructure.web.dto.AssignRoleRequest;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.infrastructure.web.dto.CreateAccountRequest;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.infrastructure.web.dto.EditAccountRequest;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.in.AssignPermissionsUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.infrastructure.web.dto.AssignPermissionsRequest;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.infrastructure.web.dto.ChangePasswordRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/accounts")
public class ManageAccountUseCaseAdapter {
    private final ManageAccountUseCase manageAccountUseCase;
    private final AssignPermissionsUseCase assignPermissionsUseCase;

    public ManageAccountUseCaseAdapter(
            ManageAccountUseCase manageAccountUseCase,
            AssignPermissionsUseCase assignPermissionsUseCase) {

        this.manageAccountUseCase = manageAccountUseCase;
        this.assignPermissionsUseCase = assignPermissionsUseCase;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@RequestBody CreateAccountRequest request) {
        Account account = manageAccountUseCase.createAccount(
                request.username(), request.email(), request.password(), request.roleId());
        return ResponseEntity.status(HttpStatus.CREATED).body(AccountResponse.fromDomain(account));
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> listAccounts() {
        List<AccountResponse> accounts = manageAccountUseCase.listAccounts().stream()
                .map(AccountResponse::fromDomain)
                .collect(Collectors.toList());
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable Integer id) {
        return ResponseEntity.ok(AccountResponse.fromDomain(manageAccountUseCase.getAccount(id)));
    }

    @GetMapping("/{id}/permissions")
    public ResponseEntity<List<String>> getPermissions(@PathVariable Integer id) {
        return ResponseEntity.ok(assignPermissionsUseCase.getPermissions(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AccountResponse> editAccount(@PathVariable Integer id, @RequestBody EditAccountRequest request) {
        Account account = manageAccountUseCase.editAccount(id, request.username(), request.email());
        return ResponseEntity.ok(AccountResponse.fromDomain(account));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<AccountResponse> activateAccount(@PathVariable Integer id) {
        Account account = manageAccountUseCase.activateAccount(id);
        return ResponseEntity.ok(AccountResponse.fromDomain(account));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<AccountResponse> deactivateAccount(@PathVariable Integer id) {
        Account account = manageAccountUseCase.deactivateAccount(id);
        return ResponseEntity.ok(AccountResponse.fromDomain(account));
    }

    @PatchMapping("/{id}/role")
    public ResponseEntity<AccountResponse> assignRole(
            @PathVariable Integer id,
            @RequestBody AssignRoleRequest request) {

        Account account = manageAccountUseCase.assignRole(id, request.roleId());

        return ResponseEntity.ok(AccountResponse.fromDomain(account));
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<Void> changePassword(
            @PathVariable Integer id,
            @RequestBody ChangePasswordRequest request) {

        manageAccountUseCase.changePassword(id, request.password());

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/permissions")
    public ResponseEntity<Void> assignPermissions(
            @PathVariable Integer id,
            @RequestBody AssignPermissionsRequest request) {

        assignPermissionsUseCase.assignPermissions(id, request.getPermissions());

        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(Account.AccountNotFoundException.class)
    public ResponseEntity<String> handleNotFound(Account.AccountNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(Account.DuplicateEmailException.class)
    public ResponseEntity<String> handleDuplicateEmail(Account.DuplicateEmailException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(Account.RoleNotFoundException.class)
    public ResponseEntity<String> handleRoleNotFound(Account.RoleNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgument(
            IllegalArgumentException ex) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }
}
