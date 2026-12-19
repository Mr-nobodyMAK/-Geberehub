<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.geberehub.model.Order" %>
<%@ page import="com.geberehub.model.OrderItem" %>
<%@ page import="com.geberehub.model.Delivery" %>
<%@ page import="com.geberehub.model.Payment" %>
<%@ page import="com.geberehub.util.HtmlUtil" %>
<%@ page import="com.geberehub.util.CsrfUtil" %>
<%
    String ctx = request.getContextPath();
    String csrfToken = CsrfUtil.getToken(request);
    request.setAttribute("activeMenu", "orders");
    @SuppressWarnings("unchecked")
    List<Order> orders = (List<Order>) request.getAttribute("orders");
    String[] flow = {"PENDING", "CONFIRMED", "READY", "SHIPPED", "DELIVERED"};
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Pre-Orders | Buyer Portal</title>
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
                <h1>My Pre-Orders &amp; Delivery Tracking</h1>
                <p>Track order confirmations, harvest preparation, delivery progress, and payment status.</p>
            </div>
            <div class="inline-actions">
                <button type="button" class="btn btn-secondary btn-sm sidebar-toggle" id="sidebarToggle">Menu</button>
                <a class="btn btn-primary btn-sm" href="<%= ctx %>/buyer/products">+ New Pre-Order</a>
            </div>
        </div>

        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <% if (orders != null && !orders.isEmpty()) { %>
            <div style="display:flex; flex-direction:column; gap:1.15rem;">
                <% for (Order o : orders) {
                    Delivery d = o.getDelivery();
                    Payment pay = o.getPayment();
                    int stageIdx = -1;
                    for (int i = 0; i < flow.length; i++) {
                        if (flow[i].equals(o.getOrderStatus())) {
                            stageIdx = i;
                            break;
                        }
                    } %>
                    <article class="card">
                        <div style="display:flex; justify-content:space-between; flex-wrap:wrap; gap:0.75rem; border-bottom:1px solid var(--border); padding-bottom:0.85rem; margin-bottom:0.85rem;">
                            <div>
                                <strong style="font-size:1.08rem; color:var(--green-900);">Order #<%= o.getOrderId() %></strong>
                                <span style="color:var(--text-muted); font-size:0.86rem;">&bull; Placed <%= HtmlUtil.escape(o.getOrderDate()) %></span>
                                <div style="font-size:0.88rem; color:var(--text-muted); margin-top:0.2rem;">
                                    <strong>Farm:</strong> <%= HtmlUtil.escape(o.getFarmName()) %> (<%= HtmlUtil.escape(o.getFarmerLocation()) %>)
                                    &bull; <strong>Farmer Phone:</strong> <%= HtmlUtil.escape(o.getFarmerPhone() != null ? o.getFarmerPhone() : "N/A") %>
                                </div>
                            </div>
                            <div class="inline-actions">
                                <span class="badge <%= HtmlUtil.badgeClass(o.getOrderStatus()) %>"><%= HtmlUtil.escape(o.getOrderStatus()) %></span>
                                <% if ("PENDING".equals(o.getOrderStatus())) { %>
                                    <form action="<%= ctx %>/buyer/orders/cancel" method="post" data-confirm="Cancel Order #<%= o.getOrderId() %> and restore reserved stock?">
                                        <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                        <input type="hidden" name="orderId" value="<%= o.getOrderId() %>">
                                        <button type="submit" class="btn btn-danger btn-sm">Cancel Order</button>
                                    </form>
                                <% } %>
                            </div>
                        </div>

                        <div class="table-wrap" style="margin-bottom:0.85rem;">
                            <table>
                                <thead>
                                <tr>
                                    <th>Product</th>
                                    <th>Quantity</th>
                                    <th>Unit Price</th>
                                    <th>Subtotal</th>
                                </tr>
                                </thead>
                                <tbody>
                                <% for (OrderItem item : o.getItems()) { %>
                                    <tr>
                                        <td><strong><%= HtmlUtil.escape(item.getProductName()) %></strong></td>
                                        <td><%= HtmlUtil.formatQty(item.getQuantity()) %> <%= HtmlUtil.escape(item.getUnit()) %></td>
                                        <td><%= HtmlUtil.formatMoney(item.getUnitPrice()) %></td>
                                        <td><strong><%= HtmlUtil.formatMoney(item.getSubtotal()) %></strong></td>
                                    </tr>
                                <% } %>
                                </tbody>
                            </table>
                        </div>

                        <div class="two-col-grid" style="gap:1rem;">
                            <div>
                                <p style="margin:0.2rem 0; font-size:0.88rem;"><strong>Delivery Address:</strong> <%= HtmlUtil.escape(o.getDeliveryAddress()) %></p>
                                <% if (o.getOrderNotes() != null && !o.getOrderNotes().isEmpty()) { %>
                                    <p style="margin:0.2rem 0; font-size:0.88rem;"><strong>Order Notes:</strong> <%= HtmlUtil.escape(o.getOrderNotes()) %></p>
                                <% } %>
                                <p style="margin:0.2rem 0; font-size:0.88rem;">
                                    <strong>Delivery Status:</strong>
                                    <span class="badge <%= HtmlUtil.badgeClass(d != null ? d.getDeliveryStatus() : "PENDING") %>">
                                        <%= HtmlUtil.escape(d != null ? d.getDeliveryStatus() : "PENDING") %>
                                    </span>
                                    <% if (d != null && d.getExpectedDate() != null) { %>
                                        &bull; Expected: <%= HtmlUtil.escape(d.getExpectedDate()) %>
                                    <% } %>
                                    <% if (d != null && d.getDeliveredAt() != null) { %>
                                        &bull; Delivered: <%= HtmlUtil.escape(d.getDeliveredAt()) %>
                                    <% } %>
                                </p>
                            </div>
                            <div>
                                <p style="margin:0.2rem 0; font-size:0.88rem;">
                                    <strong>Order Total:</strong> <strong style="color:var(--green-900);"><%= HtmlUtil.formatMoney(o.getTotalAmount()) %></strong>
                                </p>
                                <p style="margin:0.2rem 0; font-size:0.88rem;">
                                    <strong>Payment:</strong>
                                    <%= HtmlUtil.escape(pay != null ? pay.getPaymentMethod() : "CASH") %>
                                    <span class="badge <%= HtmlUtil.badgeClass(pay != null ? pay.getPaymentStatus() : "UNPAID") %>">
                                        <%= HtmlUtil.escape(pay != null ? pay.getPaymentStatus() : "UNPAID") %>
                                    </span>
                                </p>
                            </div>
                        </div>

                        <% if (!"CANCELLED".equals(o.getOrderStatus())) { %>
                            <div class="order-stepper" aria-label="Order progress">
                                <% for (int i = 0; i < flow.length; i++) { %>
                                    <span class="step-chip <%= i <= stageIdx ? "done" : "" %>"><%= flow[i] %></span>
                                <% } %>
                            </div>
                        <% } %>
                    </article>
                <% } %>
            </div>
        <% } else { %>
            <div class="empty-state">
                <h3>No pre-orders yet</h3>
                <p>Browse our marketplace to reserve upcoming harvests directly from local farmers.</p>
                <a class="btn btn-primary" href="<%= ctx %>/buyer/products">Browse Produce</a>
            </div>
        <% } %>
    </main>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>
