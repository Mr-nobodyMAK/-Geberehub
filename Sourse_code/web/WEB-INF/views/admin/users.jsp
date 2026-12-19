<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.geberehub.model.User" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%@ page import="com.geberehub.util.CsrfUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = CsrfUtil.getToken(request);
    Integer sessionUserId = (Integer) session.getAttribute("userId");
    request.setAttribute("activeMenu", "users");
    @SuppressWarnings("unchecked")
    List<User> users = (List<User>) request.getAttribute("users");
    String search = (String) request.getAttribute("search");
    String selectedRole = (String) request.getAttribute("selectedRole");
    String selectedStatus = (String) request.getAttribute("selectedStatus");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Manage Users | Admin Portal</title>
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
                <h1>User Management</h1>
                <p>Search registered buyers, farmers, and administrators, and manage account access.</p>
            </div>
            <button type="button" class="btn btn-secondary btn-sm sidebar-toggle" id="sidebarToggle">Menu</button>
        </div>

        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <form class="filter-bar" action="<%= ctx %>/admin/users" method="get">
            <input class="form-control" type="text" name="q" placeholder="Search name, email, or phone..."
                   value="<%= HtmlUtil.escape(search != null ? search : "") %>">
            <select class="form-control" name="role">
                <option value="">All Roles</option>
                <% if ("BUYER".equals(selectedRole)) { %><option value="BUYER" selected>BUYER</option><% } else { %><option value="BUYER">BUYER</option><% } %>
                <% if ("FARMER".equals(selectedRole)) { %><option value="FARMER" selected>FARMER</option><% } else { %><option value="FARMER">FARMER</option><% } %>
                <% if ("ADMIN".equals(selectedRole)) { %><option value="ADMIN" selected>ADMIN</option><% } else { %><option value="ADMIN">ADMIN</option><% } %>
            </select>
            <select class="form-control" name="status">
                <option value="">All Statuses</option>
                <% if ("ACTIVE".equals(selectedStatus)) { %><option value="ACTIVE" selected>ACTIVE</option><% } else { %><option value="ACTIVE">ACTIVE</option><% } %>
                <% if ("SUSPENDED".equals(selectedStatus)) { %><option value="SUSPENDED" selected>SUSPENDED</option><% } else { %><option value="SUSPENDED">SUSPENDED</option><% } %>
            </select>
            <button type="submit" class="btn btn-primary">Filter</button>
            <a href="<%= ctx %>/admin/users" class="btn btn-secondary">Reset</a>
        </form>

        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Phone</th>
                    <th>Role</th>
                    <th>Status</th>
                    <th>Joined</th>
                    <th>Action</th>
                </tr>
                </thead>
                <tbody>
                <% if (users != null && !users.isEmpty()) {
                    for (User u : users) { %>
                    <tr>
                        <td>#<%= u.getUserId() %></td>
                        <td>
                            <div style="display:flex; align-items:center; gap:0.6rem;">
                                <img class="avatar" style="width:34px; height:34px;" src="<%= HtmlUtil.profileImageUrl(ctx, u.getProfileImage()) %>" alt="<%= HtmlUtil.escape(u.getFullName()) %>">
                                <div>
                                    <strong><%= HtmlUtil.escape(u.getFullName()) %></strong>
                                    <% if (u.getBusinessName() != null && !u.getBusinessName().isEmpty()) { %>
                                        <br><small><%= HtmlUtil.escape(u.getBusinessName()) %> (<%= HtmlUtil.escape(u.getBuyerType() != null ? u.getBuyerType() : "BUYER") %>)</small>
                                    <% } %>
                                </div>
                            </div>
                        </td>
                        <td><%= HtmlUtil.escape(u.getEmail()) %></td>
                        <td><%= HtmlUtil.escape(u.getPhone() != null ? u.getPhone() : "-") %></td>
                        <td><span class="badge badge-neutral"><%= HtmlUtil.escape(u.getRole()) %></span></td>
                        <td><span class="badge <%= HtmlUtil.badgeClass(u.getAccountStatus()) %>"><%= HtmlUtil.escape(u.getAccountStatus()) %></span></td>
                        <td><%= HtmlUtil.escape(u.getCreatedAt()) %></td>
                        <td>
                            <% if (sessionUserId != null && u.getUserId() != sessionUserId) { %>
                                <% if ("ACTIVE".equals(u.getAccountStatus())) { %>
                                    <form action="<%= ctx %>/admin/users/status" method="post" data-confirm="Suspend user <%= HtmlUtil.escape(u.getFullName()) %>?">
                                        <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                        <input type="hidden" name="userId" value="<%= u.getUserId() %>">
                                        <input type="hidden" name="accountStatus" value="SUSPENDED">
                                        <button type="submit" class="btn btn-danger btn-sm">Suspend</button>
                                    </form>
                                <% } else { %>
                                    <form action="<%= ctx %>/admin/users/status" method="post">
                                        <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                        <input type="hidden" name="userId" value="<%= u.getUserId() %>">
                                        <input type="hidden" name="accountStatus" value="ACTIVE">
                                        <button type="submit" class="btn btn-primary btn-sm">Reactivate</button>
                                    </form>
                                <% } %>
                            <% } else { %>
                                <small style="color:var(--text-muted);">Current Session</small>
                            <% } %>
                        </td>
                    </tr>
                <%  }
                   } else { %>
                    <tr><td colspan="8" style="text-align:center;">No users found matching your filters.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>
