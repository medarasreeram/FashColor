
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<%
    String contextPath = request.getContextPath();
%>

<section class="fc-home">

    <!-- HERO SECTION -->
    <section class="fc-hero">
        <div class="fc-hero-content">
            <span class="fc-hero-label">FASHCOLOR COLLECTION</span>

            <h1>
                Life is too short to wear
                <span>boring clothes.</span>
            </h1>

            <p>
                Discover styles that express your personality.
                Find your perfect look with FashColor.
            </p>

            <a href="<%= contextPath %>/products" class="fc-product-button">
                Explore Collection
                <i class="fa-solid fa-arrow-right"></i>
            </a>
        </div>

        <div class="fc-hero-artwork">
            <div class="fc-artwork-glow"></div>

            <img
                src="<%= contextPath %>/assets/images/products/WOM-DRS-001.jpg"
                alt="Featured FashColor fashion collection"
                class="fc-hero-image">

            <div class="fc-floating-shape fc-shape-one">✦</div>
            <div class="fc-floating-shape fc-shape-two">♡</div>
            <div class="fc-floating-shape fc-shape-three">✧</div>

            <div class="fc-hero-floating-card">
                <strong>BE BOLD</strong>
                <span>BE YOU</span>
            </div>
        </div>
    </section>

    <!-- SHOPPING PROMISES -->
    <section class="fc-promise">

        <div class="fc-promise-item">
            <i class="fa-solid fa-shirt"></i>
            <div>
                <strong>Fresh Styles</strong>
                <span>Discover new looks</span>
            </div>
        </div>

        <div class="fc-promise-item">
            <i class="fa-solid fa-heart"></i>
            <div>
                <strong>Made for You</strong>
                <span>Express your style</span>
            </div>
        </div>

        <div class="fc-promise-item">
            <i class="fa-solid fa-truck-fast"></i>
            <div>
                <strong>Easy Shopping</strong>
                <span>Shop with convenience</span>
            </div>
        </div>

        <div class="fc-promise-item">
            <i class="fa-solid fa-star"></i>
            <div>
                <strong>Love Every Look</strong>
                <span>Style your moments</span>
            </div>
        </div>

    </section>

    <!-- CATEGORY SECTION -->
    <section class="fc-category-section">

        <div class="fc-section-heading">
            <span class="fc-section-eyebrow">FIND YOUR STYLE</span>
            <h2>Explore Our Collections</h2>
            <p>A little something for every style and every moment.</p>
        </div>

        <div class="fc-category-grid">

            <a href="<%= contextPath %>/products?categoryId=1"
               class="fc-category-card fc-category-men">

                <img
                    src="<%= contextPath %>/assets/images/products/MEN-TSH-001.jpg"
                    alt="Men's fashion collection"
                    class="fc-category-image">

                <div class="fc-category-info">
                    <span>EXPLORE THE COLLECTION</span>
                    <h3>Men</h3>
                    <span class="fc-category-link">
                        Shop Now <i class="fa-solid fa-arrow-right"></i>
                    </span>
                </div>
            </a>

            <a href="<%= contextPath %>/products?categoryId=2"
               class="fc-category-card fc-category-women">

                <img
                    src="<%= contextPath %>/assets/images/products/WOM-DRS-001.jpg"
                    alt="Women's fashion collection"
                    class="fc-category-image">

                <div class="fc-category-info">
                    <span>EXPLORE THE COLLECTION</span>
                    <h3>Women</h3>
                    <span class="fc-category-link">
                        Shop Now <i class="fa-solid fa-arrow-right"></i>
                    </span>
                </div>
            </a>

            <a href="<%= contextPath %>/products?categoryId=5"
               class="fc-category-card fc-category-accessories">

                <img
                    src="<%= contextPath %>/assets/images/products/ACC-WAL-001.jpg"
                    alt="Fashion accessories collection"
                    class="fc-category-image">

                <div class="fc-category-info">
                    <span>COMPLETE YOUR LOOK</span>
                    <h3>Accessories</h3>
                    <span class="fc-category-link">
                        Shop Now <i class="fa-solid fa-arrow-right"></i>
                    </span>
                </div>
            </a>

        </div>
    </section>

    <!-- FEATURED PRODUCTS -->
    <section class="fc-featured-section">

        <div class="fc-section-heading">
            <span class="fc-section-eyebrow">HANDPICKED FOR YOU</span>
            <h2>Featured Products</h2>
            <p>Explore some of the styles waiting for you.</p>
        </div>

        <c:choose>

            <c:when test="${not empty featuredProducts}">

                <div class="fc-featured-grid">

                    <c:forEach var="product" items="${featuredProducts}">

                        <article class="fc-product-card">

                            <a href="${pageContext.request.contextPath}/product?id=${product.productId}"
                               class="fc-product-image-wrapper">

                                <c:choose>

                                    <c:when test="${not empty product.imageUrl}">

                                        <img
                                            src="${pageContext.request.contextPath}/${product.imageUrl}"
                                            alt="<c:out value='${product.productName}'/>"
                                            class="fc-product-image"
                                            loading="lazy">

                                    </c:when>

                                    <c:otherwise>

                                        <div class="fc-product-image-placeholder">
                                            <i class="fa-solid fa-image"></i>
                                            <span>Image unavailable</span>
                                        </div>

                                    </c:otherwise>

                                </c:choose>

                            </a>

                            <div class="fc-product-info">

                                <c:if test="${not empty product.brand}">
                                    <span class="fc-product-category">
                                        <c:out value="${product.brand}"/>
                                    </span>
                                </c:if>

                                <h3>
                                    <c:out value="${product.productName}"/>
                                </h3>

                                <div class="fc-product-price">

                                    <c:choose>

                                        <c:when test="${product.discountPrice != null && product.discountPrice.compareTo(product.price) < 0}">

                                            <strong>
                                                ₹<c:out value="${product.discountPrice}"/>
                                            </strong>

                                            <del>
                                                ₹<c:out value="${product.price}"/>
                                            </del>

                                        </c:when>

                                        <c:otherwise>

                                            <strong>
                                                ₹<c:out value="${product.price}"/>
                                            </strong>

                                        </c:otherwise>

                                    </c:choose>

                                </div>

                                <a href="${pageContext.request.contextPath}/product?id=${product.productId}"
                                   class="fc-product-button">

                                    View Product
                                    <i class="fa-solid fa-arrow-right"></i>

                                </a>

                            </div>

                        </article>

                    </c:forEach>

                </div>

            </c:when>

            <c:otherwise>

                <div class="fc-no-products">
                    <i class="fa-solid fa-bag-shopping"></i>
                    <h3>New styles are on their way!</h3>
                    <p>There are currently no active products to display.</p>
                </div>

            </c:otherwise>

        </c:choose>

        <div class="fc-featured-footer">

            <a href="<%= contextPath %>/products" class="fc-product-button">
                View All Products
                <i class="fa-solid fa-arrow-right"></i>
            </a>

        </div>

    </section>

    <!-- DISCOVER SECTION -->
    <section class="fc-discover-section">

        <div class="fc-discover-content">

            <span class="fc-section-eyebrow">
                YOUR STYLE. YOUR STORY.
            </span>

            <h2>
                Wear What Makes You Feel Amazing.
            </h2>

            <p>
                Discover your next favourite outfit and make
                every day a little more colourful.
            </p>

            <a href="<%= contextPath %>/products"
               class="fc-primary-button">

                Start Exploring
                <i class="fa-solid fa-arrow-right"></i>

            </a>

        </div>

    </section>

</section>
