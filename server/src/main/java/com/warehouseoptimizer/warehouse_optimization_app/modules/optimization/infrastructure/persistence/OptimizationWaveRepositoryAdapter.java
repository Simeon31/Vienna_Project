package com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.infrastructure.persistence;

import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.application.ports.out.OptimizationWaveRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.optimization.domain.OptimizationWave;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class OptimizationWaveRepositoryAdapter
        implements OptimizationWaveRepository {

    private final OptimizationWaveJpaRepository jpaRepository;

    public OptimizationWaveRepositoryAdapter(
            OptimizationWaveJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public OptimizationWave save(OptimizationWave wave) {

        OptimizationWaveEntity entity = new OptimizationWaveEntity(
                wave.id(),
                wave.status(),
                wave.createdAt(),
                wave.orderIds()
        );

        OptimizationWaveEntity savedEntity = jpaRepository.save(entity);

        return toDomain(savedEntity);
    }

    @Override
    public Optional<OptimizationWave> findById(Long id) {
        return jpaRepository.findById(id)
                .map(this::toDomain);
    }

    @Override
    public boolean existsByOrderId(Long orderId) {
        return jpaRepository.existsByOrderIdsContaining(orderId);
    }
    @Override
    public List<OptimizationWave> findAll() {
        return jpaRepository.findAll()
                .stream()
                .map(this::toDomain)
                .toList();
    }

    private OptimizationWave toDomain(OptimizationWaveEntity entity) {
        return new OptimizationWave(
                entity.getId(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getOrderIds()
        );
    }
}
