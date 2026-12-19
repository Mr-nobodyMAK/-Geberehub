<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%@ page import="com.geberehub.util.CsrfUtil" %>
<%
    String ctx = request.getContextPath();
    Integer sessionUserId = (Integer) session.getAttribute("userId");
    String sessionUserName = (String) session.getAttribute("userName");
    String sessionRole = (String) session.getAttribute("userRole");
    String csrfToken = CsrfUtil.getToken(request);
    String dashboardPath = "/";
    if ("ADMIN".equals(sessionRole)) {
        dashboardPath = "/admin/dashboard";
    } else if ("FARMER".equals(sessionRole)) {
        dashboardPath = "/farmer/dashboard";
    } else if ("BUYER".equals(sessionRole)) {
        dashboardPath = "/buyer/dashboard";
    }
%>
<header class="site-header">
    <div class="container navbar">
        <a class="brand" href="<%= ctx %>/home">
            <img class="brand-logo" src="<%= ctx %>/assets/images/geberehub-logo.png" alt="Geberehub Logo">
        </a>
        <button type="button" class="nav-toggle" id="navToggle" aria-label="Toggle Navigation">Menu</button>
        <nav class="nav-links" aria-label="Main navigation">
            <a href="<%= ctx %>/home">Home</a>
            <a href="<%= ctx %>/products">Marketplace</a>
            <a href="<%= ctx %>/home#how-it-works">How It Works</a>
            <% if (sessionUserId != null) { %>
                <a href="<%= ctx %><%= dashboardPath %>">Dashboard</a>
            <% } %>
        </nav>
        <div class="nav-actions">
            <% if (sessionUserId == null) { %>
                <a class="btn btn-secondary btn-sm" href="<%= ctx %>/login">Sign In</a>
                <a class="btn btn-primary btn-sm" href="<%= ctx %>/register">Get Started</a>
            <% } else { %>
                <span class="badge badge-success"><%= HtmlUtil.escape(sessionRole) %>: <%= HtmlUtil.escape(sessionUserName) %></span>
                <form action="<%= ctx %>/logout" method="post" style="margin:0;">
                    <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                    <button type="submit" class="btn btn-secondary btn-sm">Logout</button>
                </form>
            <% } %>
        </div>
    </div>
</header>
