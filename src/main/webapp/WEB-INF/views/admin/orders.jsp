
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<style>
    .admin-inventory {
        width: 100%;
        max-width: 1500px;
        margin: 0 auto;
        padding: 20px 22px 30px;
        color: #222;
        font-family: Arial, sans-serif;
    }

    .admin-inventory * {
        box-sizing: border-box;
    }

    .admin-inventory .page-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        flex-wrap: wrap;
        gap: 12px;
        margin-bottom: 18px;
    }

    .admin-inventory h2 {
        margin: 0 0 5px;
        font-size: 24px;
        font-weight: 700;
    }

    .admin-inventory .subtitle {
        margin: 0;
        color: #777;
        font-size: 13px;
    }

    .admin-inventory .summary-grid {
        display: grid;
        grid-template-columns: repeat(3, minmax(0, 1fr));
        gap: 12px;
        margin-bottom: 18px;
    }

    .admin-inventory .summary-card {
        padding: 13px 15px;
        background: #fff;
        border: 1px solid #e5e5e5;
        border-radius: 6px;
    }

    .admin-inventory .summary-label {
        display: block;
        margin-bottom: 7px;
        color: #777;
        font-size: 11px;
        font-weight: 600;
    }

    .admin-inventory .summary-value {
        color: #171717;
        font-size: 23px;
        font-weight: 700;
        line-height: 1.2;
    }

    .admin-inventory .summary-card.warning .summary-value {
        color: #99701b;
    }

    .admin-inventory .summary-card.danger .summary-value {
        color: #a52b2b;
    }

    .admin-inventory .message {
        padding: 10px 13px;
        margin-bottom: 14px;
        border-radius: 5px;
        font-size: 13px;
    }

    .admin-inventory .success {
        color: #245b35;
        background: #edf6ef;
        border: 1px solid #cce5d1;
    }

    .admin-inventory .error {
        color: #842029;
        background: #f8eeee;
        border: 1px solid #edcaca;
    }

    .admin-inventory .table-card {
        overflow: hidden;
        background: #fff;
        border: 1px solid #e5e5e5;
        border-radius: 7px;
    }

    .admin-inventory .table-heading {
        display: flex;
        justify-content: space-between;
        align-items: center;
        gap: 10px;
        padding: 13px 16px;
        border-bottom: 1px solid #e8e8e8;
    }

    .admin-inventory .table-heading h3 {
        margin: 0;
        font-size: 15px;
        font-weight: 700;
    }

    .admin-inventory .table-heading span {
        color: #777;
        font-size: 12px;
    }

    .admin-inventory .table-scroll {
        width: 100%;
        overflow-x: auto;
    }

    .admin-inventory table {
        width: 100%;
        min-width: 1050px;
        border-collapse: collapse;
        font-size: 12px;
    }

    .admin-inventory th {
        padding: 11px 13px;
        background: #f5f5f5;
        color: #444;
        text-align: left;
        font-size: 11px;
        font-weight: 700;
        white-space: nowrap;
        border-bottom: 1px solid #e5e5e5;
    }

    .admin-inventory td {
        padding: 10px 13px;
        color: #555;
        border-bottom: 1px solid #eee;
        vertical-align: middle;
    }

    .admin-inventory tbody tr:last-child td {
        border-bottom: none;
    }

    .admin-inventory .product-row {
        background: #fafafa;
    }

    .admin-inventory .product-row td {
        color: #222;
        font-weight: 700;
        border-top: 1px solid #e5e5e5;
    }

    .admin-inventory .product-name {
        font-weight: 700;
    }

    .admin-inventory .variant-row td {
        background: #fff;
    }

    .admin-inventory .variant-name {
        padding-left: 25px;
        color: #555;
    }

    .admin-inventory .stock-number {
        font-weight: 700;
        color: #222;
    }

    .admin-inventory .stock-status {
        display: inline-block;
        padding: 5px 8px;
        border-radius: 4px;
        font-size: 10px;
        font-weight: 700;
        white-space: nowrap;
    }

    .admin-inventory .in-stock {
        color: #28633a;
        background: #e8f2ea;
    }

    .admin-inventory .low-stock {
        color: #79601b;
        background: #f5f0df;
    }

    .admin-inventory .out-stock {
        color: #9b3030;
        background: #f8eeee;
    }

    .admin-inventory .update-form {
        display: flex;
        align-items: center;
        gap: 6px;
        min-width: 180px;
    }

    .admin-inventory input[type="number"] {
        width: 75px;
        padding: 7px 8px;
        border: 1px solid #ccc;
        border-radius: 4px;
        font-size: 12px;
    }

    .admin-inventory .update-btn {
        padding: 7px 10px;
        border: 1px solid #171717;
        border-radius: 4px;
        background: #171717;
        color: #fff;
        font-size: 11px;
        font-weight: 600;
        cursor: pointer;
    }

    .admin-inventory .update-btn:hover {
        background: #444;
    }

    .admin-inventory .managed-text {
        color: #888;
        font-size: 11px;
        font-weight: 400;
    }

    .admin-inventory .empty-row {
        padding: 30px;
        text-align: center;
        color: #777;
    }

    .admin-inventory .back-link {
        display: inline-block;
        margin-top: 15px;
        color: #555;
        font-size: 12px;
        text-decoration: none;
    }

    .admin-inventory .back-link:hover {
        color: #000;
        text-decoration: underline;
    }

    @media (max-width: 900px) {
        .admin-inventory .summary-grid {
            grid-template-columns: repeat(2, minmax(0, 1fr));
        }
    }

    @media (max-width: 600px) {
        .admin-inventory {
            padding: 16px 10px 24px;
        }

        .admin-inventory h2 {
            font-size: 21px;
        }

        .admin-inventory .summary-grid {
            gap: 8px;
        }

        .admin-inventory .summary-card {
            padding: 11px;
        }

        .admin-inventory .summary-value {
            font-size: 20px;
        }
    }
