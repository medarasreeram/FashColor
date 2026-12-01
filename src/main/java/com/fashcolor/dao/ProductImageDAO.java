
package com.fashcolor.dao;

import java.util.List;

import com.fashcolor.model.ProductImage;

public interface ProductImageDAO {

    // Add an image to a product
    boolean addProductImage(ProductImage productImage);

    // Find an image using its ID
    ProductImage getProductImageById(int imageId);

    // Get all images belonging to a product
    List<ProductImage> getImagesByProductId(int productId);

    // Get the primary image of a product
    ProductImage getPrimaryImage(int productId);

    // Get all product images
    List<ProductImage> getAllProductImages();

    // Update image details
    boolean updateProductImage(ProductImage productImage);

    // Set an image as the primary image
    boolean setPrimaryImage(int productId, int imageId);

    // Check whether an image belongs to a product
    boolean imageBelongsToProduct(int productId, int imageId);

    // Delete an image using its ID
    boolean deleteProductImage(int imageId);

    // Delete all images belonging to a product
    boolean deleteImagesByProductId(int productId);

    // Count images belonging to a product
    int getImageCountByProductId(int productId);
}
