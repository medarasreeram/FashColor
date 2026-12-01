
package com.fashcolor.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.fashcolor.dto.CartDisplayItem;
import com.fashcolor.model.Address;
import com.fashcolor.model.Cart;
import com.fashcolor.model.CartItem;
import com.fashcolor.model.OrderItem;
import com.fashcolor.model.Product;
import com.fashcolor.model.ProductImage;
import com.fashcolor.model.ProductVariant;
import com.fashcolor.model.User;
import com.fashcolor.service.AddressService;
import com.fashcolor.service.CartService;
import com.fashcolor.service.CartItemService;
import com.fashcolor.service.ProductService;
import com.fashcolor.service.ProductVariantService;
import com.fashcolor.service.ProductImageService;
import com.fashcolor.service.CheckoutService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private AddressService addressService;
    private CartService cartService;
    private CartItemService cartItemService;
    private ProductService productService;
    private ProductVariantService productVariantService;
    private ProductImageService productImageService;
    private CheckoutService checkoutService;

    @Override
    public void init() throws ServletException {

        addressService = new AddressService();
        cartService = new CartService();
        cartItemService = new CartItemService();
        productService = new ProductService();
        productVariantService = new ProductVariantService();
        productImageService = new ProductImageService();
        checkoutService = new CheckoutService();
    }

    // DISPLAY CHECKOUT PAGE

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        User user = getLoggedInUser(request);

        if (user == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login"
            );
            return;
        }

        try {

            loadCheckoutData(request, user);

            request.setAttribute(
                    "contentPage",
                    "/WEB-INF/views/checkout/checkout.jsp"
            );

            request.getRequestDispatcher(
                    "/WEB-INF/views/partials/layout.jsp"
            ).forward(request, response);

        } catch (Exception e) {

            e.printStackTrace();

            throw new ServletException(
                    "Unable to load checkout page.", e
            );
        }
    }

    // PROCESS CHECKOUT

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        User user = getLoggedInUser(request);

        if (user == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login"
            );
            return;
        }

        try {

            HttpSession session = request.getSession();

            // 1. VALIDATE CHECKOUT TOKEN

            String submittedToken =
                    request.getParameter("checkoutToken");

            String sessionToken =
                    (String) session.getAttribute("checkoutToken");

            if (submittedToken == null
                    || sessionToken == null
                    || !sessionToken.equals(submittedToken)) {

                throw new IllegalArgumentException(
                        "This checkout request has expired. Please try again."
                );
            }

            session.removeAttribute("checkoutToken");

            int userId = user.getUserId();

            // 2. VALIDATE ADDRESS

            int addressId = parsePositiveInt(
                    request.getParameter("addressId")
            );

            if (!addressService.addressBelongsToUser(
                    userId, addressId)) {

                throw new IllegalArgumentException(
                        "Please select a valid delivery address."
                );
            }

            // 3. VALIDATE PAYMENT METHOD

            String paymentMethod =
                    request.getParameter("paymentMethod");

            if (!"COD".equals(paymentMethod)) {

                throw new IllegalArgumentException(
                        "Please select a valid payment method."
                );
            }

            // 4. GET CUSTOMER CART

            Cart cart = cartService.getCartByUserId(userId);

            if (cart == null) {

                throw new IllegalStateException(
                        "Your shopping cart is empty."
                );
            }

            List<CartItem> cartItems =
                    cartItemService.getCartItemsByCartId(
                            cart.getCartId()
                    );

            if (cartItems == null || cartItems.isEmpty()) {

                throw new IllegalStateException(
                        "Your shopping cart is empty."
                );
            }

            List<OrderItem> orderItems = new ArrayList<>();

            BigDecimal totalAmount = BigDecimal.ZERO;

            // 5. VALIDATE PRODUCTS, VARIANTS AND STOCK

            for (CartItem cartItem : cartItems) {

                if (cartItem == null
                        || cartItem.getQuantity() <= 0) {

                    throw new IllegalArgumentException(
                            "Invalid product quantity in your cart."
                    );
                }

                Product product =
                        productService.getProductById(
                                cartItem.getProductId()
                        );

                if (product == null || !product.isActive()) {

                    throw new IllegalArgumentException(
                            "A product in your cart is unavailable."
                    );
                }

                int availableStock;

                if (cartItem.getVariantId() > 0) {

                    ProductVariant variant =
                            productVariantService.getVariantById(
                                    cartItem.getVariantId()
                            );

                    if (variant == null
                            || variant.getProductId()
                                    != cartItem.getProductId()) {

                        throw new IllegalArgumentException(
                                "A selected product variant is unavailable."
                        );
                    }

                    availableStock = variant.getStockQuantity();

                } else {

                    availableStock = product.getStockQuantity();
                }

                if (cartItem.getQuantity() > availableStock) {

                    throw new IllegalArgumentException(
                            "Insufficient stock for "
                                    + product.getProductName() + "."
                    );
                }

                // USE CURRENT DATABASE PRICE

                BigDecimal price = product.getPrice();

                if (price == null || price.signum() <= 0) {

                    throw new IllegalStateException(
                            "Invalid product price."
                    );
                }

                BigDecimal itemTotal = price.multiply(
                        BigDecimal.valueOf(cartItem.getQuantity())
                );

                totalAmount = totalAmount.add(itemTotal);

                // PREPARE ORDER ITEM

                OrderItem orderItem = new OrderItem();

                orderItem.setProductId(product.getProductId());
                orderItem.setVariantId(cartItem.getVariantId());
                orderItem.setProductName(product.getProductName());
                orderItem.setQuantity(cartItem.getQuantity());
                orderItem.setPrice(price);

                orderItems.add(orderItem);
            }

            if (totalAmount.signum() <= 0) {

                throw new IllegalStateException(
                        "Invalid checkout total."
                );
            }

            // 6. PLACE ORDER

            int orderId = checkoutService.placeOrder(
                    userId,
                    addressId,
                    cart.getCartId(),
                    orderItems,
                    totalAmount
            );

            if (orderId <= 0) {

                throw new IllegalStateException(
                        "Unable to place your order. Please check your cart and try again."
                );
            }

            // 7. UPDATE CART COUNT

            session.setAttribute("cartItemCount", 0);

            session.setAttribute(
                    "checkoutSuccessMessage",
                    "Your order has been placed successfully."
            );

            // 8. REDIRECT TO CONFIRMATION

            response.sendRedirect(
                    request.getContextPath()
                            + "/order-confirmation?orderId=" + orderId
            );

        } catch (IllegalArgumentException
                | IllegalStateException e) {

            HttpSession session = request.getSession();

            session.setAttribute(
                    "checkoutErrorMessage",
                    e.getMessage()
            );

            response.sendRedirect(
                    request.getContextPath() + "/checkout"
            );

        } catch (Exception e) {

            e.printStackTrace();

            HttpSession session = request.getSession();

            session.setAttribute(
                    "checkoutErrorMessage",
                    "Unable to complete checkout. Please try again."
            );

            response.sendRedirect(
                    request.getContextPath() + "/checkout"
            );
        }
    }

    // LOAD CHECKOUT DATA

    private void loadCheckoutData(
            HttpServletRequest request,
            User user) {

        int userId = user.getUserId();

        List<Address> addresses =
                addressService.getAddressesByUserId(userId);

        Cart cart = cartService.getCartByUserId(userId);

        List<CartDisplayItem> displayItems =
                new ArrayList<>();

        BigDecimal cartTotal = BigDecimal.ZERO;

        if (cart != null) {

            List<CartItem> cartItems =
                    cartItemService.getCartItemsByCartId(
                            cart.getCartId()
                    );

            if (cartItems != null) {

                for (CartItem cartItem : cartItems) {

                    if (cartItem == null
                            || cartItem.getQuantity() <= 0) {

                        throw new IllegalStateException(
                                "Your cart contains an invalid item."
                        );
                    }

                    // GET PRODUCT

                    Product product =
                            productService.getProductById(
                                    cartItem.getProductId()
                            );

                    if (product == null || !product.isActive()) {

                        throw new IllegalStateException(
                                "A product in your cart is unavailable."
                        );
                    }

                    // GET CURRENT PRODUCT PRICE

                    BigDecimal price = product.getPrice();

                    if (price == null || price.signum() <= 0) {

                        throw new IllegalStateException(
                                "A product in your cart has an invalid price."
                        );
                    }

                    BigDecimal itemTotal = price.multiply(
                            BigDecimal.valueOf(cartItem.getQuantity())
                    );

                    cartTotal = cartTotal.add(itemTotal);

                    // GET SELECTED VARIANT

                    ProductVariant variant = null;

                    if (cartItem.getVariantId() > 0) {

                        variant =
                                productVariantService.getVariantById(
                                        cartItem.getVariantId()
                                );
                    }

                    // GET PRODUCT IMAGE SAFELY

                    ProductImage primaryImage = null;

                    try {

                        primaryImage =
                                productImageService.getPrimaryImage(
                                        cartItem.getProductId()
                                );

                    } catch (Exception imageException) {

                        // Image failure must not prevent
                        // product details from appearing.

                        imageException.printStackTrace();
                    }

                    // BUILD DISPLAY ITEM

                    CartDisplayItem displayItem =
                            new CartDisplayItem();

                    displayItem.setCartItem(cartItem);
                    displayItem.setProduct(product);
                    displayItem.setVariant(variant);
                    displayItem.setPrimaryImage(primaryImage);

                    displayItems.add(displayItem);
                }
            }
        }

        // GENERATE CHECKOUT TOKEN

        HttpSession session = request.getSession();

        String checkoutToken = UUID.randomUUID().toString();

        session.setAttribute("checkoutToken", checkoutToken);

        request.setAttribute("checkoutToken", checkoutToken);

        // SEND DATA TO JSP

        request.setAttribute("loggedInUser", user);
        request.setAttribute("addresses", addresses);
        request.setAttribute("displayItems", displayItems);
        request.setAttribute("cartTotal", cartTotal);

        request.setAttribute(
                "successMessage",
                session.getAttribute("checkoutSuccessMessage")
        );

        request.setAttribute(
                "errorMessage",
                session.getAttribute("checkoutErrorMessage")
        );

        session.removeAttribute("checkoutSuccessMessage");
        session.removeAttribute("checkoutErrorMessage");
    }

    // GET LOGGED-IN USER

    private User getLoggedInUser(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if (session == null) {
            return null;
        }

        Object loggedInUser =
                session.getAttribute("loggedInUser");

        if (loggedInUser instanceof User) {
            return (User) loggedInUser;
        }

        return null;
    }

    // PARSE POSITIVE INTEGER

    private int parsePositiveInt(String value) {

        try {

            int number = Integer.parseInt(value);

            if (number <= 0) {
                throw new NumberFormatException();
            }

            return number;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Please select a valid delivery address."
            );
        }
    }
}
