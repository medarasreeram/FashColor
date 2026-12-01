
package com.fashcolor.service;

import java.util.List;
import java.util.Objects;

import com.fashcolor.dao.ProductImageDAO;
import com.fashcolor.dao.impl.ProductImageDAOImpl;
import com.fashcolor.model.ProductImage;

public class ProductImageService {

    private final ProductImageDAO productImageDAO;

    // Default constructor
    public ProductImageService() {
        this.productImageDAO = new ProductImageDAOImpl();
    }

    // Constructor for dependency injection
    public ProductImageService(ProductImageDAO productImageDAO) {
        this.productImageDAO = Objects.requireNonNull(
                productImageDAO,
                "ProductImageDAO cannot be null."
        );
    }

    // Add an image to a product
    public boolean addProductImage(ProductImage productImage) {
        validateProductImage(productImage);
        return productImageDAO.addProductImage(productImage);
    }

    // Get image by ID
    public ProductImage getProductImageById(int imageId) {
        validateImageId(imageId);
        return productImageDAO.getProductImageById(imageId);
    }

    // Get all images belonging to a product
    public List<ProductImage> getImagesByProductId(int productId) {
        validateProductId(productId);
        return productImageDAO.getImagesByProductId(productId);
    }

    // Get primary image of a product
    public ProductImage getPrimaryImage(int productId) {
        validateProductId(productId);
        return productImageDAO.getPrimaryImage(productId);
    }

    // Get all product images
    public List<ProductImage> getAllProductImages() {
        return productImageDAO.getAllProductImages();
    }

    // Update image details
    public boolean updateProductImage(ProductImage productImage) {
        validateProductImage(productImage);

        if (productImage.getImageId() <= 0) {
            throw new IllegalArgumentException("Invalid image ID.");
        }

        return productImageDAO.updateProductImage(productImage);
    }

    // Set an image as the primary image
    public boolean setPrimaryImage(int productId, int imageId) {
        validateProductId(productId);
        validateImageId(imageId);

        if (!productImageDAO.imageBelongsToProduct(productId, imageId)) {
            throw new IllegalArgumentException(
                    "The selected image does not belong to this product."
            );
        }

        return productImageDAO.setPrimaryImage(productId, imageId);
    }

    // Check whether an image belongs to a product
    public boolean imageBelongsToProduct(int productId, int imageId) {
        validateProductId(productId);
        validateImageId(imageId);

        return productImageDAO.imageBelongsToProduct(productId, imageId);
    }

    // Delete an image using its ID
    public boolean deleteProductImage(int imageId) {
        validateImageId(imageId);
        return productImageDAO.deleteProductImage(imageId);
    }

    // Delete all images belonging to a product
    public boolean deleteImagesByProductId(int productId) {
        validateProductId(productId);
        return productImageDAO.deleteImagesByProductId(productId);
    }

    // Count images belonging to a product
    public int getImageCountByProductId(int productId) {
        validateProductId(productId);
        return productImageDAO.getImageCountByProductId(productId);
    }

    // Validate product image details
    private void validateProductImage(ProductImage productImage) {
        if (productImage == null) {
            throw new IllegalArgumentException(
                    "Product image cannot be null."
            );
        }

        if (productImage.getProductId() <= 0) {
            throw new IllegalArgumentException("Invalid product ID.");
        }

        if (productImage.getImageUrl() == null ||
                productImage.getImageUrl().trim().isEmpty()) {
            throw new IllegalArgumentException("Image URL is required.");
        }
    }

    // Validate product ID
    private void validateProductId(int productId) {
        if (productId <= 0) {
            throw new IllegalArgumentException("Invalid product ID.");
        }
    }

    // Validate image ID
    private void validateImageId(int imageId) {
        if (imageId <= 0) {
            throw new IllegalArgumentException("Invalid image ID.");
        }
    }
}
