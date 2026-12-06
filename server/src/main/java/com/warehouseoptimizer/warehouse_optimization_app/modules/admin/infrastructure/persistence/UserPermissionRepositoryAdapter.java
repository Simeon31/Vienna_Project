package com.warehouseoptimizer.warehouse_optimization_app.modules.admin.infrastructure.persistence;

import com.warehouseoptimizer.warehouse_optimization_app.modules.admin.application.ports.out.UserPermissionRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public class UserPermissionRepositoryAdapter implements UserPermissionRepository {

    private final UserPermissionJpaRepository userPermissionJpaRepository;
<<<<<<< HEAD

    public UserPermissionRepositoryAdapter(
            UserPermissionJpaRepository userPermissionJpaRepository
    ) {
        this.userPermissionJpaRepository = userPermissionJpaRepository;
=======
    private final PermissionJpaRepository permissionJpaRepository;

    public UserPermissionRepositoryAdapter(
            UserPermissionJpaRepository userPermissionJpaRepository,
            PermissionJpaRepository permissionJpaRepository
    ) {
        this.userPermissionJpaRepository = userPermissionJpaRepository;
        this.permissionJpaRepository = permissionJpaRepository;
>>>>>>> 3d9abfa98ca21c41937c26d1569e9f61e5b306ac
    }

    @Override
    @Transactional
    public void replacePermissions(Integer userId, List<Integer> permissionIds) {

        userPermissionJpaRepository.deleteByUserId(userId);

        for (Integer permissionId : permissionIds) {
            UserPermissionEntity entity = new UserPermissionEntity(userId, permissionId);
            userPermissionJpaRepository.save(entity);
        }
    }
<<<<<<< HEAD
=======

    @Override
    public List<String> findPermissionNames(Integer userId) {
        List<Integer> permissionIds = userPermissionJpaRepository.findByUserId(userId).stream()
                .map(UserPermissionEntity::getPermissionId)
                .toList();

        return permissionJpaRepository.findAllById(permissionIds).stream()
                .map(PermissionEntity::getName)
                .sorted()
                .toList();
    }
>>>>>>> 3d9abfa98ca21c41937c26d1569e9f61e5b306ac
}