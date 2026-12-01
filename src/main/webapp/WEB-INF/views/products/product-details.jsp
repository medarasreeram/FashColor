
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Set" %>
<%@ page import="java.util.LinkedHashSet" %>
<%@ page import="com.fashcolor.model.Product" %>
<%@ page import="com.fashcolor.model.ProductVariant" %>
<%@ page import="com.fashcolor.model.ProductImage" %>

<%!
    private String normalizeImageUrl(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            return null;
        }

        String normalized = imageUrl.trim()
                .replace("\\", "/")
                .replace(" ", "%20");

        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }

        return normalized;
    }
%>

<%
    Product product = (Product) request.getAttribute("product");

    List<ProductVariant> variants =
            (List<ProductVariant>) request.getAttribute("variants");

    List<ProductImage> images =
            (List<ProductImage>) request.getAttribute("images");

    ProductImage primaryImage =
            (ProductImage) request.getAttribute("primaryImage");

    String contextPath = request.getContextPath();

    boolean hasVariants = variants != null && !variants.isEmpty();
    boolean hasImages = images != null && !images.isEmpty();

    String mainImageUrl = null;

    if (primaryImage != null) {
        mainImageUrl = normalizeImageUrl(primaryImage.getImageUrl());
    }

    if (mainImageUrl == null && hasImages) {
        mainImageUrl = normalizeImageUrl(images.get(0).getImageUrl());
    }

    Set<String> availableSizes = new LinkedHashSet<>();
    Set<String> availableColors = new LinkedHashSet<>();

    if (hasVariants) {
        for (ProductVariant variant : variants) {
            if (variant.getStockQuantity() > 0) {

                if (variant.getSize() != null
                        && !variant.getSize().isBlank()) {
                    availableSizes.add(variant.getSize());
                }

                if (variant.getColor() != null
                        && !variant.getColor().isBlank()) {
                    availableColors.add(variant.getColor());
                }
            }
        }
    }
%>

<style>
    .product-quantity {
        margin: 25px 0;
    }

    .product-quantity > label {
        display: block;
        margin-bottom: 11px;
        color: #555;
        font-size: 13px;
        font-weight: 600;
    }

    .product-quantity-control {
        display: inline-flex;
        align-items: center;
        height: 42px;
        overflow: hidden;
        border: 1px solid #d8d8d8;
        border-radius: 4px;
        background: #fff;
    }

    .product-quantity-btn {
        width: 42px;
        height: 40px;
        display: flex;
        align-items: center;
        justify-content: center;
        border: none;
        background: #f5f5f5;
        color: #222;
        font-size: 21px;
        cursor: pointer;
        transition: background .2s, color .2s;
    }

    .product-quantity-btn:hover:not(:disabled) {
        background: #171717;
        color: #fff;
    }

    .product-quantity-btn:disabled {
        opacity: .45;
        cursor: not-allowed;
    }

    .product-quantity-control input[type="number"] {
        width: 55px;
        height: 40px;
        padding: 0;
        border: none;
        border-left: 1px solid #e5e5e5;
        border-right: 1px solid #e5e5e5;
        border-radius: 0;
        outline: none;
        text-align: center;
        font-size: 14px;
        font-weight: 600;
        color: #222;
        background: #fff;
        appearance: textfield;
        -moz-appearance: textfield;
    }

    .product-quantity-control input[type="number"]::-webkit-inner-spin-button,
    .product-quantity-control input[type="number"]::-webkit-outer-spin-button {
        -webkit-appearance: none;
        margin: 0;
    }

    /* WISHLIST BUTTON */

    .add-to-wishlist-form {
        display: block !important;
        width: 100%;
        margin-top: 15px;
        clear: both;
    }

    .add-to-wishlist-btn {
        display: block !important;
        visibility: visible !important;
        opacity: 1 !important;
        width: 100%;
        min-height: 48px;
        padding: 12px 20px;
        border: 1px solid #222;
        border-radius: 4px;
        background: #fff;
        color: #222;
        font-size: 14px;
        font-weight: 600;
        cursor: pointer;
        transition: background .2s, color .2s;
    }

    .add-to-wishlist-btn:hover {
        background: #171717;
        color: #fff;
    }
