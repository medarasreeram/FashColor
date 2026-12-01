
package com.fashcolor.controller;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import com.fashcolor.model.Order;
import com.fashcolor.model.User;
import com.fashcolor.service.OrderService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin/orders")
public class AdminOrderServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private OrderService orderService;

    private static final List<String> VALID_STATUSES =
            Arrays.asList(
                    "PLACED",
                    "PROCESSING",
                    "SHIPPED",
                    "DELIVERED",
                    "CANCELLED"
            );

    @Override
    public void init() throws ServletException {
        orderService = new OrderService();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        if (!isAdmin(request, response)) {
            return;
        }

        List<Order> orders = orderService.getAllOrders();

        request.setAttribute("orders", orders);
        request.setAttribute("totalOrders", orders.size());

        request.setAttribute(
                "contentPage",
                "/WEB-INF/views/admin/orders.jsp"
        );

        request.getRequestDispatcher(
                "/WEB-INF/views/partials/layout.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        if (!isAdmin(request, response)) {
            return;
        }

        request.setCharacterEncoding("UTF-8");

        try {
            int orderId = Integer.parseInt(
                    request.getParameter("orderId")
            );

            String status = request.getParameter("orderStatus");

            if (orderId <= 0) {
                throw new IllegalArgumentException(
                        "Invalid order ID."
                );
            }

            if (status == null ||
                    !VALID_STATUSES.contains(status.toUpperCase())) {
                throw new IllegalArgumentException(
                        "Invalid order status."
                );
            }

            boolean updated = orderService.updateOrderStatus(
                    orderId,
                    status.toUpperCase()
            );

            if (!updated) {
                throw new IllegalArgumentException(
                        "Unable to update order status."
                );
            }

            request.getSession().setAttribute(
                    "adminOrderSuccess",
                    "Order status updated successfully."
            );

        } catch (IllegalArgumentException e) {

            request.getSession().setAttribute(
                    "adminOrderError",
                    "Invalid order details."
            );
        }

        response.sendRedirect(
                request.getContextPath() + "/admin/orders"
        );
    }

    private boolean isAdmin(HttpServletRequest request,
                            HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                !(session.getAttribute("loggedInUser") instanceof User)) {

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );

            return false;
        }

        User user = (User) session.getAttribute("loggedInUser");

        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Admin access required."
            );

            return false;
        }

        return true;
    }
}
