<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%@ page import="com.geberehub.util.CsrfUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = CsrfUtil.getToken(request);
    String fullNameValue = (String) request.getAttribute("fullNameValue");
    String emailValue = (String) request.getAttribute("emailValue");
    String phoneValue = (String) request.getAttribute("phoneValue");
    String buyerTypeValue = (String) request.getAttribute("buyerTypeValue");
    String businessNameValue = (String) request.getAttribute("businessNameValue");
    String addressValue = (String) request.getAttribute("addressValue");
    if (buyerTypeValue == null) buyerTypeValue = "INDIVIDUAL";
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Buyer Registration | Geberehub</title>
    <link rel="icon" type="image/png" href="<%= ctx %>/assets/images/geberehub-logo.png">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/includes/navbar.jsp" />

<main class="auth-wrapper">
    <div class="auth-card wide">
        <div class="auth-header auth-header-left">
            <div class="auth-logo-wrap">
                <img class="auth-logo" src="<%= ctx %>/assets/images/geberehub-logo.png" alt="Geberehub Logo">
            </div>
            <span class="badge badge-info">Buyer Registration</span>
            <h1 class="auth-title">Create Buyer Account</h1>
            <p class="auth-subtitle">Order fresh farm products directly before harvest. Upload your profile photo or business logo after signing in.</p>
        </div>

        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <form action="<%= ctx %>/register/buyer" method="post" data-confirm-password="true">
            <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
            <input type="hidden" name="role" value="BUYER">

            <div class="form-grid">
                <div class="form-section-title">Contact &amp; Business Details</div>

                <div class="form-group">
                    <label for="fullName">Contact Full Name</label>
                    <input class="form-control" id="fullName" type="text" name="fullName" required
                           autocomplete="name"
                           value="<%= HtmlUtil.escape(fullNameValue != null ? fullNameValue : "") %>"
                           placeholder="e.g. Meron Tadesse">
                </div>

                <div class="form-group">
                    <label for="buyerType">Buyer Type</label>
                    <select class="form-control" id="buyerType" name="buyerType" required>
                        <% if ("INDIVIDUAL".equals(buyerTypeValue)) { %><option value="INDIVIDUAL" selected>Individual Consumer</option><% } else { %><option value="INDIVIDUAL">Individual Consumer</option><% } %>
                        <% if ("RESTAURANT".equals(buyerTypeValue)) { %><option value="RESTAURANT" selected>Restaurant / Hotel</option><% } else { %><option value="RESTAURANT">Restaurant / Hotel</option><% } %>
                        <% if ("RETAILER".equals(buyerTypeValue)) { %><option value="RETAILER" selected>Retailer / Grocery</option><% } else { %><option value="RETAILER">Retailer / Grocery</option><% } %>
                    </select>
                </div>

                <div class="form-group">
                    <label for="businessName">Business Name (if applicable)</label>
                    <input class="form-control" id="businessName" type="text" name="businessName"
                           autocomplete="organization"
                           value="<%= HtmlUtil.escape(businessNameValue != null ? businessNameValue : "") %>"
                           placeholder="e.g. Zoma Kitchen / FreshMart">
                </div>

                <div class="form-group">
                    <label for="phone">Phone Number</label>
                    <input class="form-control" id="phone" type="tel" name="phone" required
                           autocomplete="tel"
                           value="<%= HtmlUtil.escape(phoneValue != null ? phoneValue : "") %>"
                           placeholder="+251 91 234 5678">
                </div>

                <div class="form-group full">
                    <label for="email">Email Address</label>
                    <input class="form-control" id="email" type="email" name="email" required
                           autocomplete="email"
                           value="<%= HtmlUtil.escape(emailValue != null ? emailValue : "") %>"
                           placeholder="buyer@example.com">
                </div>

                <div class="form-group full">
                    <label for="address">Delivery Address &amp; Location</label>
                    <input class="form-control" id="address" type="text" name="address"
                           autocomplete="street-address"
                           value="<%= HtmlUtil.escape(addressValue != null ? addressValue : "") %>"
                           placeholder="e.g. Bole Sub-City, Woreda 03, Addis Ababa">
                </div>

                <div class="form-section-title">Account Security</div>

                <div class="form-group">
                    <label for="password">Password</label>
                    <div class="password-field-wrap">
                        <input class="form-control" id="password" type="password" name="password" required minlength="8"
                               autocomplete="new-password"
                               placeholder="Min 8 chars, letters & digits">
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
            </div>

            <button type="submit" class="btn btn-primary btn-block" data-loading-text="Creating Account...">Create Buyer Account</button>
        </form>

        <p class="auth-footer-note">
            Are you a local farmer? <a href="<%= ctx %>/register/farmer">Register as Farmer</a> &bull;
            <a href="<%= ctx %>/login">Sign In</a>
        </p>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>