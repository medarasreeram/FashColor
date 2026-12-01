package com.fashcolor.dto;

import com.fashcolor.model.CartItem;
import com.fashcolor.model.Product;
import com.fashcolor.model.ProductImage;
import com.fashcolor.model.ProductVariant;

public class CartDisplayItem {

    private CartItem cartItem;
    private Product product;
    private ProductImage primaryImage;
    private ProductVariant variant;

    public CartItem getCartItem() {
        return cartItem;
    }

    public void setCartItem(CartItem cartItem) {
        this.cartItem = cartItem;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public ProductImage getPrimaryImage() {
        return primaryImage;
    }

    public void setPrimaryImage(ProductImage primaryImage) {
        this.primaryImage = primaryImage;
    }

    public ProductVariant getVariant() {
        return variant;
    }

    public void setVariant(ProductVariant variant) {
        this.variant = variant;
    }
}