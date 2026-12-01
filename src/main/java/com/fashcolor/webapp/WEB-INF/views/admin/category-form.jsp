
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<style>
.admin-category-form {
    max-width: 850px;
    margin: 28px auto;
    padding: 0 22px 35px;
    color: #222;
    font-family: Arial, sans-serif;
}

.admin-category-form .form-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 15px;
    margin-bottom: 25px;
}

.admin-category-form h2 {
    margin: 0;
    font-size: 25px;
    font-weight: 700;
}

.admin-category-form .form-card {
    background: #fff;
    border: 1px solid #e5e5e5;
    border-radius: 10px;
    padding: 28px;
}

.admin-category-form .field {
    margin-bottom: 21px;
}

.admin-category-form label {
    display: block;
    margin-bottom: 8px;
    font-size: 14px;
    font-weight: 600;
}

.admin-category-form input[type="text"],
.admin-category-form textarea {
    width: 100%;
    box-sizing: border-box;
    padding: 12px 13px;
    border: 1px solid #d5d5d5;
    border-radius: 6px;
    font-size: 14px;
    outline: none;
}

.admin-category-form input:focus,
.admin-category-form textarea:focus {
    border-color: #333;
}

.admin-category-form textarea {
    min-height: 110px;
    resize: vertical;
}

.admin-category-form .active-option {
    display: flex;
    align-items: center;
    gap: 9px;
    font-size: 14px;
}

.admin-category-form .active-option label {
    margin: 0;
}

.admin-category-form .form-actions {
    display: flex;
    gap: 12px;
    margin-top: 27px;
}

.admin-category-form .btn {
    display: inline-block;
    padding: 11px 20px;
    border: 1px solid #171717;
    border-radius: 6px;
    font-size: 14px;
    font-weight: 600;
    text-decoration: none;
    cursor: pointer;
}

.admin-category-form .btn-primary {
    color: #fff;
    background: #171717;
}

.admin-category-form .btn-secondary {
    color: #222;
    background: #fff;
}

.admin-category-form .error-message {
    padding: 12px 15px;
    margin-bottom: 18px;
    color: #a32020;
    background: #fff1f1;
    border: 1px solid #f0cccc;
    border-radius: 6px;
}
</style>

<div class="admin-category-form">

    <div class="form-header">
        <h2>
            <c:choose>
                <c:when test="${not empty category}">
                    Edit Category
                </c:when>
                <c:otherwise>
                    Add New Category
                </c:otherwise>
            </c:choose>
        </h2>

        <a class="btn btn-secondary"
           href="${pageContext.request.contextPath}/admin/categories">
            Back to Categories
        </a>
    </div>

    <c:if test="${not empty errorMessage}">
        <div class="error-message">
            <c:out value="${errorMessage}"/>
        </div>
    </c:if>

    <div class="form-card">

        <form action="${pageContext.request.contextPath}/admin/categories"
              method="post">

            <input type="hidden" name="action" value="save">

            <c:if test="${not empty category}">
                <input type="hidden"
                       name="categoryId"
                       value="${category.categoryId}">
            </c:if>

            <div class="field">
                <label for="categoryName">Category Name *</label>
                <input type="text"
                       id="categoryName"
                       name="categoryName"
                       value="<c:out value='${category.categoryName}'/>"
                       maxlength="100"
                       placeholder="Enter category name"
                       required>
            </div>

            <div class="field">
                <label for="description">Description</label>
                <textarea id="description"
                          name="description"
                          maxlength="255"
                          placeholder="Enter category description"><c:out value="${category.description}"/></textarea>
            </div>

            <div class="field">
                <label for="imageUrl">Category Image URL</label>
                <input type="text"
                       id="imageUrl"
                       name="imageUrl"
                       value="<c:out value='${category.imageUrl}'/>"
                       maxlength="500"
                       placeholder="Enter image URL">
            </div>

            <div class="field active-option">
                <input type="checkbox"
                       id="active"
                       name="active"
                       value="true"
                       <c:if test="${empty category or category.active}">checked</c:if>>
                <label for="active">Category is active</label>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">
                    Save Category
                </button>

                <a href="${pageContext.request.contextPath}/admin/categories"
                   class="btn btn-secondary">
                    Cancel
                </a>
            </div>

        </form>
    </div>
</div>
