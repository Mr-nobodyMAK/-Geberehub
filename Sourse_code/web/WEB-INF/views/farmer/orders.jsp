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
    String selectedStatus = (String) request.getAttribute("selectedStatus");
    String[] statuses = {"PENDING", "CONFIRMED", "READY", "SHIPPED", "DELIVERED", "CANCELLED"};
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Incoming Pre-Orders | Farmer Portal</title>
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
                <h1>Incoming Pre-Orders</h1>
                <p>Confirm orders, prepare harvests, update delivery status, and record payment collection.</p>
            </div>
            <button type="button" class="btn btn-secondary btn-sm sidebar-toggle" id="sidebarToggle">Menu</button>
        </div>

        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <form class="filter-bar" action="<%= ctx %>/farmer/orders" method="get">
            <select class="form-control" name="status">
                <option value="">All Order Statuses</option>
                <% for (String st : statuses) {
                    if (st.equals(selectedStatus)) { %>
                        <option value="<%= st %>" selected><%= st %></option>
                    <% } else { %>
                        <option value="<%= st %>"><%= st %></option>
                    <% }
                } %>
            </select>
            <button type="submit" class="btn btn-primary">Filter</button>
            <a href="<%= ctx %>/farmer/orders" class="btn btn-secondary">Reset</a>
        </form>

        <% if (orders != null && !orders.isEmpty()) { %>
            <div style="display:flex; flex-direction:column; gap:1.15rem;">
                <% for (Order o : orders) {
                    Delivery d = o.getDelivery();
                    Payment pay = o.getPayment();
                    String st = o.getOrderStatus(); %>
                    <article class="card">
                        <div style="display:flex; justify-content:space-between; flex-wrap:wrap; gap:0.75rem; border-bottom:1px solid var(--border); padding-bottom:0.8rem; margin-bottom:0.8rem;">
                            <div style="display:flex; gap:0.85rem; align-items:flex-start;">
                                <img class="avatar" src="<%= HtmlUtil.profileImageUrl(ctx, o.getBuyerProfileImage()) %>" alt="<%= HtmlUtil.escape(o.getBuyerName()) %>">
                                <div>
                                    <strong style="font-size:1.06rem; color:var(--green-900);">Order #<%= o.getOrderId() %></strong>
                                    <span style="color:var(--text-muted); font-size:0.85rem;">&bull; <%= HtmlUtil.escape(o.getOrderDate()) %></span>
                                    <div style="font-size:0.88rem; color:var(--text-muted); margin-top:0.2rem;">
                                        <strong>Buyer:</strong> <%= HtmlUtil.escape(o.getBuyerName()) %>
                                        <% if (o.getBuyerBusinessName() != null && !o.getBuyerBusinessName().isEmpty()) { %>
                                            (<%= HtmlUtil.escape(o.getBuyerBusinessName()) %>)
                                        <% } %>
                                        &bull; <%= HtmlUtil.escape(o.getBuyerEmail()) %><% if (o.getBuyerPhone() != null) { %> &bull; <%= HtmlUtil.escape(o.getBuyerPhone()) %><% } %>
                                    </div>
                                    <div style="font-size:0.88rem; color:var(--text-muted);">
                                        <strong>Delivery Address:</strong> <%= HtmlUtil.escape(o.getDeliveryAddress()) %>
                                    </div>
                                    <% if (o.getOrderNotes() != null && !o.getOrderNotes().isEmpty()) { %>
                                        <div style="font-size:0.86rem; color:var(--green-900); margin-top:0.2rem;">
                                            <strong>Buyer Notes:</strong> <%= HtmlUtil.escape(o.getOrderNotes()) %>
                                        </div>
                                    <% } %>
                                </div>
                            </div>
                            <div>
                                <span class="badge <%= HtmlUtil.badgeClass(st) %>"><%= HtmlUtil.escape(st) %></span>
                                <div style="font-weight:800; color:var(--green-900); margin-top:0.35rem;"><%= HtmlUtil.formatMoney(o.getTotalAmount()) %></div>
                            </div>
                        </div>

                        <div class="table-wrap" style="margin-bottom:0.85rem;">
                            <table>
                                <thead>
                                <tr><th>Product</th><th>Quantity</th><th>Unit Price</th><th>Subtotal</th></tr>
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

                        <div style="display:flex; justify-content:space-between; flex-wrap:wrap; gap:1rem; align-items:center;">
                            <div class="inline-actions">
                                <% if ("PENDING".equals(st)) { %>
                                    <form action="<%= ctx %>/farmer/orders/status" method="post" class="inline-actions">
                                        <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                        <input type="hidden" name="orderId" value="<%= o.getOrderId() %>">
                                        <input type="hidden" name="orderStatus" value="CONFIRMED">
                                        <input class="form-control" type="date" name="expectedDate"
                                               value="<%= HtmlUtil.escape(d != null && d.getExpectedDate() != null ? d.getExpectedDate() : "") %>"
                                               title="Expected delivery date" style="padding:0.35rem 0.5rem; font-size:0.82rem;">
                                        <button type="submit" class="btn btn-primary btn-sm">Confirm Order</button>
                                    </form>
                                    <form action="<%= ctx %>/farmer/orders/status" method="post" data-confirm="Reject Order #<%= o.getOrderId() %> and restore stock?">
                                        <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                        <input type="hidden" name="orderId" value="<%= o.getOrderId() %>">
                                        <input type="hidden" name="orderStatus" value="CANCELLED">
                                        <button type="submit" class="btn btn-danger btn-sm">Reject</button>
                                    </form>
                                <% } else if ("CONFIRMED".equals(st)) { %>
                                    <form action="<%= ctx %>/farmer/orders/status" method="post">
                                        <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                        <input type="hidden" name="orderId" value="<%= o.getOrderId() %>">
                                        <input type="hidden" name="orderStatus" value="READY">
                                        <button type="submit" class="btn btn-primary btn-sm">Mark as READY</button>
                                    </form>
                                    <form action="<%= ctx %>/farmer/orders/status" method="post" data-confirm="Cancel Order #<%= o.getOrderId() %> and restore stock?">
                                        <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                        <input type="hidden" name="orderId" value="<%= o.getOrderId() %>">
                                        <input type="hidden" name="orderStatus" value="CANCELLED">
                                        <button type="submit" class="btn btn-danger btn-sm">Cancel</button>
                                    </form>
                                <% } else if ("READY".equals(st)) { %>
                                    <form action="<%= ctx %>/farmer/orders/status" method="post">
                                        <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                        <input type="hidden" name="orderId" value="<%= o.getOrderId() %>">
                                        <input type="hidden" name="orderStatus" value="SHIPPED">
                                        <button type="submit" class="btn btn-primary btn-sm">Mark SHIPPED</button>
                                    </form>
                                    <form action="<%= ctx %>/farmer/orders/status" method="post">
                                        <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                        <input type="hidden" name="orderId" value="<%= o.getOrderId() %>">
                                        <input type="hidden" name="orderStatus" value="DELIVERED">
                                        <button type="submit" class="btn btn-accent btn-sm">Mark DELIVERED</button>
                                    </form>
                                <% } else if ("SHIPPED".equals(st)) { %>
                                    <form action="<%= ctx %>/farmer/orders/status" method="post">
                                        <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                        <input type="hidden" name="orderId" value="<%= o.getOrderId() %>">
                                        <input type="hidden" name="orderStatus" value="DELIVERED">
                                        <button type="submit" class="btn btn-primary btn-sm">Mark DELIVERED</button>
                                    </form>
                                <% } %>
                            </div>

                            <div class="inline-actions" style="font-size:0.86rem;">
                                <span>Delivery: <span class="badge <%= HtmlUtil.badgeClass(d != null ? d.getDeliveryStatus() : "PENDING") %>">
                                    <%= HtmlUtil.escape(d != null ? d.getDeliveryStatus() : "PENDING") %></span></span>
                                <span>Payment (<%= HtmlUtil.escape(pay != null ? pay.getPaymentMethod() : "CASH") %>):
                                    <span class="badge <%= HtmlUtil.badgeClass(pay != null ? pay.getPaymentStatus() : "UNPAID") %>">
                                        <%= HtmlUtil.escape(pay != null ? pay.getPaymentStatus() : "UNPAID") %></span></span>
                                <% if (pay != null && "UNPAID".equals(pay.getPaymentStatus()) && !"CANCELLED".equals(st)) { %>
                                    <form action="<%= ctx %>/farmer/orders/payment" method="post">
                                        <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                        <input type="hidden" name="orderId" value="<%= o.getOrderId() %>">
                                        <input type="hidden" name="paymentStatus" value="PAID">
                                        <button type="submit" class="btn btn-secondary btn-sm">Mark Paid</button>
                                    </form>
                                <% } %>
                            </div>
                        </div>
                    </article>
                <% } %>
            </div>
        <% } else { %>
            <div class="empty-state">No incoming orders match this filter.</div>
        <% } %>
    </main>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>
