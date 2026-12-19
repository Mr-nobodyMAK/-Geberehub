<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.geberehub.model.Category" %>
<%@ page import="com.geberehub.model.Product" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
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
    <title>Browse Agricultural Produce | Geberehub</title>
    <link rel="icon" type="image/png" href="<%= ctx %>/assets/images/geberehub-logo.png">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/includes/navbar.jsp" />

<main class="section">
    <div class="container">
        <div class="page-header">
            <div>
                <h1>Agricultural Marketplace</h1>
                <p>Browse verified upcoming harvests and available farm produce.</p>
            </div>
        </div>

        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <form class="filter-bar" action="<%= ctx %>/products" method="get">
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
            <a href="<%= ctx %>/products" class="btn btn-secondary">Reset</a>
        </form>

        <% if (products != null && !products.isEmpty()) { %>
            <div class="product-grid">
                <% for (Product p : products) {
                    String imgUrl = HtmlUtil.productImageUrl(ctx, p.getProductImage(), p.getCategoryName()); %>
                    <article class="product-card">
                        <div class="product-thumb">
                            <img src="<%= imgUrl %>" alt="<%= HtmlUtil.escape(p.getProductName()) %>">
                            <span class="product-cat-tag"><%= HtmlUtil.escape(p.getCategoryName() != null ? p.getCategoryName() : "Produce") %></span>
                        </div>
                        <div class="product-body">
                            <h3 class="product-title"><%= HtmlUtil.escape(p.getProductName()) %></h3>
                            <div class="product-meta">
                                <span><strong>Farm:</strong> <%= HtmlUtil.escape(p.getFarmName()) %></span>
                                <span><strong>Location:</strong> <%= HtmlUtil.escape(p.getFarmerLocation()) %></span>
                                <span><strong>Expected Harvest:</strong> <%= HtmlUtil.escape(p.getHarvestDate()) %></span>
                                <span><strong>Available:</strong> <%= HtmlUtil.formatQty(p.getQuantityAvailable()) %> <%= HtmlUtil.escape(p.getUnit()) %></span>
                            </div>
                            <div class="product-footer">
                                <div class="price-tag">
                                    <%= HtmlUtil.formatMoney(p.getPrice()) %>
                                    <span>/ <%= HtmlUtil.escape(p.getUnit()) %></span>
                                </div>
                                <a class="btn btn-primary btn-sm" href="<%= ctx %>/product?id=<%= p.getProductId() %>">Details</a>
                            </div>
                        </div>
                    </article>
                <% } %>
            </div>
        <% } else { %>
            <div class="empty-state">
                <h3>No matching agricultural products found</h3>
                <p>Try clearing your filters or searching with another keyword.</p>
                <a class="btn btn-secondary" href="<%= ctx %>/products">Show All Available Produce</a>
            </div>
        <% } %>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>
