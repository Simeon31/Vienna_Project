package com.warehouseoptimizer.warehouse_optimization_app.modules.product.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

interface ProductJpaRepository extends JpaRepository<ProductEntity, Long>, JpaSpecificationExecutor<ProductEntity> {

    Optional<ProductEntity> findBySku(String sku);

    long countByActive(boolean active);

    @Query("select distinct product.category from ProductEntity product "
            + "where product.category is not null order by product.category")
    List<String> findDistinctCategories();
}