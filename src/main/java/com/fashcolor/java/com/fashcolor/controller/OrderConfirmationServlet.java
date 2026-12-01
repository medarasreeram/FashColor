
package com.fashcolor.controller;

import java.io.IOException;
import java.util.List;

import com.fashcolor.model.Order;
import com.fashcolor.model.OrderItem;
import com.fashcolor.model.ProductVariant;
import com.fashcolor.model.User;
import com.fashcolor.service.OrderService;
import com.fashcolor.service.OrderItemService;
import com.fashcolor.service.ProductVariantService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/order-confirmation")
public class OrderConfirmationServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private OrderService orderService;
    private OrderItemService orderItemService;
    private ProductVariantService productVariantService;

    @Override
    public void init() throws ServletException {
        orderService = new OrderService();
        orderItemService = new OrderItemService();
        productVariantService = new ProductVariantService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || !(session.getAttribute("loggedInUser") instanceof User)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("loggedInUser");

        try {
            int orderId = parseOrderId(request.getParameter("orderId"));

            boolean belongsToUser = orderService.orderBelongsToUser(
                    user.getUserId(), orderId);

            if (!belongsToUser) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Order not found.");
                return;
            }

            Order order = orderService.getOrderById(orderId);

            if (order == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Order not found.");
                return;
            }

            List<OrderItem> orderItems =
                    orderItemService.getOrderItemsByOrderId(orderId);

            // Load the selected size and colour for every order item.
            for (OrderItem item : orderItems) {

                if (item.getVariantId() > 0) {

                    ProductVariant variant =
                            productVariantService.getVariantById(
                                    item.getVariantId());

                    if (variant != null) {
                        request.setAttribute(
                                "variant_" + item.getOrderItemId(),
                                variant);
                    }
                }
            }

            request.setAttribute("order", order);
            request.setAttribute("orderItems", orderItems);

            request.setAttribute(
                    "successMessage",
                    session.getAttribute("checkoutSuccessMessage"));

            session.removeAttribute("checkoutSuccessMessage");

            request.setAttribute(
                    "contentPage",
                    "/WEB-INF/views/orders/order-confirmation.jsp");

            request.getRequestDispatcher(
                    "/WEB-INF/views/partials/layout.jsp")
                    .forward(request, response);

        } catch (IllegalArgumentException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid order ID.");

        } catch (Exception e) {
            throw new ServletException(
                    "Unable to load order confirmation.", e);
        }
    }

    private int parseOrderId(String value) {

        try {
            int orderId = Integer.parseInt(value);

            if (orderId <= 0) {
                throw new NumberFormatException();
            }

            return orderId;

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid order ID.");
        }
    }
}
