
package com.fashcolor.dao;

import java.util.List;

import com.fashcolor.model.Order;
import com.fashcolor.model.OrderItem;
import com.fashcolor.model.Payment;

public interface CheckoutDAO {

    /**
     * Creates an order, saves its items, records payment,
     * and clears the cart within one database transaction.
     *
     * @return generated order ID if successful, otherwise -1
     */
    int placeOrder(
            Order order,
            List<OrderItem> orderItems,
            Payment payment,
            int cartId
    );
}
