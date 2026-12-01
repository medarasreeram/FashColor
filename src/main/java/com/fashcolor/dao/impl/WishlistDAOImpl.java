
package com.fashcolor.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.fashcolor.dao.WishlistDAO;
import com.fashcolor.model.Wishlist;
import com.fashcolor.util.DBConnection;

public class WishlistDAOImpl implements WishlistDAO {

    @Override
    public boolean addToWishlist(Wishlist wishlist) {

        String sql = "INSERT INTO wishlist (user_id, product_id) "
                + "VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, wishlist.getUserId());
            ps.setLong(2, wishlist.getProductId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public Wishlist getWishlistById(long wishlistId) {

        String sql = "SELECT * FROM wishlist WHERE wishlist_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, wishlistId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapWishlist(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public List<Wishlist> getWishlistByUserId(long userId) {

        List<Wishlist> wishlistItems = new ArrayList<>();

        String sql = "SELECT * FROM wishlist "
                + "WHERE user_id = ? ORDER BY created_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    wishlistItems.add(mapWishlist(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return wishlistItems;
    }

    @Override
    public boolean isProductInWishlist(long userId, long productId) {

        String sql = "SELECT COUNT(*) FROM wishlist "
                + "WHERE user_id = ? AND product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, userId);
            ps.setLong(2, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public Wishlist getWishlistItem(long userId, long productId) {

        String sql = "SELECT * FROM wishlist "
                + "WHERE user_id = ? AND product_id = ? LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, userId);
            ps.setLong(2, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapWishlist(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public boolean removeFromWishlist(long userId, long productId) {

        String sql = "DELETE FROM wishlist "
                + "WHERE user_id = ? AND product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, userId);
            ps.setLong(2, productId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean deleteWishlistItem(long wishlistId) {

        String sql = "DELETE FROM wishlist WHERE wishlist_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, wishlistId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean clearWishlist(long userId) {

        String sql = "DELETE FROM wishlist WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, userId);

            return ps.executeUpdate() >= 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public int getWishlistCount(long userId) {

        String sql = "SELECT COUNT(*) FROM wishlist WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    @Override
    public boolean wishlistItemBelongsToUser(long userId, long wishlistId) {

        String sql = "SELECT COUNT(*) FROM wishlist "
                + "WHERE user_id = ? AND wishlist_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, userId);
            ps.setLong(2, wishlistId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    private Wishlist mapWishlist(ResultSet rs) throws SQLException {

        Wishlist wishlist = new Wishlist();

        wishlist.setWishlistId(rs.getLong("wishlist_id"));
        wishlist.setUserId(rs.getLong("user_id"));
        wishlist.setProductId(rs.getLong("product_id"));

        if (rs.getTimestamp("created_at") != null) {
            wishlist.setAddedAt(
                    rs.getTimestamp("created_at").toLocalDateTime()
            );
        }

        return wishlist;
    }
}
