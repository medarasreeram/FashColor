
package com.fashcolor.service;

import java.util.List;

import com.fashcolor.dao.WishlistDAO;
import com.fashcolor.dao.impl.WishlistDAOImpl;
import com.fashcolor.model.Wishlist;

public class WishlistService {

    private final WishlistDAO wishlistDAO;

    public WishlistService() {
        this.wishlistDAO = new WishlistDAOImpl();
    }

    public WishlistService(WishlistDAO wishlistDAO) {
        this.wishlistDAO = wishlistDAO;
    }

    public boolean addToWishlist(Wishlist wishlist) {

        validateWishlist(wishlist);

        if (wishlistDAO.isProductInWishlist(
                wishlist.getUserId(), wishlist.getProductId())) {

            throw new IllegalArgumentException(
                    "This product is already in the wishlist.");
        }

        return wishlistDAO.addToWishlist(wishlist);
    }

    public Wishlist getWishlistById(long wishlistId) {

        validateWishlistId(wishlistId);

        return wishlistDAO.getWishlistById(wishlistId);
    }

    public List<Wishlist> getWishlistByUserId(long userId) {

        validateUserId(userId);

        return wishlistDAO.getWishlistByUserId(userId);
    }

    public boolean isProductInWishlist(long userId, long productId) {

        validateUserId(userId);
        validateProductId(productId);

        return wishlistDAO.isProductInWishlist(userId, productId);
    }

    public Wishlist getWishlistItem(long userId, long productId) {

        validateUserId(userId);
        validateProductId(productId);

        return wishlistDAO.getWishlistItem(userId, productId);
    }

    public boolean removeFromWishlist(long userId, long productId) {

        validateUserId(userId);
        validateProductId(productId);

        return wishlistDAO.removeFromWishlist(userId, productId);
    }

    public boolean deleteWishlistItem(long wishlistId) {

        validateWishlistId(wishlistId);

        return wishlistDAO.deleteWishlistItem(wishlistId);
    }

    public boolean clearWishlist(long userId) {

        validateUserId(userId);

        return wishlistDAO.clearWishlist(userId);
    }

    public int getWishlistCount(long userId) {

        validateUserId(userId);

        return wishlistDAO.getWishlistCount(userId);
    }

    public boolean wishlistItemBelongsToUser(
            long userId, long wishlistId) {

        validateUserId(userId);
        validateWishlistId(wishlistId);

        return wishlistDAO.wishlistItemBelongsToUser(
                userId, wishlistId);
    }

    private void validateWishlist(Wishlist wishlist) {

        if (wishlist == null) {
            throw new IllegalArgumentException(
                    "Wishlist cannot be null.");
        }

        if (wishlist.getUserId() <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        if (wishlist.getProductId() <= 0) {
            throw new IllegalArgumentException("Invalid product ID.");
        }
    }

    private void validateUserId(long userId) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }
    }

    private void validateProductId(long productId) {

        if (productId <= 0) {
            throw new IllegalArgumentException("Invalid product ID.");
        }
    }

    private void validateWishlistId(long wishlistId) {

        if (wishlistId <= 0) {
            throw new IllegalArgumentException("Invalid wishlist ID.");
        }
    }
}