</style>

<% if (product != null) { %>

<section class="product-details-page">

    <div class="product-details-container">

        <!-- PRODUCT IMAGE GALLERY -->

        <div class="product-details-gallery">

            <div class="product-details-image">

                <% if (mainImageUrl != null) { %>

                    <img
                        id="mainProductImage"
                        src="<%= contextPath %>/<%= mainImageUrl %>"
                        alt="<%= product.getProductName() %>"
                        class="product-main-image"
                        onerror="this.onerror=null; this.src='<%= contextPath %>/assets/images/product-placeholder.png';">

                <% } else { %>

                    <img
                        id="mainProductImage"
                        src="<%= contextPath %>/assets/images/product-placeholder.png"
                        alt="Product image unavailable"
                        class="product-main-image">

                <% } %>

            </div>

            <!-- PRODUCT IMAGE THUMBNAILS -->

            <% if (hasImages) { %>

                <div class="product-image-thumbnails">

                    <% for (ProductImage image : images) { %>

                        <% String thumbnailUrl =
                                normalizeImageUrl(image.getImageUrl()); %>

                        <% if (thumbnailUrl != null) { %>

                            <button
                                type="button"
                                class="product-thumbnail-btn"
                                onclick="changeProductImage(this)"
                                aria-label="View product image">

                                <img
                                    src="<%= contextPath %>/<%= thumbnailUrl %>"
                                    alt="Product thumbnail"
                                    class="product-thumbnail"
                                    onerror="this.parentElement.style.display='none';">

                            </button>

                        <% } %>

                    <% } %>

                </div>

            <% } %>

        </div>

        <!-- PRODUCT INFORMATION -->

        <div class="product-details-info">

            <p class="product-brand">
                <%= product.getBrand() == null
                        ? "FashColor Collection"
                        : product.getBrand() %>
            </p>

            <h1><%= product.getProductName() %></h1>

            <div class="product-details-price">
                ₹<%= product.getPrice() %>
            </div>

            <div class="product-description">
                <%= product.getDescription() == null
                        ? "Discover this product from our collection."
                        : product.getDescription() %>
            </div>

            <!-- ADD TO CART FORM -->

            <form action="<%= contextPath %>/cart"
                  method="post"
                  id="addToCartForm">

                <input type="hidden" name="action" value="add">

                <input
                    type="hidden"
                    name="productId"
                    value="<%= product.getProductId() %>">

                <!-- SELECT SIZE AND COLOUR -->

                <% if (hasVariants && !availableSizes.isEmpty()
                        && !availableColors.isEmpty()) { %>

                    <div class="variant-selection">

                        <!-- SIZE OPTIONS -->

                        <div class="variant-group">

                            <div class="variant-heading">
                                <label>Select Size</label>
                                <span id="selectedSizeText">Choose a size</span>
                            </div>

                            <div class="size-options" id="sizeOptions">

                                <% for (String size : availableSizes) { %>

                                    <button
                                        type="button"
                                        class="size-option"
                                        data-size="<%= size %>">
                                        <%= size %>
                                    </button>

                                <% } %>

                            </div>

                        </div>

                        <!-- COLOUR OPTIONS -->

                        <div class="variant-group">

                            <div class="variant-heading">
                                <label>Select Colour</label>
                                <span id="selectedColorText">Choose a colour</span>
                            </div>

                            <div class="color-options" id="colorOptions">

                                <% for (String color : availableColors) { %>

                                    <button
                                        type="button"
                                        class="color-option"
                                        data-color="<%= color %>">

                                        <span class="color-option-name">
                                            <%= color %>
                                        </span>

                                    </button>

                                <% } %>

                            </div>

                        </div>

                        <!-- ACTUAL AVAILABLE VARIANTS -->

                        <div id="variantData" hidden>

                            <% for (ProductVariant variant : variants) { %>

                                <% if (variant.getStockQuantity() > 0) { %>

                                    <div
                                        class="available-variant"
                                        data-variant-id="<%= variant.getVariantId() %>"
                                        data-size="<%= variant.getSize() == null ? "" : variant.getSize() %>"
                                        data-color="<%= variant.getColor() == null ? "" : variant.getColor() %>"
                                        data-stock="<%= variant.getStockQuantity() %>">
                                    </div>

                                <% } %>

                            <% } %>

                        </div>

                        <input
                            type="hidden"
                            name="variantId"
                            id="variantId"
                            value="">

                        <p id="variantMessage" class="variant-message">
                            Please select a size and colour.
                        </p>

                    </div>

                <% } else { %>

                    <p class="variant-unavailable">
                        No size or colour options are currently available.
                    </p>

                <% } %>

                <!-- QUANTITY WITH PLUS AND MINUS -->

                <div class="product-quantity">

                    <label for="quantity">Quantity</label>

                    <div class="product-quantity-control">

                        <button
                            type="button"
                            class="product-quantity-btn"
                            id="quantityMinus"
                            aria-label="Decrease quantity">
                            −
                        </button>

                        <input
                            type="number"
                            id="quantity"
                            name="quantity"
                            value="1"
                            min="1"
                            step="1"
                            required>

                        <button
                            type="button"
                            class="product-quantity-btn"
                            id="quantityPlus"
                            aria-label="Increase quantity">
                            +
                        </button>

                    </div>

                </div>

                <!-- ADD TO CART BUTTON -->

                <button
                    type="submit"
                    class="add-to-cart-btn"
                    id="addToCartButton"
                    <%= !hasVariants || availableSizes.isEmpty()
                            || availableColors.isEmpty() ? "disabled" : "" %>>

                    Add to Cart

                </button>

            </form>

            <!-- ADD TO WISHLIST FORM -->

            <form action="<%= contextPath %>/wishlist"
                  method="post"
                  class="add-to-wishlist-form">

                <input type="hidden" name="action" value="add">

                <input
                    type="hidden"
                    name="productId"
                    value="<%= product.getProductId() %>">

                <button type="submit" class="add-to-wishlist-btn">
                    ♡ Add to Wishlist
                </button>

            </form>

        </div>

    </div>

</section>

<% } else { %>

<section class="product-not-found">

    <h2>Product not found</h2>

    <a href="<%= contextPath %>/products">
        Continue Shopping
    </a>

</section>

<% } %>

