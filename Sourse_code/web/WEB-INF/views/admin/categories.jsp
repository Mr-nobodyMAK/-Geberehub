<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.geberehub.model.Category" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%@ page import="com.geberehub.util.CsrfUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = CsrfUtil.getToken(request);
    request.setAttribute("activeMenu", "categories");
    @SuppressWarnings("unchecked")
    List<Category> categories = (List<Category>) request.getAttribute("categories");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Manage Categories | Admin Portal</title>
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
                <h1>Product Categories</h1>
                <p>Add, edit, or remove agricultural categories used in the marketplace.</p>
            </div>
            <button type="button" class="btn btn-secondary btn-sm sidebar-toggle" id="sidebarToggle">Menu</button>
        </div>

        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <div class="two-col-grid">
            <div class="card">
                <h2 class="card-title">Add New Category</h2>
                <form action="<%= ctx %>/admin/categories/save" method="post">
                    <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                    <div class="form-group">
                        <label for="categoryName">Category Name</label>
                        <input class="form-control" id="categoryName" type="text" name="categoryName" required placeholder="e.g. Spices & Herbs">
                    </div>
                    <div class="form-group">
                        <label for="description">Description</label>
                        <textarea class="form-control" id="description" name="description" placeholder="Brief description of products in this category..."></textarea>
                    </div>
                    <button type="submit" class="btn btn-primary">Create Category</button>
                </form>
            </div>

            <div class="card">
                <h2 class="card-title">Existing Categories</h2>
                <div class="table-wrap">
                    <table>
                        <thead>
                        <tr><th>Name</th><th>Description</th><th>Actions</th></tr>
                        </thead>
                        <tbody>
                        <% if (categories != null && !categories.isEmpty()) {
                            for (Category c : categories) { %>
                            <tr>
                                <td><strong><%= HtmlUtil.escape(c.getCategoryName()) %></strong></td>
                                <td><%= HtmlUtil.escape(c.getDescription() != null ? c.getDescription() : "-") %></td>
                                <td>
                                    <div class="inline-actions">
                                        <details>
                                            <summary class="btn btn-secondary btn-sm">Edit</summary>
                                            <form action="<%= ctx %>/admin/categories/save" method="post" style="margin-top:0.5rem; min-width:210px;">
                                                <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                                <input type="hidden" name="categoryId" value="<%= c.getCategoryId() %>">
                                                <input class="form-control" type="text" name="categoryName" required
                                                       value="<%= HtmlUtil.escape(c.getCategoryName()) %>" style="margin-bottom:0.4rem;">
                                                <input class="form-control" type="text" name="description"
                                                       value="<%= HtmlUtil.escape(c.getDescription() != null ? c.getDescription() : "") %>"
                                                       placeholder="Description" style="margin-bottom:0.4rem;">
                                                <button type="submit" class="btn btn-primary btn-sm">Save</button>
                                            </form>
                                        </details>
                                        <form action="<%= ctx %>/admin/categories/delete" method="post" data-confirm="Delete category <%= HtmlUtil.escape(c.getCategoryName()) %>?">
                                            <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                            <input type="hidden" name="categoryId" value="<%= c.getCategoryId() %>">
                                            <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        <%  }
                           } else { %>
                            <tr><td colspan="3">No categories found.</td></tr>
                        <% } %>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>
