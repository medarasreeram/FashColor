
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<style>
    .cart-page {
        width: 100%;
        max-width: 1280px;
        margin: 0 auto;
        padding: 55px 28px 80px;
        box-sizing: border-box;
        color: #171717;
        font-family: inherit;
    }

    .cart-page * { box-sizing: border-box; }

    .cart-header {
        display: flex;
        justify-content: space-between;
        align-items: flex-end;
        gap: 25px;
        padding-bottom: 30px;
        border-bottom: 1px solid #e8e8e8;
        margin-bottom: 28px;
    }

    .cart-eyebrow {
        color: #888;
        font-size: 11px;
        font-weight: 700;
        letter-spacing: 2.5px;
        margin: 0 0 12px;
    }

    .cart-header h1 {
        font-size: clamp(30px, 4vw, 43px);
        font-weight: 700;
        letter-spacing: -1.5px;
        margin: 0 0 9px;
    }

    .cart-header > div > p:last-child {
        color: #777;
        font-size: 14px;
        margin: 0;
    }

    .continue-shopping {
        color: #222;
        text-decoration: none;
        font-size: 13px;
        font-weight: 600;
        border-bottom: 1px solid #222;
        padding-bottom: 5px;
        white-space: nowrap;
        transition: opacity .2s;
    }

    .continue-shopping:hover { opacity: .55; }

    .cart-message {
        padding: 15px 18px;
        margin-bottom: 25px;
        border-radius: 5px;
        font-size: 14px;
    }

    .success-message {
        color: #246b3b;
        background: #f0f8f1;
        border: 1px solid #d6ead9;
    }

    .error-message {
        color: #a12b2b;
        background: #fff2f2;
        border: 1px solid #f0d2d2;
    }

    .cart-layout {
        display: grid;
        grid-template-columns: minmax(0, 1fr) 350px;
        gap: 35px;
        align-items: start;
    }

    .cart-items-section { min-width: 0; }

    .cart-items-heading {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 17px;
    }

    .cart-items-heading h2 {
        font-size: 19px;
        font-weight: 700;
        margin: 0;
    }

    .cart-items-heading span {
        color: #888;
        font-size: 13px;
    }

    .cart-item-card {
        display: grid;
        grid-template-columns: 145px minmax(0, 1fr) auto;
        gap: 22px;
        padding: 22px 0;
        border-bottom: 1px solid #eaeaea;
    }

    .cart-product-image {
        width: 145px;
        height: 175px;
        background: #f5f5f5;
        overflow: hidden;
        border-radius: 4px;
    }

    .cart-product-image img {
        display: block;
        width: 100%;
        height: 100%;
        object-fit: cover;
    }

    .no-product-image {
        width: 100%;
        height: 100%;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #aaa;
        font-size: 28px;
    }

    .cart-product-details {
        min-width: 0;
        padding-top: 4px;
    }

    .cart-product-details h3 {
        font-size: 16px;
        font-weight: 650;
        line-height: 1.4;
        margin: 0 0 7px;
    }

    .cart-product-brand {
        color: #888;
        font-size: 12px;
        margin: 0 0 13px;
    }

    .cart-variant-info {
        display: flex;
        flex-wrap: wrap;
        gap: 8px 17px;
        margin-bottom: 13px;
    }

    .cart-variant-info span {
        color: #666;
        background: #f5f5f5;
        border-radius: 3px;
        padding: 6px 9px;
        font-size: 12px;
    }

    .cart-unit-price {
        font-size: 14px;
        font-weight: 650;
        margin: 0 0 17px;
    }

    /* AUTOMATIC QUANTITY CONTROLS */

    .cart-quantity-form {
        display: flex;
        align-items: center;
        flex-wrap: wrap;
        gap: 9px;
    }

    .cart-quantity-form label {
        color: #777;
        font-size: 12px;
    }

    .quantity-control {
        display: inline-flex;
        align-items: center;
        height: 36px;
        border: 1px solid #d8d8d8;
        border-radius: 4px;
        overflow: hidden;
        background: #fff;
    }

    .quantity-btn {
        width: 35px;
        height: 35px;
        display: flex;
        align-items: center;
        justify-content: center;
        border: none;
        background: #f5f5f5;
        color: #222;
        font-size: 19px;
        font-weight: 500;
        cursor: pointer;
        transition: background .2s, color .2s;
    }

    .quantity-btn:hover {
        background: #222;
        color: #fff;
    }

    .quantity-btn:disabled {
        opacity: .5;
        cursor: wait;
    }

    .cart-quantity-form input[type="number"] {
        width: 43px;
        height: 35px;
        padding: 0;
        border: none;
        border-left: 1px solid #e5e5e5;
        border-right: 1px solid #e5e5e5;
        border-radius: 0;
        text-align: center;
        font-size: 13px;
        font-weight: 600;
        color: #222;
        background: #fff;
        outline: none;
        appearance: textfield;
        -moz-appearance: textfield;
    }

    .cart-quantity-form input[type="number"]::-webkit-inner-spin-button,
    .cart-quantity-form input[type="number"]::-webkit-outer-spin-button {
        -webkit-appearance: none;
        margin: 0;
    }

    .cart-item-actions {
        min-width: 95px;
        display: flex;
        flex-direction: column;
        justify-content: space-between;
        align-items: flex-end;
        padding-top: 5px;
        padding-bottom: 2px;
    }

    .cart-line-total {
        font-size: 15px;
        font-weight: 700;
        white-space: nowrap;
        margin: 0;
    }

    .remove-cart-item {
        display: inline-flex;
        align-items: center;
        gap: 7px;
        border: 0;
        background: transparent;
        color: #888;
        font-size: 12px;
        cursor: pointer;
        padding: 7px 0;
        transition: color .2s;
    }

    .remove-cart-item:hover { color: #c62828; }

    .clear-cart-form {
        display: flex;
        justify-content: flex-end;
        margin-top: 22px;
    }

    .clear-cart-button {
        background: transparent;
        border: 0;
        color: #888;
        font-size: 12px;
        text-decoration: underline;
        cursor: pointer;
        padding: 7px 0;
    }

    .clear-cart-button:hover { color: #c62828; }

    .cart-summary {
        position: sticky;
        top: 25px;
        padding: 27px 24px;
        background: #fafafa;
        border: 1px solid #eaeaea;
        border-radius: 5px;
    }

    .cart-summary h2 {
        font-size: 19px;
        font-weight: 700;
        margin: 0 0 25px;
    }

    .summary-row {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        gap: 12px;
        margin-bottom: 19px;
        font-size: 13px;
        color: #666;
    }

    .summary-row span:last-child {
        text-align: right;
        color: #222;
    }

    .summary-divider {
        height: 1px;
        background: #dedede;
        margin: 22px 0;
    }

    .summary-total {
        display: flex;
        justify-content: space-between;
        align-items: center;
        gap: 12px;
        margin-bottom: 23px;
    }

    .summary-total span {
        font-size: 15px;
        font-weight: 650;
    }

    .summary-total strong {
        font-size: 21px;
        font-weight: 750;
        white-space: nowrap;
    }

    .checkout-button {
        min-height: 49px;
        width: 100%;
        display: flex;
        justify-content: center;
        align-items: center;
        gap: 12px;
        padding: 13px 15px;
        background: #171717;
        border: 1px solid #171717;
        border-radius: 3px;
        color: #fff;
        font-size: 13px;
        font-weight: 650;
        text-decoration: none;
        transition: .2s;
    }

    .checkout-button:hover {
        background: #fff;
        color: #171717;
    }

    .secure-checkout {
        text-align: center;
        color: #888;
        font-size: 11px;
        margin: 17px 0 0;
    }

    .secure-checkout i { margin-right: 5px; }

    .empty-cart {
        max-width: 600px;
        margin: 75px auto;
        padding: 45px 25px;
        text-align: center;
    }

    .empty-cart-icon {
        width: 85px;
        height: 85px;
        display: flex;
        justify-content: center;
        align-items: center;
        margin: 0 auto 24px;
        border-radius: 50%;
        background: #f5f5f5;
        color: #333;
        font-size: 30px;
    }

    .empty-cart h2 {
        font-size: 25px;
        margin: 0 0 12px;
    }

    .empty-cart > p {
        color: #888;
        font-size: 14px;
        margin-bottom: 27px;
    }

    .shop-now-button {
        display: inline-flex;
        justify-content: center;
        align-items: center;
        padding: 14px 27px;
        background: #171717;
        color: #fff;
        border: 1px solid #171717;
        border-radius: 3px;
        text-decoration: none;
        font-size: 13px;
        font-weight: 650;
        transition: .2s;
    }

    .shop-now-button:hover {
        background: #fff;
        color: #171717;
    }

    @media (max-width: 900px) {
        .cart-layout {
            grid-template-columns: minmax(0, 1fr) 300px;
            gap: 22px;
        }

        .cart-item-card {
            grid-template-columns: 115px minmax(0, 1fr);
            gap: 16px;
        }

        .cart-product-image {
            width: 115px;
            height: 150px;
        }

        .cart-item-actions {
            grid-column: 2;
            flex-direction: row;
            align-items: center;
            min-width: 0;
            padding: 0;
        }
    }

    @media (max-width: 680px) {
        .cart-page { padding: 35px 17px 55px; }

        .cart-header {
            align-items: flex-start;
            flex-direction: column;
            gap: 18px;
        }

        .cart-layout {
            grid-template-columns: 1fr;
            gap: 30px;
        }

        .cart-item-card {
            grid-template-columns: 100px minmax(0, 1fr);
            gap: 13px;
        }

        .cart-product-image {
            width: 100px;
            height: 135px;
        }

        .cart-product-details h3 { font-size: 14px; }

        .cart-product-brand { margin-bottom: 9px; }

        .cart-variant-info {
            gap: 6px;
            margin-bottom: 9px;
        }

        .cart-variant-info span {
            font-size: 11px;
            padding: 5px 7px;
        }

        .cart-unit-price { margin-bottom: 11px; }

        .cart-item-actions { grid-column: 2; }

        .cart-summary {
            position: static;
            padding: 23px 19px;
        }
    }
</style>

<section class="cart-page">

    <div class="cart-header">
        <div>
            <p class="cart-eyebrow">YOUR SHOPPING BAG</p>
            <h1>Shopping Cart</h1>
            <p>Review your selected items before checkout.</p>
        </div>

        <a href="${pageContext.request.contextPath}/products"
           class="continue-shopping">
            <i class="fa-solid fa-arrow-left"></i>
            Continue Shopping
        </a>
    </div>

    <c:if test="${not empty successMessage}">
        <div class="cart-message success-message">
            <i class="fa-solid fa-circle-check"></i>
            <c:out value="${successMessage}"/>
        </div>
    </c:if>

    <c:if test="${not empty errorMessage}">
        <div class="cart-message error-message">
            <i class="fa-solid fa-circle-exclamation"></i>
            <c:out value="${errorMessage}"/>
        </div>
    </c:if>

    <c:choose>

        <c:when test="${empty displayItems}">

            <div class="empty-cart">
                <div class="empty-cart-icon">
                    <i class="fa-solid fa-bag-shopping"></i>
                </div>

                <h2>Your cart is empty</h2>

                <p>
                    Looks like you haven't added anything to your cart yet.
                    Discover something you'll love.
                </p>

                <a href="${pageContext.request.contextPath}/products"
                   class="shop-now-button">
                    Explore Products
                    <i class="fa-solid fa-arrow-right"></i>
                </a>
            </div>

        </c:when>

        <c:otherwise>

            <div class="cart-layout">

                <div class="cart-items-section">

                    <div class="cart-items-heading">
                        <h2>Your Items</h2>
                        <span>${totalItemQuantity} items</span>
                    </div>

                    <c:forEach var="item" items="${displayItems}">

                        <div class="cart-item-card">

                            <div class="cart-product-image">

                                <c:choose>
                                    <c:when test="${not empty item.primaryImage}">
                                        <img
                                            src="${pageContext.request.contextPath}/${item.primaryImage.imageUrl}"
                                            alt="<c:out value='${item.product.productName}'/>">
                                    </c:when>

                                    <c:otherwise>
                                        <div class="no-product-image">
                                            <i class="fa-regular fa-image"></i>
                                        </div>
                                    </c:otherwise>
                                </c:choose>

                            </div>

                            <div class="cart-product-details">

                                <h3>
                                    <c:out value="${item.product.productName}"/>
                                </h3>

                                <p class="cart-product-brand">
                                    <c:out value="${item.product.brand}"/>
                                </p>

                                <c:if test="${not empty item.variant}">
                                    <div class="cart-variant-info">

                                        <span>
                                            Size:
                                            <strong><c:out value="${item.variant.size}"/></strong>
                                        </span>

                                        <span>
                                            Color:
                                            <strong><c:out value="${item.variant.color}"/></strong>
                                        </span>

                                    </div>
                                </c:if>

                                <p class="cart-unit-price">
                                    ₹<fmt:formatNumber
                                        value="${item.cartItem.price}"
                                        minFractionDigits="2"/>
                                </p>

                                <form
                                    action="${pageContext.request.contextPath}/cart"
                                    method="post"
                                    class="cart-quantity-form">

                                    <input type="hidden"
                                           name="action"
                                           value="update">

                                    <input type="hidden"
                                           name="cartItemId"
                                           value="${item.cartItem.cartItemId}">

                                    <label>Quantity</label>

                                    <div class="quantity-control">

                                        <button type="button"
                                                class="quantity-btn quantity-minus"
                                                aria-label="Decrease quantity">
                                            −
                                        </button>

                                        <input type="number"
                                               name="quantity"
                                               class="quantity-input"
                                               value="${item.cartItem.quantity}"
                                               min="1"
                                               step="1"
                                               required>

                                        <button type="button"
                                                class="quantity-btn quantity-plus"
                                                aria-label="Increase quantity">
                                            +
                                        </button>

                                    </div>

                                </form>

                            </div>

                            <div class="cart-item-actions">

                                <p class="cart-line-total">
                                    ₹<fmt:formatNumber
                                        value="${item.cartItem.price * item.cartItem.quantity}"
                                        minFractionDigits="2"/>
                                </p>

                                <form
                                    action="${pageContext.request.contextPath}/cart"
                                    method="post">

                                    <input type="hidden"
                                           name="action"
                                           value="remove">

                                    <input type="hidden"
                                           name="cartItemId"
                                           value="${item.cartItem.cartItemId}">

                                    <button type="submit"
                                            class="remove-cart-item">
                                        <i class="fa-regular fa-trash-can"></i>
                                        Remove
                                    </button>

                                </form>

                            </div>

                        </div>

                    </c:forEach>

                    <form
                        action="${pageContext.request.contextPath}/cart"
                        method="post"
                        class="clear-cart-form">

                        <input type="hidden"
                               name="action"
                               value="clear">

                        <button type="submit"
                                class="clear-cart-button">
                            <i class="fa-regular fa-trash-can"></i>
                            Clear Cart
                        </button>

                    </form>

                </div>

                <aside class="cart-summary">

                    <h2>Order Summary</h2>

                    <div class="summary-row">
                        <span>Total Items</span>
                        <span>${totalItemQuantity}</span>
                    </div>

                    <div class="summary-row">
                        <span>Subtotal</span>
                        <span>
                            ₹<fmt:formatNumber
                                value="${cartTotal}"
                                minFractionDigits="2"/>
                        </span>
                    </div>

                    <div class="summary-row">
                        <span>Shipping</span>
                        <span>Calculated at checkout</span>
                    </div>

                    <div class="summary-divider"></div>

                    <div class="summary-total">
                        <span>Total</span>
                        <strong>
                            ₹<fmt:formatNumber
                                value="${cartTotal}"
                                minFractionDigits="2"/>
                        </strong>
                    </div>

                    <a href="${pageContext.request.contextPath}/checkout"
                       class="checkout-button">
                        Proceed to Checkout
                        <i class="fa-solid fa-arrow-right"></i>
                    </a>

                    <p class="secure-checkout">
                        <i class="fa-solid fa-lock"></i>
                        Secure checkout
                    </p>

                </aside>

            </div>

        </c:otherwise>

    </c:choose>

</section>

<script>
document.addEventListener("DOMContentLoaded", function () {

    document.querySelectorAll(".cart-quantity-form").forEach(function (form) {

        const quantityInput = form.querySelector(".quantity-input");
        const minusButton = form.querySelector(".quantity-minus");
        const plusButton = form.querySelector(".quantity-plus");

        if (!quantityInput || !minusButton || !plusButton) {
            return;
        }

        let submitting = false;

        function saveQuantity() {
            if (submitting) {
                return;
            }

            let quantity = parseInt(quantityInput.value, 10);

            if (isNaN(quantity) || quantity < 1) {
                quantity = 1;
                quantityInput.value = 1;
            }

            submitting = true;

            minusButton.disabled = true;
            plusButton.disabled = true;
            quantityInput.disabled = true;

            form.requestSubmit();
        }

        minusButton.addEventListener("click", function () {

            if (submitting) return;

            let quantity = parseInt(quantityInput.value, 10) || 1;

            if (quantity > 1) {
                quantityInput.value = quantity - 1;
                saveQuantity();
            }

        });

        plusButton.addEventListener("click", function () {

            if (submitting) return;

            let quantity = parseInt(quantityInput.value, 10) || 1;

            quantityInput.value = quantity + 1;
            saveQuantity();

        });

        quantityInput.addEventListener("change", function () {

            if (submitting) return;

            let quantity = parseInt(quantityInput.value, 10);

            if (isNaN(quantity) || quantity < 1) {
                quantityInput.value = 1;
            }

            saveQuantity();

        });

    });

});
</script>
