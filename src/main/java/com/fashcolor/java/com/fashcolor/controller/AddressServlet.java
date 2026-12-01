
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

@WebServlet("/addresses")
public class AddressServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private AddressService addressService;
    private UserService userService;

    @Override
    public void init() throws ServletException {
        addressService = new AddressService();
        userService = new UserService();
    }

    // Display customer profile and saved addresses
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        User sessionUser = getLoggedInUser(request);

        if (sessionUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            User user = userService.getUserById(sessionUser.getUserId());

            if (user == null) {
                request.getSession().invalidate();
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }

            user.setPassword(null);

            List<Address> addresses =
                    addressService.getAddressesByUserId(user.getUserId());

            request.setAttribute("user", user);
            request.setAttribute("addresses", addresses);

            HttpSession session = request.getSession();

            request.setAttribute(
                    "successMessage",
                    session.getAttribute("addressSuccessMessage"));

            request.setAttribute(
                    "errorMessage",
                    session.getAttribute("addressErrorMessage"));

            session.removeAttribute("addressSuccessMessage");
            session.removeAttribute("addressErrorMessage");

            request.setAttribute(
                    "contentPage",
                    "/WEB-INF/views/auth/profile.jsp");

            request.getRequestDispatcher(
                    "/WEB-INF/views/partials/layout.jsp")
                    .forward(request, response);

        } catch (Exception e) {
            throw new ServletException(
                    "Unable to load customer addresses.", e);
        }
    }

    // Add, update, delete or set default address
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        User user = getLoggedInUser(request);

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");

        try {
            if (action == null || action.isBlank()) {
                throw new IllegalArgumentException(
                        "Invalid address action.");
            }

            switch (action) {

                case "add":
                    addAddress(request, user);
                    break;

                case "update":
                    updateAddress(request, user);
                    break;

                case "delete":
                    deleteAddress(request, user);
                    break;

                case "default":
                    setDefaultAddress(request, user);
                    break;

                default:
                    throw new IllegalArgumentException(
                            "Unknown address action.");
            }

        } catch (Exception e) {
            request.getSession().setAttribute(
                    "addressErrorMessage",
                    e.getMessage() == null
                            ? "Unable to process your address."
                            : e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/addresses");
    }

    // Add a new delivery address
    private void addAddress(HttpServletRequest request, User user) {

        Address address = createAddressFromRequest(request);

        address.setUserId(user.getUserId());
        address.setDefaultAddress(
                addressService.getAddressesByUserId(user.getUserId())
                        .isEmpty());

        boolean success = addressService.addAddress(address);

        if (!success) {
            throw new IllegalStateException(
                    "Unable to save your delivery address.");
        }

        setSuccessMessage(request, "Delivery address added successfully.");
    }

    // Update an existing address
    private void updateAddress(HttpServletRequest request, User user) {

        int addressId = parsePositiveInt(
                request.getParameter("addressId"));

        if (!addressService.addressBelongsToUser(
                user.getUserId(), addressId)) {

            throw new IllegalArgumentException(
                    "Address not found.");
        }

        Address address = createAddressFromRequest(request);

        address.setAddressId(addressId);
        address.setUserId(user.getUserId());

        boolean success = addressService.updateAddress(address);

        if (!success) {
            throw new IllegalStateException(
                    "Unable to update your delivery address.");
        }

        setSuccessMessage(request, "Delivery address updated successfully.");
    }

    // Delete an address
    private void deleteAddress(HttpServletRequest request, User user) {

        int addressId = parsePositiveInt(
                request.getParameter("addressId"));

        if (!addressService.addressBelongsToUser(
                user.getUserId(), addressId)) {

            throw new IllegalArgumentException(
                    "Address not found.");
        }

        boolean success = addressService.deleteAddress(addressId);

        if (!success) {
            throw new IllegalStateException(
                    "Unable to delete your delivery address.");
        }

        setSuccessMessage(request, "Delivery address deleted successfully.");
    }

    // Set an address as default
    private void setDefaultAddress(HttpServletRequest request, User user) {

        int addressId = parsePositiveInt(
                request.getParameter("addressId"));

        boolean success = addressService.setDefaultAddress(
                user.getUserId(), addressId);

        if (!success) {
            throw new IllegalStateException(
                    "Unable to set the default delivery address.");
        }

        setSuccessMessage(request, "Default address updated successfully.");
    }

    // Build an address from submitted form fields
    private Address createAddressFromRequest(HttpServletRequest request) {

        String addressLine = request.getParameter("addressLine1");
        String city = request.getParameter("city");
        String state = request.getParameter("state");
        String postalCode = request.getParameter("postalCode");
        String country = request.getParameter("country");

        if (addressLine == null || addressLine.isBlank()
                || city == null || city.isBlank()) {

            throw new IllegalArgumentException(
                    "Address and city are required.");
        }

        Address address = new Address();

        address.setAddressLine1(addressLine.trim());
        address.setCity(city.trim());
        address.setState(state == null ? null : state.trim());
        address.setPostalCode(
                postalCode == null ? null : postalCode.trim());

        address.setCountry(
                country == null || country.isBlank()
                        ? "India"
                        : country.trim());

        return address;
    }

    private User getLoggedInUser(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if (session == null) {
            return null;
        }

        Object loggedInUser = session.getAttribute("loggedInUser");

        if (loggedInUser instanceof User) {
            return (User) loggedInUser;
        }

        return null;
    }

    private int parsePositiveInt(String value) {

        try {
            int number = Integer.parseInt(value);

            if (number <= 0) {
                throw new NumberFormatException();
            }

            return number;

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Please select a valid address.");
        }
    }

    private void setSuccessMessage(HttpServletRequest request,
                                   String message) {

        request.getSession().setAttribute(
                "addressSuccessMessage", message);
    }
}
