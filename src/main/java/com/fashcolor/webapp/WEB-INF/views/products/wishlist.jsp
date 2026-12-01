
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Collections" %>
<%@ page import="com.fashcolor.model.Product" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<%
    List<Product> wishlistProducts =
            (List<Product>) request.getAttribute("wishlistProducts");

    Integer wishlistCount =
            (Integer) request.getAttribute("wishlistCount");

    if (wishlistProducts == null) {
        wishlistProducts = Collections.emptyList();
    }

    if (wishlistCount == null) {
        wishlistCount = wishlistProducts.size();
    }
%>

<div class="wishlist-page">

    <!-- Wishlist Header -->
    <div class="wishlist-header">
        <div>
            <h1>My Wishlist</h1>
            <p>Your favourite products, all in one place.</p>
        </div>

        <span class="wishlist-count">
            <%= wishlistCount %> Items
        </span>
    </div>

    <!-- Success Message -->
    <c:if test="${not empty successMessage}">
        <div class="wishlist-message success">
            <c:out value="${successMessage}" />
        </div>
    </c:if>

    <!-- Error Message -->
    <c:if test="${not empty errorMessage}">
        <div class="wishlist-message error">
            <c:out value="${errorMessage}" />
        </div>
    </c:if>

    <% if (wishlistProducts.isEmpty()) { %>

        <!-- Empty Wishlist -->
        <div class="wishlist-empty">
            <div class="empty-icon">♡</div>

            <h2>Your wishlist is empty</h2>

            <p>You haven't saved any products yet.</p>

            <a href="${pageContext.request.contextPath}/products"
               class="continue-shopping">
                Explore Products
            </a>
        </div>

    <% } else { %>

        <!-- Wishlist Actions -->
        <div class="wishlist-actions">

            <a href="${pageContext.request.contextPath}/products"
               class="continue-link">
                Continue Shopping
            </a>

            <form action="${pageContext.request.contextPath}/wishlist"
                  method="post"
                  onsubmit="return confirm('Are you sure you want to clear your wishlist?');">

                <input type="hidden" name="action" value="clear">

                <button type="submit" class="clear-wishlist">
                    Clear Wishlist
                </button>
            </form>

        </div>

        <!-- Wishlist Products -->
        <div class="wishlist-grid">

            <% for (Product product : wishlistProducts) { %>

                <div class="wishlist-card">

                    <!-- Product Image -->
                    <a href="${pageContext.request.contextPath}/product?id=<%= product.getProductId() %>"
                       class="wishlist-image-link">

                        <% if (product.getImageUrl() != null
                                && !product.getImageUrl().trim().isEmpty()) { %>

                            <img
                                src="${pageContext.request.contextPath}/<%= product.getImageUrl().replaceFirst("^/+", "") %>"
                                alt="<%= product.getProductName() %>"
                                class="wishlist-product-image"
                                onerror="this.onerror=null; this.src='${pageContext.request.contextPath}/assets/images/products/placeholder.jpg';">

                        <% } else { %>

                            <div class="wishlist-placeholder">
                                ♡
                            </div>

                        <% } %>

                    </a>

                    <!-- Product Details -->
                    <div class="wishlist-product-details">

                        <% if (product.getBrand() != null
                                && !product.getBrand().trim().isEmpty()) { %>

                            <p class="wishlist-brand">
                                <%= product.getBrand() %>
                            </p>

                        <% } %>

                        <h3>
                            <%= product.getProductName() %>
                        </h3>

                        <div class="wishlist-price">

                            <% if (product.getDiscountPrice() != null
                                    && product.getDiscountPrice().compareTo(product.getPrice()) < 0) { %>

                                <span class="discount-price">
                                    ₹<%= product.getDiscountPrice() %>
                                </span>

                                <span class="original-price">
                                    ₹<%= product.getPrice() %>
                                </span>

                            <% } else { %>

                                <span class="regular-price">
                                    ₹<%= product.getPrice() %>
                                </span>

                            <% } %>

                        </div>

                        <% if (product.getStockQuantity() > 0) { %>

                            <p class="stock-available">In Stock</p>

                        <% } else { %>

                            <p class="stock-unavailable">Out of Stock</p>

                        <% } %>

                        <!-- Product Actions -->
                        <div class="wishlist-card-actions">

                            <a href="${pageContext.request.contextPath}/product?id=<%= product.getProductId() %>"
                               class="view-product">
                                View Product
                            </a>

                            <form action="${pageContext.request.contextPath}/wishlist"
                                  method="post">

                                <input type="hidden"
                                       name="action"
                                       value="remove">

                                <input type="hidden"
                                       name="productId"
                                       value="<%= product.getProductId() %>">

                                <button type="submit"
                                        class="remove-wishlist">
                                    Remove
                                </button>

                            </form>

                        </div>

                    </div>

                </div>

            <% } %>

        </div>

    <% } %>

