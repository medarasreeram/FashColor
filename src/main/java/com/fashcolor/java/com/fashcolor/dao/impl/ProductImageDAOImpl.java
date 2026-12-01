
package com.fashcolor.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.fashcolor.dao.ProductImageDAO;
import com.fashcolor.model.ProductImage;
import com.fashcolor.util.DBConnection;

public class ProductImageDAOImpl implements ProductImageDAO {

    @Override
    public boolean addProductImage(ProductImage productImage) {

        String sql = "INSERT INTO product_images "
                + "(product_id, image_url, is_primary) "
                + "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productImage.getProductId());
            ps.setString(2, productImage.getImageUrl());
            ps.setBoolean(3, productImage.isPrimary());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public ProductImage getProductImageById(int imageId) {

        String sql = "SELECT * FROM product_images WHERE image_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, imageId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapProductImage(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public List<ProductImage> getImagesByProductId(int productId) {

        List<ProductImage> images = new ArrayList<>();

        String sql = "SELECT * FROM product_images "
                + "WHERE product_id = ? "
                + "ORDER BY is_primary DESC, image_id ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    images.add(mapProductImage(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return images;
    }

    @Override
    public ProductImage getPrimaryImage(int productId) {

        String sql = "SELECT * FROM product_images "
                + "WHERE product_id = ? "
                + "AND is_primary = TRUE LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapProductImage(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public List<ProductImage> getAllProductImages() {

        List<ProductImage> images = new ArrayList<>();

        String sql = "SELECT * FROM product_images ORDER BY image_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                images.add(mapProductImage(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return images;
    }

    @Override
    public boolean updateProductImage(ProductImage productImage) {

        String sql = "UPDATE product_images "
                + "SET image_url = ?, is_primary = ? "
                + "WHERE image_id = ? AND product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, productImage.getImageUrl());
            ps.setBoolean(2, productImage.isPrimary());
            ps.setInt(3, productImage.getImageId());
            ps.setInt(4, productImage.getProductId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean setPrimaryImage(int productId, int imageId) {

        String verifySql = "SELECT 1 FROM product_images "
                + "WHERE product_id = ? AND image_id = ?";

        String clearSql = "UPDATE product_images "
                + "SET is_primary = FALSE WHERE product_id = ?";

        String setSql = "UPDATE product_images "
                + "SET is_primary = TRUE "
                + "WHERE product_id = ? AND image_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                try (PreparedStatement verifyPs =
                        con.prepareStatement(verifySql)) {

                    verifyPs.setInt(1, productId);
                    verifyPs.setInt(2, imageId);

                    try (ResultSet rs = verifyPs.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement clearPs =
                        con.prepareStatement(clearSql)) {

                    clearPs.setInt(1, productId);
                    clearPs.executeUpdate();
                }

                try (PreparedStatement setPs =
                        con.prepareStatement(setSql)) {

                    setPs.setInt(1, productId);
                    setPs.setInt(2, imageId);

                    int rowsUpdated = setPs.executeUpdate();

                    if (rowsUpdated > 0) {
                        con.commit();
                        return true;
                    }

                    con.rollback();
                    return false;
                }

            } catch (SQLException e) {
                con.rollback();
                throw e;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean imageBelongsToProduct(int productId, int imageId) {

        String sql = "SELECT 1 FROM product_images "
                + "WHERE product_id = ? AND image_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ps.setInt(2, imageId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean deleteProductImage(int imageId) {

        String sql = "DELETE FROM product_images WHERE image_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, imageId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean deleteImagesByProductId(int productId) {

        String sql = "DELETE FROM product_images WHERE product_id = ?";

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
    public int getImageCountByProductId(int productId) {

        String sql = "SELECT COUNT(*) FROM product_images "
                + "WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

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

    private ProductImage mapProductImage(ResultSet rs)
            throws SQLException {

        ProductImage productImage = new ProductImage();

        productImage.setImageId(rs.getInt("image_id"));
        productImage.setProductId(rs.getInt("product_id"));
        productImage.setImageUrl(rs.getString("image_url"));
        productImage.setPrimary(rs.getBoolean("is_primary"));

        // The product_images table does not contain a created_at column.
        // Therefore, createdAt remains null.

        return productImage;
    }
}
