<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<style>
    .admin-products {
        width: 100%;
        max-width: 1500px;
        margin: 0 auto;
        padding: 16px 22px 25px;
        color: #222;
        font-family: Arial, sans-serif;
    }

    .admin-products * {
        box-sizing: border-box;
    }

    .admin-products .admin-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        flex-wrap: wrap;
        gap: 12px;
        margin-bottom: 16px;
    }

    .admin-products .admin-header h2 {
        margin: 0 0 3px;
        font-size: 23px;
        font-weight: 700;
    }

    .admin-products .admin-header p {
        margin: 0;
        color: #777;
        font-size: 13px;
    }

    .admin-products .add-product-btn {
        display: inline-block;
        padding: 9px 14px;
        background: #171717;
        color: #fff;
        border: 1px solid #171717;
        border-radius: 4px;
        text-decoration: none;
        font-size: 12px;
        font-weight: 600;
    }

    .admin-products .add-product-btn:hover {
        background: #444;
        color: #fff;
    }

    .admin-products .admin-alert {
        padding: 9px 12px;
        margin-bottom: 12px;
        border-radius: 4px;
        font-size: 13px;
    }

    .admin-products .alert-success {
        color: #155724;
        background: #d4edda;
        border: 1px solid #c3e6cb;
    }

    .admin-products .alert-danger {
        color: #721c24;
        background: #f8d7da;
        border: 1px solid #f5c6cb;
    }

    .admin-products .product-table-card {
        width: 100%;
        border: 1px solid #e5e5e5;
        border-radius: 6px;
        overflow: hidden;
        background: #fff;
    }

    .admin-products .table-heading {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 11px 14px;
        border-bottom: 1px solid #e5e5e5;
    }

    .admin-products .table-heading h3 {
        margin: 0;
        font-size: 15px;
        font-weight: 700;
    }

    .admin-products .table-heading span {
        color: #777;
        font-size: 12px;
    }

    .admin-products .table-scroll {
        width: 100%;
        overflow-x: auto;
    }

    .admin-products table {
        width: 100%;
        min-width: 900px;
        border-collapse: collapse;
        margin: 0;
        font-size: 12px;
    }

    .admin-products thead th {
        padding: 10px 11px;
        background: #f4f4f4;
        color: #444;
        text-align: left;
        font-size: 11px;
        font-weight: 700;
        border-bottom: 1px solid #ddd;
        white-space: nowrap;
    }

    .admin-products tbody td {
        padding: 7px 11px;
        border-bottom: 1px solid #eee;
        vertical-align: middle;
    }

    .admin-products tbody tr:last-child td {
        border-bottom: none;
    }

    .admin-products tbody tr:hover {
        background: #fafafa;
    }

    .admin-products .product-image {
        display: block;
        width: 42px;
        height: 48px;
        object-fit: cover;
        border-radius: 3px;
        background: #f2f2f2;
    }

    .admin-products .product-name {
        font-size: 12px;
        font-weight: 600;
        color: #222;
    }

    .admin-products .product-details {
        margin-top: 2px;
        color: #888;
        font-size: 10px;
    }

    .admin-products .status {
        display: inline-block;
        padding: 4px 7px;
        border-radius: 3px;
        font-size: 10px;
        font-weight: 600;
    }

    .admin-products .status-active {
        background: #e5eee7;
        color: #28633a;
    }

    .admin-products .status-inactive {
        background: #eee;
        color: #555;
    }

    .admin-products .stock-out {
        color: #b42318;
        font-weight: 600;
    }

    .admin-products .action-buttons {
        display: flex;
        align-items: center;
        gap: 5px;
        white-space: nowrap;
    }

    .admin-products .action-buttons form {
        display: inline;
        margin: 0;
    }

    .admin-products .action-btn {
        display: inline-block;
        padding: 5px 7px;
        border: 1px solid;
        border-radius: 3px;
        background: #fff;
        font-size: 10px;
        font-weight: 600;
        cursor: pointer;
        text-decoration: none;
        line-height: 1.2;
    }

    .admin-products .edit-btn {
        color: #222;
        border-color: #777;
    }

    .admin-products .toggle-btn {
        color: #555;
        border-color: #aaa;
    }

    .admin-products .delete-btn {
        color: #b42318;
        border-color: #d5a2a2;
    }

    .admin-products .action-btn:hover {
        background: #eee;
    }

    .admin-products .empty-row {
        padding: 25px;
        text-align: center;
        color: #777;
    }

    .admin-products .back-link {
        display: inline-block;
        margin-top: 12px;
        color: #555;
        font-size: 12px;
        text-decoration: none;
    }

    .admin-products .back-link:hover {
        color: #000;
        text-decoration: underline;
    }

    @media (max-width: 600px) {
        .admin-products {
            padding: 14px 10px 20px;
        }

        .admin-products .admin-header h2 {
            font-size: 20px;
        }
    }