</style>

<section class="admin-inventory">

    <div class="page-header">
        <div>
            <h2>Inventory Management</h2>
            <p class="subtitle">Monitor product stock and individual size and colour variants.</p>
        </div>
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
            <span class="summary-label">Total Products</span>
            <div class="summary-value"><c:out value="${totalProducts}"/></div>
        </div>

        <div class="summary-card">
            <span class="summary-label">Total Variants</span>
            <div class="summary-value"><c:out value="${totalVariants}"/></div>
        </div>

        <div class="summary-card warning">
            <span class="summary-label">Low Stock Products</span>
            <div class="summary-value"><c:out value="${lowStockCount}"/></div>
        </div>

        <div class="summary-card danger">
            <span class="summary-label">Out of Stock Products</span>
            <div class="summary-value"><c:out value="${outOfStockCount}"/></div>
        </div>

        <div class="summary-card warning">
            <span class="summary-label">Low Stock Variants</span>
            <div class="summary-value"><c:out value="${lowStockVariants}"/></div>
        </div>

        <div class="summary-card danger">
            <span class="summary-label">Out of Stock Variants</span>
            <div class="summary-value"><c:out value="${outOfStockVariants}"/></div>
        </div>

    </div>

    <div class="table-card">

        <div class="table-heading">
            <h3>Product and Variant Inventory</h3>
            <span>Update individual variant quantities below</span>
        </div>

        <div class="table-scroll">
            <table>
                <thead>
                    <tr>
                        <th>Product ID</th>
                        <th>Product / Variant</th>
                        <th>Brand</th>
                        <th>SKU</th>
                        <th>Stock</th>
                        <th>Status</th>
                        <th>Update Stock</th>
                    </tr>
                </thead>

                <tbody>
                    <c:choose>
                        <c:when test="${not empty products}">

                            <c:forEach var="product" items="${products}">

                                <tr class="product-row">
                                    <td><c:out value="${product.productId}"/></td>

                                    <td class="product-name">
                                        <c:out value="${product.productName}"/>
                                    </td>

                                    <td><c:out value="${product.brand}"/></td>

                                    <td><c:out value="${product.sku}"/></td>

                                    <td class="stock-number">
                                        <c:out value="${product.stockQuantity}"/>
                                    </td>

                                    <td>
                                        <c:choose>
                                            <c:when test="${product.stockQuantity le 0}">
                                                <span class="stock-status out-stock">Out of Stock</span>
                                            </c:when>
                                            <c:when test="${product.stockQuantity le 5}">
                                                <span class="stock-status low-stock">Low Stock</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="stock-status in-stock">In Stock</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>

                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty product.variants}">
                                                <span class="managed-text">Managed by variants</span>
                                            </c:when>
                                            <c:otherwise>
                                                <a class="update-btn"
                                                   href="${pageContext.request.contextPath}/admin/products?action=edit&id=${product.productId}">
                                                    Edit Product
                                                </a>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                </tr>

                                <c:forEach var="variant" items="${product.variants}">
                                    <tr class="variant-row">

                                        <td>
                                            <c:out value="${product.productId}"/>
                                        </td>

                                        <td class="variant-name">
                                            <c:out value="${product.productName}"/>
                                            -
                                            <c:out value="${variant.size}"/>
                                            /
                                            <c:out value="${variant.color}"/>
                                        </td>

                                        <td><c:out value="${product.brand}"/></td>

                                        <td><c:out value="${variant.sku}"/></td>

                                        <td class="stock-number">
                                            <c:out value="${variant.stockQuantity}"/>
                                        </td>

                                        <td>
                                            <c:choose>
                                                <c:when test="${variant.stockQuantity le 0}">
                                                    <span class="stock-status out-stock">Out of Stock</span>
                                                </c:when>
                                                <c:when test="${variant.stockQuantity le 5}">
                                                    <span class="stock-status low-stock">Low Stock</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="stock-status in-stock">In Stock</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>

                                        <td>
                                            <form class="update-form"
                                                  method="post"
                                                  action="${pageContext.request.contextPath}/admin/inventory">

                                                <input type="hidden" name="action"
                                                       value="updateVariantStock"/>

                                                <input type="hidden" name="variantId"
                                                       value="${variant.variantId}"/>

                                                <input type="number"
                                                       name="stockQuantity"
                                                       min="0"
                                                       max="1000000"
                                                       value="${variant.stockQuantity}"
                                                       required/>

                                                <button type="submit" class="update-btn">
                                                    Update
                                                </button>
                                            </form>
                                        </td>

                                    </tr>
                                </c:forEach>

                            </c:forEach>

                        </c:when>

                        <c:otherwise>
                            <tr>
                                <td colspan="7" class="empty-row">
                                    No inventory records found.
                                </td>
                            </tr>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>

    <a href="${pageContext.request.contextPath}/admin" class="back-link">
        &larr; Back to Dashboard
    </a>

</section>
