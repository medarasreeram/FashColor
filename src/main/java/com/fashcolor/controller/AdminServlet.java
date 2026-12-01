
package com.fashcolor.controller;

import java.io.IOException;

import com.fashcolor.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Check whether the user is logged in
        if (session == null || session.getAttribute("loggedInUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("loggedInUser");

        // Check administrator permission
        if (user.getRole() == null ||
                !"ADMIN".equalsIgnoreCase(user.getRole())) {

            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "You are not authorized to access the Admin Panel.");
            return;
        }

        // Forward to Admin Dashboard
        request.setAttribute("pageTitle", "Admin Dashboard");

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/dashboard.jsp"
        ).forward(request, response);
    }
}
