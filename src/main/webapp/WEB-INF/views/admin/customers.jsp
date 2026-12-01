
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<style>
.admin-customers {
    width: 100%;
    max-width: 1500px;
    margin: 0 auto;
    padding: 18px 24px 30px;
    color: #202020;
    font-family: Arial, sans-serif;
    box-sizing: border-box;
}

.admin-customers * {
    box-sizing: border-box;
}

.admin-customers .page-heading {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16px;
    margin-bottom: 20px;
}

.admin-customers h1 {
    margin: 0 0 5px;
    font-size: 25px;
    font-weight: 700;
}

.admin-customers .subtitle {
    margin: 0;
    color: #777;
    font-size: 13px;
}

.admin-customers .back-link {
    color: #333;
    text-decoration: none;
    border: 1px solid #d8d8d8;
    padding: 9px 13px;
    border-radius: 5px;
    font-size: 13px;
    white-space: nowrap;
}

.admin-customers .back-link:hover {
    background: #f3f3f3;
}

.admin-customers .summary {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 15px;
    padding: 16px 19px;
    margin-bottom: 17px;
    background: #fff;
    border: 1px solid #e5e5e5;
    border-radius: 7px;
}

.admin-customers .summary-label {
    color: #777;
    font-size: 12px;
    margin-bottom: 5px;
}

.admin-customers .summary-value {
    font-size: 25px;
    font-weight: 700;
}

.admin-customers .search-panel {
    display: flex;
    gap: 9px;
    margin-bottom: 17px;
}

.admin-customers .search-panel input {
    flex: 1;
    min-width: 0;
    height: 39px;
    padding: 0 12px;
    border: 1px solid #d8d8d8;
    border-radius: 5px;
    font-size: 13px;
    outline: none;
}

.admin-customers .search-panel input:focus {
    border-color: #555;
}

.admin-customers .search-panel button {
    height: 39px;
    padding: 0 19px;
    border: 0;
    border-radius: 5px;
    background: #202020;
    color: #fff;
    font-size: 13px;
    cursor: pointer;
}

.admin-customers .search-panel button:hover {
    background: #444;
}

.admin-customers .clear-search {
    display: flex;
    align-items: center;
    color: #555;
    text-decoration: none;
    font-size: 13px;
    padding: 0 8px;
}

.admin-customers .message {
    padding: 11px 14px;
    border-radius: 5px;
    margin-bottom: 14px;
    font-size: 13px;
}

.admin-customers .success {
    background: #f0f7f1;
    border: 1px solid #d5e9d8;
    color: #285c32;
}

.admin-customers .error {
    background: #fff2f2;
    border: 1px solid #f0d2d2;
    color: #a12626;
}

.admin-customers .table-card {
    background: #fff;
    border: 1px solid #e5e5e5;
    border-radius: 7px;
    overflow: hidden;
}

.admin-customers .table-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 14px 17px;
    border-bottom: 1px solid #e8e8e8;
}

.admin-customers .table-header h2 {
    margin: 0;
    font-size: 15px;
    font-weight: 700;
}

.admin-customers .result-count {
    color: #777;
    font-size: 12px;
}

.admin-customers .table-wrap {
    width: 100%;
    overflow-x: auto;
}

.admin-customers table {
    width: 100%;
    min-width: 760px;
    border-collapse: collapse;
}

.admin-customers th {
    padding: 12px 15px;
    background: #f7f7f7;
    color: #666;
    font-size: 11px;
    font-weight: 700;
    text-align: left;
    text-transform: uppercase;
    letter-spacing: .35px;
    white-space: nowrap;
}

.admin-customers td {
    padding: 13px 15px;
    border-top: 1px solid #ededed;
    font-size: 13px;
    vertical-align: middle;
}

.admin-customers tbody tr:hover {
    background: #fafafa;
}

.admin-customers .customer-name {
    font-weight: 600;
    color: #222;
}

.admin-customers .customer-id {
    color: #777;
    font-size: 12px;
}

.admin-customers .role-badge {
    display: inline-block;
    padding: 5px 9px;
    background: #f0f0f0;
    border-radius: 20px;
    color: #444;
    font-size: 11px;
    font-weight: 600;
}

.admin-customers .empty-state {
    padding: 35px 15px;
    text-align: center;
    color: #777;
}

@media (max-width: 650px) {
    .admin-customers {
        padding: 14px 12px 24px;
    }

    .admin-customers .page-heading {
        align-items: flex-start;
        flex-direction: column;
    }

    .admin-customers .search-panel {
        flex-wrap: wrap;
    }

    .admin-customers .search-panel input {
        flex-basis: 100%;
    }

    .admin-customers .search-panel button {
        flex: 1;
    }
}
</style>

<div class="admin-customers">

    <div class="page-heading">
        <div>
            <h1>Customer Management</h1>
            <p class="subtitle">
                View registered customers and their account details.
            </p>
        </div>

        <a class="back-link"
           href="${pageContext.request.contextPath}/admin">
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

    <div class="summary">
        <div>
            <div class="summary-label">Registered Customers</div>
            <div class="summary-value">
                <c:out value="${totalCustomers}"/>
            </div>
        </div>

        <span class="role-badge">CUSTOMER ACCOUNTS</span>
    </div>

    <form class="search-panel"
          method="get"
          action="${pageContext.request.contextPath}/admin/customers">

        <input type="text"
               name="keyword"
               value="<c:out value='${searchKeyword}'/>"
               placeholder="Search by customer name, email or phone">

        <button type="submit">Search</button>

        <c:if test="${not empty searchKeyword}">
            <a class="clear-search"
               href="${pageContext.request.contextPath}/admin/customers">
                Clear
            </a>
        </c:if>
    </form>

    <div class="table-card">

        <div class="table-header">
            <h2>Customer Directory</h2>
            <span class="result-count">
                <c:out value="${totalCustomers}"/> results
            </span>
        </div>

        <div class="table-wrap">
            <table>
                <thead>
                    <tr>
                        <th>Customer</th>
                        <th>Email</th>
                        <th>Phone</th>
                        <th>Role</th>
                        <th>Registration Date</th>
                    </tr>
                </thead>

                <tbody>
                    <c:choose>
                        <c:when test="${not empty customers}">
                            <c:forEach var="customer" items="${customers}">
                                <tr>
                                    <td>
                                        <div class="customer-name">
                                            <c:out value="${customer.firstName}"/>
                                            <c:out value="${customer.lastName}"/>
                                        </div>
                                        <div class="customer-id">
                                            ID: <c:out value="${customer.userId}"/>
                                        </div>
                                    </td>

                                    <td>
                                        <c:out value="${customer.email}"/>
                                    </td>

                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty customer.phone}">
                                                <c:out value="${customer.phone}"/>
                                            </c:when>
                                            <c:otherwise>—</c:otherwise>
                                        </c:choose>
                                    </td>

                                    <td>
                                        <span class="role-badge">
                                            <c:out value="${customer.role}"/>
                                        </span>
                                    </td>

                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty customer.createdAt}">
                                                <c:out value="${customer.createdAt}"/>
                                            </c:when>
                                            <c:otherwise>—</c:otherwise>
                                        </c:choose>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:when>

                        <c:otherwise>
                            <tr>
                                <td colspan="5" class="empty-state">
                                    No customers found. Try another search keyword.
                                </td>
                            </tr>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>
</div>
