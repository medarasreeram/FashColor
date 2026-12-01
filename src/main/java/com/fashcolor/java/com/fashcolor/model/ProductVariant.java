
package com.fashcolor.model;

import java.time.LocalDateTime;

public class ProductVariant {

    private int variantId;
    private int productId;
    private String size;
    private String color;
    private int stockQuantity;
    private String sku;
    private LocalDateTime createdAt;

    public ProductVariant() {
    }

    public ProductVariant(int variantId, int productId, String size,
                          String color, int stockQuantity, String sku,
                          LocalDateTime createdAt) {
        this.variantId = variantId;
        this.productId = productId;
        this.size = size;
        this.color = color;
        this.stockQuantity = stockQuantity;
        this.sku = sku;
        this.createdAt = createdAt;
    }

    public int getVariantId() {
        return variantId;
    }

    public void setVariantId(int variantId) {
        this.variantId = variantId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "ProductVariant{" +
                "variantId=" + variantId +
                ", productId=" + productId +
                ", size='" + size + '\'' +
                ", color='" + color + '\'' +
                ", stockQuantity=" + stockQuantity +
                ", sku='" + sku + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
