<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.geberehub.model.DashboardStats" %>
<%@ page import="com.geberehub.model.Order" %>
<%@ page import="com.geberehub.model.Product" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    String sessionUserName = (String) session.getAttribute("userName");
    request.setAttribute("activeMenu", "dashboard");
    DashboardStats stats = (DashboardStats) request.getAttribute("stats");
    @SuppressWarnings("unchecked")
    List<Order> recentOrders = (List<Order>) request.getAttribute("recentOrders");
    @SuppressWarnings("unchecked")
    List<Product> featured = (List<Product>) request.getAttribute("featuredProducts");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Buyer Dashboard | Geberehub</title>
    <link rel="icon" type="image/png" href="<%= ctx %>/assets/images/geberehub-logo.png">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/includes/navbar.jsp" />

<div class="app-shell">
    <jsp:include page="/WEB-INF/views/includes/sidebar.jsp" />
    <main class="dashboard-main">
        <div class="page-header">
            <div style="display:flex; align-items:center; gap:0.85rem;">
                <img class="avatar-lg" style="width:60px; height:60px;"
                     src="<%= HtmlUtil.profileImageUrl(ctx, (String) session.getAttribute("userProfileImage")) %>"
                     alt="<%= HtmlUtil.escape(sessionUserName) %>">
                <div>
                    <h1>Welcome back, <%= HtmlUtil.escape(sessionUserName) %></h1>
                    <p>Monitor your pre-orders and discover fresh upcoming farm harvests.</p>
                </div>
            </div>
            <div class="inline-actions">
                <button type="button" class="btn btn-secondary btn-sm sidebar-toggle" id="sidebarToggle">Menu</button>
                <a class="btn btn-secondary btn-sm" href="<%= ctx %>/buyer/profile">Profile &amp; Logo</a>
                <a class="btn btn-primary" href="<%= ctx %>/buyer/products">Browse Produce</a>
            </div>
        </div>

        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <div class="stats-grid">
            <div class="stat-card">
                <div class="stat-label">Total Pre-Orders</div>
                <div class="stat-value"><%= stats != null ? stats.getTotalOrders() : 0 %></div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Active / In Progress</div>
                <div class="stat-value"><%= stats != null ? stats.getPendingOrders() : 0 %></div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Delivered Orders</div>
                <div class="stat-value"><%= stats != null ? stats.getCompletedOrders() : 0 %></div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Total Order Value</div>
                <div class="stat-value" style="font-size:1.25rem;"><%= stats != null ? HtmlUtil.formatMoney(stats.getTotalRevenue()) : "0.00 ETB" %></div>
            </div>
        </div>

        <section style="margin-bottom:2rem;">
            <div class="section-head" style="margin-bottom:1rem;">
                <div>
                    <h2 style="font-size:1.2rem;">Recent Pre-Orders</h2>
                </div>
                <a class="btn btn-secondary btn-sm" href="<%= ctx %>/buyer/orders">View All Orders</a>
            </div>

            <% if (recentOrders != null && !recentOrders.isEmpty()) { %>
                <div class="table-wrap">
                    <table>
                        <thead>
                        <tr>
                            <th>Order #</th>
                            <th>Farm</th>
                            <th>Total</th>
                            <th>Order Status</th>
                            <th>Delivery</th>
                            <th>Payment</th>
                        </tr>
                        </thead>
                        <tbody>
                        <% for (Order o : recentOrders) { %>
                            <tr>
                                <td><strong>#<%= o.getOrderId() %></strong><br><small><%= HtmlUtil.escape(o.getOrderDate()) %></small></td>
                                <td><%= HtmlUtil.escape(o.getFarmName()) %></td>
                                <td><strong><%= HtmlUtil.formatMoney(o.getTotalAmount()) %></strong></td>
                                <td><span class="badge <%= HtmlUtil.badgeClass(o.getOrderStatus()) %>"><%= HtmlUtil.escape(o.getOrderStatus()) %></span></td>
                                <td><span class="badge <%= HtmlUtil.badgeClass(o.getDelivery() != null ? o.getDelivery().getDeliveryStatus() : "PENDING") %>">
                                    <%= HtmlUtil.escape(o.getDelivery() != null ? o.getDelivery().getDeliveryStatus() : "PENDING") %></span></td>
                                <td><span class="badge <%= HtmlUtil.badgeClass(o.getPayment() != null ? o.getPayment().getPaymentStatus() : "UNPAID") %>">
                                    <%= HtmlUtil.escape(o.getPayment() != null ? o.getPayment().getPaymentStatus() : "UNPAID") %></span></td>
                            </tr>
                        <% } %>
                        </tbody>
                    </table>
                </div>
            <% } else { %>
                <div class="empty-state">You have not placed any pre-orders yet. Browse fresh produce below!</div>
            <% } %>
        </section>

        <section>
            <div class="section-head" style="margin-bottom:1rem;">
                <div>
                    <h2 style="font-size:1.2rem;">Fresh Available Harvests</h2>
                </div>
                <a class="btn btn-primary btn-sm" href="<%= ctx %>/buyer/products">Explore All</a>
            </div>
            <% if (featured != null && !featured.isEmpty()) { %>
                <div class="product-grid">
                    <% for (Product p : featured) {
                        String imgUrl = HtmlUtil.productImageUrl(ctx, p.getProductImage(), p.getCategoryName()); %>
                        <article class="product-card">
                            <div class="product-thumb">
                                <img src="<%= imgUrl %>" alt="<%= HtmlUtil.escape(p.getProductName()) %>">
                                <span class="product-cat-tag"><%= HtmlUtil.escape(p.getCategoryName()) %></span>
                            </div>
                            <div class="product-body">
                                <h3 class="product-title"><%= HtmlUtil.escape(p.getProductName()) %></h3>
                                <div class="product-meta">
                                    <span><strong>Farm:</strong> <%= HtmlUtil.escape(p.getFarmName()) %></span>
                                    <span><strong>Harvest:</strong> <%= HtmlUtil.escape(p.getHarvestDate()) %></span>
                                    <span><strong>Stock:</strong> <%= HtmlUtil.formatQty(p.getQuantityAvailable()) %> <%= HtmlUtil.escape(p.getUnit()) %></span>
                                </div>
                                <div class="product-footer">
                                    <div class="price-tag"><%= HtmlUtil.formatMoney(p.getPrice()) %> <span>/ <%= HtmlUtil.escape(p.getUnit()) %></span></div>
                                    <a class="btn btn-primary btn-sm" href="<%= ctx %>/buyer/product?id=<%= p.getProductId() %>">Pre-Order</a>
                                </div>
                            </div>
                        </article>
                    <% } %>
                </div>
            <% } else { %>
                <div class="empty-state">No products available right now.</div>
            <% } %>
        </section>
    </main>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>
