
package com.fashcolor.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.fashcolor.dao.OrderDAO;
import com.fashcolor.dao.impl.OrderDAOImpl;
import com.fashcolor.model.Order;
import com.fashcolor.model.Payment;

public class OrderService {

    private final OrderDAO orderDAO;
    private final PaymentService paymentService;

    // Default constructor
    public OrderService() {
        this.orderDAO = new OrderDAOImpl();
        this.paymentService = new PaymentService();
    }

    // Constructor for OrderDAO dependency injection
    public OrderService(OrderDAO orderDAO) {

        if (orderDAO == null) {
            throw new IllegalArgumentException("OrderDAO cannot be null.");
        }

        this.orderDAO = orderDAO;
        this.paymentService = new PaymentService();
    }

    // Constructor for both dependencies
    public OrderService(OrderDAO orderDAO, PaymentService paymentService) {

        if (orderDAO == null) {
            throw new IllegalArgumentException("OrderDAO cannot be null.");
        }

        if (paymentService == null) {
            throw new IllegalArgumentException("PaymentService cannot be null.");
        }

        this.orderDAO = orderDAO;
        this.paymentService = paymentService;
    }

    // Create a new order and return its generated ID
    public int createOrder(Order order) {

        validateOrder(order);

        return orderDAO.createOrder(order);
    }

    // Get order by ID
    public Order getOrderById(int orderId) {

        validateOrderId(orderId);

        return orderDAO.getOrderById(orderId);
    }

    // Get order by order number
    public Order getOrderByNumber(String orderNumber) {

        validateRequiredText(orderNumber, "Order number");

        // The actual database has no order_number column.
        return null;
    }

    // Get all orders
    public List<Order> getAllOrders() {

        return orderDAO.getAllOrders();
    }

    // Get all orders belonging to a user
    public List<Order> getOrdersByUserId(int userId) {

        validateUserId(userId);

        return orderDAO.getOrdersByUserId(userId);
    }

    // Get orders by order status
    public List<Order> getOrdersByStatus(String orderStatus) {

        validateRequiredText(orderStatus, "Order status");

        return orderDAO.getOrdersByStatus(orderStatus.trim());
    }

    // Get orders by payment status
    public List<Order> getOrdersByPaymentStatus(String paymentStatus) {

        validateRequiredText(paymentStatus, "Payment status");

        List<Order> orders = new ArrayList<>();

        List<Payment> payments =
                paymentService.getPaymentsByStatus(paymentStatus.trim());

        if (payments == null || payments.isEmpty()) {
            return orders;
        }

        for (Payment payment : payments) {

            if (payment == null || payment.getOrderId() <= 0) {
                continue;
            }

            Order order = orderDAO.getOrderById(payment.getOrderId());

            if (order != null) {
                orders.add(order);
            }
        }

        return orders;
    }

    // Update order information
    public boolean updateOrder(Order order) {

        validateOrder(order);

        if (order.getOrderId() <= 0) {
            throw new IllegalArgumentException("Invalid order ID.");
        }

        return orderDAO.updateOrder(order);
    }

    // Update order status
    public boolean updateOrderStatus(int orderId, String orderStatus) {

        validateOrderId(orderId);
        validateRequiredText(orderStatus, "Order status");

        return orderDAO.updateOrderStatus(
                orderId, orderStatus.trim());
    }

    // Update payment status using order ID
    public boolean updatePaymentStatus(int orderId, String paymentStatus) {

        validateOrderId(orderId);
        validateRequiredText(paymentStatus, "Payment status");

        Payment payment = paymentService.getPaymentByOrderId(orderId);

        if (payment == null) {
            return false;
        }

        return paymentService.updatePaymentStatus(
                payment.getPaymentId(),
                paymentStatus.trim()
        );
    }

    // Cancel an order
    public boolean cancelOrder(int orderId) {

        validateOrderId(orderId);

        return orderDAO.cancelOrder(orderId);
    }

    // Check whether an order belongs to a user
    public boolean orderBelongsToUser(int userId, int orderId) {

        validateUserId(userId);
        validateOrderId(orderId);

        return orderDAO.orderBelongsToUser(userId, orderId);
    }

    // Check whether an order number already exists
    public boolean orderNumberExists(String orderNumber) {

        validateRequiredText(orderNumber, "Order number");

        // The actual database has no order_number column.
        return false;
    }

    // Count orders belonging to a user
    public int getOrderCountByUserId(int userId) {

        validateUserId(userId);

        return orderDAO.getOrderCountByUserId(userId);
    }

    // Count all orders
    public int getTotalOrderCount() {

        return orderDAO.getTotalOrderCount();
    }

    // Delete an order using its ID
    public boolean deleteOrder(int orderId) {

        validateOrderId(orderId);

        return orderDAO.deleteOrder(orderId);
    }

    // Validate order details
    private void validateOrder(Order order) {

        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null.");
        }

        if (order.getUserId() <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        if (order.getTotalAmount() == null
                || order.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Order total must be greater than zero.");
        }
    }

    // Validate order ID
    private void validateOrderId(int orderId) {

        if (orderId <= 0) {
            throw new IllegalArgumentException("Invalid order ID.");
        }
    }

    // Validate user ID
    private void validateUserId(int userId) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }
    }

    // Validate required text
    private void validateRequiredText(String value, String fieldName) {

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    fieldName + " is required.");
        }
    }
}
