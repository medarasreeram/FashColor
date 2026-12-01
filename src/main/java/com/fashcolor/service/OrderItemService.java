
package com.fashcolor.service;

import java.math.BigDecimal;
import java.util.List;

import com.fashcolor.dao.OrderItemDAO;
import com.fashcolor.dao.impl.OrderItemDAOImpl;
import com.fashcolor.model.OrderItem;

public class OrderItemService {

    private final OrderItemDAO orderItemDAO;

    // Default constructor
    public OrderItemService() {
        this.orderItemDAO = new OrderItemDAOImpl();
    }

    // Constructor for dependency injection
    public OrderItemService(OrderItemDAO orderItemDAO) {

        if (orderItemDAO == null) {
            throw new IllegalArgumentException(
                    "OrderItemDAO cannot be null.");
        }

        this.orderItemDAO = orderItemDAO;
    }

    // Add a product to an order
    public boolean addOrderItem(OrderItem orderItem) {

        validateOrderItem(orderItem);

        return orderItemDAO.addOrderItem(orderItem);
    }

    // Get order item by ID
    public OrderItem getOrderItemById(int orderItemId) {

        validateOrderItemId(orderItemId);

        return orderItemDAO.getOrderItemById(orderItemId);
    }

    // Get all items belonging to an order
    public List<OrderItem> getOrderItemsByOrderId(int orderId) {

        validateOrderId(orderId);

        return orderItemDAO.getOrderItemsByOrderId(orderId);
    }

    // Get all order items belonging to a product
    public List<OrderItem> getOrderItemsByProductId(int productId) {

        validateProductId(productId);

        return orderItemDAO.getOrderItemsByProductId(productId);
    }

    // Update order item information
    public boolean updateOrderItem(OrderItem orderItem) {

        validateOrderItem(orderItem);

        if (orderItem.getOrderItemId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid order item ID.");
        }

        return orderItemDAO.updateOrderItem(orderItem);
    }

    // Calculate the subtotal of an order item
    public BigDecimal calculateItemSubtotal(int orderItemId) {

        validateOrderItemId(orderItemId);

        return orderItemDAO.calculateItemSubtotal(orderItemId);
    }

    // Calculate the total amount of all items in an order
    public BigDecimal calculateOrderSubtotal(int orderId) {

        validateOrderId(orderId);

        return orderItemDAO.calculateOrderSubtotal(orderId);
    }

    // Count items in an order
    public int getOrderItemCount(int orderId) {

        validateOrderId(orderId);

        return orderItemDAO.getOrderItemCount(orderId);
    }

    // Delete one order item
    public boolean deleteOrderItem(int orderItemId) {

        validateOrderItemId(orderItemId);

        return orderItemDAO.deleteOrderItem(orderItemId);
    }

    // Delete all items belonging to an order
    public boolean deleteOrderItemsByOrderId(int orderId) {

        validateOrderId(orderId);

        return orderItemDAO.deleteOrderItemsByOrderId(orderId);
    }

    // Validate order item details
    private void validateOrderItem(OrderItem orderItem) {

        if (orderItem == null) {
            throw new IllegalArgumentException(
                    "Order item cannot be null.");
        }

        if (orderItem.getOrderId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid order ID.");
        }

        if (orderItem.getProductId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid product ID.");
        }

        if (orderItem.getVariantId() < 0) {
            throw new IllegalArgumentException(
                    "Invalid product variant ID.");
        }

        if (orderItem.getProductName() == null
                || orderItem.getProductName().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Product name is required.");
        }

        if (orderItem.getQuantity() <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }

        if (orderItem.getPrice() == null
                || orderItem.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Price cannot be negative or null.");
        }
    }

    // Validate order ID
    private void validateOrderId(int orderId) {

        if (orderId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid order ID.");
        }
    }

    // Validate order item ID
    private void validateOrderItemId(int orderItemId) {

        if (orderItemId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid order item ID.");
        }
    }

    // Validate product ID
    private void validateProductId(int productId) {

        if (productId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid product ID.");
        }
    }
}
