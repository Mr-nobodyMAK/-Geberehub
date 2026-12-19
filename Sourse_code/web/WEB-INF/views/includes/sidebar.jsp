<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%
    String sideCtx = request.getContextPath();
    String sideRole = (String) session.getAttribute("userRole");
    String sideName = (String) session.getAttribute("userName");
    String sideAvatar = (String) session.getAttribute("userProfileImage");
    String sideFarmName = (String) session.getAttribute("farmName");
    String sideFarmerStatus = (String) session.getAttribute("farmerVerificationStatus");
    String activeMenu = (String) request.getAttribute("activeMenu");
    if (activeMenu == null) activeMenu = "";
%>
<aside class="sidebar" id="dashboardSidebar">
    <a class="sidebar-brand" href="<%= sideCtx %>/home">
        <img class="sidebar-logo" src="<%= sideCtx %>/assets/images/geberehub-logo.png" alt="Geberehub Logo">
    </a>
    <div class="sidebar-profile" style="display:flex; align-items:center; gap:0.75rem;">
        <img class="avatar" src="<%= HtmlUtil.profileImageUrl(sideCtx, sideAvatar) %>" alt="<%= HtmlUtil.escape(sideName) %>">
        <div style="min-width:0;">
            <strong style="overflow:hidden; text-overflow:ellipsis; white-space:nowrap;"><%= HtmlUtil.escape(sideName) %></strong>
            <% if ("FARMER".equals(sideRole) && sideFarmName != null) { %>
                <small><%= HtmlUtil.escape(sideFarmName) %></small>
                <div style="margin-top:0.35rem;">
                    <span class="badge <%= HtmlUtil.badgeClass(sideFarmerStatus) %>"><%= HtmlUtil.escape(sideFarmerStatus) %></span>
                </div>
            <% } else { %>
                <small><%= HtmlUtil.escape(sideRole) %> Portal</small>
            <% } %>
        </div>
    </div>

    <nav class="sidebar-nav" aria-label="Dashboard navigation">
        <% if ("ADMIN".equals(sideRole)) { %>
            <a class="<%= "dashboard".equals(activeMenu) ? "active" : "" %>" href="<%= sideCtx %>/admin/dashboard">Overview</a>
            <a class="<%= "farmers".equals(activeMenu) ? "active" : "" %>" href="<%= sideCtx %>/admin/farmers">Farmer Verifications</a>
            <a class="<%= "users".equals(activeMenu) ? "active" : "" %>" href="<%= sideCtx %>/admin/users">Manage Users</a>
            <a class="<%= "products".equals(activeMenu) ? "active" : "" %>" href="<%= sideCtx %>/admin/products">Monitor Products</a>
            <a class="<%= "categories".equals(activeMenu) ? "active" : "" %>" href="<%= sideCtx %>/admin/categories">Categories</a>
            <a class="<%= "orders".equals(activeMenu) ? "active" : "" %>" href="<%= sideCtx %>/admin/orders">Orders &amp; Payments</a>
            <a class="<%= "reports".equals(activeMenu) ? "active" : "" %>" href="<%= sideCtx %>/admin/reports">Reports &amp; Stats</a>
        <% } else if ("FARMER".equals(sideRole)) { %>
            <a class="<%= "dashboard".equals(activeMenu) ? "active" : "" %>" href="<%= sideCtx %>/farmer/dashboard">Dashboard</a>
            <a class="<%= "products".equals(activeMenu) ? "active" : "" %>" href="<%= sideCtx %>/farmer/products">My Products</a>
            <% if ("APPROVED".equals(sideFarmerStatus)) { %>
                <a class="<%= "add-product".equals(activeMenu) ? "active" : "" %>" href="<%= sideCtx %>/farmer/products/add">+ Add Product</a>
            <% } %>
            <a class="<%= "orders".equals(activeMenu) ? "active" : "" %>" href="<%= sideCtx %>/farmer/orders">Incoming Pre-Orders</a>
            <a class="<%= "profile".equals(activeMenu) ? "active" : "" %>" href="<%= sideCtx %>/farmer/profile">Farm Profile</a>
        <% } else if ("BUYER".equals(sideRole)) { %>
            <a class="<%= "dashboard".equals(activeMenu) ? "active" : "" %>" href="<%= sideCtx %>/buyer/dashboard">Dashboard</a>
            <a class="<%= "products".equals(activeMenu) ? "active" : "" %>" href="<%= sideCtx %>/buyer/products">Browse Produce</a>
            <a class="<%= "orders".equals(activeMenu) ? "active" : "" %>" href="<%= sideCtx %>/buyer/orders">My Pre-Orders</a>
            <a class="<%= "profile".equals(activeMenu) ? "active" : "" %>" href="<%= sideCtx %>/buyer/profile">My Profile</a>
        <% } %>
    </nav>
</aside>
