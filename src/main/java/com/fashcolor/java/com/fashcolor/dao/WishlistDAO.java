
package com.fashcolor.dao;

import java.util.List;

import com.fashcolor.model.Wishlist;

public interface WishlistDAO {

    boolean addToWishlist(Wishlist wishlist);

    Wishlist getWishlistById(long wishlistId);

    List<Wishlist> getWishlistByUserId(long userId);

    boolean isProductInWishlist(long userId, long productId);

    Wishlist getWishlistItem(long userId, long productId);

    boolean removeFromWishlist(long userId, long productId);

    boolean deleteWishlistItem(long wishlistId);

    boolean clearWishlist(long userId);

    int getWishlistCount(long userId);

    boolean wishlistItemBelongsToUser(long userId, long wishlistId);
}
