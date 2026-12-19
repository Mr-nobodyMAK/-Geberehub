<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.geberehub.model.DashboardStats" %>
<%@ page import="com.geberehub.model.Farmer" %>
<%@ page import="com.geberehub.model.Order" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%@ page import="com.geberehub.util.CsrfUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = CsrfUtil.getToken(request);
    request.setAttribute("activeMenu", "dashboard");
    DashboardStats stats = (DashboardStats) request.getAttribute("stats");
    @SuppressWarnings("unchecked")
    List<Farmer> pendingFarmers = (List<Farmer>) request.getAttribute("pendingFarmers");
    @SuppressWarnings("unchecked")
    List<Order> recentOrders = (List<Order>) request.getAttribute("recentOrders");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard | Geberehub</title>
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
                <h1>Administrator Dashboard</h1>
                <p>Platform oversight, farmer verification, user management, and order analytics.</p>
            </div>
            <button type="button" class="btn btn-secondary btn-sm sidebar-toggle" id="sidebarToggle">Menu</button>
        </div>

        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <div class="stats-grid">
            <div class="stat-card">
                <div class="stat-label">Total Users</div>
                <div class="stat-value"><%= stats.getTotalUsers() %></div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Total Farmers</div>
                <div class="stat-value"><%= stats.getTotalFarmers() %></div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Pending Verifications</div>
                <div class="stat-value" style="color:var(--warning);"><%= stats.getPendingFarmers() %></div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Total Products</div>
                <div class="stat-value"><%= stats.getTotalProducts() %></div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Total Orders</div>
                <div class="stat-value"><%= stats.getTotalOrders() %></div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Pending Orders</div>
                <div class="stat-value"><%= stats.getPendingOrders() %></div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Completed Orders</div>
                <div class="stat-value" style="color:var(--success);"><%= stats.getCompletedOrders() %></div>
            </div>
            <div class="stat-card">
                <div class="stat-label">Gross Order Volume</div>
                <div class="stat-value" style="font-size:1.2rem;"><%= HtmlUtil.formatMoney(stats.getTotalRevenue()) %></div>
            </div>
        </div>

        <div class="two-col-grid">
            <div class="card">
                <div class="section-head" style="margin-bottom:0.85rem;">
                    <h2 class="card-title" style="margin:0;">Pending Farmer Verification Requests</h2>
                    <a class="btn btn-secondary btn-sm" href="<%= ctx %>/admin/farmers">View All</a>
                </div>
                <% if (pendingFarmers != null && !pendingFarmers.isEmpty()) { %>
                    <div class="table-wrap">
                        <table>
                            <thead>
                            <tr><th>Farm</th><th>Owner</th><th>Location</th><th>Action</th></tr>
                            </thead>
                            <tbody>
                            <% for (Farmer f : pendingFarmers) { %>
                                <tr>
                                    <td><strong><%= HtmlUtil.escape(f.getFarmName()) %></strong></td>
                                    <td><%= HtmlUtil.escape(f.getFullName()) %></td>
                                    <td><%= HtmlUtil.escape(f.getLocation()) %></td>
                                    <td>
                                        <div class="inline-actions">
                                            <form action="<%= ctx %>/admin/farmers/verify" method="post">
                                                <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                                <input type="hidden" name="farmerId" value="<%= f.getFarmerId() %>">
                                                <input type="hidden" name="verificationStatus" value="APPROVED">
                                                <input type="hidden" name="returnTo" value="dashboard">
                                                <button type="submit" class="btn btn-primary btn-sm">Approve</button>
                                            </form>
                                            <form action="<%= ctx %>/admin/farmers/verify" method="post">
                                                <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                                <input type="hidden" name="farmerId" value="<%= f.getFarmerId() %>">
                                                <input type="hidden" name="verificationStatus" value="REJECTED">
                                                <input type="hidden" name="returnTo" value="dashboard">
                                                <button type="submit" class="btn btn-danger btn-sm">Reject</button>
                                            </form>
                                        </div>
                                    </td>
                                </tr>
                            <% } %>
                            </tbody>
                        </table>
                    </div>
                <% } else { %>
                    <div class="empty-state">No pending farmer applications right now.</div>
                <% } %>
            </div>

            <div class="card">
                <div class="section-head" style="margin-bottom:0.85rem;">
                    <h2 class="card-title" style="margin:0;">Recent Platform Orders</h2>
                    <a class="btn btn-secondary btn-sm" href="<%= ctx %>/admin/orders">View All</a>
                </div>
                <% if (recentOrders != null && !recentOrders.isEmpty()) { %>
                    <div class="table-wrap">
                        <table>
                            <thead>
                            <tr><th>Order</th><th>Buyer</th><th>Farm</th><th>Amount</th><th>Status</th></tr>
                            </thead>
                            <tbody>
                            <% for (Order o : recentOrders) { %>
                                <tr>
                                    <td>#<%= o.getOrderId() %></td>
                                    <td><%= HtmlUtil.escape(o.getBuyerName()) %></td>
                                    <td><%= HtmlUtil.escape(o.getFarmName()) %></td>
                                    <td><%= HtmlUtil.formatMoney(o.getTotalAmount()) %></td>
                                    <td><span class="badge <%= HtmlUtil.badgeClass(o.getOrderStatus()) %>"><%= HtmlUtil.escape(o.getOrderStatus()) %></span></td>
                                </tr>
                            <% } %>
                            </tbody>
                        </table>
                    </div>
                <% } else { %>
                    <div class="empty-state">No orders placed yet.</div>
                <% } %>
            </div>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>
