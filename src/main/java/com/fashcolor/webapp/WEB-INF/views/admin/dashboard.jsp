
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<style>
.admin-dashboard {
    width: 100%;
    max-width: 1450px;
    margin: 0 auto;
    padding: 22px;
    color: #222;
    font-family: Arial, sans-serif;
}

.admin-dashboard * {
    box-sizing: border-box;
}

.admin-dashboard .dashboard-header {
    margin-bottom: 22px;
}

.admin-dashboard h2 {
    margin: 0 0 6px;
    color: #171717;
    font-size: 25px;
    font-weight: 700;
}

.admin-dashboard .subtitle {
    margin: 0;
    color: #777;
    font-size: 13px;
}

.admin-dashboard .section-heading {
    margin: 0 0 12px;
    color: #333;
    font-size: 15px;
    font-weight: 700;
}

.admin-dashboard .dashboard-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 14px;
}

.admin-dashboard .dashboard-card {
    display: flex;
    flex-direction: column;
    min-height: 155px;
    padding: 18px;
    background: #fff;
    border: 1px solid #e5e5e5;
    border-radius: 7px;
    text-decoration: none;
    transition: border-color 0.15s ease, box-shadow 0.15s ease;
}

.admin-dashboard a.dashboard-card:hover {
    border-color: #aaa;
    box-shadow: 0 3px 12px rgba(0, 0, 0, 0.05);
}

.admin-dashboard .card-top {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    margin-bottom: 13px;
}

.admin-dashboard .card-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 37px;
    height: 37px;
    border-radius: 6px;
    background: #f0f0f0;
    color: #222;
    font-size: 18px;
    font-weight: 700;
}

.admin-dashboard .card-arrow {
    color: #888;
    font-size: 18px;
}

.admin-dashboard .card-title {
    margin: 0 0 6px;
    color: #171717;
    font-size: 16px;
    font-weight: 700;
}

.admin-dashboard .card-description {
    margin: 0;
    color: #777;
    font-size: 12px;
    line-height: 1.6;
}

.admin-dashboard .card-action {
    margin-top: auto;
    padding-top: 13px;
    color: #222;
    font-size: 12px;
    font-weight: 700;
}

.admin-dashboard .dashboard-note {
    margin-top: 18px;
    padding: 12px 14px;
    background: #f5f5f5;
    border: 1px solid #e8e8e8;
    border-radius: 5px;
    color: #666;
    font-size: 12px;
    line-height: 1.6;
}

@media (max-width: 650px) {
    .admin-dashboard {
        padding: 16px 12px 24px;
    }

    .admin-dashboard h2 {
        font-size: 22px;
    }

    .admin-dashboard .dashboard-grid {
        grid-template-columns: 1fr;
        gap: 10px;
    }

    .admin-dashboard .dashboard-card {
        min-height: 140px;
        padding: 15px;
    }
}
</style>

<section class="admin-dashboard">

    <div class="dashboard-header">
        <h2>Admin Dashboard</h2>
        <p class="subtitle">
            Manage your FashColor store from one place.
        </p>
    </div>

    <h3 class="section-heading">Store Management</h3>

    <div class="dashboard-grid">

        <!-- Products -->
        <a href="${pageContext.request.contextPath}/admin/products"
           class="dashboard-card">

            <div class="card-top">
                <div class="card-icon">P</div>
                <span class="card-arrow">&rarr;</span>
            </div>

            <h3 class="card-title">Products</h3>

            <p class="card-description">
                Add products, edit product details, update prices and manage product status.
            </p>

            <span class="card-action">Manage Products &rarr;</span>
        </a>

        <!-- Categories -->
        <a href="${pageContext.request.contextPath}/admin/categories"
           class="dashboard-card">

            <div class="card-top">
                <div class="card-icon">C</div>
                <span class="card-arrow">&rarr;</span>
            </div>

            <h3 class="card-title">Categories</h3>

            <p class="card-description">
                Create categories, update descriptions and manage category availability.
            </p>

            <span class="card-action">Manage Categories &rarr;</span>
        </a>

        <!-- Orders -->
        <a href="${pageContext.request.contextPath}/admin/orders"
           class="dashboard-card">

            <div class="card-top">
                <div class="card-icon">O</div>
                <span class="card-arrow">&rarr;</span>
            </div>

            <h3 class="card-title">Orders</h3>

            <p class="card-description">
                Review customer orders and update order processing and delivery status.
            </p>

            <span class="card-action">Manage Orders &rarr;</span>
        </a>

        <!-- Inventory -->
        <a href="${pageContext.request.contextPath}/admin/inventory"
           class="dashboard-card">

            <div class="card-top">
                <div class="card-icon">I</div>
                <span class="card-arrow">&rarr;</span>
            </div>

            <h3 class="card-title">Inventory</h3>

            <p class="card-description">
                Monitor product stock, size and colour variants, and update quantities.
            </p>

            <span class="card-action">Manage Inventory &rarr;</span>
        </a>

        <!-- Customers -->
        <a href="${pageContext.request.contextPath}/admin/customers"
           class="dashboard-card">

            <div class="card-top">
                <div class="card-icon">U</div>
                <span class="card-arrow">&rarr;</span>
            </div>

            <h3 class="card-title">Customers</h3>

            <p class="card-description">
                View registered customers and search their account details.
            </p>

            <span class="card-action">Manage Customers &rarr;</span>
        </a>

    </div>

    <div class="dashboard-note">
        <strong>Admin access:</strong>
        Use these sections to manage products, categories, customer orders,
        inventory and customer records.
    </div>

</section>
