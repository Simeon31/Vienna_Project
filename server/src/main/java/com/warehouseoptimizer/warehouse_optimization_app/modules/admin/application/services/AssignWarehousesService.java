package com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.services;

import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.in.AssignWarehousesUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out.AccountRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out.RoleRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out.UserWarehouseRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.domain.Account;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AssignWarehousesService implements AssignWarehousesUseCase {

    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;
    private final UserWarehouseRepository userWarehouseRepository;

    public AssignWarehousesService(
            AccountRepository accountRepository,
            RoleRepository roleRepository,
            UserWarehouseRepository userWarehouseRepository
    ) {
        this.accountRepository = accountRepository;
        this.roleRepository = roleRepository;
        this.userWarehouseRepository = userWarehouseRepository;
    }

    @Override
    public void assignWarehouses(Integer accountId, List<Long> warehouseIds) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new Account.AccountNotFoundException(accountId));

        if (!account.isActive() && warehouseIds != null && !warehouseIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot assign an inactive account to a warehouse"
            );
        }

        String roleName = roleRepository.findRoleNameById(account.getRoleId())
                .orElseThrow(() -> new Account.RoleNotFoundException(account.getRoleId()));

        if (!roleName.equalsIgnoreCase("MANAGER") && !roleName.equalsIgnoreCase("EMPLOYEE")) {
            throw new IllegalArgumentException(
                    "Only employees and managers can be assigned to warehouses"
            );
        }

        if (warehouseIds == null) {
            throw new IllegalArgumentException("Warehouse list must not be null");
        }

        if (warehouseIds.size() > 1) {
            throw new IllegalArgumentException(
                    "A user can only be assigned to one warehouse"
            );
        }

        if (warehouseIds.stream().anyMatch(id -> id == null)) {
            throw new IllegalArgumentException("Warehouse ID must not be null");
        }

        for (Long warehouseId : warehouseIds) {
            if (!userWarehouseRepository.warehouseExists(warehouseId)) {
                throw new IllegalArgumentException(
                        "Warehouse not found: " + warehouseId
                );
            }

            if (!userWarehouseRepository.isWarehouseActive(warehouseId)) {
                throw new IllegalArgumentException(
                        "Cannot assign users to an inactive warehouse"
                );
            }
        }

        userWarehouseRepository.replaceWarehouses(accountId, warehouseIds);
    }

    @Override
    public List<Long> getAssignedWarehouses(Integer accountId) {

        accountRepository.findById(accountId)
                .orElseThrow(() -> new Account.AccountNotFoundException(accountId));

        return userWarehouseRepository.findWarehouseIds(accountId);
    }
}
