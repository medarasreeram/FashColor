
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="contextPath" value="${pageContext.request.contextPath}" />

<style>
.admin-inventory {
    width: 100%;
    max-width: 1450px;
    margin: 0 auto;
    padding: 22px 26px 35px;
    color: #202020;
    font-family: Arial, sans-serif;
    box-sizing: border-box;
}

.admin-inventory * {
    box-sizing: border-box;
}

.admin-inventory .inventory-heading {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 18px;
    margin-bottom: 22px;
}

.admin-inventory h1 {
    font-size: 26px;
    font-weight: 700;
    margin: 0 0 6px;
}

.admin-inventory .subtitle {
    color: #777;
    font-size: 13px;
    margin: 0;
}

.admin-inventory .back-link {
    padding: 10px 15px;
    border: 1px solid #d8d8d8;
    border-radius: 5px;
    color: #333;
    text-decoration: none;
    font-size: 13px;
    white-space: nowrap;
}

.admin-inventory .back-link:hover {
    background: #f3f3f3;
}

.admin-inventory .message {
    padding: 12px 15px;
    border-radius: 6px;
    margin-bottom: 16px;
    font-size: 13px;
}

.admin-inventory .success {
    color: #285c32;
    background: #f0f7f1;
    border: 1px solid #d5e9d8;
}

.admin-inventory .error {
    color: #a12626;
    background: #fff2f2;
    border: 1px solid #f0d2d2;
}

.admin-inventory .summary-grid {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 12px;
    margin-bottom: 25px;
}

.admin-inventory .summary-card {
    background: #fff;
    border: 1px solid #e6e6e6;
    border-radius: 7px;
    padding: 16px 18px;
    min-height: 88px;
}

.admin-inventory .summary-label {
    color: #777;
    font-size: 12px;
    margin-bottom: 9px;
}

.admin-inventory .summary-value {
    font-size: 25px;
    font-weight: 700;
    line-height: 1;
}

.admin-inventory .summary-card.warning .summary-value {
    color: #a66b00;
}

.admin-inventory .summary-card.danger .summary-value {
    color: #bd3030;
}

.admin-inventory .section-heading {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 12px;
    margin-bottom: 13px;
}

.admin-inventory .section-heading h2 {
    font-size: 18px;
    font-weight: 700;
    margin: 0;
}

.admin-inventory .section-count {
    font-size: 12px;
    color: #777;
}

.admin-inventory .product-list {
    display: flex;
    flex-direction: column;
    gap: 11px;
}

.admin-inventory .product-card {
    background: #fff;
    border: 1px solid #e5e5e5;
    border-radius: 7px;
    overflow: hidden;
}

.admin-inventory .product-summary {
    list-style: none;
    display: grid;
    grid-template-columns: minmax(220px, 2fr) minmax(100px, .8fr) minmax(110px, .8fr) minmax(100px, .7fr) 24px;
    align-items: center;
    gap: 14px;
    padding: 16px 18px;
    cursor: pointer;
}

.admin-inventory .product-summary::-webkit-details-marker {
    display: none;
}

.admin-inventory .product-summary:hover {
    background: #fafafa;
}

.admin-inventory .product-name {
    font-size: 14px;
    font-weight: 700;
    color: #222;
    margin-bottom: 5px;
}

.admin-inventory .product-meta {
    font-size: 11px;
    color: #888;
}

.admin-inventory .product-info-label {
    display: block;
    color: #888;
    font-size: 10px;
    text-transform: uppercase;
    letter-spacing: .4px;
    margin-bottom: 5px;
}

.admin-inventory .product-info-value {
    font-size: 13px;
    font-weight: 600;
    color: #333;
    overflow-wrap: anywhere;
}

.admin-inventory .stock-number {
    font-size: 18px;
    font-weight: 700;
}

.admin-inventory .status {
    display: inline-block;
    padding: 5px 9px;
    border-radius: 20px;
    font-size: 10px;
    font-weight: 700;
    white-space: nowrap;
}

.admin-inventory .status.in-stock {
    background: #edf6ef;
    color: #347443;
}

.admin-inventory .status.low-stock {
    background: #fff5df;
    color: #946000;
}

.admin-inventory .status.out-stock {
    background: #fff0f0;
    color: #b52d2d;
}

.admin-inventory .chevron {
    color: #777;
    font-size: 19px;
    text-align: center;
    transition: transform .2s ease;
}

.admin-inventory details[open] .chevron {
    transform: rotate(180deg);
}

.admin-inventory .variant-area {
    border-top: 1px solid #ededed;
    padding: 15px 18px 17px;
    background: #fcfcfc;
}

.admin-inventory .variant-heading {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
    gap: 10px;
}

.admin-inventory .variant-heading strong {
    font-size: 12px;
}

.admin-inventory .variant-heading span {
    font-size: 11px;
    color: #888;
}

.admin-inventory .variant-table-wrap {
    width: 100%;
    overflow-x: auto;
}

.admin-inventory .variant-table {
    width: 100%;
    min-width: 650px;
    border-collapse: collapse;
}

