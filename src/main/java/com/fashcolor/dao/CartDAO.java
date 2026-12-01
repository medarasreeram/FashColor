
package com.fashcolor.dao;

import com.fashcolor.model.Cart;

public interface CartDAO {

    // Create a new cart for a user
    boolean createCart(Cart cart);

    // Find a cart using its ID
    Cart getCartById(int cartId);

    // Find a user's cart
    Cart getCartByUserId(int userId);

    // Check whether a user already has a cart
    boolean cartExistsForUser(int userId);

    // Update cart information
    boolean updateCart(Cart cart);

    // Check whether a cart belongs to a particular user
    boolean cartBelongsToUser(int userId, int cartId);

    // Delete a cart using its ID
    boolean deleteCart(int cartId);

    // Delete a user's cart
    boolean deleteCartByUserId(int userId);
}
