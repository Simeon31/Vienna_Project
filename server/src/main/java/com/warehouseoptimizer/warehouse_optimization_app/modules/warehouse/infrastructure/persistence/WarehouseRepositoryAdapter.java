package com.warehouseoptimizer.warehouse_optimization_app.modules.warehouse.infrastructure.persistence;

import com.warehouseoptimizer.warehouse_optimization_app.modules.warehouse.application.ports.out.WarehouseRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.warehouse.domain.Warehouse;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import com.warehouseoptimizer.warehouse_optimization_app.shared.PageResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class WarehouseRepositoryAdapter implements WarehouseRepository {

    private final WarehouseJpaRepository jpaRepository;

    public WarehouseRepositoryAdapter(WarehouseJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Warehouse save(Warehouse warehouse) {
        WarehouseEntity entity = toEntity(warehouse);
        WarehouseEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Warehouse> findAll() {
        return jpaRepository.findAll(Sort.by("id")).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<Warehouse> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Warehouse> findByIdForUpdate(Long id) {
        return jpaRepository.findByIdForUpdate(id).map(this::toDomain);
    }

    @Override
    public PageResult<Warehouse> search(String search, Boolean active, int page, int size) {
        // Only the conditions the caller actually set end up in the query
        List<Specification<WarehouseEntity>> conditions = new ArrayList<>();
        if (!search.isEmpty()) {
            conditions.add(nameOrAddressContains(search));
        }
        if (active != null) {
            conditions.add(hasActive(active));
        }

        Page<WarehouseEntity> result = jpaRepository.findAll(
                Specification.allOf(conditions),
                PageRequest.of(page, size, Sort.by("id")));

        List<Warehouse> warehouses = result.getContent().stream().map(this::toDomain).toList();
        return new PageResult<>(warehouses, page, size, result.getTotalElements());
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }

    @Override
    public long countActive() {
        return jpaRepository.countByActive(true);
    }

    private static Specification<WarehouseEntity> nameOrAddressContains(String search) {
        String pattern = "%" + search.toLowerCase() + "%";
        return (root, query, builder) -> builder.or(
                builder.like(builder.lower(root.get("name")), pattern),
                builder.like(builder.lower(root.get("address")), pattern));
    }

    private static Specification<WarehouseEntity> hasActive(boolean active) {
        return (root, query, builder) -> builder.equal(root.get("active"), active);
    }

    private WarehouseEntity toEntity(Warehouse warehouse) {
        WarehouseEntity entity = new WarehouseEntity(
                warehouse.name(),
                warehouse.address(),
                warehouse.latitude(),
                warehouse.longitude(),
                warehouse.capacity(),
                warehouse.active());
        if(warehouse.id() != null) {
            entity.setId(warehouse.id());
        }
        return entity;
    }

    private Warehouse toDomain(WarehouseEntity entity) {
        return new Warehouse(
                entity.getId(),
                entity.getName(),
                entity.getAddress(),
                entity.getLatitude(),
                entity.getLongitude(),
                entity.getCapacity(),
                entity.isActive());
    }
}