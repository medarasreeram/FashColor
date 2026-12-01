
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<style>
.admin-product-form {
    width: calc(100% - 40px);
    max-width: 1050px;
    margin: 25px auto 45px;
    color: #222;
    font-family: Arial, sans-serif;
}

.admin-product-form *,
.admin-product-form *::before,
.admin-product-form *::after {
    box-sizing: border-box;
}

.admin-product-form .page-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 15px;
    margin-bottom: 22px;
}

.admin-product-form .page-header h2 {
    margin: 0 0 6px;
    font-size: 25px;
    font-weight: 700;
}

.admin-product-form .page-header p {
    margin: 0;
    color: #777;
    font-size: 14px;
}

.admin-product-form .form-card {
    padding: 28px;
    background: #fff;
    border: 1px solid #e5e5e5;
    border-radius: 10px;
}

.admin-product-form .form-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 21px 24px;
}

.admin-product-form .field {
    min-width: 0;
}

.admin-product-form .field.full-width {
    grid-column: 1 / -1;
}

.admin-product-form label {
    display: block;
    margin-bottom: 8px;
    color: #333;
    font-size: 13px;
    font-weight: 600;
}

.admin-product-form .required {
    color: #b42318;
}

.admin-product-form input,
.admin-product-form select,
.admin-product-form textarea {
    display: block;
    width: 100%;
    min-height: 43px;
    padding: 10px 12px;
    color: #222;
    background: #fff;
    border: 1px solid #d8d8d8;
    border-radius: 6px;
    font-family: inherit;
    font-size: 14px;
    outline: none;
}

.admin-product-form input:focus,
.admin-product-form select:focus,
.admin-product-form textarea:focus {
    border-color: #555;
    box-shadow: 0 0 0 2px rgba(0, 0, 0, 0.06);
}

.admin-product-form textarea {
    min-height: 115px;
    resize: vertical;
}

.admin-product-form .status-options {
    display: flex;
    gap: 12px;
}

.admin-product-form .status-option {
    display: flex;
    align-items: center;
    gap: 9px;
    min-width: 125px;
    padding: 11px 14px;
    border: 1px solid #ddd;
    border-radius: 6px;
    cursor: pointer;
}

.admin-product-form .status-option input {
    width: 16px;
    min-height: 16px;
    margin: 0;
    accent-color: #222;
}

.admin-product-form .status-option span {
    font-size: 13px;
    font-weight: 600;
}

.admin-product-form .error-message {
    margin-bottom: 18px;
    padding: 12px 15px;
    color: #a32020;
    background: #fff1f1;
    border: 1px solid #f0cccc;
    border-radius: 6px;
    font-size: 14px;
}

.admin-product-form .form-actions {
    display: flex;
    align-items: center;
    gap: 11px;
    margin-top: 27px;
    padding-top: 22px;
    border-top: 1px solid #eee;
}

.admin-product-form .btn {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    min-height: 42px;
    padding: 10px 21px;
    border: 1px solid #222;
    border-radius: 6px;
    font-size: 13px;
    font-weight: 600;
    text-decoration: none;
    cursor: pointer;
}

.admin-product-form .btn-primary {
    color: #fff;
    background: #222;
}

.admin-product-form .btn-primary:hover {
    background: #444;
}

.admin-product-form .btn-secondary {
    color: #222;
    background: #fff;
}

.admin-product-form .btn-secondary:hover {
    background: #f4f4f4;
}

@media (max-width: 650px) {
    .admin-product-form {
        width: calc(100% - 24px);
        margin-top: 18px;
    }

    .admin-product-form .form-card {
        padding: 19px;
    }

    .admin-product-form .form-grid {
        grid-template-columns: 1fr;
        gap: 17px;
    }

    .admin-product-form .field.full-width {
        grid-column: auto;
    }

    .admin-product-form .page-header {
        align-items: flex-start;
        flex-direction: column;
    }

    .admin-product-form .status-options {
        flex-wrap: wrap;
    }
}
</style>

