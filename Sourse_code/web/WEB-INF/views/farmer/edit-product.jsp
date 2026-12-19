<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.geberehub.model.Category" %>
<%@ page import="com.geberehub.model.Product" %>
<%@ page import="com.geberehub.model.ProductImage" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%@ page import="com.geberehub.util.CsrfUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = CsrfUtil.getToken(request);
    request.setAttribute("activeMenu", "products");
    Product product = (Product) request.getAttribute("product");
    @SuppressWarnings("unchecked")
    List<Category> categories = (List<Category>) request.getAttribute("categories");
    List<ProductImage> existingImages = product.getImages();
    int existingCount = existingImages != null ? existingImages.size() : 0;
    int remainingSlots = Math.max(0, 6 - existingCount);
    String[] units = {"kg", "quintal", "crate", "liter", "dozen", "bunch", "piece", "sack", "g"};
    String[] statuses = {"AVAILABLE", "SOLD_OUT", "INACTIVE"};
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Edit Product | Farmer Portal</title>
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
                <h1>Edit Product: <%= HtmlUtil.escape(product.getProductName()) %></h1>
                <p>Update stock, pricing, harvest date, or manage product gallery photos.</p>
            </div>
            <div class="inline-actions">
                <button type="button" class="btn btn-secondary btn-sm sidebar-toggle" id="sidebarToggle">Menu</button>
                <a class="btn btn-secondary btn-sm" href="<%= ctx %>/farmer/products">&larr; Back to Products</a>
            </div>
        </div>

        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <div class="card" style="max-width:860px; margin-bottom:1.5rem;">
            <h2 class="card-title">Current Product Gallery (<%= existingCount %> / 6 photos)</h2>
            <% if (existingImages != null && !existingImages.isEmpty()) { %>
                <div class="upload-preview-grid" style="grid-template-columns:repeat(auto-fill, minmax(175px, 1fr));">
                    <% for (ProductImage img : existingImages) {
                        String imgUrl = HtmlUtil.productImageUrl(ctx, img.getImagePath(), product.getCategoryName()); %>
                        <div class="preview-item">
                            <img src="<%= imgUrl %>" alt="<%= HtmlUtil.escape(product.getProductName()) %>">
                            <div class="preview-meta">
                                <% if (img.isPrimary()) { %>
                                    <span class="badge badge-success" style="margin-bottom:0.4rem;">Primary Image</span>
                                <% } %>
                                <div class="inline-actions" style="margin-top:0.3rem;">
                                    <% if (!img.isPrimary()) { %>
                                        <form action="<%= ctx %>/farmer/products/image/primary" method="post">
                                            <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                            <input type="hidden" name="productId" value="<%= product.getProductId() %>">
                                            <input type="hidden" name="imageId" value="<%= img.getImageId() %>">
                                            <button type="submit" class="btn btn-secondary btn-sm">Set Primary</button>
                                        </form>
                                    <% } %>
                                    <form action="<%= ctx %>/farmer/products/image/delete" method="post" data-confirm="Remove this product photo?">
                                        <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                        <input type="hidden" name="productId" value="<%= product.getProductId() %>">
                                        <input type="hidden" name="imageId" value="<%= img.getImageId() %>">
                                        <button type="submit" class="btn btn-danger btn-sm">Remove</button>
                                    </form>
                                </div>
                            </div>
                        </div>
                    <% } %>
                </div>
            <% } else { %>
                <p style="color:var(--text-muted); margin:0;">No custom photos uploaded yet. Category default placeholder is displayed on the marketplace.</p>
            <% } %>
        </div>

        <div class="card" style="max-width:860px;">
            <h2 class="card-title">Product Details &amp; Add Photos</h2>
            <form action="<%= ctx %>/farmer/products/edit" method="post" enctype="multipart/form-data">
                <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                <input type="hidden" name="productId" value="<%= product.getProductId() %>">

                <div class="form-grid">
                    <div class="form-group">
                        <label for="productName">Product Name</label>
                        <input class="form-control" id="productName" type="text" name="productName" required
                               value="<%= HtmlUtil.escape(product.getProductName()) %>">
                    </div>

                    <div class="form-group">
                        <label for="categoryId">Category</label>
                        <select class="form-control" id="categoryId" name="categoryId" required>
                            <% if (categories != null) {
                                for (Category c : categories) {
                                    if (c.getCategoryId() == product.getCategoryId()) { %>
                                        <option value="<%= c.getCategoryId() %>" selected><%= HtmlUtil.escape(c.getCategoryName()) %></option>
                                    <% } else { %>
                                        <option value="<%= c.getCategoryId() %>"><%= HtmlUtil.escape(c.getCategoryName()) %></option>
                                    <% }
                                }
                            } %>
                        </select>
                    </div>

                    <div class="form-group">
                        <label for="price">Price per Unit (ETB)</label>
                        <input class="form-control" id="price" type="number" name="price" step="0.01" min="0.01" required
                               value="<%= product.getPrice() %>">
                    </div>

                    <div class="form-group">
                        <label for="quantityAvailable">Available Quantity</label>
                        <input class="form-control" id="quantityAvailable" type="number" name="quantityAvailable" step="0.5" min="0" required
                               value="<%= product.getQuantityAvailable() %>">
                    </div>

                    <div class="form-group">
                        <label for="unit">Measurement Unit</label>
                        <select class="form-control" id="unit" name="unit" required>
                            <% for (String u : units) {
                                if (u.equalsIgnoreCase(product.getUnit())) { %>
                                    <option value="<%= u %>" selected><%= u %></option>
                                <% } else { %>
                                    <option value="<%= u %>"><%= u %></option>
                                <% }
                            } %>
                        </select>
                    </div>

                    <div class="form-group">
                        <label for="harvestDate">Expected Harvest Date</label>
                        <input class="form-control" id="harvestDate" type="date" name="harvestDate" required
                               value="<%= HtmlUtil.escape(product.getHarvestDate()) %>">
                    </div>

                    <div class="form-group">
                        <label for="productStatus">Product Status</label>
                        <select class="form-control" id="productStatus" name="productStatus">
                            <% for (String s : statuses) {
                                if (s.equals(product.getProductStatus())) { %>
                                    <option value="<%= s %>" selected><%= s %></option>
                                <% } else { %>
                                    <option value="<%= s %>"><%= s %></option>
                                <% }
                            } %>
                        </select>
                    </div>

                    <div class="form-group full">
                        <label for="editProductImagesInput">Add More Photos (up to <%= remainingSlots %> remaining &mdash; JPEG, PNG, WebP)</label>
                        <% if (remainingSlots == 0) { %>
                            <input class="form-control" id="editProductImagesInput" type="file" name="productImages"
                                   accept=".jpg,.jpeg,.png,.webp" multiple disabled
                                   data-preview-target="editProductPreviewGrid"
                                   data-error-target="editProductImageError"
                                   data-max-files="1">
                            <div class="inline-actions" style="margin-top:0.4rem;">
                                <button type="button" class="btn btn-secondary btn-sm" data-clear-file="editProductImagesInput" disabled>Clear Selected Images</button>
                            </div>
                        <% } else { %>
                            <input class="form-control" id="editProductImagesInput" type="file" name="productImages"
                                   accept=".jpg,.jpeg,.png,.webp" multiple
                                   data-preview-target="editProductPreviewGrid"
                                   data-error-target="editProductImageError"
                                   data-max-files="<%= remainingSlots %>">
                            <div class="inline-actions" style="margin-top:0.4rem;">
                                <button type="button" class="btn btn-secondary btn-sm" data-clear-file="editProductImagesInput">Clear Selected Images</button>
                            </div>
                        <% } %>
                        <div id="editProductImageError" class="alert alert-error" style="display:none; margin-top:0.45rem;"></div>
                        <div id="editProductPreviewGrid" class="upload-preview-grid" data-is-grid="true"></div>
                    </div>

                    <div class="form-group full">
                        <label for="description">Description</label>
                        <textarea class="form-control" id="description" name="description"><%= HtmlUtil.escape(product.getDescription() != null ? product.getDescription() : "") %></textarea>
                    </div>
                </div>

                <button type="submit" class="btn btn-primary" data-loading-text="Saving Changes...">Save Product Changes</button>
            </form>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>
