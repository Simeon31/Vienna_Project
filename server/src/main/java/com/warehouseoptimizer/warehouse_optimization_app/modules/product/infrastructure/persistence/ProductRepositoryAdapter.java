package com.warehouseoptimizer.warehouse_optimization_app.modules.product.infrastructure.persistence;

import com.warehouseoptimizer.warehouse_optimization_app.modules.product.application.ports.out.ProductRepository;
import com.warehouseoptimizer.warehouse_optimization_app.modules.product.domain.Product;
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
public class ProductRepositoryAdapter implements ProductRepository {

    private final ProductJpaRepository jpaRepository;

    public ProductRepositoryAdapter(ProductJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Product save(Product product) {
        ProductEntity saved = jpaRepository.save(toEntity(product));
        return toDomain(saved);
    }

    @Override
    public List<Product> findAll() {
        return jpaRepository.findAll(Sort.by("id")).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<Product> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Product> findBySku(String sku) {
        return jpaRepository.findBySku(sku).map(this::toDomain);
    }

    @Override
    public PageResult<Product> search(String search, Boolean active, String category, int page, int size) {
        // Only the conditions the caller actually set end up in the query
        List<Specification<ProductEntity>> conditions = new ArrayList<>();
        if (!search.isEmpty()) {
            conditions.add(skuOrNameContains(search));
        }
        if (active != null) {
            conditions.add(hasActive(active));
        }
        if (category != null) {
            conditions.add(hasCategory(category));
        }

        Page<ProductEntity> result = jpaRepository.findAll(
                Specification.allOf(conditions),
                PageRequest.of(page, size, Sort.by("id")));

        List<Product> products = result.getContent().stream().map(this::toDomain).toList();
        return new PageResult<>(products, page, size, result.getTotalElements());
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }

    @Override
    public long countActive() {
        return jpaRepository.countByActive(true);
    }

    @Override
    public List<String> findCategories() {
        return jpaRepository.findDistinctCategories();
    }

    private static Specification<ProductEntity> skuOrNameContains(String search) {
        String pattern = "%" + search.toLowerCase() + "%";
        return (root, query, builder) -> builder.or(
                builder.like(builder.lower(root.get("sku")), pattern),
                builder.like(builder.lower(root.get("name")), pattern));
    }

    private static Specification<ProductEntity> hasActive(boolean active) {
        return (root, query, builder) -> builder.equal(root.get("active"), active);
    }

    private static Specification<ProductEntity> hasCategory(String category) {
        return (root, query, builder) -> builder.equal(root.get("category"), category);
    }

    private ProductEntity toEntity(Product product) {
        ProductEntity entity = new ProductEntity(
                product.sku(),
                product.name(),
                product.category(),
                product.lengthCm(),
                product.widthCm(),
                product.heightCm(),
                product.weightKg(),
                product.active());
        if(product.id() != null) {
            entity.setId(product.id());
        }
        return entity;
    }

    private Product toDomain(ProductEntity entity) {
        return new Product(
                entity.getId(),
                entity.getSku(),
                entity.getName(),
                entity.getCategory(),
                entity.getLengthCm(),
                entity.getWidthCm(),
                entity.getHeightCm(),
                entity.getWeightKg(),
                entity.isActive());
    }
}
