
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<section class="checkout-page">

    <!-- CHECKOUT HEADER -->
    <div class="checkout-header">
        <p class="checkout-eyebrow">ALMOST YOURS</p>
        <h1>Checkout</h1>
        <p>Complete your details and get your favourite styles delivered.</p>
    </div>

    <!-- ERROR MESSAGE -->
    <c:if test="${not empty errorMessage}">
        <div class="checkout-message error-message">
            <c:out value="${errorMessage}" />
        </div>
    </c:if>

    <form action="${pageContext.request.contextPath}/checkout"
          method="post"
          id="checkoutForm">

        <input type="hidden"
               name="checkoutToken"
               value="${checkoutToken}">

        <div class="checkout-layout">

            <!-- LEFT SIDE -->
            <div class="checkout-main">

                <!-- DELIVERY ADDRESS -->
                <section class="checkout-card">

                    <div class="checkout-section-heading">
                        <span class="checkout-step">01</span>
                        <div>
                            <h2>Delivery Address</h2>
                            <p>Where should we deliver your order?</p>
                        </div>
                    </div>

                    <c:choose>

                        <c:when test="${not empty addresses}">

                            <div class="address-list">

                                <c:forEach var="address" items="${addresses}">

                                    <label class="address-option">

                                        <input type="radio"
                                               name="addressId"
                                               value="${address.addressId}"
                                               required
                                               <c:if test="${address.defaultAddress}">
                                                   checked="checked"
                                               </c:if>>

                                        <div class="address-details">

                                            <strong>
                                                <c:out value="${address.fullName}" />
                                            </strong>

                                            <p>
                                                <c:out value="${address.addressLine1}" />
                                            </p>

                                            <c:if test="${not empty address.addressLine2}">
                                                <p>
                                                    <c:out value="${address.addressLine2}" />
                                                </p>
                                            </c:if>

                                            <p>
                                                <c:out value="${address.city}" />

                                                <c:if test="${not empty address.state}">
                                                    , <c:out value="${address.state}" />
                                                </c:if>

                                                <c:if test="${not empty address.postalCode}">
                                                    - <c:out value="${address.postalCode}" />
                                                </c:if>
                                            </p>

                                            <p>
                                                <c:out value="${address.country}" />
                                            </p>

                                            <c:if test="${not empty address.phone}">
                                                <p>
                                                    Phone:
                                                    <c:out value="${address.phone}" />
                                                </p>
                                            </c:if>

                                            <c:if test="${address.defaultAddress}">
                                                <span class="default-address-badge">
                                                    Default Address
                                                </span>
                                            </c:if>

                                        </div>

                                    </label>

                                </c:forEach>

                            </div>

                            <a href="${pageContext.request.contextPath}/addresses"
                               class="profile-secondary-link">

                                <i class="fa-solid fa-pen"></i>
                                Manage Addresses

                            </a>

                        </c:when>

                        <c:otherwise>

                            <div class="no-address-message">
                                <h3>No delivery address found</h3>
                                <p>Please add a delivery address before continuing.</p>

                                <a href="${pageContext.request.contextPath}/addresses">
                                    Manage Addresses
                                </a>
                            </div>

                        </c:otherwise>

                    </c:choose>

                </section>

                <!-- PAYMENT METHOD -->
                <section class="checkout-card">

                    <div class="checkout-section-heading">
                        <span class="checkout-step">02</span>

                        <div>
                            <h2>Payment Method</h2>
                            <p>Choose how you want to pay.</p>
                        </div>
                    </div>

                    <div class="payment-options">

                        <label class="payment-option">

                            <input type="radio"
                                   name="paymentMethod"
                                   value="COD"
                                   required
                                   checked>

                            <span class="payment-icon">
                                <i class="fa-solid fa-money-bill-wave"></i>
                            </span>

                            <span>
                                <strong>Cash on Delivery</strong>
                                <small>Pay when your order arrives.</small>
                            </span>

                        </label>

                    </div>

                </section>

            </div>

            <!-- RIGHT SIDE: ORDER SUMMARY -->
            <aside class="checkout-summary">

                <h2>Order Summary</h2>

                <c:choose>

                    <c:when test="${not empty displayItems}">

                        <div class="checkout-products">

                            <c:forEach var="item" items="${displayItems}">

                                <div class="checkout-product">

                                    <!-- PRODUCT IMAGE -->
                                    <div class="checkout-product-image">

                                        <c:choose>

                                            <c:when test="${not empty item.primaryImage
                                                            and not empty item.primaryImage.imageUrl}">

                                                <img
                                                    src="${pageContext.request.contextPath}/${item.primaryImage.imageUrl}"
                                                    alt="<c:out value='${item.product.productName}' />">

                                            </c:when>

                                            <c:otherwise>

                                                <i class="fa-regular fa-image"></i>

                                            </c:otherwise>

                                        </c:choose>

                                    </div>

                                    <!-- PRODUCT DETAILS -->
                                    <div class="checkout-product-info">

                                        <h3>
                                            <c:out value="${item.product.productName}" />
                                        </h3>

                                        <c:if test="${not empty item.variant}">

                                            <p>
                                                Size:
                                                <c:out value="${item.variant.size}" />
                                            </p>

                                            <p>
                                                Colour:
                                                <c:out value="${item.variant.color}" />
                                            </p>

                                        </c:if>

                                        <p>
                                            Quantity:
                                            <c:out value="${item.cartItem.quantity}" />
                                        </p>

                                        <strong>
                                            ₹<fmt:formatNumber
                                                value="${item.product.price * item.cartItem.quantity}"
                                                minFractionDigits="2"
                                                maxFractionDigits="2" />
                                        </strong>

                                    </div>

                                </div>

                            </c:forEach>

                        </div>

                    </c:when>

                    <c:otherwise>

                        <div class="empty-summary">
                            <i class="fa-solid fa-bag-shopping"></i>
                            <p>Your cart is empty.</p>
                        </div>

                    </c:otherwise>

                </c:choose>

                <!-- PRICE DETAILS -->
                <div class="checkout-summary-divider"></div>

                <div class="checkout-total-row">

                    <span>Subtotal</span>

                    <strong>
                        ₹<fmt:formatNumber
                            value="${cartTotal}"
                            minFractionDigits="2"
                            maxFractionDigits="2" />
                    </strong>

                </div>

                <div class="checkout-total-row">
                    <span>Shipping</span>
                    <span>Free</span>
                </div>

                <div class="checkout-summary-divider"></div>

                <!-- GRAND TOTAL -->
                <div class="checkout-grand-total">

                    <span>Total Amount</span>

                    <strong>
                        ₹<fmt:formatNumber
                            value="${cartTotal}"
                            minFractionDigits="2"
                            maxFractionDigits="2" />
                    </strong>

                </div>

                <!-- PLACE ORDER -->
                <button type="submit"
                        class="place-order-button"
                        <c:if test="${empty addresses or empty displayItems}">
                            disabled="disabled"
                        </c:if>>

                    Place Order
                    <i class="fa-solid fa-arrow-right"></i>

                </button>

                <!-- SECURITY MESSAGE -->
                <p class="checkout-security">
                    <i class="fa-solid fa-lock"></i>
                    Your information is protected.
                </p>

            </aside>

        </div>

    </form>

</section>

<script src="${pageContext.request.contextPath}/assets/js/checkout.js"></script>
