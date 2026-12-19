<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="com.geberehub.model.DashboardStats" %>
<%@ page import="com.geberehub.model.Order" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    request.setAttribute("activeMenu", "reports");
    DashboardStats stats = (DashboardStats) request.getAttribute("stats");
    @SuppressWarnings("unchecked")
    Map<String, Integer> statusCounts = (Map<String, Integer>) request.getAttribute("statusCounts");
    @SuppressWarnings("unchecked")
    List<Order> recentOrders = (List<Order>) request.getAttribute("recentOrders");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Reports &amp; Statistics | Admin Portal</title>
    <link rel="icon" type="image/png" href="<%= ctx %>/assets/images/geberehub-logo.png">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/includes/navbar.jsp" />

<div class="app-shell">
    <jsp:include page="/WEB-INF/views/includes/sidebar.jsp" />
    <main class="dashboard-main">
        <div class="page-header">
            <div>
                <h1>Platform Reports &amp; Analytics</h1>
                <p>Live summary of users, farmers, supply availability, order progression, and payments.</p>
            </div>
            <button type="button" class="btn btn-secondary btn-sm sidebar-toggle" id="sidebarToggle">Menu</button>
        </div>

        <div class="stats-grid">
            <div class="stat-card">
                <div class="stat-label">Registered Buyers</div>
                <div class="stat-value"><%= stats.getTotalBuyers() %></div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Approved Farmers</div>
                <div class="stat-value"><%= stats.getApprovedFarmers() %> / <%= stats.getTotalFarmers() %></div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Available Listings</div>
                <div class="stat-value"><%= stats.getAvailableProducts() %> / <%= stats.getTotalProducts() %></div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Gross Order Revenue</div>
                <div class="stat-value" style="font-size:1.2rem;"><%= HtmlUtil.formatMoney(stats.getTotalRevenue()) %></div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Collected (PAID) Revenue</div>
                <div class="stat-value" style="font-size:1.2rem; color:var(--success);"><%= HtmlUtil.formatMoney(stats.getPaidRevenue()) %></div>
            </div>
        </div>

        <div class="two-col-grid">
            <div class="card">
                <h2 class="card-title">Order Breakdown by Status</h2>
                <div class="table-wrap">
                    <table>
                        <thead><tr><th>Status</th><th>Count</th></tr></thead>
                        <tbody>
                        <% if (statusCounts != null) {
                            for (Map.Entry<String, Integer> e : statusCounts.entrySet()) { %>
                            <tr>
                                <td><span class="badge <%= HtmlUtil.badgeClass(e.getKey()) %>"><%= HtmlUtil.escape(e.getKey()) %></span></td>
                                <td><strong><%= e.getValue() %></strong></td>
                            </tr>
                        <%  }
                           } %>
                        </tbody>
                    </table>
                </div>
            </div>

            <div class="card">
                <h2 class="card-title">Latest Transactions</h2>
                <div class="table-wrap">
                    <table>
                        <thead><tr><th>Order</th><th>Farm</th><th>Amount</th><th>Payment</th></tr></thead>
                        <tbody>
                        <% if (recentOrders != null && !recentOrders.isEmpty()) {
                            for (Order o : recentOrders) { %>
                            <tr>
                                <td>#<%= o.getOrderId() %></td>
                                <td><%= HtmlUtil.escape(o.getFarmName()) %></td>
                                <td><%= HtmlUtil.formatMoney(o.getTotalAmount()) %></td>
                                <td><span class="badge <%= HtmlUtil.badgeClass(o.getPayment() != null ? o.getPayment().getPaymentStatus() : "UNPAID") %>">
                                    <%= HtmlUtil.escape(o.getPayment() != null ? o.getPayment().getPaymentStatus() : "UNPAID") %></span></td>
                            </tr>
                        <%  }
                           } else { %>
                            <tr><td colspan="4">No transactions recorded yet.</td></tr>
                        <% } %>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>