</div>

<style>

.wishlist-page {
    max-width: 1200px;
    margin: 40px auto;
    padding: 0 20px;
    color: #222;
}

.wishlist-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 30px;
}

.wishlist-header h1 {
    font-size: 30px;
    margin-bottom: 8px;
}

.wishlist-header p {
    color: #777;
}

.wishlist-count {
    font-size: 14px;
    color: #555;
}

.wishlist-message {
    padding: 14px 18px;
    margin-bottom: 20px;
    border-radius: 4px;
}

.wishlist-message.success {
    background: #edf7ed;
    color: #27632a;
}

.wishlist-message.error {
    background: #fdecec;
    color: #a12626;
}

/* Empty Wishlist */

.wishlist-empty {
    text-align: center;
    padding: 80px 20px;
    border: 1px solid #eee;
}

.empty-icon {
    font-size: 65px;
    color: #999;
    margin-bottom: 15px;
}

.wishlist-empty h2 {
    margin-bottom: 12px;
}

.wishlist-empty p {
    color: #777;
    margin-bottom: 25px;
}

.continue-shopping {
    display: inline-block;
    padding: 12px 25px;
    background: #111;
    color: white;
    text-decoration: none;
}

/* Wishlist Actions */

.wishlist-actions {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 25px;
}

.continue-link {
    color: #222;
    text-decoration: none;
}

.clear-wishlist,
.remove-wishlist {
    background: none;
    border: 1px solid #222;
    padding: 9px 16px;
    cursor: pointer;
}

/* Product Grid */

.wishlist-grid {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 25px;
}

.wishlist-card {
    border: 1px solid #e8e8e8;
    background: #fff;
    overflow: hidden;
}

.wishlist-image-link {
    display: block;
    width: 100%;
    height: 300px;
    background: #f5f5f5;
    overflow: hidden;
}

.wishlist-product-image {
    width: 100%;
    height: 100%;
    object-fit: cover;
    display: block;
}

.wishlist-placeholder {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 55px;
    color: #999;
}

/* Product Information */

.wishlist-product-details {
    padding: 18px;
}

.wishlist-brand {
    color: #777;
    font-size: 12px;
    text-transform: uppercase;
    margin-bottom: 7px;
}

.wishlist-product-details h3 {
    font-size: 16px;
    font-weight: 600;
    margin-bottom: 12px;
}

.wishlist-price {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 10px;
}

.regular-price,
.discount-price {
    font-size: 17px;
    font-weight: 600;
    color: #111;
}

.original-price {
    color: #888;
    text-decoration: line-through;
    font-size: 14px;
}

.stock-available {
    color: #287a39;
    font-size: 13px;
    margin-bottom: 15px;
}

.stock-unavailable {
    color: #b32626;
    font-size: 13px;
    margin-bottom: 15px;
}

/* Card Buttons */

.wishlist-card-actions {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 10px;
    margin-top: 15px;
}

.view-product {
    display: inline-block;
    background: #111;
    color: #fff;
    text-decoration: none;
    padding: 10px 15px;
    font-size: 13px;
}

.remove-wishlist {
    color: #a12626;
    border-color: #a12626;
    font-size: 13px;
}

.view-product:hover {
    background: #333;
}

.remove-wishlist:hover {
    background: #a12626;
    color: #fff;
}

/* Responsive Layout */

@media (max-width: 900px) {
    .wishlist-grid {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }
}

@media (max-width: 600px) {
    .wishlist-header {
        align-items: flex-start;
        gap: 15px;
    }

    .wishlist-header h1 {
        font-size: 24px;
    }

    .wishlist-grid {
        grid-template-columns: 1fr;
    }

    .wishlist-image-link {
        height: 320px;
    }

    .wishlist-actions {
        gap: 15px;
    }
}

</style>
