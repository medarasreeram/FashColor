
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<section class="order-confirmation-page">

    <div class="order-confirmation-card">

        <div class="confirmation-icon">
            <i class="fa-solid fa-check"></i>
        </div>

        <p class="confirmation-eyebrow">FASHCOLOR</p>

        <h1>Thank You for Your Order!</h1>

        <p class="confirmation-message">
            Your order has been placed successfully.
            We're getting your items ready.
        </p>

        <c:if test="${not empty successMessage}">
            <p class="checkout-message">
                <c:out value="${successMessage}" />
            </p>
        </c:if>

        <div class="confirmation-order-info">

            <div>
                <span>Order ID</span>
                <strong>#${order.orderId}</strong>
            </div>

            <div>
                <span>Order Status</span>
                <strong>
                    <c:out value="${order.orderStatus}" />
                </strong>
            </div>

            <div>
                <span>Payment Method</span>
                <strong>Cash on Delivery</strong>
            </div>

        </div>

        <div class="confirmation-divider"></div>

        <h2>Order Summary</h2>

        <div class="confirmation-items">

            <c:choose>

                <c:when test="${not empty orderItems}">

                    <c:forEach var="item" items="${orderItems}">

                        <div class="confirmation-item">

                            <div class="confirmation-item-info">

                                <h3>
                                    <c:out value="${item.productName}" />
                                </h3>

                                <p>
                                    Quantity: ${item.quantity}
                                </p>

                                <c:if test="${item.variantId > 0}">

                                    <c:set
                                        var="variantKey"
                                        value="variant_${item.orderItemId}" />

                                    <c:set
                                        var="variant"
                                        value="${requestScope[variantKey]}" />

                                    <c:if test="${not empty variant}">

                                        <div class="confirmation-variant-details">

                                            <c:if test="${not empty variant.size}">
                                                <span>
                                                    Size:
                                                    <strong>
                                                        <c:out value="${variant.size}" />
                                                    </strong>
                                                </span>
                                            </c:if>

                                            <c:if test="${not empty variant.color}">
                                                <span>
                                                    Colour:
                                                    <strong>
                                                        <c:out value="${variant.color}" />
                                                    </strong>
                                                </span>
                                            </c:if>

                                        </div>

                                    </c:if>

                                </c:if>

                            </div>

                            <strong>
                                ₹<fmt:formatNumber
                                    value="${item.subtotal}"
                                    minFractionDigits="2"
                                    maxFractionDigits="2" />
                            </strong>

                        </div>

                    </c:forEach>

                </c:when>

                <c:otherwise>
                    <p>Order items are currently unavailable.</p>
                </c:otherwise>

            </c:choose>

        </div>

        <div class="confirmation-total">

            <span>Total Amount</span>

            <strong>
                ₹<fmt:formatNumber
                    value="${order.totalAmount}"
                    minFractionDigits="2"
                    maxFractionDigits="2" />
            </strong>

        </div>

        <div class="confirmation-actions">

            <a href="${pageContext.request.contextPath}/products"
               class="confirmation-continue-button">
                Continue Shopping
                <i class="fa-solid fa-arrow-right"></i>
            </a>

            <a href="${pageContext.request.contextPath}/home"
               class="confirmation-home-link">
                Back to Home
            </a>

        </div>

    </div>

</section>
