<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<% String ctx = request.getContextPath(); %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>404 Page Not Found | Geberehub</title>
    <link rel="icon" type="image/png" href="<%= ctx %>/assets/images/geberehub-logo.png">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/includes/navbar.jsp" />

<main class="auth-wrapper">
    <div class="auth-card" style="text-align:center;">
        <span class="badge badge-warning">404 Not Found</span>
        <h1 style="margin:0.75rem 0 0.4rem; color:var(--green-900);">Page Not Found</h1>
        <p style="color:var(--text-muted); margin-bottom:1.5rem;">
            The page or agricultural listing you requested could not be found.
        </p>
        <div class="inline-actions" style="justify-content:center;">
            <a class="btn btn-primary" href="<%= ctx %>/home">Return Home</a>
            <a class="btn btn-secondary" href="<%= ctx %>/products">Browse Marketplace</a>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>