<!-- PRODUCT DETAILS JAVASCRIPT -->

<script>

function changeProductImage(button) {

    const thumbnail = button.querySelector("img");
    const mainImage = document.getElementById("mainProductImage");

    if (thumbnail && mainImage) {
        mainImage.src = thumbnail.src;
    }
}

document.addEventListener("DOMContentLoaded", function () {

    const sizeButtons = document.querySelectorAll(".size-option");
    const colorButtons = document.querySelectorAll(".color-option");

    const variantElements = document.querySelectorAll(".available-variant");

    const variantInput = document.getElementById("variantId");
    const addToCartButton = document.getElementById("addToCartButton");

    const selectedSizeText = document.getElementById("selectedSizeText");
    const selectedColorText = document.getElementById("selectedColorText");

    const variantMessage = document.getElementById("variantMessage");

    const quantityInput = document.getElementById("quantity");
    const minusButton = document.getElementById("quantityMinus");
    const plusButton = document.getElementById("quantityPlus");

    const form = document.getElementById("addToCartForm");

    if (!form || !quantityInput || !minusButton || !plusButton) {
        return;
    }

    let selectedSize = "";
    let selectedColor = "";

    function updateQuantityButtons() {

        const quantity = Number(quantityInput.value) || 1;
        const maxStock = Number(quantityInput.max);

        minusButton.disabled = quantity <= 1;

        plusButton.disabled =
            quantity >= maxStock && Number.isFinite(maxStock);
    }

    minusButton.addEventListener("click", function () {

        let quantity = parseInt(quantityInput.value, 10) || 1;

        if (quantity > 1) {
            quantityInput.value = quantity - 1;
        }

        updateQuantityButtons();
    });

    plusButton.addEventListener("click", function () {

        let quantity = parseInt(quantityInput.value, 10) || 1;
        const maxStock = Number(quantityInput.max);

        if (!Number.isFinite(maxStock) || quantity < maxStock) {
            quantityInput.value = quantity + 1;
        }

        updateQuantityButtons();
    });

    quantityInput.addEventListener("input", function () {

        let quantity = parseInt(quantityInput.value, 10);

        if (quantityInput.value !== "" && quantity < 1) {
            quantityInput.value = 1;
        }

        const maxStock = Number(quantityInput.max);

        if (Number.isFinite(maxStock) && quantity > maxStock) {
            quantityInput.value = maxStock;
        }

        updateQuantityButtons();
    });

    function findMatchingVariant() {

        return Array.from(variantElements).find(function (variant) {

            return variant.dataset.size === selectedSize &&
                   variant.dataset.color === selectedColor;
        });
    }

    function updateSelection() {

        sizeButtons.forEach(function (button) {

            const matching = Array.from(variantElements).some(function (variant) {

                return variant.dataset.size === button.dataset.size &&
                       (!selectedColor ||
                        variant.dataset.color === selectedColor);
            });

            button.disabled = !matching;

            button.classList.toggle(
                "selected",
                button.dataset.size === selectedSize
            );
        });

        colorButtons.forEach(function (button) {

            const matching = Array.from(variantElements).some(function (variant) {

                return variant.dataset.color === button.dataset.color &&
                       (!selectedSize ||
                        variant.dataset.size === selectedSize);
            });

            button.disabled = !matching;

            button.classList.toggle(
                "selected",
                button.dataset.color === selectedColor
            );
        });

        const matchingVariant = findMatchingVariant();

        if (selectedSize && selectedColor && matchingVariant) {

            variantInput.value = matchingVariant.dataset.variantId;

            selectedSizeText.textContent = selectedSize;
            selectedColorText.textContent = selectedColor;

            variantMessage.textContent =
                "Available stock: " + matchingVariant.dataset.stock;

            addToCartButton.disabled = false;

            quantityInput.max = matchingVariant.dataset.stock;

            if (Number(quantityInput.value) > Number(quantityInput.max)) {
                quantityInput.value = quantityInput.max;
            }

        } else {

            variantInput.value = "";

            addToCartButton.disabled = true;

            quantityInput.removeAttribute("max");

            if (selectedSize && selectedColor) {

                variantMessage.textContent =
                    "This size and colour combination is unavailable.";

            } else {

                variantMessage.textContent =
                    "Please select a size and colour.";
            }
        }

        updateQuantityButtons();
    }

    sizeButtons.forEach(function (button) {

        button.addEventListener("click", function () {

            selectedSize = button.dataset.size;

            updateSelection();
        });
    });

    colorButtons.forEach(function (button) {

        button.addEventListener("click", function () {

            selectedColor = button.dataset.color;

            updateSelection();
        });
    });

    form.addEventListener("submit", function (event) {

        const matchingVariant = findMatchingVariant();

        if (!matchingVariant || !variantInput.value) {

            event.preventDefault();

            variantMessage.textContent =
                "Please select an available size and colour.";

            return;
        }

        const quantity = Number(quantityInput.value);
        const stock = Number(matchingVariant.dataset.stock);

        if (!Number.isInteger(quantity) || quantity < 1 || quantity > stock) {

            event.preventDefault();

            variantMessage.textContent =
                "Only " + stock + " items are available.";
        }
    });

    updateSelection();

});

</script>
