package com.warehouseoptimizer.warehouse_optimization_app.modules.admin.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

interface UserWarehouseJpaRepository
        extends JpaRepository<UserWarehouseEntity, UserWarehouseId> {

    void deleteByUserId(Integer userId);

    List<UserWarehouseEntity> findByUserId(Integer userId);

    @Query(value = "SELECT COUNT(*) FROM warehouse WHERE id = :warehouseId", nativeQuery = true)
    long countWarehouses(Long warehouseId);

    @Query(value = "SELECT COUNT(*) FROM warehouse WHERE id = :warehouseId AND active = true", nativeQuery = true)
    long countActiveWarehouses(Long warehouseId);
}