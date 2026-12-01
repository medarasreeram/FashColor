
package com.fashcolor.service;

import java.math.BigDecimal;
import java.util.List;

import com.fashcolor.dao.CartItemDAO;
import com.fashcolor.dao.impl.CartItemDAOImpl;
import com.fashcolor.model.CartItem;

public class CartItemService {

    private final CartItemDAO cartItemDAO;

    // Default constructor
    public CartItemService() {
        this.cartItemDAO = new CartItemDAOImpl();
    }

    // Constructor for dependency injection
    public CartItemService(CartItemDAO cartItemDAO) {

        if (cartItemDAO == null) {
            throw new IllegalArgumentException(
                    "Cart item DAO cannot be null.");
        }

        this.cartItemDAO = cartItemDAO;
    }

    // Add a product variant to the cart
    public boolean addCartItem(CartItem cartItem) {

        validateCartItem(cartItem);

        int variantId = cartItem.getVariantId();

        if (variantId > 0 &&
                cartItemDAO.cartVariantExists(
                        cartItem.getCartId(),
                        cartItem.getProductId(),
                        variantId)) {

            throw new IllegalArgumentException(
                    "This product variant already exists in the cart. Update its quantity instead.");
        }

        return cartItemDAO.addCartItem(cartItem);
    }

    // Get cart item by ID
    public CartItem getCartItemById(int cartItemId) {

        validateCartItemId(cartItemId);

        return cartItemDAO.getCartItemById(cartItemId);
    }

    // Get all items belonging to a cart
    public List<CartItem> getCartItemsByCartId(int cartId) {

        validateCartId(cartId);

        return cartItemDAO.getCartItemsByCartId(cartId);
    }

    // Find a particular product inside a cart
    public CartItem getCartItemByProductId(int cartId, int productId) {

        validateCartId(cartId);
        validateProductId(productId);

        return cartItemDAO.getCartItemByProductId(cartId, productId);
    }

    // Find a specific product variant inside a cart
    public CartItem getCartItemByVariantId(
            int cartId, int productId, int variantId) {

        validateCartId(cartId);
        validateProductId(productId);
        validateVariantId(variantId);

        return cartItemDAO.getCartItemByVariantId(
                cartId, productId, variantId);
    }

    // Update the quantity of a cart item
    public boolean updateCartItemQuantity(int cartItemId, int quantity) {

        validateCartItemId(cartItemId);
        validateQuantity(quantity);

        return cartItemDAO.updateCartItemQuantity(
                cartItemId, quantity);
    }

    // Update complete cart item information
    public boolean updateCartItem(CartItem cartItem) {

        validateCartItem(cartItem);

        if (cartItem.getCartItemId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid cart item ID.");
        }

        return cartItemDAO.updateCartItem(cartItem);
    }

    // Check whether a product already exists in a cart
    public boolean cartItemExists(int cartId, int productId) {

        validateCartId(cartId);
        validateProductId(productId);

        return cartItemDAO.cartItemExists(cartId, productId);
    }

    // Check whether a specific product variant exists in a cart
    public boolean cartVariantExists(
            int cartId, int productId, int variantId) {

        validateCartId(cartId);
        validateProductId(productId);
        validateVariantId(variantId);

        return cartItemDAO.cartVariantExists(
                cartId, productId, variantId);
    }

    // Increase the quantity of a cart item
    public boolean increaseQuantity(int cartItemId, int quantity) {

        validateCartItemId(cartItemId);
        validatePositiveQuantity(quantity);

        return cartItemDAO.increaseQuantity(
                cartItemId, quantity);
    }

    // Decrease the quantity of a cart item
    public boolean decreaseQuantity(int cartItemId, int quantity) {

        validateCartItemId(cartItemId);
        validatePositiveQuantity(quantity);

        return cartItemDAO.decreaseQuantity(
                cartItemId, quantity);
    }

    // Remove one item from the cart
    public boolean removeCartItem(int cartItemId) {

        validateCartItemId(cartItemId);

        return cartItemDAO.removeCartItem(cartItemId);
    }

    // Remove all variants of a particular product
    public boolean removeProductFromCart(int cartId, int productId) {

        validateCartId(cartId);
        validateProductId(productId);

        return cartItemDAO.removeProductFromCart(
                cartId, productId);
    }

    // Remove a specific product variant from the cart
    public boolean removeVariantFromCart(
            int cartId, int productId, int variantId) {

        validateCartId(cartId);
        validateProductId(productId);
        validateVariantId(variantId);

        return cartItemDAO.removeVariantFromCart(
                cartId, productId, variantId);
    }

    // Remove all items from a cart
    public boolean clearCart(int cartId) {

        validateCartId(cartId);

        return cartItemDAO.clearCart(cartId);
    }

    // Count different cart rows
    public int getCartItemCount(int cartId) {

        validateCartId(cartId);

        return cartItemDAO.getCartItemCount(cartId);
    }

    // Calculate total quantity of products in a cart
    public int getTotalItemQuantity(int cartId) {

        validateCartId(cartId);

        return cartItemDAO.getTotalItemQuantity(cartId);
    }

    // Calculate total price of a cart
    public BigDecimal getCartTotal(int cartId) {

        validateCartId(cartId);

        return cartItemDAO.getCartTotal(cartId);
    }

    // Validate cart item details
    private void validateCartItem(CartItem cartItem) {

        if (cartItem == null) {
            throw new IllegalArgumentException(
                    "Cart item cannot be null.");
        }

        validateCartId(cartItem.getCartId());
        validateProductId(cartItem.getProductId());
        validateQuantity(cartItem.getQuantity());

        if (cartItem.getPrice() == null ||
                cartItem.getPrice().compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Cart item price cannot be negative or null.");
        }

        if (cartItem.getVariantId() < 0) {
            throw new IllegalArgumentException(
                    "Invalid product variant ID.");
        }
    }

    // Validate cart ID
    private void validateCartId(int cartId) {

        if (cartId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid cart ID.");
        }
    }

    // Validate cart item ID
    private void validateCartItemId(int cartItemId) {

        if (cartItemId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid cart item ID.");
        }
    }

    // Validate product ID
    private void validateProductId(int productId) {

        if (productId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid product ID.");
        }
    }

    // Validate variant ID
    private void validateVariantId(int variantId) {

        if (variantId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid product variant ID.");
        }
    }

    // Validate quantity
    private void validateQuantity(int quantity) {

        if (quantity < 0) {
            throw new IllegalArgumentException(
                    "Quantity cannot be negative.");
        }
    }

    // Validate positive quantity
    private void validatePositiveQuantity(int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }
    }
}
