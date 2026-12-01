
package com.fashcolor.dao.impl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.fashcolor.dao.CheckoutDAO;
import com.fashcolor.model.Order;
import com.fashcolor.model.OrderItem;
import com.fashcolor.model.Payment;
import com.fashcolor.util.DBConnection;

public class CheckoutDAOImpl implements CheckoutDAO {

    @Override
    public int placeOrder(
            Order order,
            List<OrderItem> orderItems,
            Payment payment,
            int cartId) {

        if (order == null
                || orderItems == null
                || orderItems.isEmpty()
                || payment == null
                || cartId <= 0
                || order.getUserId() <= 0
                || order.getAddressId() <= 0
                || order.getTotalAmount() == null
                || order.getTotalAmount().signum() <= 0
                || payment.getAmount() == null
                || payment.getPaymentMethod() == null
                || !"COD".equalsIgnoreCase(
                        payment.getPaymentMethod().trim())
                || payment.getPaymentStatus() == null
                || !"PENDING".equalsIgnoreCase(
                        payment.getPaymentStatus().trim())
                || payment.getTransactionId() != null) {

            return -1;
        }

        String addressSql =
                "SELECT address_id FROM addresses "
                + "WHERE address_id = ? AND user_id = ?";

        String cartSql =
                "SELECT cart_id FROM carts "
                + "WHERE cart_id = ? AND user_id = ? "
                + "FOR UPDATE";

        String cartItemsSql =
                "SELECT ci.product_id, ci.variant_id, ci.quantity, "
                + "p.product_name, p.price, p.status, "
                + "COALESCE(p.stock_quantity, 0) AS product_stock, "
                + "pv.stock_quantity AS variant_stock "
                + "FROM cart_items ci "
                + "INNER JOIN products p "
                + "ON ci.product_id = p.product_id "
                + "LEFT JOIN product_variants pv "
                + "ON ci.variant_id = pv.variant_id "
                + "AND pv.product_id = p.product_id "
                + "WHERE ci.cart_id = ? "
                + "FOR UPDATE";

        // Stock update for products without variants.
        String updateProductStockSql =
                "UPDATE products "
                + "SET stock_quantity = COALESCE(stock_quantity, 0) - ? "
                + "WHERE product_id = ? "
                + "AND status = 'ACTIVE' "
                + "AND COALESCE(stock_quantity, 0) >= ?";

        // Stock update for the selected variant.
        String updateVariantStockSql =
                "UPDATE product_variants "
                + "SET stock_quantity = stock_quantity - ? "
                + "WHERE variant_id = ? "
                + "AND product_id = ? "
                + "AND stock_quantity >= ?";

        // Also decrease the parent product's aggregate stock.
        String updateParentProductStockSql =
                "UPDATE products "
                + "SET stock_quantity = COALESCE(stock_quantity, 0) - ? "
                + "WHERE product_id = ? "
                + "AND status = 'ACTIVE' "
                + "AND COALESCE(stock_quantity, 0) >= ?";

        String orderSql =
                "INSERT INTO orders "
                + "(user_id, address_id, total_amount, order_status) "
                + "VALUES (?, ?, ?, ?)";

        String orderItemSql =
                "INSERT INTO order_items "
                + "(order_id, product_id, variant_id, "
                + "product_name, quantity, price) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        String paymentSql =
                "INSERT INTO payments "
                + "(order_id, payment_method, transaction_id, "
                + "amount, payment_status) "
                + "VALUES (?, ?, ?, ?, ?)";

        String clearCartSql =
                "DELETE FROM cart_items WHERE cart_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int userId = order.getUserId();
                int addressId = order.getAddressId();

                // 1. Verify address ownership.

                try (PreparedStatement ps =
                        con.prepareStatement(addressSql)) {

                    ps.setInt(1, addressId);
                    ps.setInt(2, userId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return -1;
                        }
                    }
                }

                // 2. Lock and verify cart ownership.

