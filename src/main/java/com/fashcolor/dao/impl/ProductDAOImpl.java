
package com.fashcolor.dao.impl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.fashcolor.dao.ProductDAO;
import com.fashcolor.model.Product;
import com.fashcolor.util.DBConnection;

public class ProductDAOImpl implements ProductDAO {

    // Add a new product
    @Override
    public boolean addProduct(Product product) {

        String sql = "INSERT INTO products "
                + "(category_id, product_name, brand, description, price, "
                + "stock_quantity, sku, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, product.getCategoryId());
            ps.setString(2, product.getProductName());
            ps.setString(3, product.getBrand());
            ps.setString(4, product.getDescription());
            ps.setBigDecimal(5, product.getPrice());
            ps.setInt(6, product.getStockQuantity());
            ps.setString(7, product.getSku());
            ps.setString(8, product.isActive() ? "ACTIVE" : "INACTIVE");

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Get product by ID
    @Override
    public Product getProductById(int productId) {

        String sql = "SELECT * FROM products WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapProduct(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Get product by SKU
    @Override
    public Product getProductBySKU(String sku) {

        String sql = "SELECT * FROM products WHERE sku = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, sku);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapProduct(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Get all products
    @Override
    public List<Product> getAllProducts() {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products ORDER BY product_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapProduct(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return products;
    }

    // Get active products
    @Override
    public List<Product> getActiveProducts() {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products "
                + "WHERE status = 'ACTIVE' "
                + "ORDER BY product_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapProduct(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return products;
    }

    // Get products by category
    @Override
    public List<Product> getProductsByCategory(int categoryId) {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products "
                + "WHERE category_id = ? "
                + "ORDER BY product_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, categoryId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapProduct(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return products;
    }

    // Get active products by brand
    @Override
    public List<Product> getProductsByBrand(String brand) {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products "
                + "WHERE status = 'ACTIVE' "
                + "AND LOWER(TRIM(brand)) = LOWER(TRIM(?)) "
                + "ORDER BY product_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, brand);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapProduct(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return products;
    }

    // Search products
    @Override
    public List<Product> searchProducts(String keyword) {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products "
                + "WHERE status = 'ACTIVE' "
                + "AND (product_name LIKE ? "
                + "OR description LIKE ? "
                + "OR sku LIKE ? "
                + "OR brand LIKE ?) "
                + "ORDER BY product_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%"
                    + (keyword == null ? "" : keyword.trim())
                    + "%";

            ps.setString(1, search);
            ps.setString(2, search);
            ps.setString(3, search);
            ps.setString(4, search);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapProduct(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return products;
    }

    // Filter, sort and paginate products
    @Override
    public List<Product> filterProducts(
            String keyword,
            Integer categoryId,
            String brand,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStock,
            String sortBy,
            String sortDirection,
            int pageNumber,
            int pageSize) {

        List<Product> products = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT * FROM products WHERE status = 'ACTIVE'");

        List<Object> parameters = new ArrayList<>();

        appendFilterConditions(
                sql,
                parameters,
                keyword,
                categoryId,
                brand,
                minPrice,
                maxPrice,
                inStock
        );

        // Allow only known sorting columns
        String orderColumn = "created_at";

        if ("name".equalsIgnoreCase(sortBy)) {
            orderColumn = "product_name";
        } else if ("price".equalsIgnoreCase(sortBy)) {
            orderColumn = "price";
        } else if ("stock".equalsIgnoreCase(sortBy)) {
            orderColumn = "stock_quantity";
        }

        String direction = "ASC";

        if ("DESC".equalsIgnoreCase(sortDirection)) {
            direction = "DESC";
        }

        sql.append(" ORDER BY ")
                .append(orderColumn)
                .append(" ")
                .append(direction)
                .append(", product_id DESC");

        // Pagination
        int safePage = Math.max(pageNumber, 1);
        int safeSize = Math.max(pageSize, 1);
        long offset = (long) (safePage - 1) * safeSize;

        sql.append(" LIMIT ? OFFSET ?");

        parameters.add(safeSize);
        parameters.add(offset);

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                ps.setObject(i + 1, parameters.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapProduct(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return products;
    }

    // Add the same filter conditions to product and count queries
    private void appendFilterConditions(
            StringBuilder sql,
            List<Object> parameters,
            String keyword,
            Integer categoryId,
            String brand,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStock) {

        if (keyword != null && !keyword.trim().isEmpty()) {

            sql.append(" AND (product_name LIKE ? ")
                    .append("OR description LIKE ? ")
                    .append("OR sku LIKE ? ")
                    .append("OR brand LIKE ?)");

            String search = "%" + keyword.trim() + "%";

            parameters.add(search);
            parameters.add(search);
            parameters.add(search);
            parameters.add(search);
        }

        if (categoryId != null) {
            sql.append(" AND category_id = ?");
            parameters.add(categoryId);
        }

        if (brand != null && !brand.trim().isEmpty()) {
            sql.append(" AND LOWER(TRIM(brand)) = LOWER(TRIM(?))");
            parameters.add(brand.trim());
        }

        if (minPrice != null) {
            sql.append(" AND price >= ?");
            parameters.add(minPrice);
        }

        if (maxPrice != null) {
            sql.append(" AND price <= ?");
            parameters.add(maxPrice);
        }

        if (inStock != null) {
            if (inStock) {
                sql.append(" AND stock_quantity > 0");
            } else {
                sql.append(" AND (stock_quantity = 0 OR stock_quantity IS NULL)");
            }
        }
    }

    // Get products within a price range
    @Override
    public List<Product> getProductsByPriceRange(
            BigDecimal minPrice,
            BigDecimal maxPrice) {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products "
                + "WHERE status = 'ACTIVE' "
                + "AND price BETWEEN ? AND ? "
                + "ORDER BY price ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBigDecimal(1, minPrice);
            ps.setBigDecimal(2, maxPrice);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapProduct(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return products;
    }

    // Get products that are in stock
    @Override
    public List<Product> getInStockProducts() {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products "
                + "WHERE stock_quantity > 0 "
                + "AND status = 'ACTIVE'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapProduct(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return products;
    }

    // Get products that are out of stock
    @Override
    public List<Product> getOutOfStockProducts() {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products "
                + "WHERE (stock_quantity = 0 OR stock_quantity IS NULL) "
                + "AND status = 'ACTIVE'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapProduct(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return products;
    }

    // Update product details
    @Override
    public boolean updateProduct(Product product) {

        String sql = "UPDATE products SET "
                + "category_id = ?, "
                + "product_name = ?, "
                + "brand = ?, "
                + "description = ?, "
                + "price = ?, "
                + "stock_quantity = ?, "
                + "sku = ? "
                + "WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, product.getCategoryId());
            ps.setString(2, product.getProductName());
            ps.setString(3, product.getBrand());
            ps.setString(4, product.getDescription());
            ps.setBigDecimal(5, product.getPrice());
            ps.setInt(6, product.getStockQuantity());
            ps.setString(7, product.getSku());
            ps.setInt(8, product.getProductId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Set product stock quantity
    @Override
    public boolean updateStock(int productId, int quantity) {

        if (quantity < 0) {
            return false;
        }

        String sql = "UPDATE products SET stock_quantity = ? "
                + "WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, productId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Increase or decrease stock
    @Override
    public boolean changeStock(int productId, int quantityChange) {

        String sql = "UPDATE products "
                + "SET stock_quantity = stock_quantity + ? "
                + "WHERE product_id = ? "
                + "AND stock_quantity + ? >= 0";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantityChange);
            ps.setInt(2, productId);
            ps.setInt(3, quantityChange);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Activate or deactivate a product
    @Override
    public boolean updateProductStatus(int productId, boolean active) {

        String sql = "UPDATE products SET status = ? "
                + "WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, active ? "ACTIVE" : "INACTIVE");
            ps.setInt(2, productId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Check whether SKU exists
    @Override
    public boolean skuExists(String sku) {

        String sql = "SELECT COUNT(*) FROM products WHERE sku = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, sku);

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

    // Check duplicate SKU excluding current product
    @Override
    public boolean skuExistsForOtherProduct(String sku, int productId) {

        String sql = "SELECT COUNT(*) FROM products "
                + "WHERE sku = ? AND product_id != ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, sku);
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

    // Get total product count
    @Override
    public int getTotalProductCount() {

        String sql = "SELECT COUNT(*) FROM products";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    // Get count after applying filters
    @Override
    public int getFilteredProductCount(
            String keyword,
            Integer categoryId,
            String brand,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStock) {

        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM products WHERE status = 'ACTIVE'");

        List<Object> parameters = new ArrayList<>();

        appendFilterConditions(
                sql,
                parameters,
                keyword,
                categoryId,
                brand,
                minPrice,
                maxPrice,
                inStock
        );

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                ps.setObject(i + 1, parameters.get(i));
            }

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

    // Get distinct brand names from active products
    @Override
    public List<String> getAllBrands() {

        List<String> brands = new ArrayList<>();

        String sql = "SELECT DISTINCT TRIM(brand) AS brand_name "
                + "FROM products "
                + "WHERE status = 'ACTIVE' "
                + "AND brand IS NOT NULL "
                + "AND TRIM(brand) <> '' "
                + "ORDER BY brand_name ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                brands.add(rs.getString("brand_name"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return brands;
    }

    // Get minimum product price
    @Override
    public BigDecimal getMinimumProductPrice() {

        String sql = "SELECT MIN(price) FROM products "
                + "WHERE status = 'ACTIVE'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                BigDecimal price = rs.getBigDecimal(1);
                return price != null ? price : BigDecimal.ZERO;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return BigDecimal.ZERO;
    }

    // Get maximum product price
    @Override
    public BigDecimal getMaximumProductPrice() {

        String sql = "SELECT MAX(price) FROM products "
                + "WHERE status = 'ACTIVE'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                BigDecimal price = rs.getBigDecimal(1);
                return price != null ? price : BigDecimal.ZERO;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return BigDecimal.ZERO;
    }

    // Delete product
    @Override
    public boolean deleteProduct(int productId) {

        String sql = "DELETE FROM products WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Convert database result into Product object
    private Product mapProduct(ResultSet rs) throws SQLException {

        Product product = new Product();

        product.setProductId(rs.getInt("product_id"));
        product.setCategoryId(rs.getInt("category_id"));
        product.setProductName(rs.getString("product_name"));
        product.setBrand(rs.getString("brand"));
        product.setDescription(rs.getString("description"));
        product.setPrice(rs.getBigDecimal("price"));

        // Discount price is not present in the current products table.
        product.setDiscountPrice(null);

        product.setStockQuantity(rs.getInt("stock_quantity"));
        product.setSku(rs.getString("sku"));

        String status = rs.getString("status");
        product.setActive("ACTIVE".equalsIgnoreCase(status));

        if (rs.getTimestamp("created_at") != null) {
            product.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime()
            );
        }

        // updated_at does not exist in the current database table.
        product.setUpdatedAt(null);

        return product;
    }
}
