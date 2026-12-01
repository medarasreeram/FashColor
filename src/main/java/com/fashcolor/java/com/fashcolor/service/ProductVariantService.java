
package com.fashcolor.service;

import java.util.List;

import com.fashcolor.dao.ProductVariantDAO;
import com.fashcolor.dao.impl.ProductVariantDAOImpl;
import com.fashcolor.model.ProductVariant;

public class ProductVariantService {

    private final ProductVariantDAO productVariantDAO;

    public ProductVariantService() {
        this.productVariantDAO = new ProductVariantDAOImpl();
    }

    public ProductVariantService(ProductVariantDAO productVariantDAO) {

        if (productVariantDAO == null) {
            throw new IllegalArgumentException(
                    "ProductVariantDAO cannot be null.");
        }

        this.productVariantDAO = productVariantDAO;
    }

    public boolean addVariant(ProductVariant variant) {

        validateVariant(variant);

        return productVariantDAO.addVariant(variant);
    }

    public ProductVariant getVariantById(int variantId) {

        if (variantId <= 0) {
            return null;
        }

        return productVariantDAO.getVariantById(variantId);
    }

    public List<ProductVariant> getVariantsByProductId(int productId) {

        if (productId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid product ID.");
        }

        return productVariantDAO.getVariantsByProductId(productId);
    }

    public List<ProductVariant> getAllVariants() {

        return productVariantDAO.getAllVariants();
    }

    public boolean updateVariant(ProductVariant variant) {

        validateVariant(variant);

        if (variant.getVariantId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid variant ID.");
        }

        return productVariantDAO.updateVariant(variant);
    }

    public boolean updateVariantStock(int variantId, int stockQuantity) {

        if (variantId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid variant ID.");
        }

        if (stockQuantity < 0) {
            throw new IllegalArgumentException(
                    "Stock quantity cannot be negative.");
        }

        return productVariantDAO.updateVariantStockAndProductTotal(
                variantId, stockQuantity);
    }

    public boolean deleteVariant(int variantId) {

        if (variantId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid variant ID.");
        }

        return productVariantDAO.deleteVariant(variantId);
    }

    public boolean deleteVariantsByProductId(int productId) {

        if (productId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid product ID.");
        }

        return productVariantDAO.deleteVariantsByProductId(productId);
    }

    public boolean variantExists(int variantId) {

        if (variantId <= 0) {
            return false;
        }

        return productVariantDAO.variantExists(variantId);
    }

    public boolean variantBelongsToProduct(
            int variantId, int productId) {

        if (variantId <= 0 || productId <= 0) {
            return false;
        }

        return productVariantDAO.variantBelongsToProduct(
                variantId, productId);
    }

    public int getTotalVariantCount() {

        return productVariantDAO.getTotalVariantCount();
    }

    private void validateVariant(ProductVariant variant) {

        if (variant == null) {
            throw new IllegalArgumentException(
                    "Product variant cannot be null.");
        }

        if (variant.getProductId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid product ID.");
        }

        if (variant.getSize() == null
                || variant.getSize().isBlank()) {
            throw new IllegalArgumentException(
                    "Variant size is required.");
        }

        if (variant.getColor() == null
                || variant.getColor().isBlank()) {
            throw new IllegalArgumentException(
                    "Variant color is required.");
        }

        if (variant.getStockQuantity() < 0) {
            throw new IllegalArgumentException(
                    "Stock quantity cannot be negative.");
        }
    }
}
