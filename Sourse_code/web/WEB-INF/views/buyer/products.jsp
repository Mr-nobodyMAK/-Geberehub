<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.geberehub.model.Category" %>
<%@ page import="com.geberehub.model.Product" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    request.setAttribute("activeMenu", "products");
    @SuppressWarnings("unchecked")
    List<Category> categories = (List<Category>) request.getAttribute("categories");
    @SuppressWarnings("unchecked")
    List<Product> products = (List<Product>) request.getAttribute("products");
    String keyword = (String) request.getAttribute("keyword");
    Integer selectedCategoryId = (Integer) request.getAttribute("selectedCategoryId");
    String selectedSort = (String) request.getAttribute("selectedSort");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Browse Produce | Buyer Portal</title>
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
                <h1>Browse Agricultural Produce</h1>
                <p>Search verified local harvests and place pre-orders directly with farmers.</p>
            </div>
            <button type="button" class="btn btn-secondary btn-sm sidebar-toggle" id="sidebarToggle">Menu</button>
        </div>

        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <form class="filter-bar" action="<%= ctx %>/buyer/products" method="get">
            <input class="form-control" type="text" name="q" placeholder="Search produce, farm, or location..."
                   value="<%= HtmlUtil.escape(keyword != null ? keyword : "") %>">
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
            <select class="form-control" name="sort">
                <% if ("newest".equals(selectedSort) || selectedSort == null) { %><option value="newest" selected>Newest Listings</option><% } else { %><option value="newest">Newest Listings</option><% } %>
                <% if ("harvest_asc".equals(selectedSort)) { %><option value="harvest_asc" selected>Soonest Harvest</option><% } else { %><option value="harvest_asc">Soonest Harvest</option><% } %>
                <% if ("price_asc".equals(selectedSort)) { %><option value="price_asc" selected>Price: Low to High</option><% } else { %><option value="price_asc">Price: Low to High</option><% } %>
                <% if ("price_desc".equals(selectedSort)) { %><option value="price_desc" selected>Price: High to Low</option><% } else { %><option value="price_desc">Price: High to Low</option><% } %>
            </select>
            <button type="submit" class="btn btn-primary">Filter</button>
            <a href="<%= ctx %>/buyer/products" class="btn btn-secondary">Reset</a>
        </form>

        <% if (products != null && !products.isEmpty()) { %>
            <div class="product-grid">
                <% for (Product p : products) {
                    String imgUrl = HtmlUtil.productImageUrl(ctx, p.getProductImage(), p.getCategoryName()); %>
                    <article class="product-card">
                        <div class="product-thumb">
                            <img src="<%= imgUrl %>" alt="<%= HtmlUtil.escape(p.getProductName()) %>">
                            <span class="product-cat-tag"><%= HtmlUtil.escape(p.getCategoryName()) %></span>
                        </div>
                        <div class="product-body">
                            <h3 class="product-title"><%= HtmlUtil.escape(p.getProductName()) %></h3>
                            <div class="product-meta">
                                <span><strong>Farm:</strong> <%= HtmlUtil.escape(p.getFarmName()) %> (<%= HtmlUtil.escape(p.getFarmerLocation()) %>)</span>
                                <span><strong>Harvest Date:</strong> <%= HtmlUtil.escape(p.getHarvestDate()) %></span>
                                <span><strong>Available:</strong> <%= HtmlUtil.formatQty(p.getQuantityAvailable()) %> <%= HtmlUtil.escape(p.getUnit()) %></span>
                            </div>
                            <div class="product-footer">
                                <div class="price-tag"><%= HtmlUtil.formatMoney(p.getPrice()) %> <span>/ <%= HtmlUtil.escape(p.getUnit()) %></span></div>
                                <a class="btn btn-primary btn-sm" href="<%= ctx %>/buyer/product?id=<%= p.getProductId() %>">Pre-Order</a>
                            </div>
                        </div>
                    </article>
                <% } %>
            </div>
        <% } else { %>
            <div class="empty-state">No available products matched your search.</div>
        <% } %>
    </main>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>
