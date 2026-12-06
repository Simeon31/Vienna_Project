package com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.in;

import java.util.List;

public interface AssignPermissionsUseCase {

    void assignPermissions(Integer accountId, List<String> permissionNames);
<<<<<<< HEAD
=======
    /** Names of the permissions the account currently has, e.g. WAREHOUSE_MANAGEMENT. */
    List<String> getPermissions(Integer accountId);
>>>>>>> 3d9abfa98ca21c41937c26d1569e9f61e5b306ac
}

