<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.geberehub.model.Farmer" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%@ page import="com.geberehub.util.CsrfUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = CsrfUtil.getToken(request);
    request.setAttribute("activeMenu", "farmers");
    @SuppressWarnings("unchecked")
    List<Farmer> farmers = (List<Farmer>) request.getAttribute("farmers");
    String selectedStatus = (String) request.getAttribute("selectedStatus");
    String search = (String) request.getAttribute("search");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Farmer Verifications | Admin Portal</title>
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
                <h1>Farmer Verification &amp; Directory</h1>
                <p>Review farmer applications and approve or reject farm profiles.</p>
            </div>
            <button type="button" class="btn btn-secondary btn-sm sidebar-toggle" id="sidebarToggle">Menu</button>
        </div>

        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <form class="filter-bar" action="<%= ctx %>/admin/farmers" method="get">
            <input class="form-control" type="text" name="q" placeholder="Search farm name, location, farmer..."
                   value="<%= HtmlUtil.escape(search != null ? search : "") %>">
            <select class="form-control" name="status">
                <option value="">All Verification Statuses</option>
                <% if ("PENDING".equals(selectedStatus)) { %><option value="PENDING" selected>PENDING</option><% } else { %><option value="PENDING">PENDING</option><% } %>
                <% if ("APPROVED".equals(selectedStatus)) { %><option value="APPROVED" selected>APPROVED</option><% } else { %><option value="APPROVED">APPROVED</option><% } %>
                <% if ("REJECTED".equals(selectedStatus)) { %><option value="REJECTED" selected>REJECTED</option><% } else { %><option value="REJECTED">REJECTED</option><% } %>
            </select>
            <button type="submit" class="btn btn-primary">Filter</button>
            <a href="<%= ctx %>/admin/farmers" class="btn btn-secondary">Reset</a>
        </form>

        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Farm</th>
                    <th>Farmer &amp; Contact</th>
                    <th>Location</th>
                    <th>Description</th>
                    <th>Account</th>
                    <th>Verification</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                <% if (farmers != null && !farmers.isEmpty()) {
                    for (Farmer f : farmers) { %>
                    <tr>
                        <td>
                            <div style="display:flex; align-items:center; gap:0.65rem;">
                                <img src="<%= HtmlUtil.farmImageUrl(ctx, f.getFarmImage()) %>" alt="<%= HtmlUtil.escape(f.getFarmName()) %>"
                                     style="width:56px; height:40px; object-fit:cover; border-radius:6px; border:1px solid var(--border); flex-shrink:0;">
                                <div>
                                    <strong><%= HtmlUtil.escape(f.getFarmName()) %></strong><br><small>ID #<%= f.getFarmerId() %></small>
                                </div>
                            </div>
                        </td>
                        <td>
                            <div style="display:flex; align-items:center; gap:0.6rem;">
                                <img class="avatar" style="width:36px; height:36px;" src="<%= HtmlUtil.profileImageUrl(ctx, f.getProfileImage()) %>" alt="<%= HtmlUtil.escape(f.getFullName()) %>">
                                <div>
                                    <%= HtmlUtil.escape(f.getFullName()) %><br>
                                    <small><%= HtmlUtil.escape(f.getEmail()) %></small><br>
                                    <small><%= HtmlUtil.escape(f.getPhone() != null ? f.getPhone() : "") %></small>
                                </div>
                            </div>
                        </td>
                        <td><%= HtmlUtil.escape(f.getLocation()) %></td>
                        <td style="max-width:260px;"><%= HtmlUtil.escape(f.getDescription() != null ? f.getDescription() : "-") %></td>
                        <td><span class="badge <%= HtmlUtil.badgeClass(f.getAccountStatus()) %>"><%= HtmlUtil.escape(f.getAccountStatus()) %></span></td>
                        <td><span class="badge <%= HtmlUtil.badgeClass(f.getVerificationStatus()) %>"><%= HtmlUtil.escape(f.getVerificationStatus()) %></span></td>
                        <td>
                            <div class="inline-actions">
                                <% if (!"APPROVED".equals(f.getVerificationStatus())) { %>
                                    <form action="<%= ctx %>/admin/farmers/verify" method="post">
                                        <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                        <input type="hidden" name="farmerId" value="<%= f.getFarmerId() %>">
                                        <input type="hidden" name="verificationStatus" value="APPROVED">
                                        <button type="submit" class="btn btn-primary btn-sm">Approve</button>
                                    </form>
                                <% } %>
                                <% if (!"REJECTED".equals(f.getVerificationStatus())) { %>
                                    <form action="<%= ctx %>/admin/farmers/verify" method="post">
                                        <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                        <input type="hidden" name="farmerId" value="<%= f.getFarmerId() %>">
                                        <input type="hidden" name="verificationStatus" value="REJECTED">
                                        <button type="submit" class="btn btn-danger btn-sm">Reject</button>
                                    </form>
                                <% } %>
                            </div>
                        </td>
                    </tr>
                <%  }
                   } else { %>
                    <tr><td colspan="7" style="text-align:center;">No farmers found matching your filters.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>
