
package com.fashcolor.service;

import java.math.BigDecimal;
import java.util.List;

import com.fashcolor.dao.PaymentDAO;
import com.fashcolor.dao.impl.PaymentDAOImpl;
import com.fashcolor.model.Payment;

public class PaymentService {

    private final PaymentDAO paymentDAO;

    // Default constructor
    public PaymentService() {
        this.paymentDAO = new PaymentDAOImpl();
    }

    // Constructor for dependency injection
    public PaymentService(PaymentDAO paymentDAO) {
        if (paymentDAO == null) {
            throw new IllegalArgumentException("PaymentDAO cannot be null.");
        }
        this.paymentDAO = paymentDAO;
    }

    // Create a new payment record
    public boolean createPayment(Payment payment) {
        validatePayment(payment);

        if (payment.getTransactionId() != null
                && !payment.getTransactionId().trim().isEmpty()
                && transactionIdExists(payment.getTransactionId().trim())) {
            throw new IllegalArgumentException("Transaction ID already exists.");
        }

        return paymentDAO.createPayment(payment);
    }

    // Get payment by ID
    public Payment getPaymentById(int paymentId) {
        validatePaymentId(paymentId);
        return paymentDAO.getPaymentById(paymentId);
    }

    // Get payment by order ID
    public Payment getPaymentByOrderId(int orderId) {
        validateOrderId(orderId);
        return paymentDAO.getPaymentByOrderId(orderId);
    }

    // Get payment by transaction ID
    public Payment getPaymentByTransactionId(String transactionId) {
        validateRequiredText(transactionId, "Transaction ID");
        return paymentDAO.getPaymentByTransactionId(transactionId.trim());
    }

    // Get all payments
    public List<Payment> getAllPayments() {
        return paymentDAO.getAllPayments();
    }

    // Get payments by status
    public List<Payment> getPaymentsByStatus(String paymentStatus) {
        validateRequiredText(paymentStatus, "Payment status");
        return paymentDAO.getPaymentsByStatus(paymentStatus.trim());
    }

    // Get all payments belonging to an order
    public List<Payment> getPaymentsByOrderId(int orderId) {
        validateOrderId(orderId);
        return paymentDAO.getPaymentsByOrderId(orderId);
    }

    // Update payment information
    public boolean updatePayment(Payment payment) {
        validatePayment(payment);

        if (payment.getPaymentId() <= 0) {
            throw new IllegalArgumentException("Invalid payment ID.");
        }

        return paymentDAO.updatePayment(payment);
    }

    // Update payment status
    public boolean updatePaymentStatus(int paymentId, String paymentStatus) {
        validatePaymentId(paymentId);
        validateRequiredText(paymentStatus, "Payment status");

        return paymentDAO.updatePaymentStatus(
                paymentId, paymentStatus.trim());
    }

    // Update transaction ID
    public boolean updateTransactionId(int paymentId, String transactionId) {
        validatePaymentId(paymentId);
        validateRequiredText(transactionId, "Transaction ID");

        String newTransactionId = transactionId.trim();

        Payment existingPayment = paymentDAO.getPaymentById(paymentId);

        if (existingPayment == null) {
            return false;
        }

        String oldTransactionId = existingPayment.getTransactionId();

        if (newTransactionId.equals(oldTransactionId)) {
            return true;
        }

        if (transactionIdExists(newTransactionId)) {
            throw new IllegalArgumentException(
                    "Transaction ID already exists.");
        }

        return paymentDAO.updateTransactionId(paymentId, newTransactionId);
    }

    // Check whether a transaction ID already exists
    public boolean transactionIdExists(String transactionId) {
        validateRequiredText(transactionId, "Transaction ID");
        return paymentDAO.transactionIdExists(transactionId.trim());
    }

    // Check whether a payment belongs to an order
    public boolean paymentBelongsToOrder(int paymentId, int orderId) {
        validatePaymentId(paymentId);
        validateOrderId(orderId);

        return paymentDAO.paymentBelongsToOrder(paymentId, orderId);
    }

    // Count payments belonging to an order
    public int getPaymentCountByOrderId(int orderId) {
        validateOrderId(orderId);
        return paymentDAO.getPaymentCountByOrderId(orderId);
    }

    // Delete a payment record
    public boolean deletePayment(int paymentId) {
        validatePaymentId(paymentId);
        return paymentDAO.deletePayment(paymentId);
    }

    // Validate payment details
    private void validatePayment(Payment payment) {

        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null.");
        }

        if (payment.getOrderId() <= 0) {
            throw new IllegalArgumentException("Invalid order ID.");
        }

        if (payment.getAmount() == null
                || payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero.");
        }

        validateRequiredText(payment.getPaymentMethod(), "Payment method");
        validateRequiredText(payment.getPaymentStatus(), "Payment status");
    }

    // Validate payment ID
    private void validatePaymentId(int paymentId) {
        if (paymentId <= 0) {
            throw new IllegalArgumentException("Invalid payment ID.");
        }
    }

    // Validate order ID
    private void validateOrderId(int orderId) {
        if (orderId <= 0) {
            throw new IllegalArgumentException("Invalid order ID.");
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
