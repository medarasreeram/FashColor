
package com.fashcolor.dao.impl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.fashcolor.dao.CartItemDAO;
import com.fashcolor.model.CartItem;
import com.fashcolor.util.DBConnection;

public class CartItemDAOImpl implements CartItemDAO {

    // Add an item to cart
    @Override
    public boolean addCartItem(CartItem cartItem) {

        if (cartItem == null || cartItem.getQuantity() <= 0) {
            return false;
        }

        String sql = "INSERT INTO cart_items "
                + "(cart_id, product_id, variant_id, quantity) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            int variantId = cartItem.getVariantId();

            if (variantId > 0 &&
                    !isValidVariant(con, cartItem.getProductId(), variantId)) {
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, cartItem.getCartId());
                ps.setInt(2, cartItem.getProductId());

                if (variantId > 0) {
                    ps.setInt(3, variantId);
                } else {
                    ps.setNull(3, Types.BIGINT);
                }

                ps.setInt(4, cartItem.getQuantity());

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Get cart item by ID
    @Override
    public CartItem getCartItemById(int cartItemId) {

        String sql = "SELECT ci.*, p.price AS product_price "
                + "FROM cart_items ci "
                + "JOIN products p ON ci.product_id = p.product_id "
                + "WHERE ci.cart_item_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartItemId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapCartItem(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Get all items in a cart
    @Override
    public List<CartItem> getCartItemsByCartId(int cartId) {

        List<CartItem> cartItems = new ArrayList<>();

        String sql = "SELECT ci.*, p.price AS product_price "
                + "FROM cart_items ci "
                + "JOIN products p ON ci.product_id = p.product_id "
                + "WHERE ci.cart_id = ? "
                + "ORDER BY ci.cart_item_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    cartItems.add(mapCartItem(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return cartItems;
    }

    // Get a product from a cart
    // If multiple variants exist, this returns the most recently added row.
    @Override
    public CartItem getCartItemByProductId(int cartId, int productId) {

        String sql = "SELECT ci.*, p.price AS product_price "
                + "FROM cart_items ci "
                + "JOIN products p ON ci.product_id = p.product_id "
                + "WHERE ci.cart_id = ? AND ci.product_id = ? "
                + "ORDER BY ci.cart_item_id DESC LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartId);
            ps.setInt(2, productId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapCartItem(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Update cart item quantity
    @Override
    public boolean updateCartItemQuantity(int cartItemId, int quantity) {

        if (quantity <= 0) {
            return false;
        }

        String sql = "UPDATE cart_items SET quantity = ? "
                + "WHERE cart_item_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, cartItemId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Update complete cart item information
    @Override
    public boolean updateCartItem(CartItem cartItem) {

        if (cartItem == null || cartItem.getQuantity() <= 0) {
            return false;
        }

        String sql = "UPDATE cart_items "
                + "SET variant_id = ?, quantity = ? "
                + "WHERE cart_item_id = ? AND cart_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            int variantId = cartItem.getVariantId();

            if (variantId > 0 &&
                    !isValidVariant(con, cartItem.getProductId(), variantId)) {
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                if (variantId > 0) {
                    ps.setInt(1, variantId);
                } else {
                    ps.setNull(1, Types.BIGINT);
                }

                ps.setInt(2, cartItem.getQuantity());
                ps.setInt(3, cartItem.getCartItemId());
                ps.setInt(4, cartItem.getCartId());

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Check whether a product already exists in a cart
    // This checks all variants of that product.
    @Override
    public boolean cartItemExists(int cartId, int productId) {

        String sql = "SELECT COUNT(*) FROM cart_items "
                + "WHERE cart_id = ? AND product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartId);
            ps.setInt(2, productId);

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

    // Increase item quantity
    @Override
    public boolean increaseQuantity(int cartItemId, int quantity) {

        if (quantity <= 0) {
            return false;
        }

        String sql = "UPDATE cart_items "
                + "SET quantity = quantity + ? "
                + "WHERE cart_item_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, cartItemId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Decrease item quantity
    @Override
    public boolean decreaseQuantity(int cartItemId, int quantity) {

        if (quantity <= 0) {
            return false;
        }

        String sql = "UPDATE cart_items "
                + "SET quantity = quantity - ? "
                + "WHERE cart_item_id = ? AND quantity > ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, cartItemId);
            ps.setInt(3, quantity);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Remove item by cart item ID
    @Override
    public boolean removeCartItem(int cartItemId) {

        String sql = "DELETE FROM cart_items "
                + "WHERE cart_item_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartItemId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Remove all variants of a particular product from a cart
    @Override
    public boolean removeProductFromCart(int cartId, int productId) {

        String sql = "DELETE FROM cart_items "
                + "WHERE cart_id = ? AND product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartId);
            ps.setInt(2, productId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Remove all items from a cart
    @Override
    public boolean clearCart(int cartId) {

        String sql = "DELETE FROM cart_items WHERE cart_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartId);

            return ps.executeUpdate() >= 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Get number of distinct cart rows
    @Override
    public int getCartItemCount(int cartId) {

        String sql = "SELECT COUNT(*) FROM cart_items "
                + "WHERE cart_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartId);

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

    // Get total quantity of products in cart
    @Override
    public int getTotalItemQuantity(int cartId) {

        String sql = "SELECT COALESCE(SUM(quantity), 0) "
                + "FROM cart_items WHERE cart_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartId);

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

    // Calculate total cart amount using current product prices
    @Override
    public BigDecimal getCartTotal(int cartId) {

        String sql = "SELECT COALESCE(SUM(ci.quantity * p.price), 0) "
                + "FROM cart_items ci "
                + "JOIN products p ON ci.product_id = p.product_id "
                + "WHERE ci.cart_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    BigDecimal total = rs.getBigDecimal(1);

                    return total == null ? BigDecimal.ZERO : total;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return BigDecimal.ZERO;
    }

    // Check whether a variant belongs to the selected product
    private boolean isValidVariant(Connection con, int productId, int variantId)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM product_variants "
                + "WHERE variant_id = ? AND product_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, variantId);
            ps.setInt(2, productId);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    // Convert database result into CartItem object
    private CartItem mapCartItem(ResultSet rs) throws SQLException {

        CartItem cartItem = new CartItem();

        cartItem.setCartItemId(rs.getInt("cart_item_id"));
        cartItem.setCartId(rs.getInt("cart_id"));
        cartItem.setProductId(rs.getInt("product_id"));

        int variantId = rs.getInt("variant_id");

        cartItem.setVariantId(rs.wasNull() ? 0 : variantId);

        cartItem.setQuantity(rs.getInt("quantity"));
        cartItem.setPrice(rs.getBigDecimal("product_price"));

        // The cart_items table has no added_at column.

        return cartItem;
    }
    

    // Find a specific product variant inside a cart
    @Override
    public CartItem getCartItemByVariantId(
            int cartId, int productId, int variantId) {

        String sql = "SELECT ci.*, p.price AS product_price "
                + "FROM cart_items ci "
                + "JOIN products p ON ci.product_id = p.product_id "
                + "WHERE ci.cart_id = ? "
                + "AND ci.product_id = ? "
                + "AND ci.variant_id = ? "
                + "LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartId);
            ps.setInt(2, productId);
            ps.setInt(3, variantId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapCartItem(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Check whether a specific variant exists in a cart
    @Override
    public boolean cartVariantExists(
            int cartId, int productId, int variantId) {

        String sql = "SELECT COUNT(*) FROM cart_items "
                + "WHERE cart_id = ? "
                + "AND product_id = ? "
                + "AND variant_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartId);
            ps.setInt(2, productId);
            ps.setInt(3, variantId);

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

    // Remove a specific product variant from a cart
    @Override
    public boolean removeVariantFromCart(
            int cartId, int productId, int variantId) {

        String sql = "DELETE FROM cart_items "
                + "WHERE cart_id = ? "
                + "AND product_id = ? "
                + "AND variant_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartId);
            ps.setInt(2, productId);
            ps.setInt(3, variantId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

}
