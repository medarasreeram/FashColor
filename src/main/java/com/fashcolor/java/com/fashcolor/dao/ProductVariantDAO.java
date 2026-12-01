
package com.fashcolor.dao;

import java.util.List;

import com.fashcolor.model.ProductVariant;

public interface ProductVariantDAO {

    boolean addVariant(ProductVariant variant);

    ProductVariant getVariantById(int variantId);

    List<ProductVariant> getVariantsByProductId(int productId);

    List<ProductVariant> getAllVariants();

    boolean updateVariant(ProductVariant variant);

    boolean updateVariantStock(int variantId, int stockQuantity);

    // Update variant stock and synchronize parent product stock.
    boolean updateVariantStockAndProductTotal(
            int variantId, int stockQuantity);

    boolean deleteVariant(int variantId);

    boolean deleteVariantsByProductId(int productId);

    boolean variantExists(int variantId);

    boolean variantBelongsToProduct(int variantId, int productId);

    int getTotalVariantCount();
}
