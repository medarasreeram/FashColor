<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="pageTitle" value="Manage Categories" scope="request" />

<style>
    .admin-categories {
        width: 100%;
        max-width: 1450px;
        margin: 0 auto;
        padding: 20px 22px 30px;
        color: #222;
        font-family: Arial, sans-serif;
    }

    .admin-categories * {
        box-sizing: border-box;
    }

    .admin-categories .page-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        flex-wrap: wrap;
        gap: 14px;
        margin-bottom: 20px;
    }

    .admin-categories .page-header h2 {
        margin: 0 0 5px;
        font-size: 24px;
        font-weight: 700;
    }

    .admin-categories .page-header p {
        margin: 0;
        color: #777;
        font-size: 13px;
    }

    .admin-categories .primary-btn {
        display: inline-flex;
        align-items: center;
        justify-content: center;
        padding: 10px 15px;
        background: #171717;
        color: #fff;
        border: 1px solid #171717;
        border-radius: 5px;
        text-decoration: none;
        font-size: 12px;
        font-weight: 600;
    }

    .admin-categories .primary-btn:hover {
        background: #444;
        color: #fff;
    }

    .admin-categories .message {
        padding: 10px 13px;
        margin-bottom: 14px;
        border-radius: 5px;
        font-size: 13px;
    }

    .admin-categories .success {
        color: #245b35;
        background: #edf6ef;
        border: 1px solid #cce5d1;
    }

    .admin-categories .error {
        color: #842029;
        background: #f8eeee;
        border: 1px solid #edcaca;
    }

    .admin-categories .table-card {
        overflow: hidden;
        background: #fff;
        border: 1px solid #e5e5e5;
        border-radius: 7px;
    }

    .admin-categories .table-heading {
        display: flex;
        justify-content: space-between;
        align-items: center;
        gap: 10px;
        padding: 13px 16px;
        border-bottom: 1px solid #e8e8e8;
    }

    .admin-categories .table-heading h3 {
        margin: 0;
        font-size: 15px;
        font-weight: 700;
    }

    .admin-categories .table-heading span {
        color: #777;
        font-size: 12px;
    }

    .admin-categories .table-scroll {
        width: 100%;
        overflow-x: auto;
    }

    .admin-categories table {
        width: 100%;
        min-width: 850px;
        border-collapse: collapse;
        font-size: 12px;
    }

    .admin-categories th {
        padding: 12px 14px;
        background: #f5f5f5;
        color: #444;
        text-align: left;
        font-size: 11px;
        font-weight: 700;
        white-space: nowrap;
        border-bottom: 1px solid #e5e5e5;
    }

    .admin-categories td {
        padding: 11px 14px;
        color: #555;
        border-bottom: 1px solid #eee;
        vertical-align: middle;
    }

    .admin-categories tbody tr:last-child td {
        border-bottom: none;
    }

    .admin-categories tbody tr:hover {
        background: #fafafa;
    }

    .admin-categories .category-id {
        color: #888;
        font-weight: 600;
    }

    .admin-categories .category-name {
        color: #222;
        font-weight: 600;
    }

    .admin-categories .image-url {
        color: #777;
        font-size: 11px;
        overflow-wrap: anywhere;
    }

    .admin-categories .status {
        display: inline-block;
        padding: 5px 8px;
        border-radius: 4px;
        font-size: 10px;
        font-weight: 700;
    }

    .admin-categories .active {
        color: #28633a;
        background: #e8f2ea;
    }

    .admin-categories .inactive {
        color: #666;
        background: #eee;
    }

    .admin-categories .actions {
        display: flex;
        align-items: center;
        flex-wrap: nowrap;
        gap: 6px;
        white-space: nowrap;
    }

    .admin-categories .actions form {
        display: inline;
        margin: 0;
    }

    .admin-categories .action-btn {
        display: inline-block;
        padding: 6px 9px;
        border: 1px solid #ccc;
        border-radius: 4px;
        background: #fff;
        color: #333;
        font-size: 11px;
        font-weight: 600;
        text-decoration: none;
        cursor: pointer;
    }

    .admin-categories .action-btn:hover {
        background: #eee;
    }

    .admin-categories .delete-btn {
        color: #a52626;
        border-color: #dfbaba;
    }

    .admin-categories .empty-row {
        padding: 30px;
        text-align: center;
        color: #777;
    }

    .admin-categories .back-link {
        display: inline-block;
        margin-top: 15px;
        color: #555;
        font-size: 12px;
        text-decoration: none;
    }

    .admin-categories .back-link:hover {
        color: #000;
        text-decoration: underline;
    }

    @media (max-width: 600px) {
        .admin-categories {
            padding: 16px 10px 24px;
        }

        .admin-categories .page-header h2 {
            font-size: 21px;
        }
    }
</style>

<section class="admin-categories">

    <div class="page-header">
        <div>
            <h2>Manage Categories</h2>
            <p>Create, organize and manage your store categories.</p>
        </div>

        <a href="${pageContext.request.contextPath}/admin/categories?action=new"
           class="primary-btn">
            + Add Category
        </a>
    </div>

    <c:if test="${not empty sessionScope.adminCategorySuccess}">
        <div class="message success">
            <c:out value="${sessionScope.adminCategorySuccess}"/>
        </div>
        <c:remove var="adminCategorySuccess" scope="session"/>
    </c:if>

    <c:if test="${not empty sessionScope.adminCategoryError}">
        <div class="message error">
            <c:out value="${sessionScope.adminCategoryError}"/>
        </div>
        <c:remove var="adminCategoryError" scope="session"/>
    </c:if>

    <div class="table-card">

        <div class="table-heading">
            <h3>Category List</h3>
            <span>Total: ${totalCategories}</span>
        </div>

        <div class="table-scroll">
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Category Name</th>
                        <th>Description</th>
                        <th>Image URL</th>
                        <th>Status</th>
                        <th>Actions</th>
                    </tr>
                </thead>

                <tbody>
                    <c:choose>
                        <c:when test="${not empty categories}">
                            <c:forEach var="category" items="${categories}">
                                <tr>
                                    <td class="category-id">
                                        ${category.categoryId}
                                    </td>

                                    <td class="category-name">
                                        <c:out value="${category.categoryName}"/>
                                    </td>

                                    <td>
                                        <c:out value="${category.description}"/>
                                    </td>

                                    <td class="image-url">
                                        <c:out value="${category.imageUrl}"/>
                                    </td>

                                    <td>
                                        <c:choose>
                                            <c:when test="${category.active}">
                                                <span class="status active">Active</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="status inactive">Inactive</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>

                                    <td>
                                        <div class="actions">

                                            <a class="action-btn"
                                               href="${pageContext.request.contextPath}/admin/categories?action=edit&id=${category.categoryId}">
                                                Edit
                                            </a>

                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/admin/categories">
                                                <input type="hidden" name="action" value="toggleStatus">
                                                <input type="hidden" name="categoryId" value="${category.categoryId}">

                                                <button type="submit" class="action-btn">
                                                    <c:choose>
                                                        <c:when test="${category.active}">
                                                            Deactivate
                                                        </c:when>
                                                        <c:otherwise>
                                                            Activate
                                                        </c:otherwise>
                                                    </c:choose>
                                                </button>
                                            </form>

                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/admin/categories"
                                                  onsubmit="return confirm('Are you sure you want to delete this category?');">
                                                <input type="hidden" name="action" value="delete">
                                                <input type="hidden" name="categoryId" value="${category.categoryId}">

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
                                <td colspan="6" class="empty-row">
                                    No categories found.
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