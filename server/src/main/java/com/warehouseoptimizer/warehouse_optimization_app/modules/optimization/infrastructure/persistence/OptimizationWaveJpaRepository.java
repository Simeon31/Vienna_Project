package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OptimizationWaveJpaRepository
        extends JpaRepository<OptimizationWaveEntity, Long> {

    boolean existsByOrderIdsContaining(Long orderId);
}
