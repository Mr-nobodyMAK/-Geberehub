<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.geberehub.model.User" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%@ page import="com.geberehub.util.CsrfUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = CsrfUtil.getToken(request);
    request.setAttribute("activeMenu", "profile");
    User profileUser = (User) request.getAttribute("profileUser");
    String currentBuyerType = profileUser != null && profileUser.getBuyerType() != null ? profileUser.getBuyerType() : "INDIVIDUAL";
    String avatarUrl = HtmlUtil.profileImageUrl(ctx, profileUser != null ? profileUser.getProfileImage() : null);
    boolean hasUploadedAvatar = profileUser != null && profileUser.getProfileImage() != null && !profileUser.getProfileImage().trim().isEmpty();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Profile | Buyer Portal</title>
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
                <h1>Buyer Profile, Logo &amp; Security</h1>
                <p>Manage your contact details, business information, and profile picture or business logo.</p>
            </div>
            <button type="button" class="btn btn-secondary btn-sm sidebar-toggle" id="sidebarToggle">Menu</button>
        </div>

        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <div class="card" style="margin-bottom:1.5rem;">
            <h2 class="card-title">Profile Picture / Business Logo</h2>
            <div style="display:flex; align-items:center; gap:1.25rem; flex-wrap:wrap;">
                <img id="buyerAvatarPreview" class="avatar-lg" src="<%= avatarUrl %>" alt="Buyer Profile Avatar">
                <div>
                    <p style="margin:0 0 0.5rem; color:var(--text-muted); font-size:0.9rem;">
                        Accepted formats: <strong>JPEG, PNG, WebP</strong> (max 5 MB). Preview updates immediately when you choose a file below.
                    </p>
                    <% if (hasUploadedAvatar) { %>
                        <form action="<%= ctx %>/buyer/profile" method="post" data-confirm="Remove your uploaded profile picture and restore default avatar?">
                            <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                            <input type="hidden" name="action" value="removeProfileImage">
                            <button type="submit" class="btn btn-danger btn-sm">Remove Current Photo</button>
                        </form>
                    <% } %>
                </div>
            </div>
        </div>

        <div class="two-col-grid">
            <div class="card">
                <h2 class="card-title">Personal &amp; Business Information</h2>
                <form action="<%= ctx %>/buyer/profile" method="post" enctype="multipart/form-data">
                    <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                    <input type="hidden" name="action" value="profile">

                    <div class="form-group">
                        <label for="buyerProfileImage">Upload / Replace Profile Photo or Business Logo</label>
                        <input class="form-control" id="buyerProfileImage" type="file" name="profileImage"
                               accept=".jpg,.jpeg,.png,.webp"
                               data-preview-target="buyerAvatarPreview"
                               data-error-target="buyerAvatarError"
                               data-max-files="1">
                        <div class="inline-actions" style="margin-top:0.4rem;">
                            <button type="button" class="btn btn-secondary btn-sm" data-clear-file="buyerProfileImage">Clear Selection</button>
                        </div>
                        <div id="buyerAvatarError" class="alert alert-error" style="display:none; margin-top:0.5rem;"></div>
                    </div>

                    <div class="form-group">
                        <label for="fullName">Contact Full Name</label>
                        <input class="form-control" id="fullName" type="text" name="fullName" required
                               value="<%= HtmlUtil.escape(profileUser != null ? profileUser.getFullName() : "") %>">
                    </div>

                    <div class="form-group">
                        <label for="buyerType">Buyer Type</label>
                        <select class="form-control" id="buyerType" name="buyerType" required>
                            <% if ("INDIVIDUAL".equals(currentBuyerType)) { %><option value="INDIVIDUAL" selected>Individual Consumer</option><% } else { %><option value="INDIVIDUAL">Individual Consumer</option><% } %>
                            <% if ("RESTAURANT".equals(currentBuyerType)) { %><option value="RESTAURANT" selected>Restaurant / Hotel</option><% } else { %><option value="RESTAURANT">Restaurant / Hotel</option><% } %>
                            <% if ("RETAILER".equals(currentBuyerType)) { %><option value="RETAILER" selected>Retailer / Grocery</option><% } else { %><option value="RETAILER">Retailer / Grocery</option><% } %>
                        </select>
                    </div>

                    <div class="form-group">
                        <label for="businessName">Business Name (if applicable)</label>
                        <input class="form-control" id="businessName" type="text" name="businessName"
                               value="<%= HtmlUtil.escape(profileUser != null && profileUser.getBusinessName() != null ? profileUser.getBusinessName() : "") %>">
                    </div>

                    <div class="form-group">
                        <label for="buyerEmail">Email Address</label>
                        <input class="form-control" id="buyerEmail" type="email" disabled
                               value="<%= HtmlUtil.escape(profileUser != null ? profileUser.getEmail() : "") %>">
                    </div>

                    <div class="form-group">
                        <label for="phone">Phone Number</label>
                        <input class="form-control" id="phone" type="tel" name="phone" required
                               value="<%= HtmlUtil.escape(profileUser != null && profileUser.getPhone() != null ? profileUser.getPhone() : "") %>">
                    </div>

                    <div class="form-group">
                        <label for="address">Default Delivery Address &amp; Location</label>
                        <textarea class="form-control" id="address" name="address"
                                  placeholder="Sub-city, street, building, or receiving instructions..."><%= HtmlUtil.escape(profileUser != null && profileUser.getAddress() != null ? profileUser.getAddress() : "") %></textarea>
                    </div>

                    <button type="submit" class="btn btn-primary" data-loading-text="Saving Profile...">Save Profile Changes</button>
                </form>
            </div>

            <div class="card">
                <h2 class="card-title">Change Password</h2>
                <form action="<%= ctx %>/buyer/profile" method="post" data-confirm-password="true">
                    <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                    <input type="hidden" name="action" value="password">

                    <div class="form-group">
                        <label for="currentPassword">Current Password</label>
                        <div class="password-field-wrap">
                            <input class="form-control" id="currentPassword" type="password" name="currentPassword" required>
                            <button type="button" class="password-toggle-btn" data-toggle-password="currentPassword">Show</button>
                        </div>
                    </div>

                    <div class="form-group">
                        <label for="newPassword">New Password</label>
                        <div class="password-field-wrap">
                            <input class="form-control" id="newPassword" type="password" name="newPassword" required minlength="8">
                            <button type="button" class="password-toggle-btn" data-toggle-password="newPassword">Show</button>
                        </div>
                        <span class="form-hint">Minimum 8 characters with letters and numbers.</span>
                    </div>

                    <div class="form-group">
                        <label for="confirmPassword">Confirm New Password</label>
                        <div class="password-field-wrap">
                            <input class="form-control" id="confirmPassword" type="password" name="confirmPassword" required minlength="8">
                            <button type="button" class="password-toggle-btn" data-toggle-password="confirmPassword">Show</button>
                        </div>
                    </div>

                    <button type="submit" class="btn btn-secondary" data-loading-text="Updating...">Update Password</button>
                </form>
            </div>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>
