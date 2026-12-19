<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<% String ctx = request.getContextPath(); %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Register | Geberehub</title>
    <link rel="icon" type="image/png" href="<%= ctx %>/assets/images/geberehub-logo.png">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/includes/navbar.jsp" />

<main class="auth-wrapper">
    <div class="auth-card wide">
        <div class="auth-header">
            <div class="auth-logo-wrap">
                <img class="auth-logo" src="<%= ctx %>/assets/images/geberehub-logo.png" alt="Geberehub Logo">
            </div>
            <span class="badge badge-success">Get Started</span>
            <h1 class="auth-title">Join Geberehub</h1>
            <p class="auth-subtitle">Choose how you want to participate in our local farm-to-table marketplace.</p>
        </div>

        <div class="two-col-grid">
            <div class="role-card">
                <div class="role-card-head">
                    <span class="badge badge-info">Buyer Account</span>
                    <span class="role-card-icon" aria-hidden="true">
                        <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M6 2L3 6v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6l-3-4z"></path>
                            <line x1="3" y1="6" x2="21" y2="6"></line>
                            <path d="M16 10a4 4 0 0 1-8 0"></path>
                        </svg>
                    </span>
                </div>
                <h2>Restaurants, Retailers &amp; Consumers</h2>
                <p>Browse upcoming harvests, compare prices, place pre-orders directly from farms, and track delivery status.</p>
                <a class="btn btn-primary btn-block" href="<%= ctx %>/register/buyer">Register as Buyer</a>
            </div>

            <div class="role-card">
                <div class="role-card-head">
                    <span class="badge badge-warning">Farmer Account</span>
                    <span class="role-card-icon is-gold" aria-hidden="true">
                        <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M11 20A7 7 0 0 1 9.8 6.1C15.5 5 17 4.48 19 2c1 2 2 4.18 2 8 0 5.5-4.78 10-10 10Z"></path>
                            <path d="M2 21c0-3 1.85-5.36 5.08-6C9.5 14.52 12 13 13 12"></path>
                        </svg>
                    </span>
                </div>
                <h2>Local Farmers &amp; Producers</h2>
                <p>Submit your farm profile for verification, list upcoming harvests, and manage pre-orders from buyers.</p>
                <a class="btn btn-accent btn-block" href="<%= ctx %>/register/farmer">Register as Farmer</a>
            </div>
        </div>

        <p class="auth-footer-note">
            Already have an account? <a href="<%= ctx %>/login">Sign in here</a>
        </p>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>