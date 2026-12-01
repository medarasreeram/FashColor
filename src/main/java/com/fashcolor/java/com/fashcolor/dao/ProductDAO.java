
package com.fashcolor.dao;

import java.math.BigDecimal;
import java.util.List;

import com.fashcolor.model.Product;

public interface ProductDAO {

    // Add a new product
    boolean addProduct(Product product);

    // Find a product using its ID
    Product getProductById(int productId);

    // Find a product using its SKU
    Product getProductBySKU(String sku);

    // Get all products
    List<Product> getAllProducts();

    // Get only active products
    List<Product> getActiveProducts();

    // Get products belonging to a category
    List<Product> getProductsByCategory(int categoryId);

    // Get products belonging to a brand
    List<Product> getProductsByBrand(String brand);

    // Search products using a keyword
    List<Product> searchProducts(String keyword);

    // Filter products using multiple conditions
    List<Product> filterProducts(
            String keyword,
            Integer categoryId,
            String brand,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStock,
            String sortBy,
            String sortDirection,
            int pageNumber,
            int pageSize
    );

    // Get products within a price range
    List<Product> getProductsByPriceRange(
            BigDecimal minPrice,
            BigDecimal maxPrice
    );

    // Get products that are currently in stock
    List<Product> getInStockProducts();

    // Get products that are out of stock
    List<Product> getOutOfStockProducts();

    // Update product details
    boolean updateProduct(Product product);

    // Update product stock quantity
    boolean updateStock(int productId, int quantity);

    // Increase or decrease stock quantity
    boolean changeStock(int productId, int quantityChange);

    // Activate or deactivate a product
    boolean updateProductStatus(int productId, boolean active);

    // Check whether a SKU already exists
    boolean skuExists(String sku);

    // Check duplicate SKU while excluding the current product
    boolean skuExistsForOtherProduct(String sku, int productId);

    // Count all products
    int getTotalProductCount();

    // Count products matching the filters
    int getFilteredProductCount(
            String keyword,
            Integer categoryId,
            String brand,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStock
    );

    // Get all available brand names
    List<String> getAllBrands();

    // Get minimum and maximum product prices
    BigDecimal getMinimumProductPrice();

    BigDecimal getMaximumProductPrice();

    // Delete a product
    boolean deleteProduct(int productId);
}
