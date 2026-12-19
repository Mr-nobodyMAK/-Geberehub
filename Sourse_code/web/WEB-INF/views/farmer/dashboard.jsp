<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.geberehub.model.DashboardStats" %>
<%@ page import="com.geberehub.model.Farmer" %>
<%@ page import="com.geberehub.model.Order" %>
<%@ page import="com.geberehub.model.Product" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    request.setAttribute("activeMenu", "dashboard");
    Farmer farmer = (Farmer) request.getAttribute("farmer");
    DashboardStats stats = (DashboardStats) request.getAttribute("stats");
    @SuppressWarnings("unchecked")
    List<Order> recentOrders = (List<Order>) request.getAttribute("recentOrders");
    @SuppressWarnings("unchecked")
    List<Product> recentProducts = (List<Product>) request.getAttribute("recentProducts");
    boolean approved = farmer != null && "APPROVED".equals(farmer.getVerificationStatus());
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Farmer Dashboard | Geberehub</title>
    <link rel="icon" type="image/png" href="<%= ctx %>/assets/images/geberehub-logo.png">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/includes/navbar.jsp" />

<div class="app-shell">
    <jsp:include page="/WEB-INF/views/includes/sidebar.jsp" />
    <main class="dashboard-main">
        <div class="page-header">
            <div style="display:flex; align-items:center; gap:0.9rem;">
                <img class="avatar-lg" style="width:68px; height:68px;"
                     src="<%= HtmlUtil.profileImageUrl(ctx, farmer != null ? farmer.getProfileImage() : null) %>"
                     alt="<%= HtmlUtil.escape(farmer != null ? farmer.getFullName() : "Farmer") %>">
                <div>
                    <h1><%= HtmlUtil.escape(farmer != null ? farmer.getFarmName() : "Farmer Dashboard") %></h1>
                    <p>Location: <%= HtmlUtil.escape(farmer != null ? farmer.getLocation() : "") %> &bull;
                        Verification: <span class="badge <%= HtmlUtil.badgeClass(farmer != null ? farmer.getVerificationStatus() : "PENDING") %>">
                            <%= HtmlUtil.escape(farmer != null ? farmer.getVerificationStatus() : "PENDING") %></span>
                    </p>
                </div>
            </div>
            <div class="inline-actions">
                <button type="button" class="btn btn-secondary btn-sm sidebar-toggle" id="sidebarToggle">Menu</button>
                <a class="btn btn-secondary btn-sm" href="<%= ctx %>/farmer/profile">Edit Farm &amp; Photos</a>
                <% if (approved) { %>
                    <a class="btn btn-primary" href="<%= ctx %>/farmer/products/add">+ Add Product</a>
                <% } %>
            </div>
        </div>

        <% if (farmer != null && farmer.getFarmImage() != null && !farmer.getFarmImage().isEmpty()) { %>
            <div class="card" style="padding:0.75rem; margin-bottom:1.25rem;">
                <img class="farm-cover" style="max-height:210px;"
                     src="<%= HtmlUtil.farmImageUrl(ctx, farmer.getFarmImage()) %>"
                     alt="<%= HtmlUtil.escape(farmer.getFarmName()) %>">
            </div>
        <% } %>

        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <% if (farmer != null && "PENDING".equals(farmer.getVerificationStatus())) { %>
            <div class="alert alert-warning">
                <strong>Verification Pending:</strong> Your farm application is currently under administrator review. Once approved, you can publish products to the marketplace.
            </div>
        <% } else if (farmer != null && "REJECTED".equals(farmer.getVerificationStatus())) { %>
            <div class="alert alert-error">
                <strong>Application Rejected:</strong> Your farm profile was not approved. Please review your farm information in <a href="<%= ctx %>/farmer/profile">Farm Profile</a> or contact an administrator.
            </div>
        <% } %>

        <div class="stats-grid">
            <div class="stat-card">
                <div class="stat-label">Total Products</div>
                <div class="stat-value"><%= stats != null ? stats.getTotalProducts() : 0 %></div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Active Listings</div>
                <div class="stat-value"><%= stats != null ? stats.getAvailableProducts() : 0 %></div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Pending Pre-Orders</div>
                <div class="stat-value"><%= stats != null ? stats.getPendingOrders() : 0 %></div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Completed Orders</div>
                <div class="stat-value"><%= stats != null ? stats.getCompletedOrders() : 0 %></div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Order Revenue</div>
                <div class="stat-value" style="font-size:1.25rem;"><%= stats != null ? HtmlUtil.formatMoney(stats.getTotalRevenue()) : "0.00 ETB" %></div>
            </div>
        </div>

        <div class="two-col-grid">
            <div class="card">
                <div class="section-head" style="margin-bottom:0.85rem;">
                    <h2 class="card-title" style="margin:0;">Recent Incoming Pre-Orders</h2>
                    <a class="btn btn-secondary btn-sm" href="<%= ctx %>/farmer/orders">Manage Orders</a>
                </div>
                <% if (recentOrders != null && !recentOrders.isEmpty()) { %>
                    <div class="table-wrap">
                        <table>
                            <thead>
                            <tr><th>Order</th><th>Buyer</th><th>Total</th><th>Status</th></tr>
                            </thead>
                            <tbody>
                            <% for (Order o : recentOrders) { %>
                                <tr>
                                    <td>#<%= o.getOrderId() %></td>
                                    <td><%= HtmlUtil.escape(o.getBuyerName()) %></td>
                                    <td><%= HtmlUtil.formatMoney(o.getTotalAmount()) %></td>
                                    <td><span class="badge <%= HtmlUtil.badgeClass(o.getOrderStatus()) %>"><%= HtmlUtil.escape(o.getOrderStatus()) %></span></td>
                                </tr>
                            <% } %>
                            </tbody>
                        </table>
                    </div>
                <% } else { %>
                    <div class="empty-state">No pre-orders received yet.</div>
                <% } %>
            </div>

            <div class="card">
                <div class="section-head" style="margin-bottom:0.85rem;">
                    <h2 class="card-title" style="margin:0;">My Latest Products</h2>
                    <a class="btn btn-secondary btn-sm" href="<%= ctx %>/farmer/products">All Products</a>
                </div>
                <% if (recentProducts != null && !recentProducts.isEmpty()) { %>
                    <div class="table-wrap">
                        <table>
                            <thead>
                            <tr><th>Product</th><th>Stock</th><th>Price</th><th>Status</th></tr>
                            </thead>
                            <tbody>
                            <% for (Product p : recentProducts) { %>
                                <tr>
                                    <td><strong><%= HtmlUtil.escape(p.getProductName()) %></strong><br><small>Harvest: <%= HtmlUtil.escape(p.getHarvestDate()) %></small></td>
                                    <td><%= HtmlUtil.formatQty(p.getQuantityAvailable()) %> <%= HtmlUtil.escape(p.getUnit()) %></td>
                                    <td><%= HtmlUtil.formatMoney(p.getPrice()) %></td>
                                    <td><span class="badge <%= HtmlUtil.badgeClass(p.getProductStatus()) %>"><%= HtmlUtil.escape(p.getProductStatus()) %></span></td>
                                </tr>
                            <% } %>
                            </tbody>
                        </table>
                    </div>
                <% } else { %>
                    <div class="empty-state">No products added yet.</div>
                <% } %>
            </div>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>
