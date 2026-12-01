
package com.fashcolor.controller;

import java.io.IOException;

import com.fashcolor.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/profile/change-password")
public class ChangePasswordServlet extends HttpServlet {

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

        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null || userId <= 0) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        try {

            // Check required fields
            if (currentPassword == null || currentPassword.isEmpty()
                    || newPassword == null || newPassword.isEmpty()
                    || confirmPassword == null || confirmPassword.isEmpty()) {

                setError(session, "Please fill in all password fields.");
                redirectToProfile(request, response);
                return;
            }

            // Check new password length
            if (newPassword.length() < 8) {

                setError(session,
                        "New password must contain at least 8 characters.");

                redirectToProfile(request, response);
                return;
            }

            // Confirm new password
            if (!newPassword.equals(confirmPassword)) {

                setError(session,
                        "New password and confirmation do not match.");

                redirectToProfile(request, response);
                return;
            }

            // Prevent reusing the current password
            if (newPassword.equals(currentPassword)) {

                setError(session,
                        "New password must be different from current password.");

                redirectToProfile(request, response);
                return;
            }

            // Verify current password
            boolean currentPasswordValid =
                    userService.verifyCurrentPassword(
                            userId, currentPassword
                    );

            if (!currentPasswordValid) {

                setError(session,
                        "Your current password is incorrect.");

                redirectToProfile(request, response);
                return;
            }

            // Save the new password
            boolean updated = userService.updatePassword(
                    userId, newPassword
            );

            if (updated) {

                session.setAttribute(
                        "passwordSuccessMessage",
                        "Your password has been changed successfully."
                );

            } else {

                setError(session,
                        "Unable to change your password. Please try again.");
            }

            redirectToProfile(request, response);

        } catch (Exception e) {

            throw new ServletException(
                    "Unable to change customer password.", e
            );
        }
    }

    private void setError(HttpSession session, String message) {
        session.setAttribute("passwordErrorMessage", message);
    }

    private void redirectToProfile(HttpServletRequest request,
                                   HttpServletResponse response)
            throws IOException {

        response.sendRedirect(request.getContextPath() + "/profile");
    }
}
