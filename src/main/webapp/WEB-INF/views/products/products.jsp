
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="java.net.URLEncoder" %>
<%@ page import="com.fashcolor.model.Product" %>

<%
    List<Product> products =
            (List<Product>) request.getAttribute("products");

    Integer totalProducts =
            (Integer) request.getAttribute("totalProducts");

    Integer currentPage =
            (Integer) request.getAttribute("currentPage");

    Integer totalPages =
            (Integer) request.getAttribute("totalPages");

    String keyword = (String) request.getAttribute("keyword");
    String sortBy = (String) request.getAttribute("sortBy");
    String sortDirection = (String) request.getAttribute("sortDirection");

    Integer categoryId =
            (Integer) request.getAttribute("categoryId");

    java.math.BigDecimal minPrice =
            (java.math.BigDecimal) request.getAttribute("minPrice");

    java.math.BigDecimal maxPrice =
            (java.math.BigDecimal) request.getAttribute("maxPrice");

    Boolean inStock =
            (Boolean) request.getAttribute("inStock");

    String contextPath = request.getContextPath();

    if (products == null) products = new ArrayList<>();
    if (totalProducts == null) totalProducts = 0;
    if (currentPage == null) currentPage = 1;
    if (totalPages == null) totalPages = 0;

    StringBuilder query = new StringBuilder();

    if (keyword != null && !keyword.trim().isEmpty()) {
        query.append("&q=").append(URLEncoder.encode(keyword, "UTF-8"));
    }

    if (categoryId != null) {
        query.append("&categoryId=").append(categoryId);
    }

    if (minPrice != null) {
        query.append("&minPrice=").append(minPrice);
    }

    if (maxPrice != null) {
        query.append("&maxPrice=").append(maxPrice);
    }

    if (inStock != null) {
        query.append("&inStock=").append(inStock);
    }

    if (sortBy != null) {
        query.append("&sortBy=").append(URLEncoder.encode(sortBy, "UTF-8"));
    }

    if (sortDirection != null) {
        query.append("&sortDirection=")
             .append(URLEncoder.encode(sortDirection, "UTF-8"));
    }
%>

