package com.warehouseoptimizer.warehouse_optimization_app.modules.admin.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserPermissionJpaRepository
        extends JpaRepository<UserPermissionEntity, UserPermissionId> {

    void deleteByUserId(Integer userId);

    List<UserPermissionEntity> findByUserId(Integer userId);
}