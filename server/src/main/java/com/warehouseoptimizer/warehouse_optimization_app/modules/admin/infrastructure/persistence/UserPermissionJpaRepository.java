package com.warehouseoptimizer.warehouse_optimization_app.modules.admin.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

<<<<<<< HEAD
=======
import java.util.List;

>>>>>>> 3d9abfa98ca21c41937c26d1569e9f61e5b306ac
public interface UserPermissionJpaRepository
        extends JpaRepository<UserPermissionEntity, UserPermissionId> {

    void deleteByUserId(Integer userId);
<<<<<<< HEAD
=======

    List<UserPermissionEntity> findByUserId(Integer userId);
>>>>>>> 3d9abfa98ca21c41937c26d1569e9f61e5b306ac
}