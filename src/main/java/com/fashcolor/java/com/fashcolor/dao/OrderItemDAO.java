
package com.fashcolor.dao;

import java.util.List;

import com.fashcolor.model.OrderItem;

public interface OrderItemDAO {

    // Add a product to an order
    boolean addOrderItem(OrderItem orderItem);

    // Find an order item using its ID
    OrderItem getOrderItemById(int orderItemId);

    // Get all items belonging to an order
    List<OrderItem> getOrderItemsByOrderId(int orderId);

    // Get all order items belonging to a product
    List<OrderItem> getOrderItemsByProductId(int productId);

    // Update order item information
    boolean updateOrderItem(OrderItem orderItem);

    // Calculate the subtotal of an order item
    java.math.BigDecimal calculateItemSubtotal(
            int orderItemId
    );

    // Calculate the total amount of all items in an order
    java.math.BigDecimal calculateOrderSubtotal(
            int orderId
    );

    // Count items in an order
    int getOrderItemCount(int orderId);

    // Delete one order item
    boolean deleteOrderItem(int orderItemId);

    // Delete all items belonging to an order
    boolean deleteOrderItemsByOrderId(int orderId);

}
