package com.warehouseoptimizer.warehouse_optimization_app.modules.admin.infrastructure.persistence;

import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out.UserWarehouseRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public class UserWarehouseRepositoryAdapter implements UserWarehouseRepository {

    private final UserWarehouseJpaRepository userWarehouseJpaRepository;

    public UserWarehouseRepositoryAdapter(UserWarehouseJpaRepository userWarehouseJpaRepository) {
        this.userWarehouseJpaRepository = userWarehouseJpaRepository;
    }

    @Override
    @Transactional
    public void replaceWarehouses(Integer userId, List<Long> warehouseIds) {

        userWarehouseJpaRepository.deleteByUserId(userId);
        userWarehouseJpaRepository.flush();

        for (Long warehouseId : warehouseIds) {
            UserWarehouseEntity entity = new UserWarehouseEntity(userId, warehouseId);
            userWarehouseJpaRepository.save(entity);
        }
    }

    @Override
    public List<Long> findWarehouseIds(Integer userId) {
        return userWarehouseJpaRepository.findByUserId(userId).stream()
                .map(UserWarehouseEntity::getWarehouseId)
                .toList();
    }

    @Override
    public boolean warehouseExists(Long warehouseId) {
        return userWarehouseJpaRepository.countWarehouses(warehouseId) > 0;
    }

    @Override
    public boolean isWarehouseActive(Long warehouseId) {
        return userWarehouseJpaRepository.countActiveWarehouses(warehouseId) > 0;
    }
}