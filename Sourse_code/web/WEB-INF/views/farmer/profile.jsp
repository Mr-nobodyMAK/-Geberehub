<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.geberehub.model.Farmer" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%@ page import="com.geberehub.util.CsrfUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = CsrfUtil.getToken(request);
    request.setAttribute("activeMenu", "profile");
    Farmer farmer = (Farmer) request.getAttribute("farmer");
    String avatarUrl = HtmlUtil.profileImageUrl(ctx, farmer.getProfileImage());
    String farmUrl = HtmlUtil.farmImageUrl(ctx, farmer.getFarmImage());
    boolean hasProfileImg = farmer.getProfileImage() != null && !farmer.getProfileImage().trim().isEmpty();
    boolean hasFarmImg = farmer.getFarmImage() != null && !farmer.getFarmImage().trim().isEmpty();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Farm Profile | Farmer Portal</title>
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
                <h1>Farm &amp; Personal Profile</h1>
                <p>Verification Status: <span class="badge <%= HtmlUtil.badgeClass(farmer.getVerificationStatus()) %>">
                    <%= HtmlUtil.escape(farmer.getVerificationStatus()) %></span></p>
            </div>
            <button type="button" class="btn btn-secondary btn-sm sidebar-toggle" id="sidebarToggle">Menu</button>
        </div>

        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <div class="two-col-grid" style="margin-bottom:1.5rem;">
            <div class="card">
                <h2 class="card-title">Farmer Profile Picture</h2>
                <div style="display:flex; align-items:center; gap:1.15rem; flex-wrap:wrap;">
                    <img id="farmerAvatarPreview" class="avatar-lg" src="<%= avatarUrl %>" alt="Farmer Profile Picture">
                    <div>
                        <p style="margin:0 0 0.5rem; font-size:0.88rem; color:var(--text-muted);">
                            JPEG, PNG, or WebP (max 5 MB). Choose a new photo in the form below to preview and save.
                        </p>
                        <% if (hasProfileImg) { %>
                            <form action="<%= ctx %>/farmer/profile" method="post" data-confirm="Remove your profile picture?">
                                <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                <input type="hidden" name="action" value="removeProfileImage">
                                <button type="submit" class="btn btn-danger btn-sm">Remove Profile Photo</button>
                            </form>
                        <% } %>
                    </div>
                </div>
            </div>

            <div class="card">
                <h2 class="card-title">Farm Cover Image</h2>
                <img id="farmCoverPreview" class="farm-cover" src="<%= farmUrl %>" alt="Farm Cover Image" style="max-height:175px; margin-bottom:0.75rem;">
                <% if (hasFarmImg) { %>
                    <form action="<%= ctx %>/farmer/profile" method="post" data-confirm="Remove your farm cover image?">
                        <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                        <input type="hidden" name="action" value="removeFarmImage">
                        <button type="submit" class="btn btn-danger btn-sm">Remove Farm Image</button>
                    </form>
                <% } %>
            </div>
        </div>

        <div class="two-col-grid">
            <div class="card">
                <h2 class="card-title">Farm &amp; Contact Details</h2>
                <form action="<%= ctx %>/farmer/profile" method="post" enctype="multipart/form-data">
                    <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                    <input type="hidden" name="action" value="profile">

                    <div class="form-group">
                        <label for="farmerProfileImageInput">Upload / Update Profile Picture (JPEG, PNG, WebP)</label>
                        <input class="form-control" id="farmerProfileImageInput" type="file" name="profileImage"
                               accept=".jpg,.jpeg,.png,.webp"
                               data-preview-target="farmerAvatarPreview"
                               data-error-target="farmerProfileImgError"
                               data-max-files="1">
                        <div class="inline-actions" style="margin-top:0.35rem;">
                            <button type="button" class="btn btn-secondary btn-sm" data-clear-file="farmerProfileImageInput">Clear Selection</button>
                        </div>
                        <div id="farmerProfileImgError" class="alert alert-error" style="display:none; margin-top:0.4rem;"></div>
                    </div>

                    <div class="form-group">
                        <label for="farmImageInput">Upload / Update Farm Image (JPEG, PNG, WebP)</label>
                        <input class="form-control" id="farmImageInput" type="file" name="farmImage"
                               accept=".jpg,.jpeg,.png,.webp"
                               data-preview-target="farmCoverPreview"
                               data-error-target="farmCoverImgError"
                               data-max-files="1">
                        <div class="inline-actions" style="margin-top:0.35rem;">
                            <button type="button" class="btn btn-secondary btn-sm" data-clear-file="farmImageInput">Clear Selection</button>
                        </div>
                        <div id="farmCoverImgError" class="alert alert-error" style="display:none; margin-top:0.4rem;"></div>
                    </div>

                    <div class="form-group">
                        <label for="fullName">Farmer Full Name</label>
                        <input class="form-control" id="fullName" type="text" name="fullName" required
                               value="<%= HtmlUtil.escape(farmer.getFullName()) %>">
                    </div>

                    <div class="form-group">
                        <label for="farmerEmail">Email Address</label>
                        <input class="form-control" id="farmerEmail" type="email" disabled value="<%= HtmlUtil.escape(farmer.getEmail()) %>">
                    </div>

                    <div class="form-group">
                        <label for="phone">Phone Number</label>
                        <input class="form-control" id="phone" type="tel" name="phone" required
                               value="<%= HtmlUtil.escape(farmer.getPhone() != null ? farmer.getPhone() : "") %>">
                    </div>

                    <div class="form-group">
                        <label for="farmName">Farm Name</label>
                        <input class="form-control" id="farmName" type="text" name="farmName" required
                               value="<%= HtmlUtil.escape(farmer.getFarmName()) %>">
                    </div>

                    <div class="form-group">
                        <label for="location">Location</label>
                        <input class="form-control" id="location" type="text" name="location" required
                               value="<%= HtmlUtil.escape(farmer.getLocation()) %>">
                    </div>

                    <div class="form-group">
                        <label for="description">Farm Description</label>
                        <textarea class="form-control" id="description" name="description"><%= HtmlUtil.escape(farmer.getDescription() != null ? farmer.getDescription() : "") %></textarea>
                    </div>

                    <button type="submit" class="btn btn-primary" data-loading-text="Saving Profile...">Save Profile &amp; Images</button>
                </form>
            </div>

            <div class="card">
                <h2 class="card-title">Change Password</h2>
                <form action="<%= ctx %>/farmer/profile" method="post" data-confirm-password="true">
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