<section class="products-page">

    <div class="container">

        <!-- Page Heading -->
        <div class="products-page-heading">
            <p class="section-subtitle">EXPLORE OUR COLLECTION</p>
            <h1>Our Products</h1>
            <p>Discover something beautiful for your wardrobe.</p>
        </div>

        <!-- Products Filter Toolbar -->
        <div class="products-toolbar">

            <form action="<%= contextPath %>/products"
                  method="get"
                  class="products-filter-form">

                <div class="product-filter-group">
                    <label for="searchProduct">Search products</label>
                    <input
                        type="text"
                        id="searchProduct"
                        name="q"
                        placeholder="Search by product name..."
                        value="<%= keyword == null ? "" :
                            keyword.replace("&", "&amp;")
                                   .replace("\"", "&quot;")
                                   .replace("<", "&lt;")
                                   .replace(">", "&gt;") %>">
                </div>

                <div class="product-filter-group">
                    <label for="minPrice">Minimum Price</label>
                    <input
                        type="number"
                        id="minPrice"
                        name="minPrice"
                        min="0"
                        step="0.01"
                        placeholder="Min price"
                        value="<%= minPrice == null ? "" : minPrice %>">
                </div>

                <div class="product-filter-group">
                    <label for="maxPrice">Maximum Price</label>
                    <input
                        type="number"
                        id="maxPrice"
                        name="maxPrice"
                        min="0"
                        step="0.01"
                        placeholder="Max price"
                        value="<%= maxPrice == null ? "" : maxPrice %>">
                </div>

                <% if (categoryId != null) { %>
                    <input type="hidden"
                           name="categoryId"
                           value="<%= categoryId %>">
                <% } %>

                <div class="product-filter-group">
                    <label for="sortBy">Sort products</label>
                    <select id="sortBy" name="sortBy">
                        <option value="created"
                            <%= "created".equals(sortBy) ? "selected" : "" %>>
                            Latest
                        </option>

                        <option value="price"
                            <%= "price".equals(sortBy) ? "selected" : "" %>>
                            Price
                        </option>

                        <option value="name"
                            <%= "name".equals(sortBy) ? "selected" : "" %>>
                            Name
                        </option>
                    </select>
                </div>

                <div class="product-filter-group">
                    <label for="sortDirection">Order</label>
                    <select id="sortDirection" name="sortDirection">
                        <option value="ASC"
                            <%= "ASC".equalsIgnoreCase(sortDirection)
                                ? "selected" : "" %>>
                            Low to High / A to Z
                        </option>

                        <option value="DESC"
                            <%= "DESC".equalsIgnoreCase(sortDirection)
                                ? "selected" : "" %>>
                            High to Low / Z to A
                        </option>
                    </select>
                </div>

                <div class="product-filter-group">
                    <label for="inStock">Availability</label>
                    <select id="inStock" name="inStock">
                        <option value="">All Products</option>

                        <option value="true"
                            <%= Boolean.TRUE.equals(inStock)
                                ? "selected" : "" %>>
                            In Stock
                        </option>

                        <option value="false"
                            <%= Boolean.FALSE.equals(inStock)
                                ? "selected" : "" %>>
                            Out of Stock
                        </option>
                    </select>
                </div>

                <button type="submit" class="btn btn-primary">
                    Apply Filters
                </button>

                <a href="<%= contextPath %>/products"
                   class="btn btn-secondary">
                    Clear
                </a>

            </form>
        </div>

        <!-- Results Information -->
        <div class="products-results-info">
            <p>
                Showing <strong><%= products.size() %></strong>
                products out of <strong><%= totalProducts %></strong>
            </p>
        </div>

        <!-- Empty State -->
        <% if (products.isEmpty()) { %>

            <div class="products-empty-state">
                <h2>No Products Found</h2>
                <p>Try changing your search or filter options.</p>

                <a href="<%= contextPath %>/products"
                   class="btn btn-primary">
                    View All Products
                </a>
            </div>

        <% } else { %>

            <!-- Product Grid -->
            <div class="products-grid">

                <% for (Product product : products) { %>

                    <article class="product-card">

                        <!-- Product Image -->
                        <div class="product-card-image">

                            <% if (product.getImageUrl() != null
                                    && !product.getImageUrl().trim().isEmpty()) { %>

                                <img
                                    src="<%= contextPath %>/<%= product.getImageUrl().replace("\\", "/").replace(" ", "%20").replaceFirst("^/+", "") %>"
                                    alt="<%= product.getProductName() %>"
                                    class="product-image"
                                    loading="lazy">

                            <% } else { %>

                                <div class="product-image-placeholder">
                                    <span>FashColor</span>
                                </div>

                            <% } %>

                        </div>

                        <!-- Product Information -->
                        <div class="product-card-info">

                            <h3>
                                <%= product.getProductName() %>
                            </h3>

                            <p class="product-card-description">
                                <%= product.getDescription() == null
                                    ? "Discover this product from our collection."
                                    : product.getDescription() %>
                            </p>

                            <!-- Product Price -->
                            <div class="product-card-price">
                                ₹<%= product.getPrice() %>
                            </div>

                            <!-- Stock Status -->
                            <p class="product-stock">

                                <% if (product.getStockQuantity() > 0) { %>
                                    <span class="in-stock">In Stock</span>
                                <% } else { %>
                                    <span class="out-of-stock">Out of Stock</span>
                                <% } %>

                            </p>

                            <!-- View Product -->
                            <a
                                href="<%= contextPath %>/product?id=<%= product.getProductId() %>"
                                class="btn btn-primary product-view-btn">

                                View Details

                            </a>

                            <!-- Add to Wishlist -->
                            <form
                                action="<%= contextPath %>/wishlist"
                                method="post"
                                class="product-wishlist-form">

                                <input type="hidden"
                                       name="action"
                                       value="add">

                                <input type="hidden"
                                       name="productId"
                                       value="<%= product.getProductId() %>">

                                <button type="submit"
                                        class="product-wishlist-btn">

                                    ♡ Add to Wishlist

                                </button>

                            </form>

                        </div>

                    </article>

                <% } %>

            </div>

            <!-- Pagination -->
            <% if (totalPages > 1) { %>

                <div class="products-pagination">

                    <% if (currentPage > 1) { %>

                        <a href="<%= contextPath %>/products?page=<%= currentPage - 1 %><%= query.toString() %>">
                            Previous
                        </a>

                    <% } %>

                    <span>
                        Page <%= currentPage %> of <%= totalPages %>
                    </span>

                    <% if (currentPage < totalPages) { %>

                        <a href="<%= contextPath %>/products?page=<%= currentPage + 1 %><%= query.toString() %>">
                            Next
                        </a>

                    <% } %>

                </div>

            <% } %>

        <% } %>

    </div>

</section>

<style>

/* Add to Wishlist Button */

.product-wishlist-form {
    display: block;
    width: 100%;
    margin-top: 10px;
}

.product-wishlist-btn {
    display: block;
    width: 100%;
    min-height: 43px;
    padding: 11px 15px;
    background: #fff;
    color: #111;
    border: 1px solid #222;
    font-size: 14px;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.2s ease;
}

.product-wishlist-btn:hover {
    background: #111;
    color: #fff;
}

</style>
