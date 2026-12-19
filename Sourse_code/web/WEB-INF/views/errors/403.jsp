<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    Integer sessionUserId = (Integer) session.getAttribute("userId");
    String sessionRole = (String) session.getAttribute("userRole");
    String dashboardPath = "/buyer/dashboard";
    if ("ADMIN".equals(sessionRole)) dashboardPath = "/admin/dashboard";
    else if ("FARMER".equals(sessionRole)) dashboardPath = "/farmer/dashboard";
    String msg = (String) request.getAttribute("message");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>403 Access Denied | Geberehub</title>
    <link rel="icon" type="image/png" href="<%= ctx %>/assets/images/geberehub-logo.png">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/includes/navbar.jsp" />

<main class="auth-wrapper">
    <div class="auth-card" style="text-align:center;">
        <span class="badge badge-danger">403 Forbidden</span>
        <h1 style="margin:0.75rem 0 0.4rem; color:var(--green-900);">Access Denied</h1>
        <p style="color:var(--text-muted); margin-bottom:1.5rem;">
            <%= HtmlUtil.escape(msg != null ? msg : "You do not have permission to access this resource.") %>
        </p>
        <div class="inline-actions" style="justify-content:center;">
            <a class="btn btn-primary" href="<%= ctx %>/home">Go to Homepage</a>
            <% if (sessionUserId != null) { %>
                <a class="btn btn-secondary" href="<%= ctx %><%= dashboardPath %>">My Dashboard</a>
            <% } else { %>
                <a class="btn btn-secondary" href="<%= ctx %>/login">Sign In</a>
            <% } %>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>
