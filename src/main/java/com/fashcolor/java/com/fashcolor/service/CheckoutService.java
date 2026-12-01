
package com.fashcolor.service;

import java.math.BigDecimal;
import java.util.List;

import com.fashcolor.dao.CheckoutDAO;
import com.fashcolor.dao.impl.CheckoutDAOImpl;
import com.fashcolor.model.Order;
import com.fashcolor.model.OrderItem;
import com.fashcolor.model.Payment;

public class CheckoutService {

    private final CheckoutDAO checkoutDAO;

    public CheckoutService() {
        this.checkoutDAO = new CheckoutDAOImpl();
    }

    public CheckoutService(CheckoutDAO checkoutDAO) {
        if (checkoutDAO == null) {
            throw new IllegalArgumentException(
                    "CheckoutDAO cannot be null."
            );
        }

        this.checkoutDAO = checkoutDAO;
    }

    /**
     * Places a Cash on Delivery order using the selected
     * delivery address and shopping cart.
     *
     * @return generated order ID if successful, otherwise -1
     */
    public int placeOrder(
            int userId,
            int addressId,
            int cartId,
            List<OrderItem> orderItems,
            BigDecimal totalAmount) {

        // 1. Validate customer, address and cart IDs.

        if (userId <= 0 || addressId <= 0 || cartId <= 0) {
            return -1;
        }

        // 2. Validate order items.

        if (orderItems == null || orderItems.isEmpty()) {
            return -1;
        }

        // 3. Validate the supplied total.

        if (totalAmount == null || totalAmount.signum() <= 0) {
            return -1;
        }

        // 4. Calculate the total from the supplied order items.

        BigDecimal calculatedTotal = BigDecimal.ZERO;

        for (OrderItem item : orderItems) {

            if (item == null
                    || item.getProductId() <= 0
                    || item.getQuantity() <= 0
                    || item.getProductName() == null
                    || item.getProductName().trim().isEmpty()
                    || item.getPrice() == null
                    || item.getPrice().signum() <= 0) {

                return -1;
            }

            BigDecimal itemTotal = item.getPrice().multiply(
                    BigDecimal.valueOf(item.getQuantity())
            );

            calculatedTotal = calculatedTotal.add(itemTotal);
        }

        // 5. Check that the supplied total matches the items.

        if (calculatedTotal.compareTo(totalAmount) != 0) {
            return -1;
        }

        // 6. Prepare the order.

        Order order = new Order();

        order.setUserId(userId);
        order.setAddressId(addressId);
        order.setTotalAmount(calculatedTotal);
        order.setOrderStatus("PLACED");

        // 7. Prepare the Cash on Delivery payment.

        Payment payment = new Payment();

        payment.setPaymentMethod("COD");
        payment.setPaymentStatus("PENDING");
        payment.setTransactionId(null);
        payment.setAmount(calculatedTotal);

        // 8. Send the order to DAO for database validation
        // and transaction processing.

        return checkoutDAO.placeOrder(
                order,
                orderItems,
                payment,
                cartId
        );
    }
}
