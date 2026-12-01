
package com.fashcolor.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.fashcolor.dto.CartDisplayItem;
import com.fashcolor.model.Cart;
import com.fashcolor.model.CartItem;
import com.fashcolor.model.Product;
import com.fashcolor.model.ProductImage;
import com.fashcolor.model.ProductVariant;
import com.fashcolor.model.User;

import com.fashcolor.service.CartService;
import com.fashcolor.service.CartItemService;
import com.fashcolor.service.ProductService;
import com.fashcolor.service.ProductVariantService;
import com.fashcolor.service.ProductImageService;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private CartService cartService;
    private CartItemService cartItemService;
    private ProductService productService;
    private ProductVariantService productVariantService;
    private ProductImageService productImageService;

    @Override
    public void init() throws ServletException {

        cartService = new CartService();
        cartItemService = new CartItemService();
        productService = new ProductService();
        productVariantService = new ProductVariantService();
        productImageService = new ProductImageService();
    }

    // DISPLAY SHOPPING CART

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

            Cart cart = getOrCreateCart(user.getUserId());

            if (cart == null) {
                throw new IllegalStateException(
                        "Unable to load your shopping cart."
                );
            }

            List<CartItem> cartItems =
                    cartItemService.getCartItemsByCartId(
                            cart.getCartId()
                    );

            List<CartDisplayItem> displayItems =
                    new ArrayList<>();

            BigDecimal cartTotal = BigDecimal.ZERO;

            int totalItemQuantity = 0;

            if (cartItems != null) {

                for (CartItem cartItem : cartItems) {

                    if (cartItem == null) {
                        continue;
                    }

                    // GET PRODUCT

                    Product product =
                            productService.getProductById(
                                    cartItem.getProductId()
                            );

                    if (product == null) {
                        throw new IllegalStateException(
                                "A product in your cart could not be found."
                        );
                    }

                    // GET VARIANT

                    ProductVariant variant = null;

                    if (cartItem.getVariantId() > 0) {

                        variant =
                                productVariantService.getVariantById(
                                        cartItem.getVariantId()
                                );
                    }

                    // GET IMAGE SAFELY

                    ProductImage primaryImage = null;

                    try {

                        primaryImage =
                                productImageService.getPrimaryImage(
                                        cartItem.getProductId()
                                );

                    } catch (Exception imageException) {

                        // Do not stop cart loading if image lookup fails.

                        imageException.printStackTrace();
                    }

                    // BUILD CART DISPLAY ITEM

                    CartDisplayItem displayItem =
                            new CartDisplayItem();

                    displayItem.setCartItem(cartItem);
                    displayItem.setProduct(product);
                    displayItem.setVariant(variant);
                    displayItem.setPrimaryImage(primaryImage);

                    displayItems.add(displayItem);

                    // CALCULATE QUANTITY

                    totalItemQuantity += cartItem.getQuantity();

                    // CALCULATE TOTAL USING CART ITEM PRICE

                    BigDecimal itemPrice = cartItem.getPrice();

                    if (itemPrice == null) {
                        itemPrice = product.getPrice();
                    }

                    if (itemPrice != null) {

                        BigDecimal itemTotal = itemPrice.multiply(
                                BigDecimal.valueOf(
                                        cartItem.getQuantity()
                                )
                        );

                        cartTotal = cartTotal.add(itemTotal);
                    }
                }
            }

            // SET CART DATA

            request.setAttribute("cart", cart);
            request.setAttribute("cartItems", cartItems);
            request.setAttribute("displayItems", displayItems);

            request.setAttribute("cartTotal", cartTotal);

            request.setAttribute(
                    "cartItemCount",
                    displayItems.size()
            );

            request.setAttribute(
                    "totalItemQuantity",
                    totalItemQuantity
            );

            // UPDATE SESSION CART COUNT

            HttpSession session = request.getSession();

            session.setAttribute(
                    "cartItemCount",
                    totalItemQuantity
            );

            // SUCCESS AND ERROR MESSAGES

            request.setAttribute(
                    "successMessage",
                    session.getAttribute("cartSuccessMessage")
            );

            request.setAttribute(
                    "errorMessage",
                    session.getAttribute("cartErrorMessage")
            );

            session.removeAttribute("cartSuccessMessage");
            session.removeAttribute("cartErrorMessage");

            // LOAD CART JSP

            request.setAttribute(
                    "contentPage",
                    "/WEB-INF/views/cart/cart.jsp"
            );

            request.getRequestDispatcher(
                    "/WEB-INF/views/partials/layout.jsp"
            ).forward(request, response);

        } catch (Exception e) {

            e.printStackTrace();

            throw new ServletException(
                    "Error loading shopping cart.",
                    e
            );
        }
    }

    // PROCESS CART ACTIONS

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

        String action = request.getParameter("action");

        if (action == null || action.isBlank()) {

            setErrorMessage(request, "Invalid cart action.");

            redirectToCart(request, response);
            return;
        }

        try {

            Cart cart = getOrCreateCart(user.getUserId());

            if (cart == null) {
                throw new IllegalStateException(
                        "Unable to access your shopping cart."
                );
            }

            switch (action) {

                case "add":
                    addProductToCart(request, cart);
                    break;

                case "update":
                    updateCartItem(request, cart);
                    break;

                case "remove":
                    removeCartItem(request, cart);
                    break;

                case "clear":
                    clearCart(request, cart);
                    break;

                default:
                    throw new IllegalArgumentException(
                            "Unknown cart action."
                    );
            }

        } catch (Exception e) {

            e.printStackTrace();

            setErrorMessage(
                    request,
                    e.getMessage() == null
                            ? "Something went wrong. Please try again."
                            : e.getMessage()
            );
        }

        redirectToCart(request, response);
    }

    // ADD PRODUCT TO CART

    private void addProductToCart(
            HttpServletRequest request,
            Cart cart) {

        int productId = parsePositiveInt(
                request.getParameter("productId")
        );

        int variantId = parsePositiveInt(
                request.getParameter("variantId")
        );

        int quantity = parsePositiveInt(
                request.getParameter("quantity")
        );

        Product product =
                productService.getProductById(productId);

        if (product == null || !product.isActive()) {
            throw new IllegalArgumentException(
                    "This product is currently unavailable."
            );
        }

        ProductVariant variant =
                productVariantService.getVariantById(variantId);

        if (variant == null
                || variant.getProductId() != productId) {

            throw new IllegalArgumentException(
                    "Invalid product size or color selection."
            );
        }

        if (variant.getStockQuantity() < quantity) {
            throw new IllegalArgumentException(
                    "Requested quantity is not available for this size and color."
            );
        }

        CartItem existingItem =
                cartItemService.getCartItemByVariantId(
                        cart.getCartId(),
                        productId,
                        variantId
                );

        boolean success;

        if (existingItem != null) {

            int newQuantity =
                    existingItem.getQuantity() + quantity;

            if (newQuantity > variant.getStockQuantity()) {
                throw new IllegalArgumentException(
                        "You cannot add more than the available stock for this variant."
                );
            }

            success = cartItemService.updateCartItemQuantity(
                    existingItem.getCartItemId(),
                    newQuantity
            );

        } else {

            CartItem cartItem = new CartItem();

            cartItem.setCartId(cart.getCartId());
            cartItem.setProductId(productId);
            cartItem.setVariantId(variantId);
            cartItem.setQuantity(quantity);
            cartItem.setPrice(product.getPrice());

            success = cartItemService.addCartItem(cartItem);
        }

        if (!success) {
            throw new IllegalStateException(
                    "Unable to add product to cart."
            );
        }

        setSuccessMessage(
                request,
                "Product added to your cart."
        );
    }

    // UPDATE CART ITEM

    private void updateCartItem(
            HttpServletRequest request,
            Cart cart) {

        int cartItemId = parsePositiveInt(
                request.getParameter("cartItemId")
        );

        int quantity = parsePositiveIntAllowZero(
                request.getParameter("quantity")
        );

        CartItem cartItem =
                cartItemService.getCartItemById(cartItemId);

        if (cartItem == null
                || cartItem.getCartId() != cart.getCartId()) {

            throw new IllegalArgumentException(
                    "Cart item not found."
            );
        }

        if (quantity == 0) {

            boolean removed =
                    cartItemService.removeCartItem(cartItemId);

            if (!removed) {
                throw new IllegalStateException(
                        "Unable to remove product from cart."
                );
            }

            setSuccessMessage(
                    request,
                    "Product removed from your cart."
            );

            return;
        }

        Product product =
                productService.getProductById(
                        cartItem.getProductId()
                );

        if (product == null || !product.isActive()) {
            throw new IllegalArgumentException(
                    "This product is currently unavailable."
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
                        "The selected product variant is unavailable."
                );
            }

            availableStock = variant.getStockQuantity();

        } else {

            availableStock = product.getStockQuantity();
        }

        if (quantity > availableStock) {
            throw new IllegalArgumentException(
                    "Requested quantity is not available."
            );
        }

        boolean success =
                cartItemService.updateCartItemQuantity(
                        cartItemId,
                        quantity
                );

        if (!success) {
            throw new IllegalStateException(
                    "Unable to update product quantity."
            );
        }

        setSuccessMessage(
                request,
                "Cart quantity updated successfully."
        );
    }

    // REMOVE CART ITEM

    private void removeCartItem(
            HttpServletRequest request,
            Cart cart) {

        int cartItemId = parsePositiveInt(
                request.getParameter("cartItemId")
        );

        CartItem cartItem =
                cartItemService.getCartItemById(cartItemId);

        if (cartItem == null
                || cartItem.getCartId() != cart.getCartId()) {

            throw new IllegalArgumentException(
                    "Cart item not found."
            );
        }

        boolean success =
                cartItemService.removeCartItem(cartItemId);

        if (!success) {
            throw new IllegalStateException(
                    "Unable to remove product from cart."
            );
        }

        setSuccessMessage(
                request,
                "Product removed from your cart."
        );
    }

    // CLEAR CART

    private void clearCart(
            HttpServletRequest request,
            Cart cart) {

        boolean success =
                cartItemService.clearCart(cart.getCartId());

        if (!success) {
            throw new IllegalStateException(
                    "Unable to clear your cart."
            );
        }

        setSuccessMessage(
                request,
                "Your shopping cart has been cleared."
        );
    }

    // GET OR CREATE CART

    private Cart getOrCreateCart(int userId) {

        Cart cart = cartService.getCartByUserId(userId);

        if (cart != null) {
            return cart;
        }

        if (!cartService.cartExistsForUser(userId)) {

            Cart newCart = new Cart();

            newCart.setUserId(userId);

            boolean created =
                    cartService.createCart(newCart);

            if (!created) {
                return null;
            }
        }

        return cartService.getCartByUserId(userId);
    }

    // GET LOGGED-IN USER

    private User getLoggedInUser(
            HttpServletRequest request) {

        HttpSession session =
                request.getSession(false);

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
                    "Please provide a valid positive number."
            );
        }
    }

    // PARSE ZERO OR POSITIVE INTEGER

    private int parsePositiveIntAllowZero(String value) {

        try {

            int number = Integer.parseInt(value);

            if (number < 0) {
                throw new NumberFormatException();
            }

            return number;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Please provide a valid quantity."
            );
        }
    }

    // SUCCESS MESSAGE

    private void setSuccessMessage(
            HttpServletRequest request,
            String message) {

        request.getSession().setAttribute(
                "cartSuccessMessage",
                message
        );
    }

    // ERROR MESSAGE

    private void setErrorMessage(
            HttpServletRequest request,
            String message) {

        request.getSession().setAttribute(
                "cartErrorMessage",
                message
        );
    }

    // REDIRECT TO CART

    private void redirectToCart(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        response.sendRedirect(
                request.getContextPath() + "/cart"
        );
    }
}
