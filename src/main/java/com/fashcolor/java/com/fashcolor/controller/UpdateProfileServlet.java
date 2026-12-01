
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

@WebServlet("/profile/update")
public class UpdateProfileServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private UserService userService;

    @Override
    public void init() throws ServletException {
        userService = new UserService();
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("loggedInUser") == null) {

            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User sessionUser = (User) session.getAttribute("loggedInUser");

        String firstName = getParameter(request, "firstName");
        String lastName = getParameter(request, "lastName");
        String email = getParameter(request, "email");
        String phone = getParameter(request, "phone");

        try {

            // Validate required fields
            if (firstName.isEmpty()
                    || lastName.isEmpty()
                    || email.isEmpty()) {

                setError(session, "Please fill in all required fields.");
                redirectToProfile(request, response);
                return;
            }

            // Validate email format
            if (!email.matches(
                    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

                setError(session, "Please enter a valid email address.");
                redirectToProfile(request, response);
                return;
            }

            // Validate phone number
            if (!phone.isEmpty()
                    && !phone.matches("[0-9]{10,15}")) {

                setError(session,
                        "Phone number must contain 10 to 15 digits.");

                redirectToProfile(request, response);
                return;
            }

            // Load the latest database user
            User user = userService.getUserById(sessionUser.getUserId());

            if (user == null) {

                session.invalidate();

                response.sendRedirect(
                        request.getContextPath() + "/login"
                );
                return;
            }

            // Prevent duplicate email addresses
            if (!email.equalsIgnoreCase(user.getEmail())
                    && userService.emailExists(email)) {

                setError(session,
                        "This email address is already registered.");

                redirectToProfile(request, response);
                return;
            }

            // Prevent duplicate phone numbers
            String existingPhone = user.getPhone();

            if (!phone.isEmpty()
                    && (existingPhone == null
                    || !phone.equals(existingPhone))
                    && userService.phoneExists(phone)) {

                setError(session,
                        "This phone number is already registered.");

                redirectToProfile(request, response);
                return;
            }

            // Update customer information
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setEmail(email);
            user.setPhone(phone.isEmpty() ? null : phone);

            // Preserve the existing role
            boolean updated = userService.updateUser(user);

            if (updated) {

                // Never keep the password in the session
                user.setPassword(null);

                session.setAttribute("loggedInUser", user);
                session.setAttribute("userId", user.getUserId());
                session.setAttribute("userRole", user.getRole());

                session.setAttribute(
                        "profileSuccessMessage",
                        "Your profile has been updated successfully."
                );

            } else {

                setError(session,
                        "Unable to update your profile. Please try again.");
            }

            redirectToProfile(request, response);

        } catch (Exception e) {

            throw new ServletException(
                    "Unable to update customer profile.", e
            );
        }
    }

    private String getParameter(HttpServletRequest request,
                                String name) {

        String value = request.getParameter(name);

        return value == null ? "" : value.trim();
    }

    private void setError(HttpSession session, String message) {

        session.setAttribute("profileErrorMessage", message);
    }

    private void redirectToProfile(HttpServletRequest request,
                                   HttpServletResponse response)
            throws IOException {

        response.sendRedirect(request.getContextPath() + "/profile");
    }
}
