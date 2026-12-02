package com.warehouseoptimizer.warehouse_optimization_app.modules.product.application.ports.in;

import com.warehouseoptimizer.warehouse_optimization_app.modules.product.domain.Product;
import com.warehouseoptimizer.warehouse_optimization_app.modules.product.domain.ProductStats;
import com.warehouseoptimizer.warehouse_optimization_app.shared.PageResult;

import java.util.List;

/** Input port: what the product management use case offers. */
public interface ManageProductUseCase {

    Product createProduct(String sku, String name, String category,
                          double lengthCm, double widthCm, double heightCm, double weightKg);

    List<Product> getAllProducts();

    Product getProductById(Long id);

    Product updateProduct(Long id, String sku, String name, String category,
                          double lengthCm, double widthCm, double heightCm, double weightKg);

    Product activateProduct(Long id);

    Product deactivateProduct(Long id);

    /** Products whose SKU or name contains the search text, optionally filtered by status and category. */
    PageResult<Product> searchProducts(String search, Boolean active, String category, int page, int size);

    ProductStats getProductStats();

    /** All categories in use, sorted alphabetically. */
    List<String> getCategories();
}