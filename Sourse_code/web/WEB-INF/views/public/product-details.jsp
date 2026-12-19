<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.geberehub.model.Product" %>
<%@ page import="com.geberehub.model.ProductImage" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%@ page import="com.geberehub.util.CsrfUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = CsrfUtil.getToken(request);
    Integer sessionUserId = (Integer) session.getAttribute("userId");
    String sessionRole = (String) session.getAttribute("userRole");
    Product product = (Product) request.getAttribute("product");
    String primaryImgUrl = HtmlUtil.productImageUrl(ctx, product.getProductImage(), product.getCategoryName());
    List<ProductImage> gallery = product.getImages();
    boolean isBuyer = "BUYER".equals(sessionRole);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= HtmlUtil.escape(product.getProductName()) %> | Geberehub</title>
    <link rel="icon" type="image/png" href="<%= ctx %>/assets/images/geberehub-logo.png">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/includes/navbar.jsp" />

<main class="section">
    <div class="container">
        <div style="margin-bottom:1rem;">
            <a href="<%= ctx %>/products" class="btn btn-secondary btn-sm">&larr; Back to Marketplace</a>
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
                    <h3 class="card-title">Producer &amp; Farm Information</h3>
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
                    <% if (product.getFarmerPhone() != null) { %>
                        <p style="margin:0.35rem 0;"><strong>Contact Phone:</strong> <%= HtmlUtil.escape(product.getFarmerPhone()) %></p>
                    <% } %>
                </div>
            </div>

            <div class="card">
                <span class="badge badge-success"><%= HtmlUtil.escape(product.getCategoryName() != null ? product.getCategoryName() : "Produce") %></span>
                <span class="badge <%= HtmlUtil.badgeClass(product.getProductStatus()) %>"><%= HtmlUtil.escape(product.getProductStatus()) %></span>
                <h1 style="margin:0.65rem 0 0.4rem; color:var(--green-900);"><%= HtmlUtil.escape(product.getProductName()) %></h1>
                <div class="price-tag" style="font-size:1.45rem; margin-bottom:1rem;">
                    <%= HtmlUtil.formatMoney(product.getPrice()) %>
                    <span>per <%= HtmlUtil.escape(product.getUnit()) %></span>
                </div>

                <p style="color:var(--text-muted); margin-bottom:1.25rem;">
                    <%= HtmlUtil.escape(product.getDescription() != null ? product.getDescription() : "Fresh local agricultural produce available for pre-order.") %>
                </p>

                <div class="stats-grid" style="grid-template-columns: repeat(2, 1fr); margin-bottom:1.25rem;">
                    <div class="stat-card">
                        <div class="stat-label">Stock Available</div>
                        <div class="stat-value" style="font-size:1.2rem;"><%= HtmlUtil.formatQty(product.getQuantityAvailable()) %> <%= HtmlUtil.escape(product.getUnit()) %></div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-label">Expected Harvest Date</div>
                        <div class="stat-value" style="font-size:1.2rem;"><%= HtmlUtil.escape(product.getHarvestDate()) %></div>
                    </div>
                </div>

                <% if (isBuyer) { %>
                    <form action="<%= ctx %>/buyer/orders/place" method="post">
                        <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                        <input type="hidden" name="productId" value="<%= product.getProductId() %>">

                        <div class="form-group">
                            <label for="orderQuantity">Order Quantity (<%= HtmlUtil.escape(product.getUnit()) %>)</label>
                            <input class="form-control" id="orderQuantity" type="number" name="quantity"
                                   step="0.5" min="0.5" max="<%= product.getQuantityAvailable() %>"
                                   value="1"
                                   data-unit-price="<%= product.getPrice() %>"
                                   data-max-stock="<%= product.getQuantityAvailable() %>"
                                   required>
                        </div>

                        <div class="form-group">
                            <label for="paymentMethod">Preferred Payment Method</label>
                            <select class="form-control" id="paymentMethod" name="paymentMethod" required>
                                <option value="CASH">Cash on Delivery</option>
                                <option value="MOBILE_MONEY">Mobile Money (Telebirr / CBE Birr)</option>
                                <option value="BANK_TRANSFER">Bank Transfer</option>
                            </select>
                        </div>

                        <div class="form-group">
                            <label for="deliveryAddress">Delivery Address</label>
                            <textarea class="form-control" id="deliveryAddress" name="deliveryAddress" required
                                      placeholder="Enter street, sub-city, landmark, or restaurant receiving address..."></textarea>
                        </div>

                        <div class="form-group">
                            <label for="orderNotes">Order Notes (optional)</label>
                            <textarea class="form-control" id="orderNotes" name="orderNotes" style="min-height:70px;"
                                      placeholder="Preferred delivery time or handling instructions..."></textarea>
                        </div>

                        <div class="alert alert-info" style="display:flex; justify-content:space-between; align-items:center;">
                            <span>Estimated Total (confirmed on server):</span>
                            <strong id="estimatedTotal"><%= HtmlUtil.formatMoney(product.getPrice()) %></strong>
                        </div>

                        <button type="submit" class="btn btn-primary btn-block" data-loading-text="Placing Pre-Order...">Place Pre-Order</button>
                    </form>
                <% } else if (sessionUserId == null) { %>
                    <div class="alert alert-info">
                        Sign in as a <strong>Buyer</strong> to reserve quantities and place a harvest pre-order.
                    </div>
                    <div class="inline-actions">
                        <a class="btn btn-primary" href="<%= ctx %>/login">Sign In to Pre-Order</a>
                        <a class="btn btn-secondary" href="<%= ctx %>/register/buyer">Register as Buyer</a>
                    </div>
                <% } else { %>
                    <div class="alert alert-warning">
                        Only Buyer accounts can place pre-orders. You are currently signed in as <strong><%= HtmlUtil.escape(sessionRole) %></strong>.
                    </div>
                <% } %>
            </div>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>
