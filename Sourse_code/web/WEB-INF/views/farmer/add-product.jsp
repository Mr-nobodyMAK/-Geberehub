<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.geberehub.model.Category" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%@ page import="com.geberehub.util.CsrfUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = CsrfUtil.getToken(request);
    request.setAttribute("activeMenu", "add-product");
    @SuppressWarnings("unchecked")
    List<Category> categories = (List<Category>) request.getAttribute("categories");
    String[] units = {"kg", "quintal", "crate", "liter", "dozen", "bunch", "piece", "sack", "g"};
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Add Product | Farmer Portal</title>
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
                <h1>Publish New Agricultural Product</h1>
                <p>Specify expected harvest date, available quantity, pricing, and upload one or more product photos.</p>
            </div>
            <div class="inline-actions">
                <button type="button" class="btn btn-secondary btn-sm sidebar-toggle" id="sidebarToggle">Menu</button>
                <a class="btn btn-secondary btn-sm" href="<%= ctx %>/farmer/products">&larr; Back to Products</a>
            </div>
        </div>

        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <div class="card" style="max-width:780px;">
            <form action="<%= ctx %>/farmer/products/add" method="post" enctype="multipart/form-data">
                <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">

                <div class="form-grid">
                    <div class="form-group">
                        <label for="productName">Product Name</label>
                        <input class="form-control" id="productName" type="text" name="productName" required
                               value="<%= HtmlUtil.escape(request.getParameter("productName") != null ? request.getParameter("productName") : "") %>"
                               placeholder="e.g. Organic Roma Tomatoes">
                    </div>

                    <div class="form-group">
                        <label for="categoryId">Category</label>
                        <select class="form-control" id="categoryId" name="categoryId" required>
                            <option value="">Select Category</option>
                            <% if (categories != null) {
                                for (Category c : categories) { %>
                                    <option value="<%= c.getCategoryId() %>"><%= HtmlUtil.escape(c.getCategoryName()) %></option>
                            <%  }
                               } %>
                        </select>
                    </div>

                    <div class="form-group">
                        <label for="price">Price per Unit (ETB)</label>
                        <input class="form-control" id="price" type="number" name="price" step="0.01" min="0.01" required
                               value="<%= HtmlUtil.escape(request.getParameter("price") != null ? request.getParameter("price") : "") %>">
                    </div>

                    <div class="form-group">
                        <label for="quantityAvailable">Available Quantity</label>
                        <input class="form-control" id="quantityAvailable" type="number" name="quantityAvailable" step="0.5" min="0" required
                               value="<%= HtmlUtil.escape(request.getParameter("quantityAvailable") != null ? request.getParameter("quantityAvailable") : "") %>">
                    </div>

                    <div class="form-group">
                        <label for="unit">Measurement Unit</label>
                        <select class="form-control" id="unit" name="unit" required>
                            <% for (String u : units) { %>
                                <option value="<%= u %>"><%= u %></option>
                            <% } %>
                        </select>
                    </div>

                    <div class="form-group">
                        <label for="harvestDate">Expected Harvest Date</label>
                        <input class="form-control" id="harvestDate" type="date" name="harvestDate" required
                               value="<%= HtmlUtil.escape(request.getParameter("harvestDate") != null ? request.getParameter("harvestDate") : "") %>">
                    </div>

                    <div class="form-group full">
                        <label for="productImagesInput">Product Photos (up to 6 images &mdash; JPEG, PNG, or WebP, max 5 MB each)</label>
                        <input class="form-control" id="productImagesInput" type="file" name="productImages"
                               accept=".jpg,.jpeg,.png,.webp" multiple
                               data-preview-target="addProductPreviewGrid"
                               data-error-target="addProductImageError"
                               data-max-files="6">
                        <div class="inline-actions" style="margin-top:0.45rem;">
                            <button type="button" class="btn btn-secondary btn-sm" data-clear-file="productImagesInput">Clear Selected Images</button>
                            <span class="form-hint">The first selected photo becomes the primary listing image.</span>
                        </div>
                        <div id="addProductImageError" class="alert alert-error" style="display:none; margin-top:0.5rem;"></div>
                        <div id="addProductPreviewGrid" class="upload-preview-grid" data-is-grid="true"></div>
                    </div>

                    <div class="form-group full">
                        <label for="description">Description</label>
                        <textarea class="form-control" id="description" name="description"
                                  placeholder="Describe variety, quality grade, organic practices, or packaging details..."><%= HtmlUtil.escape(request.getParameter("description") != null ? request.getParameter("description") : "") %></textarea>
                    </div>
                </div>

                <button type="submit" class="btn btn-primary" data-loading-text="Publishing Product...">Publish Product</button>
            </form>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>
