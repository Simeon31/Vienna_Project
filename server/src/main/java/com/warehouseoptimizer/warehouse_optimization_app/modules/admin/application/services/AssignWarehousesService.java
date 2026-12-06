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

        List<Long> uniqueIds = warehouseIds.stream().distinct().toList();

        for (Long warehouseId : uniqueIds) {
            if (!userWarehouseRepository.warehouseExists(warehouseId)) {
                throw new IllegalArgumentException("Warehouse not found: " + warehouseId);
            }
        }

        userWarehouseRepository.replaceWarehouses(accountId, uniqueIds);
    }

    @Override
    public List<Long> getAssignedWarehouses(Integer accountId) {

        accountRepository.findById(accountId)
                .orElseThrow(() -> new Account.AccountNotFoundException(accountId));

        return userWarehouseRepository.findWarehouseIds(accountId);
    }
}
