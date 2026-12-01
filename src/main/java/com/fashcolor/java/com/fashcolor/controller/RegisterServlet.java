
package com.fashcolor.controller;

import java.io.IOException;

import com.fashcolor.model.User;
import com.fashcolor.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private UserService userService;

    @Override
    public void init() throws ServletException {
        userService = new UserService();
    }

    // Display registration page
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        if (request.getSession(false) != null
                && request.getSession(false).getAttribute("loggedInUser") != null) {

            response.sendRedirect(
                    request.getContextPath() + "/home"
            );
            return;
        }

        showRegistrationPage(request, response);
    }

    // Process registration form
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String firstName = getParameter(request, "firstName");
        String lastName = getParameter(request, "lastName");
        String email = getParameter(request, "email");
        String phone = getParameter(request, "phone");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        // Validate required fields
        if (firstName.isEmpty() || lastName.isEmpty()
                || email.isEmpty() || password == null
                || password.isEmpty()) {

            request.setAttribute(
                    "errorMessage",
                    "Please fill in all required fields."
            );

            showRegistrationPage(request, response);
            return;
        }

        // Validate email format
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            request.setAttribute(
                    "errorMessage",
                    "Please enter a valid email address."
            );

            showRegistrationPage(request, response);
            return;
        }

        // Validate password length
        if (password.length() < 8) {

            request.setAttribute(
                    "errorMessage",
                    "Password must contain at least 8 characters."
            );

            showRegistrationPage(request, response);
            return;
        }

        // Confirm password
        if (confirmPassword == null
                || !password.equals(confirmPassword)) {

            request.setAttribute(
                    "errorMessage",
                    "Passwords do not match."
            );

            showRegistrationPage(request, response);
            return;
        }

        try {

            // Check duplicate email
            if (userService.emailExists(email)) {

                request.setAttribute(
                        "errorMessage",
                        "An account with this email already exists."
                );

                showRegistrationPage(request, response);
                return;
            }

            // Check duplicate phone number when provided
            if (!phone.isEmpty() && userService.phoneExists(phone)) {

                request.setAttribute(
                        "errorMessage",
                        "This phone number is already registered."
                );

                showRegistrationPage(request, response);
                return;
            }

            // Create user
            User user = new User();

            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setEmail(email);
            user.setPassword(password);
            user.setPhone(phone.isEmpty() ? null : phone);
            user.setRole("CUSTOMER");

            boolean registered = userService.registerUser(user);

            if (registered) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/login?registered=true"
                );

            } else {

                request.setAttribute(
                        "errorMessage",
                        "Registration failed. Please try again."
                );

                showRegistrationPage(request, response);
            }

        } catch (IllegalArgumentException e) {

            request.setAttribute(
                    "errorMessage",
                    e.getMessage()
            );

            showRegistrationPage(request, response);

        } catch (Exception e) {

            throw new ServletException(
                    "An error occurred during registration.", e
            );
        }
    }

    // Safely retrieve and trim form values
    private String getParameter(HttpServletRequest request,
                                String parameterName) {

        String value = request.getParameter(parameterName);

        return value == null ? "" : value.trim();
    }

    // Forward to registration page using shared layout
    private void showRegistrationPage(HttpServletRequest request,
                                      HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute(
                "contentPage",
                "/WEB-INF/views/auth/register.jsp"
        );

        request.getRequestDispatcher(
                "/WEB-INF/views/partials/layout.jsp"
        ).forward(request, response);
    }
}
