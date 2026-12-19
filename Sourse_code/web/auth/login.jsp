<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%@ page import="com.geberehub.util.CsrfUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = CsrfUtil.getToken(request);
    String emailValue = (String) request.getAttribute("emailValue");
    Boolean needsAdminSetup = (Boolean) request.getAttribute("needsAdminSetup");
    String regParam = request.getParameter("registered");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sign In | Geberehub</title>
    <link rel="icon" type="image/png" href="<%= ctx %>/assets/images/geberehub-logo.png">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/includes/navbar.jsp" />

<main class="auth-wrapper">
    <div class="auth-card">
        <div class="auth-header">
            <div class="auth-logo-wrap">
                <img class="auth-logo" src="<%= ctx %>/assets/images/geberehub-logo.png" alt="Geberehub Logo">
            </div>
            <span class="badge badge-info">Marketplace Access</span>
            <h1 class="auth-title">Sign In to Geberehub</h1>
            <p class="auth-subtitle">Access your farmer, buyer, or administrator dashboard.</p>
        </div>

        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <% if ("buyer".equals(regParam)) { %>
            <div class="alert alert-success">Buyer account created successfully! You can sign in now.</div>
        <% } else if ("farmer".equals(regParam)) { %>
            <div class="alert alert-success">Farmer account registered! Your farm profile is currently PENDING administrator verification. You may sign in to view your status.</div>
        <% } else if ("admin".equals(regParam)) { %>
            <div class="alert alert-success">Initial administrator account created! Please sign in below.</div>
        <% } else if ("1".equals(request.getParameter("loggedOut"))) { %>
            <div class="alert alert-info">You have signed out safely.</div>
        <% } %>

        <% if (Boolean.TRUE.equals(needsAdminSetup)) { %>
            <div class="alert alert-warning">
                No Administrator account exists yet. <a href="<%= ctx %>/admin-setup"><strong>Complete one-time Admin Setup</strong></a>.
            </div>
        <% } %>

        <form action="<%= ctx %>/login" method="post">
            <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">

            <div class="form-group">
                <label for="email">Email Address</label>
                <input class="form-control" id="email" type="email" name="email" required
                       autocomplete="email"
                       value="<%= HtmlUtil.escape(emailValue != null ? emailValue : "") %>"
                       placeholder="you@example.com">
            </div>

            <div class="form-group">
                <label for="password">Password</label>
                <div class="password-field-wrap">
                    <input class="form-control" id="password" type="password" name="password" required
                           autocomplete="current-password"
                           placeholder="Enter your password">
                    <button type="button" class="password-toggle-btn" data-toggle-password="password" aria-label="Show password">Show</button>
                </div>
            </div>

            <button type="submit" class="btn btn-primary btn-block" data-loading-text="Signing in...">Sign In</button>
        </form>

        <p class="auth-footer-note">
            New to Geberehub? <a href="<%= ctx %>/register">Create an account</a>
        </p>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>