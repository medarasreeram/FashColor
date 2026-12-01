
package com.fashcolor.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.fashcolor.dao.ProductVariantDAO;
import com.fashcolor.model.ProductVariant;
import com.fashcolor.util.DBConnection;

public class ProductVariantDAOImpl implements ProductVariantDAO {

    @Override
    public boolean addVariant(ProductVariant variant) {

        String sql = "INSERT INTO product_variants "
                + "(product_id, size, color, stock_quantity, sku) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, variant.getProductId());
            ps.setString(2, variant.getSize());
            ps.setString(3, variant.getColor());
            ps.setInt(4, variant.getStockQuantity());
            ps.setString(5, variant.getSku());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public ProductVariant getVariantById(int variantId) {

        String sql = "SELECT * FROM product_variants WHERE variant_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, variantId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapVariant(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public List<ProductVariant> getVariantsByProductId(int productId) {

        List<ProductVariant> variants = new ArrayList<>();

        String sql = "SELECT * FROM product_variants "
                + "WHERE product_id = ? ORDER BY variant_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    variants.add(mapVariant(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return variants;
    }

    @Override
    public List<ProductVariant> getAllVariants() {

        List<ProductVariant> variants = new ArrayList<>();

        String sql = "SELECT * FROM product_variants ORDER BY variant_id";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                variants.add(mapVariant(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return variants;
    }

    @Override
    public boolean updateVariant(ProductVariant variant) {

        String sql = "UPDATE product_variants SET "
                + "size = ?, color = ?, stock_quantity = ?, sku = ? "
                + "WHERE variant_id = ? AND product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, variant.getSize());
            ps.setString(2, variant.getColor());
            ps.setInt(3, variant.getStockQuantity());
            ps.setString(4, variant.getSku());
            ps.setInt(5, variant.getVariantId());
            ps.setInt(6, variant.getProductId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean updateVariantStock(int variantId, int stockQuantity) {

        return updateVariantStockAndProductTotal(
                variantId, stockQuantity);
    }

    @Override
    public boolean updateVariantStockAndProductTotal(
            int variantId, int stockQuantity) {

        if (variantId <= 0 || stockQuantity < 0) {
            return false;
        }

        String findProductSql =
                "SELECT product_id FROM product_variants "
                + "WHERE variant_id = ? FOR UPDATE";

        String lockProductSql =
                "SELECT product_id FROM products "
                + "WHERE product_id = ? FOR UPDATE";

        String updateVariantSql =
                "UPDATE product_variants "
                + "SET stock_quantity = ? WHERE variant_id = ?";

        String calculateTotalSql =
                "SELECT COALESCE(SUM(stock_quantity), 0) "
                + "FROM product_variants WHERE product_id = ?";

        String updateProductSql =
                "UPDATE products SET stock_quantity = ? "
                + "WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int productId;

                // Find and lock the variant.
                try (PreparedStatement ps =
                             con.prepareStatement(findProductSql)) {

                    ps.setInt(1, variantId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        productId = rs.getInt("product_id");
                    }
                }

                // Lock the parent product during the stock update.
                try (PreparedStatement ps =
                             con.prepareStatement(lockProductSql)) {

                    ps.setInt(1, productId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                    }
                }

                // Update the selected variant stock.
                try (PreparedStatement ps =
                             con.prepareStatement(updateVariantSql)) {

                    ps.setInt(1, stockQuantity);
                    ps.setInt(2, variantId);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                // Calculate the total stock across all variants.
                int totalStock;

                try (PreparedStatement ps =
                             con.prepareStatement(calculateTotalSql)) {

                    ps.setInt(1, productId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        totalStock = rs.getInt(1);
                    }
                }

                // Synchronize the parent product stock.
                try (PreparedStatement ps =
                             con.prepareStatement(updateProductSql)) {

                    ps.setInt(1, totalStock);
                    ps.setInt(2, productId);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                con.commit();
                return true;

            } catch (SQLException | RuntimeException e) {

                try {
                    con.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                e.printStackTrace();
                return false;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteVariant(int variantId) {

        String sql = "DELETE FROM product_variants WHERE variant_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, variantId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean deleteVariantsByProductId(int productId) {

        String sql = "DELETE FROM product_variants WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean variantExists(int variantId) {

        String sql = "SELECT 1 FROM product_variants WHERE variant_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, variantId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean variantBelongsToProduct(int variantId, int productId) {

        String sql = "SELECT 1 FROM product_variants "
                + "WHERE variant_id = ? AND product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, variantId);
            ps.setInt(2, productId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public int getTotalVariantCount() {

        String sql = "SELECT COUNT(*) FROM product_variants";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    private ProductVariant mapVariant(ResultSet rs) throws SQLException {

        ProductVariant variant = new ProductVariant();

        variant.setVariantId(rs.getInt("variant_id"));
        variant.setProductId(rs.getInt("product_id"));
        variant.setSize(rs.getString("size"));
        variant.setColor(rs.getString("color"));
        variant.setStockQuantity(rs.getInt("stock_quantity"));
        variant.setSku(rs.getString("sku"));

        Timestamp timestamp = rs.getTimestamp("created_at");

        if (timestamp != null) {
            variant.setCreatedAt(timestamp.toLocalDateTime());
        }

        return variant;
    }
}
