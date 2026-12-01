
package com.fashcolor.dao;

import java.math.BigDecimal;
import java.util.List;

import com.fashcolor.model.CartItem;

public interface CartItemDAO {

    // Add a product variant to the cart
    boolean addCartItem(CartItem cartItem);

    // Find a cart item using its ID
    CartItem getCartItemById(int cartItemId);

    // Get all items belonging to a cart
    List<CartItem> getCartItemsByCartId(int cartId);

    // Find a product inside a cart
    CartItem getCartItemByProductId(int cartId, int productId);

    // Find a specific product variant inside a cart
    CartItem getCartItemByVariantId(
            int cartId, int productId, int variantId);

    // Update the quantity of a cart item
    boolean updateCartItemQuantity(int cartItemId, int quantity);

    // Update complete cart item information
    boolean updateCartItem(CartItem cartItem);

    // Check whether a product exists in a cart
    boolean cartItemExists(int cartId, int productId);

    // Check whether a specific product variant exists in a cart
    boolean cartVariantExists(
            int cartId, int productId, int variantId);

    // Increase the quantity of a cart item
    boolean increaseQuantity(int cartItemId, int quantity);

    // Decrease the quantity of a cart item
    boolean decreaseQuantity(int cartItemId, int quantity);

    // Remove one item from the cart
    boolean removeCartItem(int cartItemId);

    // Remove all variants of a particular product
    boolean removeProductFromCart(int cartId, int productId);

    // Remove a specific product variant
    boolean removeVariantFromCart(
            int cartId, int productId, int variantId);

    // Remove all items from a cart
    boolean clearCart(int cartId);

    // Count the number of different cart rows
    int getCartItemCount(int cartId);

    // Calculate the total quantity of products in a cart
    int getTotalItemQuantity(int cartId);

    // Calculate the total price of a cart
    BigDecimal getCartTotal(int cartId);
}
