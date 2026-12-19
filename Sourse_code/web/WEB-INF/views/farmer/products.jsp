<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.geberehub.model.Farmer" %>
<%@ page import="com.geberehub.model.Product" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%@ page import="com.geberehub.util.CsrfUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = CsrfUtil.getToken(request);
    request.setAttribute("activeMenu", "products");
    Farmer farmer = (Farmer) request.getAttribute("farmer");
    @SuppressWarnings("unchecked")
    List<Product> products = (List<Product>) request.getAttribute("products");
    boolean approved = farmer != null && "APPROVED".equals(farmer.getVerificationStatus());
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Products | Farmer Portal</title>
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
                <h1>My Agricultural Products</h1>
                <p>Manage harvest listings, pricing, stock availability, and product images.</p>
            </div>
            <div class="inline-actions">
                <button type="button" class="btn btn-secondary btn-sm sidebar-toggle" id="sidebarToggle">Menu</button>
                <% if (approved) { %>
                    <a class="btn btn-primary" href="<%= ctx %>/farmer/products/add">+ Add Product</a>
                <% } %>
            </div>
        </div>

        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <% if (!approved) { %>
            <div class="alert alert-warning">
                Only approved farmers can add or edit products. Current verification status: <strong><%= HtmlUtil.escape(farmer != null ? farmer.getVerificationStatus() : "PENDING") %></strong>.
            </div>
        <% } %>

        <% if (products != null && !products.isEmpty()) { %>
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th>Product</th>
                        <th>Category</th>
                        <th>Price</th>
                        <th>Available Stock</th>
                        <th>Harvest Date</th>
                        <th>Status</th>
                        <th>Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <% for (Product p : products) {
                        String imgUrl = HtmlUtil.productImageUrl(ctx, p.getProductImage(), p.getCategoryName()); %>
                        <tr>
                            <td>
                                <div style="display:flex; align-items:center; gap:0.75rem;">
                                    <img src="<%= imgUrl %>" alt="<%= HtmlUtil.escape(p.getProductName()) %>" style="width:52px; height:40px; object-fit:cover; border-radius:6px; border:1px solid var(--border);">
                                    <div>
                                        <strong><%= HtmlUtil.escape(p.getProductName()) %></strong>
                                    </div>
                                </div>
                            </td>
                            <td><%= HtmlUtil.escape(p.getCategoryName() != null ? p.getCategoryName() : "-") %></td>
                            <td><%= HtmlUtil.formatMoney(p.getPrice()) %> / <%= HtmlUtil.escape(p.getUnit()) %></td>
                            <td><%= HtmlUtil.formatQty(p.getQuantityAvailable()) %> <%= HtmlUtil.escape(p.getUnit()) %></td>
                            <td><%= HtmlUtil.escape(p.getHarvestDate()) %></td>
                            <td><span class="badge <%= HtmlUtil.badgeClass(p.getProductStatus()) %>"><%= HtmlUtil.escape(p.getProductStatus()) %></span></td>
                            <td>
                                <div class="inline-actions">
                                    <% if (approved) { %>
                                        <a class="btn btn-secondary btn-sm" href="<%= ctx %>/farmer/products/edit?id=<%= p.getProductId() %>">Edit</a>
                                        <% if ("AVAILABLE".equals(p.getProductStatus())) { %>
                                            <form action="<%= ctx %>/farmer/products/status" method="post">
                                                <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                                <input type="hidden" name="productId" value="<%= p.getProductId() %>">
                                                <input type="hidden" name="productStatus" value="INACTIVE">
                                                <button type="submit" class="btn btn-secondary btn-sm">Deactivate</button>
                                            </form>
                                        <% } else if ("INACTIVE".equals(p.getProductStatus()) && p.getQuantityAvailable() > 0) { %>
                                            <form action="<%= ctx %>/farmer/products/status" method="post">
                                                <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                                <input type="hidden" name="productId" value="<%= p.getProductId() %>">
                                                <input type="hidden" name="productStatus" value="AVAILABLE">
                                                <button type="submit" class="btn btn-primary btn-sm">Activate</button>
                                            </form>
                                        <% } %>
                                    <% } %>
                                    <form action="<%= ctx %>/farmer/products/delete" method="post" data-confirm="Delete or deactivate this product?">
                                        <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                        <input type="hidden" name="productId" value="<%= p.getProductId() %>">
                                        <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                                    </form>
                                </div>
                            </td>
                        </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        <% } else { %>
            <div class="empty-state">
                <h3>No products listed yet</h3>
                <p>Add your upcoming harvest listings so buyers can reserve pre-orders.</p>
                <% if (approved) { %>
                    <a class="btn btn-primary" href="<%= ctx %>/farmer/products/add">Add Your First Product</a>
                <% } %>
            </div>
        <% } %>
    </main>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>
