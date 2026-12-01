
package com.fashcolor.controller;

import java.io.IOException;
import java.util.List;

import com.fashcolor.model.Address;
import com.fashcolor.model.User;
import com.fashcolor.service.AddressService;
import com.fashcolor.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private UserService userService;
    private AddressService addressService;

    @Override
    public void init() throws ServletException {
        userService = new UserService();
        addressService = new AddressService();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("loggedInUser") == null) {

            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User sessionUser = (User) session.getAttribute("loggedInUser");

        try {

            User user = userService.getUserById(sessionUser.getUserId());

            if (user == null) {
                session.invalidate();

                response.sendRedirect(
                        request.getContextPath() + "/login"
                );
                return;
            }

            // Never expose the stored password to the JSP
            user.setPassword(null);

            List<Address> addresses =
                    addressService.getAddressesByUserId(user.getUserId());

            request.setAttribute("user", user);
            request.setAttribute("addresses", addresses);

            // Address messages
            request.setAttribute(
                    "successMessage",
                    session.getAttribute("addressSuccessMessage")
            );

            request.setAttribute(
                    "errorMessage",
                    session.getAttribute("addressErrorMessage")
            );

            // Profile messages
            request.setAttribute(
                    "profileSuccessMessage",
                    session.getAttribute("profileSuccessMessage")
            );

            request.setAttribute(
                    "profileErrorMessage",
                    session.getAttribute("profileErrorMessage")
            );

            // Password messages
            request.setAttribute(
                    "passwordSuccessMessage",
                    session.getAttribute("passwordSuccessMessage")
            );

            request.setAttribute(
                    "passwordErrorMessage",
                    session.getAttribute("passwordErrorMessage")
            );

            // Remove flash messages after displaying them
            session.removeAttribute("addressSuccessMessage");
            session.removeAttribute("addressErrorMessage");

            session.removeAttribute("profileSuccessMessage");
            session.removeAttribute("profileErrorMessage");

            session.removeAttribute("passwordSuccessMessage");
            session.removeAttribute("passwordErrorMessage");

            request.setAttribute(
                    "contentPage",
                    "/WEB-INF/views/auth/profile.jsp"
            );

            request.getRequestDispatcher(
                    "/WEB-INF/views/partials/layout.jsp"
            ).forward(request, response);

        } catch (Exception e) {

            throw new ServletException(
                    "Unable to load customer profile.", e
            );
        }
    }
}
