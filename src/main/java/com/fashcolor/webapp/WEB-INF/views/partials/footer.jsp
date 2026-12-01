
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<footer class="site-footer">

    <div class="footer-container">

        <!-- Brand Section -->
        <div class="footer-brand">

            <a href="${pageContext.request.contextPath}/home"
               class="footer-logo">
                Fash<span>Color</span>
            </a>

            <p>
                Discover your style with FashColor.
                Explore fashion that makes every moment special.
            </p>

            <div class="footer-social">

                <a href="#" aria-label="Instagram">
                    <i class="fa-brands fa-instagram"></i>
                </a>

                <a href="#" aria-label="Facebook">
                    <i class="fa-brands fa-facebook-f"></i>
                </a>

                <a href="#" aria-label="Pinterest">
                    <i class="fa-brands fa-pinterest-p"></i>
                </a>

                <a href="#" aria-label="YouTube">
                    <i class="fa-brands fa-youtube"></i>
                </a>

            </div>
        </div>

        <!-- Shop Links -->
        <div class="footer-column">

            <h3>Shop</h3>

            <ul>
                <li>
                    <a href="${pageContext.request.contextPath}/products">
                        All Products
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/products?categoryId=1">
                        Men
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/products?categoryId=2">
                        Women
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/products?categoryId=5">
                        Accessories
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/products?sortBy=created&sortDirection=DESC">
                        New Arrivals
                    </a>
                </li>
            </ul>

        </div>

        <!-- Customer Support -->
        <div class="footer-column">

            <h3>Customer Support</h3>

            <ul>
                <li>
                    <a href="${pageContext.request.contextPath}/contact">
                        Contact Us
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/faq">
                        FAQs
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/shipping">
                        Shipping Information
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/returns">
                        Returns & Refunds
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/profile">
                        My Account
                    </a>
                </li>
            </ul>

        </div>

        <!-- Newsletter -->
        <div class="footer-newsletter">

            <h3>Stay in Style</h3>

            <p>
                Subscribe to receive updates about new collections,
                special offers and more.
            </p>

            <form action="#" method="post" class="newsletter-form">

                <input
                    type="email"
                    name="email"
                    placeholder="Enter your email address"
                    aria-label="Email address"
                    required>

                <button type="submit" aria-label="Subscribe">
                    <i class="fa-solid fa-arrow-right"></i>
                </button>

            </form>

        </div>

    </div>

    <!-- Footer Bottom -->
    <div class="footer-bottom">

        <p>
            &copy; <%= java.time.Year.now().getValue() %> FashColor.
            All rights reserved.
        </p>

        <div class="footer-legal">

            <a href="${pageContext.request.contextPath}/privacy">
                Privacy Policy
            </a>

            <a href="${pageContext.request.contextPath}/terms">
                Terms & Conditions
            </a>

        </div>

    </div>

</footer>
