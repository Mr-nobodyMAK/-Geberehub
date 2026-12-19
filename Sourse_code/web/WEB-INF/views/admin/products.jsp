<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.geberehub.model.Category" %>
<%@ page import="com.geberehub.model.Product" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%@ page import="com.geberehub.util.CsrfUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = CsrfUtil.getToken(request);
    request.setAttribute("activeMenu", "products");
    @SuppressWarnings("unchecked")
    List<Product> products = (List<Product>) request.getAttribute("products");
    @SuppressWarnings("unchecked")
    List<Category> categories = (List<Category>) request.getAttribute("categories");
    String search = (String) request.getAttribute("search");
    Integer selectedCategoryId = (Integer) request.getAttribute("selectedCategoryId");
    String selectedStatus = (String) request.getAttribute("selectedStatus");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Monitor Products | Admin Portal</title>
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
                <h1>Monitor Products</h1>
                <p>Oversee all listed agricultural products across verified farms.</p>
            </div>
            <button type="button" class="btn btn-secondary btn-sm sidebar-toggle" id="sidebarToggle">Menu</button>
        </div>

        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <form class="filter-bar" action="<%= ctx %>/admin/products" method="get">
            <input class="form-control" type="text" name="q" placeholder="Search product, farm, farmer..."
                   value="<%= HtmlUtil.escape(search != null ? search : "") %>">
            <select class="form-control" name="category">
                <option value="">All Categories</option>
                <% if (categories != null) {
                    for (Category c : categories) {
                        if (selectedCategoryId != null && selectedCategoryId == c.getCategoryId()) { %>
                            <option value="<%= c.getCategoryId() %>" selected><%= HtmlUtil.escape(c.getCategoryName()) %></option>
                        <% } else { %>
                            <option value="<%= c.getCategoryId() %>"><%= HtmlUtil.escape(c.getCategoryName()) %></option>
                        <% }
                    }
                } %>
            </select>
            <select class="form-control" name="status">
                <option value="">All Statuses</option>
                <% if ("AVAILABLE".equals(selectedStatus)) { %><option value="AVAILABLE" selected>AVAILABLE</option><% } else { %><option value="AVAILABLE">AVAILABLE</option><% } %>
                <% if ("SOLD_OUT".equals(selectedStatus)) { %><option value="SOLD_OUT" selected>SOLD_OUT</option><% } else { %><option value="SOLD_OUT">SOLD_OUT</option><% } %>
                <% if ("INACTIVE".equals(selectedStatus)) { %><option value="INACTIVE" selected>INACTIVE</option><% } else { %><option value="INACTIVE">INACTIVE</option><% } %>
            </select>
            <button type="submit" class="btn btn-primary">Filter</button>
            <a href="<%= ctx %>/admin/products" class="btn btn-secondary">Reset</a>
        </form>

        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>ID</th>
                    <th>Product</th>
                    <th>Farm</th>
                    <th>Category</th>
                    <th>Price</th>
                    <th>Stock</th>
                    <th>Harvest Date</th>
                    <th>Status</th>
                    <th>Moderation</th>
                </tr>
                </thead>
                <tbody>
                <% if (products != null && !products.isEmpty()) {
                    for (Product p : products) { %>
                    <tr>
                        <td>#<%= p.getProductId() %></td>
                        <td><strong><%= HtmlUtil.escape(p.getProductName()) %></strong></td>
                        <td><%= HtmlUtil.escape(p.getFarmName()) %><br><small><%= HtmlUtil.escape(p.getFarmerName()) %></small></td>
                        <td><%= HtmlUtil.escape(p.getCategoryName() != null ? p.getCategoryName() : "-") %></td>
                        <td><%= HtmlUtil.formatMoney(p.getPrice()) %> / <%= HtmlUtil.escape(p.getUnit()) %></td>
                        <td><%= HtmlUtil.formatQty(p.getQuantityAvailable()) %> <%= HtmlUtil.escape(p.getUnit()) %></td>
                        <td><%= HtmlUtil.escape(p.getHarvestDate()) %></td>
                        <td><span class="badge <%= HtmlUtil.badgeClass(p.getProductStatus()) %>"><%= HtmlUtil.escape(p.getProductStatus()) %></span></td>
                        <td>
                            <% if (!"INACTIVE".equals(p.getProductStatus())) { %>
                                <form action="<%= ctx %>/admin/products/status" method="post">
                                    <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                    <input type="hidden" name="productId" value="<%= p.getProductId() %>">
                                    <input type="hidden" name="productStatus" value="INACTIVE">
                                    <button type="submit" class="btn btn-danger btn-sm">Deactivate</button>
                                </form>
                            <% } else { %>
                                <form action="<%= ctx %>/admin/products/status" method="post">
                                    <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                    <input type="hidden" name="productId" value="<%= p.getProductId() %>">
                                    <input type="hidden" name="productStatus" value="AVAILABLE">
                                    <button type="submit" class="btn btn-primary btn-sm">Restore</button>
                                </form>
                            <% } %>
                        </td>
                    </tr>
                <%  }
                   } else { %>
                    <tr><td colspan="9" style="text-align:center;">No products found.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>
