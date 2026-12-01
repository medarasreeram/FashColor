
package com.fashcolor.controller;

import java.io.IOException;

import com.fashcolor.model.User;
import com.fashcolor.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private UserService userService;

    @Override
    public void init() throws ServletException {
        userService = new UserService();
    }

    // Display login page
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession existingSession = request.getSession(false);

        if (existingSession != null
                && existingSession.getAttribute("loggedInUser") != null) {

            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        if ("true".equals(request.getParameter("registered"))) {
            request.setAttribute(
                    "successMessage",
                    "Registration successful! Please log in."
            );
        }

        if ("true".equals(request.getParameter("logout"))) {
            request.setAttribute(
                    "successMessage",
                    "You have been logged out successfully."
            );
        }

        showLoginPage(request, response);
    }

    // Process login form
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String email = getParameter(request, "email");
        String password = request.getParameter("password");

        if (email.isEmpty() || password == null || password.isEmpty()) {

            request.setAttribute(
                    "errorMessage",
                    "Please enter your email and password."
            );

            showLoginPage(request, response);
            return;
        }

        try {

            User user = userService.loginUser(email, password);

            if (user == null) {

                request.setAttribute(
                        "errorMessage",
                        "Invalid email or password."
                );

                showLoginPage(request, response);
                return;
            }

            // Ensure password is never stored in the session
            user.setPassword(null);

            // Invalidate the previous session
            HttpSession oldSession = request.getSession(false);

            if (oldSession != null) {
                oldSession.invalidate();
            }

            // Create a fresh session
            HttpSession session = request.getSession(true);

            session.setAttribute("loggedInUser", user);
            session.setAttribute("userId", user.getUserId());
            session.setAttribute("userRole", user.getRole());

            // Session timeout: 30 minutes
            session.setMaxInactiveInterval(30 * 60);

            response.sendRedirect(
                    request.getContextPath() + "/home"
            );

        } catch (IllegalArgumentException e) {

            request.setAttribute(
                    "errorMessage",
                    e.getMessage()
            );

            showLoginPage(request, response);

        } catch (Exception e) {

            throw new ServletException(
                    "An error occurred during login.", e
            );
        }
    }

    // Read and trim request parameters
    private String getParameter(HttpServletRequest request,
                                String parameterName) {

        String value = request.getParameter(parameterName);

        return value == null ? "" : value.trim();
    }

    // Forward to shared layout and login JSP
    private void showLoginPage(HttpServletRequest request,
                               HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute(
                "contentPage",
                "/WEB-INF/views/auth/login.jsp"
        );

        request.getRequestDispatcher(
                "/WEB-INF/views/partials/layout.jsp"
        ).forward(request, response);
    }
}
