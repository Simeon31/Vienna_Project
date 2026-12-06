package com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out;

import java.util.List;

public interface UserPermissionRepository {

    void replacePermissions(Integer userId, List<Integer> permissionIds);
<<<<<<< HEAD
=======
    List<String> findPermissionNames(Integer userId);
>>>>>>> 3d9abfa98ca21c41937c26d1569e9f61e5b306ac
}