                try (PreparedStatement ps =
                        con.prepareStatement(cartSql)) {

                    ps.setInt(1, cartId);
                    ps.setInt(2, userId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return -1;
                        }
                    }
                }

                // 3. Read cart and calculate database total.

                Map<ProductVariantKey, Integer> cartQuantities =
                        new HashMap<>();

                Map<Integer, String> productNames =
                        new HashMap<>();

                Map<Integer, BigDecimal> productPrices =
                        new HashMap<>();

                Map<ProductVariantKey, Integer> availableStocks =
                        new HashMap<>();

                BigDecimal databaseTotal = BigDecimal.ZERO;

                try (PreparedStatement ps =
                        con.prepareStatement(cartItemsSql)) {

                    ps.setInt(1, cartId);

                    try (ResultSet rs = ps.executeQuery()) {

                        while (rs.next()) {

                            int productId =
                                    rs.getInt("product_id");

                            int variantId =
                                    rs.getInt("variant_id");

                            boolean hasVariant = !rs.wasNull();

                            int quantity =
                                    rs.getInt("quantity");

                            String productName =
                                    rs.getString("product_name");

                            BigDecimal price =
                                    rs.getBigDecimal("price");

                            String status =
                                    rs.getString("status");

                            int availableStock;

                            if (hasVariant) {

                                availableStock =
                                        rs.getInt("variant_stock");

                                if (rs.wasNull()) {
                                    con.rollback();
                                    return -1;
                                }

                            } else {

                                availableStock =
                                        rs.getInt("product_stock");
                            }

                            if (productId <= 0
                                    || quantity <= 0
                                    || (hasVariant && variantId <= 0)
                                    || availableStock < 0
                                    || price == null
                                    || price.signum() <= 0
                                    || productName == null
                                    || productName.trim().isEmpty()
                                    || !"ACTIVE".equalsIgnoreCase(status)) {

                                con.rollback();
                                return -1;
                            }

                            ProductVariantKey key =
                                    new ProductVariantKey(
                                            productId,
                                            hasVariant ? variantId : 0
                                    );

                            cartQuantities.merge(
                                    key,
                                    quantity,
                                    Math::addExact
                            );

                            availableStocks.put(
                                    key,
                                    availableStock
                            );

                            productNames.put(productId, productName);
                            productPrices.put(productId, price);

                            databaseTotal = databaseTotal.add(
                                    price.multiply(
                                            BigDecimal.valueOf(quantity)
                                    )
                            );
                        }
                    }
                }

                if (cartQuantities.isEmpty()) {
                    con.rollback();
                    return -1;
                }

                // 4. Validate combined stock quantities.

                for (Map.Entry<ProductVariantKey, Integer> entry
                        : cartQuantities.entrySet()) {

                    int totalQuantity = entry.getValue();

                    int availableStock =
                            availableStocks.get(entry.getKey());

                    if (totalQuantity > availableStock) {
                        con.rollback();
                        return -1;
                    }
                }

                // 5. Verify submitted order quantities.

                Map<ProductVariantKey, Integer> orderQuantities =
                        new HashMap<>();

                for (OrderItem item : orderItems) {

                    if (item == null
                            || item.getProductId() <= 0
                            || item.getQuantity() <= 0
                            || item.getVariantId() < 0) {

                        con.rollback();
                        return -1;
                    }

                    ProductVariantKey key =
                            new ProductVariantKey(
                                    item.getProductId(),
                                    item.getVariantId()
                            );

                    orderQuantities.merge(
                            key,
                            item.getQuantity(),
                            Math::addExact
                    );
                }

                if (!cartQuantities.equals(orderQuantities)) {
                    con.rollback();
                    return -1;
                }

                // 6. Verify totals.

                if (order.getTotalAmount().compareTo(databaseTotal) != 0
                        || payment.getAmount().compareTo(databaseTotal) != 0) {

                    con.rollback();
                    return -1;
                }

                // 7. Reduce stock.

                for (Map.Entry<ProductVariantKey, Integer> entry
                        : cartQuantities.entrySet()) {

                    ProductVariantKey key = entry.getKey();
                    int quantity = entry.getValue();

                    if (key.variantId > 0) {

                        // 7A. Reduce selected variant stock.

                        try (PreparedStatement ps =
                                con.prepareStatement(
                                        updateVariantStockSql)) {

                            ps.setInt(1, quantity);
                            ps.setInt(2, key.variantId);
                            ps.setInt(3, key.productId);
                            ps.setInt(4, quantity);

                            if (ps.executeUpdate() != 1) {
                                throw new SQLException(
                                        "Variant stock update failed."
                                );
                            }
                        }

                        // 7B. Reduce parent product total stock.

                        try (PreparedStatement ps =
                                con.prepareStatement(
                                        updateParentProductStockSql)) {

                            ps.setInt(1, quantity);
                            ps.setInt(2, key.productId);
                            ps.setInt(3, quantity);

                            if (ps.executeUpdate() != 1) {
                                throw new SQLException(
                                        "Parent product stock update failed."
                                );
                            }
                        }

                    } else {

                        // Product without a variant.

                        try (PreparedStatement ps =
                                con.prepareStatement(
                                        updateProductStockSql)) {

                            ps.setInt(1, quantity);
                            ps.setInt(2, key.productId);
                            ps.setInt(3, quantity);

                            if (ps.executeUpdate() != 1) {
                                throw new SQLException(
                                        "Product stock update failed."
                                );
                            }
                        }
                    }
                }

                // 8. Create order.

                int orderId;

                try (PreparedStatement ps =
                        con.prepareStatement(
                                orderSql,
                                Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, userId);
                    ps.setInt(2, addressId);
                    ps.setBigDecimal(3, databaseTotal);
                    ps.setString(4, "PLACED");

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Failed to create order."
                        );
                    }

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "Order ID was not generated."
                            );
                        }

                        orderId = rs.getInt(1);
                    }
                }

                // 9. Save order items.

                try (PreparedStatement ps =
                        con.prepareStatement(orderItemSql)) {

                    for (OrderItem item : orderItems) {

                        int productId = item.getProductId();
                        int variantId = item.getVariantId();

                        ps.setInt(1, orderId);
                        ps.setInt(2, productId);

                        if (variantId > 0) {
                            ps.setInt(3, variantId);
                        } else {
                            ps.setNull(3, Types.BIGINT);
                        }

                        ps.setString(
                                4,
                                productNames.get(productId)
                        );

                        ps.setInt(5, item.getQuantity());

                        ps.setBigDecimal(
                                6,
                                productPrices.get(productId)
                        );

                        if (ps.executeUpdate() != 1) {
                            throw new SQLException(
                                    "Failed to save order item."
                            );
                        }
                    }
                }

                // 10. Save COD payment.

                try (PreparedStatement ps =
                        con.prepareStatement(paymentSql)) {

                    ps.setInt(1, orderId);
                    ps.setString(2, "COD");
                    ps.setNull(3, Types.VARCHAR);
                    ps.setBigDecimal(4, databaseTotal);
                    ps.setString(5, "PENDING");

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Failed to save payment."
                        );
                    }
                }

                // 11. Clear cart.

                try (PreparedStatement ps =
                        con.prepareStatement(clearCartSql)) {

                    ps.setInt(1, cartId);

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException(
                                "Failed to clear cart."
                        );
                    }
                }

                // 12. Commit transaction.

                con.commit();

                return orderId;

            } catch (SQLException | RuntimeException e) {

                try {
                    con.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                throw e;

            } finally {

                try {
                    con.setAutoCommit(true);
                } catch (SQLException e) {
                    // Connection closes automatically.
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
            return -1;
        }
    }

    private static class ProductVariantKey {

        private final int productId;
        private final int variantId;

        private ProductVariantKey(int productId, int variantId) {
            this.productId = productId;
            this.variantId = variantId;
        }

        @Override
        public boolean equals(Object obj) {

            if (this == obj) {
                return true;
            }

            if (!(obj instanceof ProductVariantKey)) {
                return false;
            }

            ProductVariantKey other =
                    (ProductVariantKey) obj;

            return productId == other.productId
                    && variantId == other.variantId;
        }

        @Override
        public int hashCode() {
            return Objects.hash(productId, variantId);
        }
    }
}