<div class="admin-product-form">

    <div class="page-header">
        <div>
            <h2>
                <c:choose>
                    <c:when test="${not empty product}">
                        Edit Product
                    </c:when>
                    <c:otherwise>
                        Add New Product
                    </c:otherwise>
                </c:choose>
            </h2>
            <p>Enter the product information below.</p>
        </div>

        <a class="btn btn-secondary"
           href="${pageContext.request.contextPath}/admin/products">
            Back to Products
        </a>
    </div>

    <c:if test="${not empty errorMessage}">
        <div class="error-message">
            <c:out value="${errorMessage}"/>
        </div>
    </c:if>

    <div class="form-card">

        <form method="post"
              action="${pageContext.request.contextPath}/admin/products">

            <input type="hidden" name="action" value="save">

            <input type="hidden"
                   name="productId"
                   value="${product.productId}">

            <div class="form-grid">

                <div class="field">
                    <label for="productName">
                        Product Name <span class="required">*</span>
                    </label>
                    <input type="text"
                           id="productName"
                           name="productName"
                           value="<c:out value='${product.productName}'/>"
                           maxlength="200"
                           placeholder="Enter product name"
                           required>
                </div>

                <div class="field">
                    <label for="brand">Brand</label>
                    <input type="text"
                           id="brand"
                           name="brand"
                           value="<c:out value='${product.brand}'/>"
                           maxlength="100"
                           placeholder="Enter brand name">
                </div>

                <div class="field">
                    <label for="categoryId">
                        Category <span class="required">*</span>
                    </label>
                    <select id="categoryId" name="categoryId" required>
                        <option value="">Select Category</option>

                        <c:forEach var="category" items="${categories}">
                            <option value="${category.categoryId}"
                                <c:if test="${not empty product and product.categoryId == category.categoryId}">
                                    selected="selected"
                                </c:if>>
                                <c:out value="${category.categoryName}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="field">
                    <label for="sku">
                        SKU <span class="required">*</span>
                    </label>
                    <input type="text"
                           id="sku"
                           name="sku"
                           value="<c:out value='${product.sku}'/>"
                           maxlength="50"
                           placeholder="Enter product SKU"
                           required>
                </div>

                <div class="field">
                    <label for="price">
                        Price (₹) <span class="required">*</span>
                    </label>
                    <input type="number"
                           id="price"
                           name="price"
                           value="${product.price}"
                           min="0.01"
                           step="0.01"
                           placeholder="0.00"
                           required>
                </div>

                <div class="field">
                    <label for="stockQuantity">
                        Stock Quantity <span class="required">*</span>
                    </label>
                    <input type="number"
                           id="stockQuantity"
                           name="stockQuantity"
                           value="${product.stockQuantity}"
                           min="0"
                           step="1"
                           placeholder="Enter stock quantity"
                           required>
                </div>

                <div class="field full-width">
                    <label for="description">Description</label>
                    <textarea id="description"
                              name="description"
                              placeholder="Enter product description"><c:out value="${product.description}"/></textarea>
                </div>

                <div class="field full-width">
                    <label>Product Status</label>

                    <div class="status-options">

                        <label class="status-option" for="activeStatus">
                            <input type="radio"
                                   id="activeStatus"
                                   name="active"
                                   value="true"
                                   <c:if test="${empty product or product.active}">
                                       checked="checked"
                                   </c:if>>
                            <span>Active</span>
                        </label>

                        <label class="status-option" for="inactiveStatus">
                            <input type="radio"
                                   id="inactiveStatus"
                                   name="active"
                                   value="false"
                                   <c:if test="${not empty product and not product.active}">
                                       checked="checked"
                                   </c:if>>
                            <span>Inactive</span>
                        </label>

                    </div>
                </div>

            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">
                    Save Product
                </button>

                <a href="${pageContext.request.contextPath}/admin/products"
                   class="btn btn-secondary">
                    Cancel
                </a>
            </div>

        </form>
    </div>
</div>
