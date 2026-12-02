package com.warehouseoptimizer.warehouse_optimization_app.modules.warehouse.infrastructure.persistence;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

interface WarehouseJpaRepository extends JpaRepository<WarehouseEntity, Long>, JpaSpecificationExecutor<WarehouseEntity> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select warehouse from WarehouseEntity warehouse where warehouse.id = :id")
    Optional<WarehouseEntity> findByIdForUpdate(@Param("id") Long id);

    long countByActive(boolean active);
}