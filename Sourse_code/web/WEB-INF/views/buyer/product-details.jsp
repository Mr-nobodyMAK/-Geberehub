<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.geberehub.model.Product" %>
<%@ page import="com.geberehub.model.ProductImage" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%@ page import="com.geberehub.util.CsrfUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = CsrfUtil.getToken(request);
    request.setAttribute("activeMenu", "products");
    Product product = (Product) request.getAttribute("product");
    String primaryImgUrl = HtmlUtil.productImageUrl(ctx, product.getProductImage(), product.getCategoryName());
    List<ProductImage> gallery = product.getImages();
    String defaultAddr = (String) request.getAttribute("defaultDeliveryAddress");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= HtmlUtil.escape(product.getProductName()) %> | Pre-Order</title>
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
                <h1><%= HtmlUtil.escape(product.getProductName()) %></h1>
                <p>Review harvest details, gallery photos, and reserve your pre-order quantity.</p>
            </div>
            <div class="inline-actions">
                <button type="button" class="btn btn-secondary btn-sm sidebar-toggle" id="sidebarToggle">Menu</button>
                <a class="btn btn-secondary btn-sm" href="<%= ctx %>/buyer/products">&larr; Back to Produce</a>
            </div>
        </div>

        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <div class="details-layout">
            <div>
                <div class="product-gallery">
                    <div class="details-image">
                        <img id="mainProductImage" src="<%= primaryImgUrl %>" alt="<%= HtmlUtil.escape(product.getProductName()) %>">
                    </div>
                    <% if (gallery != null && gallery.size() > 1) { %>
                        <div class="gallery-thumbs" role="list" aria-label="Product photos">
                            <% for (int i = 0; i < gallery.size(); i++) {
                                ProductImage img = gallery.get(i);
                                String thumbUrl = HtmlUtil.productImageUrl(ctx, img.getImagePath(), product.getCategoryName());
                                boolean isActive = img.isPrimary() || (i == 0 && product.getProductImage() == null); %>
                                <button type="button"
                                        class="gallery-thumb-btn <%= isActive ? "active" : "" %>"
                                        data-src="<%= thumbUrl %>"
                                        aria-label="View product photo <%= i + 1 %>">
                                    <img src="<%= thumbUrl %>" alt="<%= HtmlUtil.escape(product.getProductName()) %> thumbnail <%= i + 1 %>">
                                </button>
                            <% } %>
                        </div>
                    <% } %>
                </div>

                <div class="card" style="margin-top:1.25rem;">
                    <h3 class="card-title">Producer &amp; Farm</h3>
                    <img class="farm-cover" style="margin-bottom:0.9rem;"
                         src="<%= HtmlUtil.farmImageUrl(ctx, product.getFarmImage()) %>"
                         alt="<%= HtmlUtil.escape(product.getFarmName()) %>">
                    <div style="display:flex; align-items:center; gap:0.75rem; margin-bottom:0.75rem;">
                        <img class="avatar" src="<%= HtmlUtil.profileImageUrl(ctx, product.getFarmerProfileImage()) %>"
                             alt="<%= HtmlUtil.escape(product.getFarmerName()) %>">
                        <div>
                            <strong><%= HtmlUtil.escape(product.getFarmName()) %></strong><br>
                            <small style="color:var(--text-muted);"><%= HtmlUtil.escape(product.getFarmerName()) %></small>
                        </div>
                    </div>
                    <p style="margin:0.35rem 0;"><strong>Location:</strong> <%= HtmlUtil.escape(product.getFarmerLocation()) %></p>
                    <p style="margin:0.35rem 0;"><strong>Phone:</strong> <%= HtmlUtil.escape(product.getFarmerPhone() != null ? product.getFarmerPhone() : "N/A") %></p>
                </div>
            </div>

            <div class="card">
                <span class="badge badge-success"><%= HtmlUtil.escape(product.getCategoryName()) %></span>
                <span class="badge <%= HtmlUtil.badgeClass(product.getProductStatus()) %>"><%= HtmlUtil.escape(product.getProductStatus()) %></span>
                <div class="price-tag" style="font-size:1.5rem; margin:0.85rem 0;">
                    <%= HtmlUtil.formatMoney(product.getPrice()) %> <span>per <%= HtmlUtil.escape(product.getUnit()) %></span>
                </div>
                <p style="color:var(--text-muted);"><%= HtmlUtil.escape(product.getDescription() != null ? product.getDescription() : "Fresh local produce.") %></p>

                <div class="stats-grid" style="grid-template-columns:repeat(2, 1fr); margin-block:1rem;">
                    <div class="stat-card">
                        <div class="stat-label">Available Stock</div>
                        <div class="stat-value" style="font-size:1.2rem;"><%= HtmlUtil.formatQty(product.getQuantityAvailable()) %> <%= HtmlUtil.escape(product.getUnit()) %></div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-label">Expected Harvest</div>
                        <div class="stat-value" style="font-size:1.2rem;"><%= HtmlUtil.escape(product.getHarvestDate()) %></div>
                    </div>
                </div>

                <% if ("AVAILABLE".equals(product.getProductStatus()) && product.getQuantityAvailable() > 0) { %>
                    <form action="<%= ctx %>/buyer/orders/place" method="post">
                        <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                        <input type="hidden" name="productId" value="<%= product.getProductId() %>">

                        <div class="form-group">
                            <label for="orderQuantity">Quantity (<%= HtmlUtil.escape(product.getUnit()) %>)</label>
                            <input class="form-control" id="orderQuantity" type="number" name="quantity"
                                   step="0.5" min="0.5" max="<%= product.getQuantityAvailable() %>" value="1"
                                   data-unit-price="<%= product.getPrice() %>"
                                   data-max-stock="<%= product.getQuantityAvailable() %>" required>
                        </div>

                        <div class="form-group">
                            <label for="paymentMethod">Payment Method</label>
                            <select class="form-control" id="paymentMethod" name="paymentMethod" required>
                                <option value="CASH">Cash on Delivery</option>
                                <option value="MOBILE_MONEY">Mobile Money (Telebirr / CBE Birr)</option>
                                <option value="BANK_TRANSFER">Bank Transfer</option>
                            </select>
                        </div>

                        <div class="form-group">
                            <label for="deliveryAddress">Delivery Address</label>
                            <textarea class="form-control" id="deliveryAddress" name="deliveryAddress" required
                                      placeholder="Enter full delivery address and receiving contact notes..."><%= HtmlUtil.escape(defaultAddr != null ? defaultAddr : "") %></textarea>
                        </div>

                        <div class="form-group">
                            <label for="orderNotes">Order Notes (optional)</label>
                            <textarea class="form-control" id="orderNotes" name="orderNotes" style="min-height:70px;"
                                      placeholder="Preferred delivery window, ripeness preference, or packaging notes..."></textarea>
                        </div>

                        <div class="alert alert-info" style="display:flex; justify-content:space-between; align-items:center;">
                            <span>Estimated Total:</span>
                            <strong id="estimatedTotal"><%= HtmlUtil.formatMoney(product.getPrice()) %></strong>
                        </div>

                        <button type="submit" class="btn btn-primary btn-block" data-loading-text="Placing Pre-Order...">Confirm Pre-Order</button>
                    </form>
                <% } else { %>
                    <div class="alert alert-warning">This product is currently sold out or inactive.</div>
                <% } %>
            </div>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>
