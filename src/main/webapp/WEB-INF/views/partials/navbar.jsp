
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.fashcolor.model.User" %>

<%
    User navUser = (User) session.getAttribute("loggedInUser");
    boolean isAdmin = navUser != null
            && "ADMIN".equalsIgnoreCase(navUser.getRole());
%>

<header class="site-header">
    <div class="announcement-bar">
        <p>Discover Your Style. Enjoy Every Moment.</p>
    </div>

    <nav class="navbar">
        <a href="${pageContext.request.contextPath}/home"
           class="navbar-brand">
            Fash<span>Color</span>
        </a>

        <button class="menu-toggle"
                type="button"
                aria-label="Toggle navigation"
                aria-expanded="false">
            <span></span>
            <span></span>
            <span></span>
        </button>

        <div class="navbar-menu">
            <ul class="nav-links">
                <li><a class="nav-link" href="${pageContext.request.contextPath}/home">Home</a></li>
                <li><a class="nav-link" href="${pageContext.request.contextPath}/products">Shop</a></li>
                <li><a class="nav-link" href="${pageContext.request.contextPath}/products?categoryId=1">Men</a></li>
                <li><a class="nav-link" href="${pageContext.request.contextPath}/products?categoryId=2">Women</a></li>
                <li><a class="nav-link" href="${pageContext.request.contextPath}/products?categoryId=5">Accessories</a></li>

                <% if (isAdmin) { %>
                    <li>
                        <a class="nav-link" href="${pageContext.request.contextPath}/admin">
                            Admin
                        </a>
                    </li>
                <% } %>
            </ul>

            <div class="nav-actions">
                <a href="${pageContext.request.contextPath}/products"
                   class="nav-icon" aria-label="Search products">
                    <i class="fa-solid fa-magnifying-glass"></i>
                </a>

                <a href="${pageContext.request.contextPath}/profile"
                   class="nav-icon" aria-label="My account">
                    <i class="fa-regular fa-user"></i>
                </a>

                <a href="${pageContext.request.contextPath}/wishlist"
                   class="nav-icon" aria-label="Wishlist">
                    <i class="fa-regular fa-heart"></i>
                </a>

                <a href="${pageContext.request.contextPath}/cart"
                   class="nav-icon cart-link" aria-label="Shopping cart">
                    <i class="fa-solid fa-bag-shopping"></i>
                    <span class="cart-count">
                        ${empty sessionScope.cartItemCount ? 0 : sessionScope.cartItemCount}
                    </span>
                </a>

                <% if (navUser != null) { %>
                    <a href="${pageContext.request.contextPath}/logout"
                       class="nav-auth-link">Logout</a>
                <% } else { %>
                    <a href="${pageContext.request.contextPath}/login"
                       class="nav-auth-link">Login</a>
                    <a href="${pageContext.request.contextPath}/register"
                       class="nav-auth-link">Register</a>
                <% } %>
            </div>
        </div>
    </nav>
</header>
