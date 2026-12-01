
package com.fashcolor.dao;

import java.util.List;

import com.fashcolor.model.Payment;

public interface PaymentDAO {

    // Save a new payment record
    boolean createPayment(Payment payment);

    // Find a payment using its ID
    Payment getPaymentById(int paymentId);

    // Find payment information using the order ID
    Payment getPaymentByOrderId(int orderId);

    // Find a payment using its transaction ID
    Payment getPaymentByTransactionId(String transactionId);

    // Get all payment records
    List<Payment> getAllPayments();

    // Get payments by payment status
    List<Payment> getPaymentsByStatus(String paymentStatus);

    // Get all payments belonging to an order
    List<Payment> getPaymentsByOrderId(int orderId);

    // Update payment information
    boolean updatePayment(Payment payment);

    // Update payment status
    boolean updatePaymentStatus(int paymentId, String paymentStatus);

    // Update transaction ID
    boolean updateTransactionId(int paymentId, String transactionId);

    // Check whether a transaction ID already exists
    boolean transactionIdExists(String transactionId);

    // Check whether a payment belongs to an order
    boolean paymentBelongsToOrder(int paymentId, int orderId);

    // Count payments belonging to an order
    int getPaymentCountByOrderId(int orderId);

    // Delete a payment record
    boolean deletePayment(int paymentId);

}
