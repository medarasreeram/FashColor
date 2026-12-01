
package com.fashcolor.service;

import com.fashcolor.dao.CartDAO;
import com.fashcolor.dao.impl.CartDAOImpl;
import com.fashcolor.model.Cart;

public class CartService {

    private final CartDAO cartDAO;

    // Default constructor
    public CartService() {
        this.cartDAO = new CartDAOImpl();
    }

    // Constructor for dependency injection
    public CartService(CartDAO cartDAO) {
        this.cartDAO = cartDAO;
    }

    // Create a new cart for a user
    public boolean createCart(Cart cart) {

        validateCart(cart);

        if (cartDAO.cartExistsForUser(cart.getUserId())) {
            throw new IllegalArgumentException(
                    "A cart already exists for this user.");
        }

        return cartDAO.createCart(cart);
    }

    // Get cart by ID
    public Cart getCartById(int cartId) {

        validateCartId(cartId);

        return cartDAO.getCartById(cartId);
    }

    // Get a user's cart
    public Cart getCartByUserId(int userId) {

        validateUserId(userId);

        return cartDAO.getCartByUserId(userId);
    }

    // Check whether a user already has a cart
    public boolean cartExistsForUser(int userId) {

        validateUserId(userId);

        return cartDAO.cartExistsForUser(userId);
    }

    // Update cart information
    public boolean updateCart(Cart cart) {

        validateCart(cart);

        if (cart.getCartId() <= 0) {
            throw new IllegalArgumentException("Invalid cart ID.");
        }

        return cartDAO.updateCart(cart);
    }

    // Check whether a cart belongs to a particular user
    public boolean cartBelongsToUser(int userId, int cartId) {

        validateUserId(userId);
        validateCartId(cartId);

        return cartDAO.cartBelongsToUser(userId, cartId);
    }

    // Delete a cart using its ID
    public boolean deleteCart(int cartId) {

        validateCartId(cartId);

        return cartDAO.deleteCart(cartId);
    }

    // Delete a user's cart
    public boolean deleteCartByUserId(int userId) {

        validateUserId(userId);

        return cartDAO.deleteCartByUserId(userId);
    }

    // Validate cart details
    private void validateCart(Cart cart) {

        if (cart == null) {
            throw new IllegalArgumentException("Cart cannot be null.");
        }

        if (cart.getUserId() <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }
    }

    // Validate user ID
    private void validateUserId(int userId) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }
    }

    // Validate cart ID
    private void validateCartId(int cartId) {

        if (cartId <= 0) {
            throw new IllegalArgumentException("Invalid cart ID.");
        }
    }
}