.admin-inventory .variant-table th {
    padding: 10px 12px;
    text-align: left;
    color: #777;
    background: #f3f3f3;
    font-size: 10px;
    text-transform: uppercase;
    letter-spacing: .4px;
    white-space: nowrap;
}

.admin-inventory .variant-table td {
    padding: 11px 12px;
    border-bottom: 1px solid #ededed;
    font-size: 12px;
    vertical-align: middle;
}

.admin-inventory .variant-table tbody tr:last-child td {
    border-bottom: 0;
}

.admin-inventory .variant-table .variant-sku {
    color: #777;
    font-size: 11px;
}

.admin-inventory .stock-form {
    display: flex;
    align-items: center;
    gap: 7px;
}

.admin-inventory .stock-input {
    width: 85px;
    height: 34px;
    padding: 0 9px;
    border: 1px solid #d5d5d5;
    border-radius: 4px;
    font-size: 12px;
}

.admin-inventory .stock-input:focus {
    outline: none;
    border-color: #555;
}

.admin-inventory .update-button {
    height: 34px;
    padding: 0 13px;
    border: 0;
    border-radius: 4px;
    background: #202020;
    color: #fff;
    font-size: 11px;
    cursor: pointer;
}

.admin-inventory .update-button:hover {
    background: #444;
}

.admin-inventory .no-variants {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 12px;
    padding: 14px 0 0;
    font-size: 12px;
    color: #777;
}

.admin-inventory .edit-stock-link {
    color: #222;
    text-decoration: none;
    border: 1px solid #ccc;
    border-radius: 4px;
    padding: 8px 12px;
    white-space: nowrap;
}

.admin-inventory .edit-stock-link:hover {
    background: #eee;
}

.admin-inventory .inventory-note {
    margin-top: 17px;
    padding: 12px 14px;
    background: #f7f7f7;
    border: 1px solid #e8e8e8;
    border-radius: 5px;
    color: #666;
    font-size: 12px;
    line-height: 1.6;
}

.admin-inventory .empty-state {
    padding: 35px 15px;
    text-align: center;
    background: #fff;
    border: 1px solid #e5e5e5;
    border-radius: 7px;
    color: #777;
    font-size: 13px;
}

