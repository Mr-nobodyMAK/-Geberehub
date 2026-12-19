<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.geberehub.model.Category" %>
<%@ page import="com.geberehub.model.Product" %>
<%@ page import="com.geberehub.model.DashboardStats" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%
    if (request.getAttribute("categories") == null && request.getAttribute("dbWarning") == null) {
        request.getRequestDispatcher("/home").forward(request, response);
        return;
    }
    String ctx = request.getContextPath();
    Integer sessionUserId = (Integer) session.getAttribute("userId");
    String sessionRole = (String) session.getAttribute("userRole");
    String dashboardPath = "/buyer/dashboard";
    if ("ADMIN".equals(sessionRole)) dashboardPath = "/admin/dashboard";
    else if ("FARMER".equals(sessionRole)) dashboardPath = "/farmer/dashboard";

    @SuppressWarnings("unchecked")
    List<Category> categories = (List<Category>) request.getAttribute("categories");
    @SuppressWarnings("unchecked")
    List<Product> featured = (List<Product>) request.getAttribute("featuredProducts");
    DashboardStats stats = (DashboardStats) request.getAttribute("stats");
    String dbWarning = (String) request.getAttribute("dbWarning");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Geberehub — Local Farm-to-Table Supply Chain &amp; Pre-Order Hub</title>
    <link rel="icon" type="image/png" href="<%= ctx %>/assets/images/geberehub-logo.png">
    <link rel="stylesheet" href="<%= ctx %>/assets/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/includes/navbar.jsp" />

