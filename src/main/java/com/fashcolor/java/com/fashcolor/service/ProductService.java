
package com.fashcolor.service;

import java.math.BigDecimal;
import java.util.List;

import com.fashcolor.dao.ProductDAO;
import com.fashcolor.dao.ProductImageDAO;
import com.fashcolor.dao.impl.ProductDAOImpl;
import com.fashcolor.dao.impl.ProductImageDAOImpl;
import com.fashcolor.model.Product;
import com.fashcolor.model.ProductImage;

public class ProductService {

    private final ProductDAO productDAO;
    private final ProductImageDAO productImageDAO;

    // Default constructor
    public ProductService() {
        this.productDAO = new ProductDAOImpl();
        this.productImageDAO = new ProductImageDAOImpl();
    }

    // Constructor for dependency injection
    public ProductService(ProductDAO productDAO) {
        this.productDAO = productDAO;
        this.productImageDAO = new ProductImageDAOImpl();
    }

    // Constructor for dependency injection of both DAOs
    public ProductService(
            ProductDAO productDAO,
            ProductImageDAO productImageDAO) {

        this.productDAO = productDAO;
        this.productImageDAO = productImageDAO;
    }

    // Attach primary images to a list of products
    private List<Product> attachPrimaryImages(List<Product> products) {

        if (products == null) {
            return products;
        }

        for (Product product : products) {

            if (product == null) {
                continue;
            }

            ProductImage primaryImage =
                    productImageDAO.getPrimaryImage(
                            product.getProductId());

            if (primaryImage != null) {
                product.setImageUrl(primaryImage.getImageUrl());
            }
        }

        return products;
    }

    // Attach primary image to a single product
    private Product attachPrimaryImage(Product product) {

        if (product == null) {
            return null;
        }

        ProductImage primaryImage =
                productImageDAO.getPrimaryImage(
                        product.getProductId());

        if (primaryImage != null) {
            product.setImageUrl(primaryImage.getImageUrl());
        }

        return product;
    }

    // Add a new product
    public boolean addProduct(Product product) {

        validateProduct(product);

        if (skuExists(product.getSku())) {
            throw new IllegalArgumentException(
                    "Product SKU already exists.");
        }

        return productDAO.addProduct(product);
    }

    // Get product by ID
    public Product getProductById(int productId) {

        validateProductId(productId);

        return attachPrimaryImage(
                productDAO.getProductById(productId));
    }

    // Get product by SKU
    public Product getProductBySKU(String sku) {

        validateRequiredText(sku, "SKU");

        return attachPrimaryImage(
                productDAO.getProductBySKU(sku.trim()));
    }

    // Get all products
    public List<Product> getAllProducts() {

        return attachPrimaryImages(
                productDAO.getAllProducts());
    }

    // Get active products
    public List<Product> getActiveProducts() {

        List<Product> products = productDAO.getActiveProducts();

        if (products != null) {

            for (Product product : products) {

                ProductImage image =
                        productImageDAO.getPrimaryImage(
                                product.getProductId());

               

                if (image != null) {
                    product.setImageUrl(image.getImageUrl());
                }
            }
        }

        return products;
    }

    // Get products by category
    public List<Product> getProductsByCategory(int categoryId) {

        if (categoryId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid category ID.");
        }

        return attachPrimaryImages(
                productDAO.getProductsByCategory(categoryId));
    }

    // Get products by brand
    public List<Product> getProductsByBrand(String brand) {

        validateRequiredText(brand, "Brand");

        return attachPrimaryImages(
                productDAO.getProductsByBrand(brand.trim()));
    }

    // Search products
    public List<Product> searchProducts(String keyword) {

        validateRequiredText(keyword, "Search keyword");

        return attachPrimaryImages(
                productDAO.searchProducts(keyword.trim()));
    }

    // Filter products
    public List<Product> filterProducts(
            String keyword,
            Integer categoryId,
            String brand,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStock,
            String sortBy,
            String sortDirection,
            int pageNumber,
            int pageSize) {

        validatePriceRange(minPrice, maxPrice);

        if (categoryId != null && categoryId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid category ID.");
        }

        if (pageNumber < 1) {
            throw new IllegalArgumentException(
                    "Page number must be at least 1.");
        }

        if (pageSize < 1) {
            throw new IllegalArgumentException(
                    "Page size must be at least 1.");
        }

        if (sortDirection != null &&
                !sortDirection.equalsIgnoreCase("ASC") &&
                !sortDirection.equalsIgnoreCase("DESC")) {

            throw new IllegalArgumentException(
                    "Invalid sort direction.");
        }

        List<Product> products = productDAO.filterProducts(
                keyword == null ? null : keyword.trim(),
                categoryId,
                brand == null ? null : brand.trim(),
                minPrice,
                maxPrice,
                inStock,
                sortBy,
                sortDirection,
                pageNumber,
                pageSize
        );

        return attachPrimaryImages(products);
    }

