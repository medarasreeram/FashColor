
package com.fashcolor.controller;

import java.io.IOException;
import java.util.List;

import com.fashcolor.model.User;
import com.fashcolor.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin/customers")
public class AdminCustomerServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private UserService userService;

    @Override
    public void init() throws ServletException {
        userService = new UserService();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        if (!isAdmin(request, response)) {
            return;
        }

        String keyword = request.getParameter("keyword");

        List<User> customers;

        if (keyword != null && !keyword.trim().isEmpty()) {
            customers = userService.searchUsers(keyword.trim());
            customers.removeIf(user ->
                    !"CUSTOMER".equalsIgnoreCase(user.getRole()));
        } else {
            customers = userService.getUsersByRole("CUSTOMER");
        }

        // Never expose password values to the JSP.
        for (User customer : customers) {
            customer.setPassword(null);
        }

        request.setAttribute("customers", customers);
        request.setAttribute("totalCustomers", customers.size());
        request.setAttribute("searchKeyword", keyword);

        HttpSession session = request.getSession();

        request.setAttribute(
                "successMessage",
                session.getAttribute("adminCustomerSuccess"));

        request.setAttribute(
                "errorMessage",
                session.getAttribute("adminCustomerError"));

        session.removeAttribute("adminCustomerSuccess");
        session.removeAttribute("adminCustomerError");

        request.setAttribute(
                "contentPage",
                "/WEB-INF/views/admin/customers.jsp");

        request.getRequestDispatcher(
                "/WEB-INF/views/partials/layout.jsp")
                .forward(request, response);
    }

    private boolean isAdmin(HttpServletRequest request,
                            HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                !(session.getAttribute("loggedInUser") instanceof User)) {
            response.sendRedirect(
                    request.getContextPath() + "/login");
            return false;
        }

        User user = (User) session.getAttribute("loggedInUser");

        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Admin access required.");
            return false;
        }

        return true;
    }
}