<main>
    <section class="hero">
        <div class="container hero-grid">
            <div>
                <div class="hero-eyebrow">Direct Farm-to-Table &bull; Harvest Pre-Orders</div>
                <h1>Reserve Fresh Local Harvests Directly From Verified Farmers</h1>
                <p>Geberehub connects local growers with restaurants, retailers, and households. Browse upcoming harvests, lock in fair prices, and track every pre-order from field to delivery.</p>

                <form class="hero-search" action="<%= ctx %>/products" method="get">
                    <input type="text" name="q" placeholder="Search teff, tomatoes, avocados, farms, or locations..." aria-label="Search agricultural products">
                    <button type="submit" class="btn btn-primary">Search Produce</button>
                </form>

                <div class="hero-cta">
                    <a class="btn btn-accent" href="<%= ctx %>/products">Browse Marketplace</a>
                    <% if (sessionUserId == null) { %>
                        <a class="btn btn-secondary" href="<%= ctx %>/register/farmer">Join as Farmer</a>
                        <a class="btn btn-secondary" href="<%= ctx %>/register/buyer">Join as Buyer</a>
                    <% } else { %>
                        <a class="btn btn-secondary" href="<%= ctx %><%= dashboardPath %>">Open My Dashboard</a>
                    <% } %>
                </div>
            </div>

            <div class="hero-panel">
                <div class="hero-logo-card">
                    <img class="hero-logo" src="<%= ctx %>/assets/images/geberehub-logo.png" alt="Geberehub Logo">
                </div>
                <h3 style="margin-top:0; margin-bottom:1rem; color:#fff;">Live Platform Snapshot</h3>
                <div class="hero-metrics">
                    <div class="hero-metric">
                        <strong><%= stats != null ? stats.getApprovedFarmers() : 0 %></strong>
                        <span>Verified Local Farms</span>
                    </div>
                    <div class="hero-metric">
                        <strong><%= stats != null ? stats.getAvailableProducts() : 0 %></strong>
                        <span>Active Harvest Listings</span>
                    </div>
                    <div class="hero-metric">
                        <strong><%= stats != null ? stats.getTotalOrders() : 0 %></strong>
                        <span>Pre-Orders Coordinated</span>
                    </div>
                    <div class="hero-metric">
                        <strong><%= stats != null ? stats.getTotalBuyers() : 0 %></strong>
                        <span>Registered Buyers</span>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <% if (dbWarning != null) { %>
        <div class="container" style="margin-top:1.25rem;">
            <div class="alert alert-warning"><%= HtmlUtil.escape(dbWarning) %></div>
        </div>
    <% } %>

    <section class="section">
        <div class="container">
            <div class="section-head">
                <div>
                    <h2>Explore Agricultural Categories</h2>
                    <p>Filter seasonal produce and staple crops by category.</p>
                </div>
                <a class="btn btn-secondary btn-sm" href="<%= ctx %>/products">View All Produce</a>
            </div>
            <div class="category-grid">
                <% if (categories != null && !categories.isEmpty()) {
                    for (Category cat : categories) { %>
                        <a class="category-card" href="<%= ctx %>/products?category=<%= cat.getCategoryId() %>">
                            <strong><%= HtmlUtil.escape(cat.getCategoryName()) %></strong>
                            <small><%= HtmlUtil.escape(cat.getDescription() != null ? cat.getDescription() : "Fresh local farm produce") %></small>
                        </a>
                <%  }
                   } else { %>
                    <div class="empty-state">No categories found yet.</div>
                <% } %>
            </div>
        </div>
    </section>

    <section class="section section-muted">
        <div class="container">
            <div class="section-head">
                <div>
                    <h2>Featured Upcoming &amp; Available Harvests</h2>
                    <p>Fresh listings from administrator-verified local farms.</p>
                </div>
                <a class="btn btn-primary btn-sm" href="<%= ctx %>/products">Explore Marketplace</a>
            </div>

            <% if (featured != null && !featured.isEmpty()) { %>
                <div class="product-grid">
                    <% for (Product p : featured) {
                        String imgUrl = HtmlUtil.productImageUrl(ctx, p.getProductImage(), p.getCategoryName()); %>
                        <article class="product-card">
                            <div class="product-thumb">
                                <img src="<%= imgUrl %>" alt="<%= HtmlUtil.escape(p.getProductName()) %>">
                                <span class="product-cat-tag"><%= HtmlUtil.escape(p.getCategoryName() != null ? p.getCategoryName() : "Produce") %></span>
                            </div>
                            <div class="product-body">
                                <h3 class="product-title"><%= HtmlUtil.escape(p.getProductName()) %></h3>
                                <div class="product-meta">
                                    <span><strong>Farm:</strong> <%= HtmlUtil.escape(p.getFarmName()) %> (<%= HtmlUtil.escape(p.getFarmerLocation()) %>)</span>
                                    <span><strong>Harvest Date:</strong> <%= HtmlUtil.escape(p.getHarvestDate()) %></span>
                                    <span><strong>Available:</strong> <%= HtmlUtil.formatQty(p.getQuantityAvailable()) %> <%= HtmlUtil.escape(p.getUnit()) %></span>
                                </div>
                                <div class="product-footer">
                                    <div class="price-tag">
                                        <%= HtmlUtil.formatMoney(p.getPrice()) %>
                                        <span>/ <%= HtmlUtil.escape(p.getUnit()) %></span>
                                    </div>
                                    <a class="btn btn-primary btn-sm" href="<%= ctx %>/product?id=<%= p.getProductId() %>">View &amp; Pre-Order</a>
                                </div>
                            </div>
                        </article>
                    <% } %>
                </div>
            <% } else { %>
                <div class="empty-state">
                    <h3 style="margin-top:0;">No products published yet</h3>
                    <p>Verified farmers can publish upcoming harvests from their dashboard. Check back soon or register as a farmer!</p>
                </div>
            <% } %>
        </div>
    </section>

    <section class="section" id="how-it-works">
        <div class="container">
            <div class="section-head">
                <div>
                    <h2>How Geberehub Works</h2>
                    <p>A transparent 4-step supply chain from farm harvest planning to delivery.</p>
                </div>
            </div>
            <div class="feature-grid">
                <div class="card">
                    <div class="step-badge">1</div>
                    <h3 class="card-title">Farmers Register &amp; Verify</h3>
                    <p>Local farmers submit farm details and are reviewed by Geberehub administrators to ensure marketplace trust.</p>
                </div>
                <div class="card">
                    <div class="step-badge">2</div>
                    <h3 class="card-title">Publish Upcoming Harvests</h3>
                    <p>Approved farmers list produce with expected harvest dates, available stock, measurement units, and fair prices.</p>
                </div>
                <div class="card">
                    <div class="step-badge">3</div>
                    <h3 class="card-title">Buyers Place Pre-Orders</h3>
                    <p>Restaurants, retailers, and households reserve quantities before harvest and provide delivery details.</p>
                </div>
                <div class="card">
                    <div class="step-badge">4</div>
                    <h3 class="card-title">Fulfill &amp; Track Delivery</h3>
                    <p>Farmers confirm, prepare, and ship harvests while buyers and admins monitor status from Pending to Delivered.</p>
                </div>
            </div>
        </div>
    </section>

    <section class="section section-muted" id="benefits">
        <div class="container two-col-grid">
            <div class="card">
                <span class="badge badge-success">For Local Farmers</span>
                <h3 class="card-title" style="margin-top:0.65rem;">Predictable Demand &amp; Fair Farm-Gate Pricing</h3>
                <ul>
                    <li>Advertise upcoming harvests before crops spoil or hit middlemen.</li>
                    <li>Receive committed pre-orders with clear quantities and delivery addresses.</li>
                    <li>Manage inventory, order confirmations, and payment records in one portal.</li>
                </ul>
                <a class="btn btn-primary" href="<%= ctx %>/register/farmer">Register Your Farm</a>
            </div>
            <div class="card">
                <span class="badge badge-info">For Buyers &amp; Restaurants</span>
                <h3 class="card-title" style="margin-top:0.65rem;">Traceable Freshness &amp; Reliable Supply</h3>
                <ul>
                    <li>Discover verified farms, harvest schedules, and real-time available stock.</li>
                    <li>Reserve wholesale or household quantities directly at transparent prices.</li>
                    <li>Monitor order confirmation, preparation, delivery dates, and payment status.</li>
                </ul>
                <a class="btn btn-accent" href="<%= ctx %>/register/buyer">Create Buyer Account</a>
            </div>
        </div>
    </section>
</main>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>
