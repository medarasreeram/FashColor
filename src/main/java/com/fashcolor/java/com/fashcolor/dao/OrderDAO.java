
package com.fashcolor.dao;

import java.util.List;

import com.fashcolor.model.Order;

public interface OrderDAO {

    // Create an order and return its generated ID
    int createOrder(Order order);

    // Find an order using its ID
    Order getOrderById(int orderId);

    // Find an order using its order number
    Order getOrderByNumber(String orderNumber);

    // Get all orders
    List<Order> getAllOrders();

    // Get orders belonging to a user
    List<Order> getOrdersByUserId(int userId);

    // Get orders by order status
    List<Order> getOrdersByStatus(String orderStatus);

    // Get orders by payment status
    List<Order> getOrdersByPaymentStatus(String paymentStatus);

    // Update order information
    boolean updateOrder(Order order);

    // Update order status
    boolean updateOrderStatus(int orderId, String orderStatus);

    // Update payment status
    boolean updatePaymentStatus(int orderId, String paymentStatus);

    // Cancel an order
    boolean cancelOrder(int orderId);

    // Check whether an order belongs to a user
    boolean orderBelongsToUser(int userId, int orderId);

    // Check whether an order number exists
    boolean orderNumberExists(String orderNumber);

    // Count orders belonging to a user
    int getOrderCountByUserId(int userId);

    // Count all orders
    int getTotalOrderCount();

    // Delete an order
    boolean deleteOrder(int orderId);
}