@media (max-width: 850px) {
    .admin-inventory .summary-grid {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    .admin-inventory .product-summary {
        grid-template-columns: minmax(180px, 2fr) minmax(80px, 1fr) minmax(90px, 1fr) 24px;
    }

    .admin-inventory .product-status {
        display: none;
    }
}

@media (max-width: 600px) {
    .admin-inventory {
        padding: 15px 12px 25px;
    }

    .admin-inventory .inventory-heading {
        align-items: flex-start;
        flex-direction: column;
    }

    .admin-inventory h1 {
        font-size: 22px;
    }

    .admin-inventory .summary-grid {
        gap: 9px;
    }

    .admin-inventory .summary-card {
        padding: 13px;
        min-height: 78px;
    }

    .admin-inventory .summary-value {
        font-size: 22px;
    }

    .admin-inventory .product-summary {
        grid-template-columns: minmax(0, 1fr) 24px;
        gap: 10px;
        padding: 14px;
    }

    .admin-inventory .product-info {
        display: none;
    }

    .admin-inventory .product-status {
        display: block;
        grid-column: 1;
    }

    .admin-inventory .chevron {
        grid-column: 2;
        grid-row: 1;
    }

    .admin-inventory .variant-area {
        padding: 12px;
    }

    .admin-inventory .no-variants {
        align-items: flex-start;
        flex-direction: column;
    }
}
</style>

<div class="admin-inventory">

    <div class="inventory-heading">
        <div>
            <h1>Inventory Management</h1>
            <p class="subtitle">
                Monitor product stock and manage individual size and colour variants.
            </p>
        </div>

        <a class="back-link" href="${contextPath}/admin">
            Back to Dashboard
        </a>
    </div>

    <c:if test="${not empty successMessage}">
        <div class="message success">
            <c:out value="${successMessage}"/>
        </div>
    </c:if>

    <c:if test="${not empty errorMessage}">
        <div class="message error">
            <c:out value="${errorMessage}"/>
        </div>
    </c:if>

    <div class="summary-grid">

        <div class="summary-card">
            <div class="summary-label">Total Products</div>
            <div class="summary-value"><c:out value="${totalProducts}"/></div>
        </div>

        <div class="summary-card">
            <div class="summary-label">Total Variants</div>
            <div class="summary-value"><c:out value="${totalVariants}"/></div>
        </div>

        <div class="summary-card warning">
            <div class="summary-label">Low Stock Products</div>
            <div class="summary-value"><c:out value="${lowStockCount}"/></div>
        </div>

        <div class="summary-card danger">
            <div class="summary-label">Out of Stock Products</div>
            <div class="summary-value"><c:out value="${outOfStockCount}"/></div>
        </div>

        <div class="summary-card warning">
            <div class="summary-label">Low Stock Variants</div>
            <div class="summary-value"><c:out value="${lowStockVariants}"/></div>
        </div>

        <div class="summary-card danger">
            <div class="summary-label">Out of Stock Variants</div>
            <div class="summary-value"><c:out value="${outOfStockVariants}"/></div>
        </div>

    </div>

    <div class="section-heading">
        <h2>Product Inventory</h2>
        <span class="section-count">
            <c:out value="${totalProducts}"/> products
        </span>
    </div>

    <c:choose>
        <c:when test="${not empty products}">

            <div class="product-list">

                <c:forEach var="product" items="${products}">

                    <details class="product-card">

                        <summary class="product-summary">

                            <div>
                                <div class="product-name">
                                    <c:out value="${product.productName}"/>
                                </div>
                                <div class="product-meta">
                                    Product ID: <c:out value="${product.productId}"/>
                                </div>
                            </div>

                            <div class="product-info">
                                <span class="product-info-label">SKU</span>
                                <span class="product-info-value">
                                    <c:out value="${product.sku}"/>
                                </span>
                            </div>

                            <div class="product-info">
                                <span class="product-info-label">Total Stock</span>
                                <span class="stock-number">
                                    <c:out value="${product.stockQuantity}"/>
                                </span>
                            </div>

                            <div class="product-status">
                                <c:choose>
                                    <c:when test="${product.stockQuantity <= 0}">
                                        <span class="status out-stock">Out of Stock</span>
                                    </c:when>
                                    <c:when test="${product.stockQuantity <= 5}">
                                        <span class="status low-stock">Low Stock</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="status in-stock">In Stock</span>
                                    </c:otherwise>
                                </c:choose>
                            </div>

                            <span class="chevron">⌄</span>

                        </summary>

                        <div class="variant-area">

                            <c:choose>

                                <c:when test="${not empty product.variants}">

                                    <div class="variant-heading">
                                        <strong>Size and Colour Variants</strong>
                                        <span>
                                            <c:out value="${product.variants.size()}"/> variants
                                        </span>
                                    </div>

                                    <div class="variant-table-wrap">
                                        <table class="variant-table">

                                            <thead>
                                                <tr>
                                                    <th>Size</th>
                                                    <th>Colour</th>
                                                    <th>Variant SKU</th>
                                                    <th>Available Stock</th>
                                                    <th>Status</th>
                                                    <th>Update Stock</th>
                                                </tr>
                                            </thead>

                                            <tbody>
                                                <c:forEach var="variant" items="${product.variants}">
                                                    <tr>

                                                        <td>
                                                            <strong>
                                                                <c:out value="${variant.size}"/>
                                                            </strong>
                                                        </td>

                                                        <td>
                                                            <c:out value="${variant.color}"/>
                                                        </td>

                                                        <td class="variant-sku">
                                                            <c:out value="${variant.sku}"/>
                                                        </td>

                                                        <td>
                                                            <strong>
                                                                <c:out value="${variant.stockQuantity}"/>
                                                            </strong>
                                                        </td>

                                                        <td>
                                                            <c:choose>
                                                                <c:when test="${variant.stockQuantity <= 0}">
                                                                    <span class="status out-stock">Out of Stock</span>
                                                                </c:when>
                                                                <c:when test="${variant.stockQuantity <= 5}">
                                                                    <span class="status low-stock">Low Stock</span>
                                                                </c:when>
                                                                <c:otherwise>
                                                                    <span class="status in-stock">In Stock</span>
                                                                </c:otherwise>
                                                            </c:choose>
                                                        </td>

                                                        <td>
                                                            <form action="${contextPath}/admin/inventory"
                                                                  method="post"
                                                                  class="stock-form">

                                                                <input type="hidden"
                                                                       name="action"
                                                                       value="updateVariantStock">

                                                                <input type="hidden"
                                                                       name="variantId"
                                                                       value="${variant.variantId}">

                                                                <input type="number"
                                                                       name="stockQuantity"
                                                                       class="stock-input"
                                                                       min="0"
                                                                       max="1000000"
                                                                       value="${variant.stockQuantity}"
                                                                       required>

                                                                <button type="submit" class="update-button">
                                                                    Update
                                                                </button>

                                                            </form>
                                                        </td>

                                                    </tr>
                                                </c:forEach>
                                            </tbody>

                                        </table>
                                    </div>

                                </c:when>

                                <c:otherwise>

                                    <div class="no-variants">
                                        <span>
                                            This product does not have size or colour variants.
                                            Update its stock from product management.
                                        </span>

                                        <a class="edit-stock-link"
                                           href="${contextPath}/admin/products?action=edit&id=${product.productId}">
                                            Edit Product Stock
                                        </a>
                                    </div>

                                </c:otherwise>

                            </c:choose>

                        </div>

                    </details>

                </c:forEach>

            </div>

        </c:when>

        <c:otherwise>
            <div class="empty-state">
                No products found in inventory.
            </div>
        </c:otherwise>
    </c:choose>

    <div class="inventory-note">
        <strong>Inventory note:</strong>
        Open a product to view its individual size and colour variants.
        Update each variant's stock separately. The parent product stock
        will be recalculated automatically after a successful update.
    </div>

</div>
