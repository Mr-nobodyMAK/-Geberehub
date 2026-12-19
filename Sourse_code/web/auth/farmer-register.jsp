<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%@ page import="com.geberehub.util.CsrfUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = CsrfUtil.getToken(request);
    String fullNameValue = (String) request.getAttribute("fullNameValue");
    String emailValue = (String) request.getAttribute("emailValue");
    String phoneValue = (String) request.getAttribute("phoneValue");
    String farmNameValue = (String) request.getAttribute("farmNameValue");
    String locationValue = (String) request.getAttribute("locationValue");
    String descriptionValue = (String) request.getAttribute("descriptionValue");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Farmer Registration | Geberehub</title>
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
            <span class="badge badge-success">Farmer Registration</span>
            <h1 class="auth-title">Register Your Farm</h1>
            <p class="auth-subtitle">Submit your personal and farm details. Administrators review and verify farms before products go live.</p>
        </div>

        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <form action="<%= ctx %>/register/farmer" method="post" data-confirm-password="true">
            <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
            <input type="hidden" name="role" value="FARMER">

            <div class="form-grid">
                <div class="form-section-title">Producer Contact</div>

                <div class="form-group">
                    <label for="fullName">Full Name</label>
                    <input class="form-control" id="fullName" type="text" name="fullName" required
                           autocomplete="name"
                           value="<%= HtmlUtil.escape(fullNameValue != null ? fullNameValue : "") %>"
                           placeholder="e.g. Dawit Tadesse">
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
                           placeholder="farmer@example.com">
                </div>

                <div class="form-section-title">Farm Profile</div>

                <div class="form-group">
                    <label for="farmName">Farm Name</label>
                    <input class="form-control" id="farmName" type="text" name="farmName" required
                           autocomplete="organization"
                           value="<%= HtmlUtil.escape(farmNameValue != null ? farmNameValue : "") %>"
                           placeholder="e.g. Green Valley Organic Farm">
                </div>

                <div class="form-group">
                    <label for="location">Farm Location</label>
                    <input class="form-control" id="location" type="text" name="location" required
                           value="<%= HtmlUtil.escape(locationValue != null ? locationValue : "") %>"
                           placeholder="e.g. Bishoftu, Oromia">
                </div>

                <div class="form-group full">
                    <label for="description">Farm Description</label>
                    <textarea class="form-control" id="description" name="description"
                              placeholder="Describe your crops, growing practices, and typical harvest seasons..."><%= HtmlUtil.escape(descriptionValue != null ? descriptionValue : "") %></textarea>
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

            <button type="submit" class="btn btn-primary btn-block" data-loading-text="Submitting Application...">Submit Farmer Application</button>
        </form>

        <p class="auth-footer-note">
            Looking to buy produce? <a href="<%= ctx %>/register/buyer">Register as Buyer</a> &bull;
            <a href="<%= ctx %>/login">Sign In</a>
        </p>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>