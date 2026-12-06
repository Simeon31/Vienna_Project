package com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.services;

import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.in.AssignPermissionsUseCase;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out.AccountRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out.PermissionRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out.RoleRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out.UserPermissionRepository;
<<<<<<< HEAD
=======
import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.domain.Account;
>>>>>>> 3d9abfa98ca21c41937c26d1569e9f61e5b306ac
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AssignPermissionsService implements AssignPermissionsUseCase {

    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserPermissionRepository userPermissionRepository;

    public AssignPermissionsService(
            AccountRepository accountRepository,
            RoleRepository roleRepository,
            PermissionRepository permissionRepository,
            UserPermissionRepository userPermissionRepository
    ) {
        this.accountRepository = accountRepository;
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.userPermissionRepository = userPermissionRepository;
    }

    @Override
    public void assignPermissions(Integer accountId, List<String> permissionNames) {

        var account = accountRepository.findById(accountId)
<<<<<<< HEAD
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
=======
                .orElseThrow(() -> new Account.AccountNotFoundException(accountId));
>>>>>>> 3d9abfa98ca21c41937c26d1569e9f61e5b306ac

        String roleName = roleRepository.findRoleNameById(account.getRoleId())
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));

        if (!roleName.equalsIgnoreCase("MANAGER")) {
            throw new IllegalArgumentException(
                    "Permissions can only be assigned to Managers"
            );
        }

        List<Integer> permissionIds = permissionNames.stream()
                .map(permissionName ->
                        permissionRepository.findByName(permissionName)
                                .orElseThrow(() ->
                                        new IllegalArgumentException(
                                                "Permission not found: " + permissionName
                                        )
                                )
                                .getId()
                )
                .toList();

        userPermissionRepository.replacePermissions(accountId, permissionIds);
    }
<<<<<<< HEAD
=======

    @Override
    public List<String> getPermissions(Integer accountId) {
        accountRepository.findById(accountId)
                .orElseThrow(() -> new Account.AccountNotFoundException(accountId));

        return userPermissionRepository.findPermissionNames(accountId);
    }
>>>>>>> 3d9abfa98ca21c41937c26d1569e9f61e5b306ac
}