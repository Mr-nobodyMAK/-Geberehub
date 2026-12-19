<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%@ page import="com.geberehub.util.CsrfUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = CsrfUtil.getToken(request);
    Boolean envConfigured = (Boolean) request.getAttribute("envConfigured");
    String fullNameValue = (String) request.getAttribute("fullNameValue");
    String emailValue = (String) request.getAttribute("emailValue");
    String phoneValue = (String) request.getAttribute("phoneValue");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Initial Administrator Setup | Geberehub</title>
    <link rel="icon" type="image/png" href="<%= ctx %>/assets/images/geberehub-logo.png">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/includes/navbar.jsp" />

<main class="auth-wrapper">
    <div class="auth-card">
        <div class="auth-header auth-header-left">
            <div class="auth-logo-wrap">
                <img class="auth-logo" src="<%= ctx %>/assets/images/geberehub-logo.png" alt="Geberehub Logo">
            </div>
            <span class="badge badge-warning">One-Time Security Bootstrap</span>
            <h1 class="auth-title">Configure Initial Administrator</h1>
            <p class="auth-subtitle">
                This page automatically locks once an administrator account is created.
            </p>
        </div>

        <div class="alert alert-info">
            <% if (Boolean.TRUE.equals(envConfigured)) { %>
                Enter the setup key configured in the <code>GEBEREHUB_ADMIN_SETUP_KEY</code> environment variable.
            <% } else { %>
                A one-time setup token has been printed to the <strong>Apache Tomcat server console/log</strong>. Copy it below to authorize setup.
            <% } %>
        </div>

        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <form action="<%= ctx %>/admin-setup" method="post" data-confirm-password="true">
            <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">

            <div class="form-group">
                <label for="setupToken">One-Time Setup Token</label>
                <input class="form-control" id="setupToken" type="text" name="setupToken" required
                       autocomplete="off"
                       placeholder="Enter token from Tomcat server log or env var">
            </div>

            <div class="form-group">
                <label for="fullName">Administrator Full Name</label>
                <input class="form-control" id="fullName" type="text" name="fullName" required
                       autocomplete="name"
                       value="<%= HtmlUtil.escape(fullNameValue != null ? fullNameValue : "") %>">
            </div>

            <div class="form-group">
                <label for="email">Administrator Email</label>
                <input class="form-control" id="email" type="email" name="email" required
                       autocomplete="email"
                       value="<%= HtmlUtil.escape(emailValue != null ? emailValue : "") %>">
            </div>

            <div class="form-group">
                <label for="phone">Phone Number</label>
                <input class="form-control" id="phone" type="tel" name="phone"
                       autocomplete="tel"
                       value="<%= HtmlUtil.escape(phoneValue != null ? phoneValue : "") %>">
            </div>

            <div class="form-group">
                <label for="password">Strong Password</label>
                <div class="password-field-wrap">
                    <input class="form-control" id="password" type="password" name="password" required minlength="8"
                           autocomplete="new-password">
                    <button type="button" class="password-toggle-btn" data-toggle-password="password">Show</button>
                </div>
            </div>

            <div class="form-group">
                <label for="confirmPassword">Confirm Password</label>
                <div class="password-field-wrap">
                    <input class="form-control" id="confirmPassword" type="password" name="confirmPassword" required minlength="8"
                           autocomplete="new-password">
                    <button type="button" class="password-toggle-btn" data-toggle-password="confirmPassword">Show</button>
                </div>
            </div>

            <button type="submit" class="btn btn-primary btn-block" data-loading-text="Creating Admin...">Create Administrator Account</button>
        </form>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>