</style>

<section class="admin-products">

    <div class="admin-header">
        <div>
            <h2>Manage Products</h2>
            <p>View and manage all FashColor products.</p>
        </div>

        <a href="${pageContext.request.contextPath}/admin/products?action=new"
           class="add-product-btn">
            + Add Product
        </a>
    </div>

    <c:if test="${not empty sessionScope.adminProductSuccess}">
        <div class="admin-alert alert-success">
            <c:out value="${sessionScope.adminProductSuccess}"/>
        </div>
        <c:remove var="adminProductSuccess" scope="session"/>
    </c:if>

    <c:if test="${not empty sessionScope.adminProductError}">
        <div class="admin-alert alert-danger">
            <c:out value="${sessionScope.adminProductError}"/>
        </div>
        <c:remove var="adminProductError" scope="session"/>
    </c:if>

    <div class="product-table-card">

        <div class="table-heading">
            <h3>Product List</h3>
            <span>Total Products: ${totalProducts}</span>
        </div>

        <div class="table-scroll">
            <table>
                <thead>
                    <tr>
                        <th>Image</th>
                        <th>Product</th>
                        <th>SKU</th>
                        <th>Price</th>
                        <th>Stock</th>
                        <th>Status</th>
                        <th>Actions</th>
                    </tr>
                </thead>

                <tbody>
                    <c:choose>
                        <c:when test="${not empty products}">
                            <c:forEach var="product" items="${products}">
                                <tr>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty product.imageUrl}">
                                                <img
                                                    src="${pageContext.request.contextPath}/${product.imageUrl}"
                                                    alt="Product"
                                                    class="product-image">
                                            </c:when>
                                            <c:otherwise>
                                                <div class="product-image"></div>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>

                                    <td>
                                        <div class="product-name">
                                            <c:out value="${product.productName}"/>
                                        </div>
                                        <div class="product-details">
                                            <c:out value="${product.brand}"/>
                                            | Category ID: ${product.categoryId}
                                        </div>
                                    </td>

                                    <td>
                                        <c:out value="${product.sku}"/>
                                    </td>

                                    <td>
                                        ₹<fmt:formatNumber
                                            value="${product.price}"
                                            minFractionDigits="2"
                                            maxFractionDigits="2"/>
                                    </td>

                                    <td>
                                        <c:choose>
                                            <c:when test="${product.stockQuantity > 0}">
                                                ${product.stockQuantity}
                                            </c:when>
                                            <c:otherwise>
                                                <span class="stock-out">Out of stock</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>

                                    <td>
                                        <c:choose>
                                            <c:when test="${product.active}">
                                                <span class="status status-active">Active</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="status status-inactive">Inactive</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>

                                    <td>
                                        <div class="action-buttons">

                                            <a href="${pageContext.request.contextPath}/admin/products?action=edit&id=${product.productId}"
                                               class="action-btn edit-btn">
                                                Edit
                                            </a>

                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/admin/products">

                                                <input type="hidden" name="action" value="toggleStatus">
                                                <input type="hidden" name="productId" value="${product.productId}">

                                                <button type="submit" class="action-btn toggle-btn">
                                                    <c:choose>
                                                        <c:when test="${product.active}">
                                                            Deactivate
                                                        </c:when>
                                                        <c:otherwise>
                                                            Activate
                                                        </c:otherwise>
                                                    </c:choose>
                                                </button>
                                            </form>

                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/admin/products"
                                                  onsubmit="return confirm('Are you sure you want to delete this product?');">

                                                <input type="hidden" name="action" value="delete">
                                                <input type="hidden" name="productId" value="${product.productId}">

                                                <button type="submit" class="action-btn delete-btn">
                                                    Delete
                                                </button>
                                            </form>

                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:when>

                        <c:otherwise>
                            <tr>
                                <td colspan="7" class="empty-row">
                                    No products found.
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