    // Get products by price range
    public List<Product> getProductsByPriceRange(
            BigDecimal minPrice,
            BigDecimal maxPrice) {

        validatePriceRange(minPrice, maxPrice);

        return attachPrimaryImages(
                productDAO.getProductsByPriceRange(
                        minPrice, maxPrice));
    }

    // Get products in stock
    public List<Product> getInStockProducts() {

        return attachPrimaryImages(
                productDAO.getInStockProducts());
    }

    // Get products out of stock
    public List<Product> getOutOfStockProducts() {

        return attachPrimaryImages(
                productDAO.getOutOfStockProducts());
    }

    // Update product
    public boolean updateProduct(Product product) {

        validateProduct(product);

        if (product.getProductId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid product ID.");
        }

        if (skuExistsForOtherProduct(
                product.getSku(), product.getProductId())) {

            throw new IllegalArgumentException(
                    "Another product already uses this SKU.");
        }

        return productDAO.updateProduct(product);
    }

    // Update stock quantity
    public boolean updateStock(int productId, int quantity) {

        validateProductId(productId);

        if (quantity < 0) {
            throw new IllegalArgumentException(
                    "Stock quantity cannot be negative.");
        }

        return productDAO.updateStock(productId, quantity);
    }

    // Increase or decrease stock
    public boolean changeStock(
            int productId, int quantityChange) {

        validateProductId(productId);

        return productDAO.changeStock(
                productId, quantityChange);
    }

    // Update product status
    public boolean updateProductStatus(
            int productId, boolean active) {

        validateProductId(productId);

        return productDAO.updateProductStatus(
                productId, active);
    }

    // Check SKU
    public boolean skuExists(String sku) {

        validateRequiredText(sku, "SKU");

        return productDAO.skuExists(sku.trim());
    }

    // Check duplicate SKU excluding current product
    public boolean skuExistsForOtherProduct(
            String sku, int productId) {

        validateRequiredText(sku, "SKU");
        validateProductId(productId);

        return productDAO.skuExistsForOtherProduct(
                sku.trim(), productId);
    }

    // Get total product count
    public int getTotalProductCount() {

        return productDAO.getTotalProductCount();
    }

    // Get filtered product count
    public int getFilteredProductCount(
            String keyword,
            Integer categoryId,
            String brand,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStock) {

        validatePriceRange(minPrice, maxPrice);

        if (categoryId != null && categoryId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid category ID.");
        }

        return productDAO.getFilteredProductCount(
                keyword == null ? null : keyword.trim(),
                categoryId,
                brand == null ? null : brand.trim(),
                minPrice,
                maxPrice,
                inStock
        );
    }

    // Get all brands
    public List<String> getAllBrands() {

        return productDAO.getAllBrands();
    }

    // Get minimum product price
    public BigDecimal getMinimumProductPrice() {

        return productDAO.getMinimumProductPrice();
    }

    // Get maximum product price
    public BigDecimal getMaximumProductPrice() {

        return productDAO.getMaximumProductPrice();
    }

    // Delete product
    public boolean deleteProduct(int productId) {

        validateProductId(productId);

        return productDAO.deleteProduct(productId);
    }

    // Validate product details
    private void validateProduct(Product product) {

        if (product == null) {
            throw new IllegalArgumentException(
                    "Product cannot be null.");
        }

        if (product.getProductName() == null ||
                product.getProductName().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Product name is required.");
        }

        if (product.getCategoryId() <= 0) {
            throw new IllegalArgumentException(
                    "Valid category is required.");
        }

        if (product.getPrice() == null ||
                product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Product price must be greater than zero.");
        }

        if (product.getStockQuantity() < 0) {
            throw new IllegalArgumentException(
                    "Stock quantity cannot be negative.");
        }

        validateRequiredText(product.getSku(), "SKU");
    }

    // Validate product ID
    private void validateProductId(int productId) {

        if (productId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid product ID.");
        }
    }

    // Validate required text
    private void validateRequiredText(
            String value, String fieldName) {

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    fieldName + " is required.");
        }
    }

    // Validate price range
    private void validatePriceRange(
            BigDecimal minPrice,
            BigDecimal maxPrice) {

        if (minPrice != null &&
                minPrice.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Minimum price cannot be negative.");
        }

        if (maxPrice != null &&
                maxPrice.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Maximum price cannot be negative.");
        }

        if (minPrice != null && maxPrice != null &&
                minPrice.compareTo(maxPrice) > 0) {

            throw new IllegalArgumentException(
                    "Minimum price cannot exceed maximum price.");
        }
    }
}
