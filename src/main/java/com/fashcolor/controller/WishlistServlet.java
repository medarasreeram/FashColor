
package com.fashcolor.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.fashcolor.model.Product;
import com.fashcolor.model.User;
import com.fashcolor.model.Wishlist;
import com.fashcolor.service.ProductService;
import com.fashcolor.service.WishlistService;

@WebServlet("/wishlist")
public class WishlistServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private WishlistService wishlistService;
    private ProductService productService;

    @Override
    public void init() throws ServletException {
        wishlistService = new WishlistService();
        productService = new ProductService();
    }

    // Display wishlist
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        User user = getLoggedInUser(request);

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            List<Wishlist> wishlistItems =
                    wishlistService.getWishlistByUserId(user.getUserId());

            List<Product> wishlistProducts = new ArrayList<>();

            for (Wishlist item : wishlistItems) {
                Product product = productService.getProductById(
                        Math.toIntExact(item.getProductId()));

                if (product != null) {
                    wishlistProducts.add(product);
                }
            }

            request.setAttribute("wishlistItems", wishlistItems);
            request.setAttribute("wishlistProducts", wishlistProducts);
            request.setAttribute(
                    "wishlistCount",
                    wishlistService.getWishlistCount(user.getUserId()));

            HttpSession session = request.getSession();

            request.setAttribute(
                    "successMessage",
                    session.getAttribute("wishlistSuccessMessage"));

            request.setAttribute(
                    "errorMessage",
                    session.getAttribute("wishlistErrorMessage"));

            session.removeAttribute("wishlistSuccessMessage");
            session.removeAttribute("wishlistErrorMessage");

            request.setAttribute(
                    "contentPage",
                    "/WEB-INF/views/products/wishlist.jsp");

            request.getRequestDispatcher(
                    "/WEB-INF/views/partials/layout.jsp")
                    .forward(request, response);

        } catch (Exception e) {
            throw new ServletException("Unable to load wishlist.", e);
        }
    }

    // Process wishlist actions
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
                        "Invalid wishlist action.");
            }

            switch (action) {
                case "add":
                    addToWishlist(request, user);
                    break;

                case "remove":
                    removeFromWishlist(request, user);
                    break;

                case "clear":
                    clearWishlist(request, user);
                    break;

                default:
                    throw new IllegalArgumentException(
                            "Unknown wishlist action.");
            }

        } catch (Exception e) {
            setErrorMessage(
                    request,
                    e.getMessage() == null
                            ? "Unable to process wishlist request."
                            : e.getMessage());
        }

        redirectToWishlist(request, response);
    }

    // Add product to wishlist
    private void addToWishlist(HttpServletRequest request, User user) {

        int productId = parsePositiveInt(
                request.getParameter("productId"));

        if (productService.getProductById(productId) == null) {
            throw new IllegalArgumentException("Product not found.");
        }

        if (wishlistService.isProductInWishlist(
                user.getUserId(), productId)) {
            throw new IllegalArgumentException(
                    "This product is already in your wishlist.");
        }

        Wishlist wishlist = new Wishlist();
        wishlist.setUserId(user.getUserId());
        wishlist.setProductId(productId);

        if (!wishlistService.addToWishlist(wishlist)) {
            throw new IllegalStateException(
                    "Unable to add product to wishlist.");
        }

        setSuccessMessage(request, "Product added to your wishlist.");
    }

    // Remove product from wishlist
    private void removeFromWishlist(HttpServletRequest request, User user) {

        int productId = parsePositiveInt(
                request.getParameter("productId"));

        if (!wishlistService.removeFromWishlist(
                user.getUserId(), productId)) {
            throw new IllegalArgumentException(
                    "Wishlist product not found.");
        }

        setSuccessMessage(request, "Product removed from your wishlist.");
    }

    // Clear wishlist
    private void clearWishlist(HttpServletRequest request, User user) {

        if (!wishlistService.clearWishlist(user.getUserId())) {
            throw new IllegalStateException(
                    "Unable to clear wishlist.");
        }

        setSuccessMessage(request, "Your wishlist has been cleared.");
    }

    // Get logged-in user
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

    // Parse positive integer
    private int parsePositiveInt(String value) {

        try {
            int number = Integer.parseInt(value);

            if (number <= 0) {
                throw new NumberFormatException();
            }

            return number;

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Please provide a valid product ID.");
        }
    }

    private void setSuccessMessage(HttpServletRequest request,
                                   String message) {
        request.getSession().setAttribute(
                "wishlistSuccessMessage", message);
    }

    private void setErrorMessage(HttpServletRequest request,
                                 String message) {
        request.getSession().setAttribute(
                "wishlistErrorMessage", message);
    }

    private void redirectToWishlist(HttpServletRequest request,
                                    HttpServletResponse response)
            throws IOException {
        response.sendRedirect(request.getContextPath() + "/wishlist");
    }
}
