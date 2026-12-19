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
    String search = (String) request.getAttribute("search");
    String[] statuses = {"PENDING", "CONFIRMED", "READY", "SHIPPED", "DELIVERED", "CANCELLED"};
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Monitor Orders &amp; Payments | Admin Portal</title>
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
                <h1>Orders, Deliveries &amp; Payment Records</h1>
                <p>Monitor all pre-orders, fulfillment progress, and payment settlements.</p>
            </div>
            <button type="button" class="btn btn-secondary btn-sm sidebar-toggle" id="sidebarToggle">Menu</button>
        </div>

        <jsp:include page="/WEB-INF/views/includes/alerts.jsp" />

        <form class="filter-bar" action="<%= ctx %>/admin/orders" method="get">
            <input class="form-control" type="text" name="q" placeholder="Search order #, buyer, farm, address..."
                   value="<%= HtmlUtil.escape(search != null ? search : "") %>">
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
            <a href="<%= ctx %>/admin/orders" class="btn btn-secondary">Reset</a>
        </form>

        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Order #</th>
                    <th>Buyer</th>
                    <th>Farm</th>
                    <th>Items</th>
                    <th>Total</th>
                    <th>Order Status</th>
                    <th>Delivery</th>
                    <th>Payment</th>
                </tr>
                </thead>
                <tbody>
                <% if (orders != null && !orders.isEmpty()) {
                    for (Order o : orders) {
                        Delivery d = o.getDelivery();
                        Payment pay = o.getPayment(); %>
                    <tr>
                        <td><strong>#<%= o.getOrderId() %></strong><br><small><%= HtmlUtil.escape(o.getOrderDate()) %></small></td>
                        <td><%= HtmlUtil.escape(o.getBuyerName()) %><br><small><%= HtmlUtil.escape(o.getBuyerEmail()) %></small></td>
                        <td><%= HtmlUtil.escape(o.getFarmName()) %><br><small><%= HtmlUtil.escape(o.getFarmerLocation()) %></small></td>
                        <td>
                            <% for (OrderItem item : o.getItems()) { %>
                                <div><%= HtmlUtil.escape(item.getProductName()) %> (<%= HtmlUtil.formatQty(item.getQuantity()) %> <%= HtmlUtil.escape(item.getUnit()) %>)</div>
                            <% } %>
                            <small style="color:var(--text-muted);">Ship to: <%= HtmlUtil.escape(o.getDeliveryAddress()) %></small>
                        </td>
                        <td><strong><%= HtmlUtil.formatMoney(o.getTotalAmount()) %></strong></td>
                        <td><span class="badge <%= HtmlUtil.badgeClass(o.getOrderStatus()) %>"><%= HtmlUtil.escape(o.getOrderStatus()) %></span></td>
                        <td>
                            <span class="badge <%= HtmlUtil.badgeClass(d != null ? d.getDeliveryStatus() : "PENDING") %>">
                                <%= HtmlUtil.escape(d != null ? d.getDeliveryStatus() : "PENDING") %>
                            </span>
                            <% if (d != null && d.getExpectedDate() != null) { %>
                                <br><small>Exp: <%= HtmlUtil.escape(d.getExpectedDate()) %></small>
                            <% } %>
                        </td>
                        <td>
                            <div><%= HtmlUtil.escape(pay != null ? pay.getPaymentMethod() : "CASH") %></div>
                            <span class="badge <%= HtmlUtil.badgeClass(pay != null ? pay.getPaymentStatus() : "UNPAID") %>">
                                <%= HtmlUtil.escape(pay != null ? pay.getPaymentStatus() : "UNPAID") %>
                            </span>
                            <% if (pay != null) {
                                String ps = pay.getPaymentStatus(); %>
                                <form action="<%= ctx %>/admin/orders/payment" method="post" class="inline-actions" style="margin-top:0.4rem;">
                                    <input type="hidden" name="csrfToken" value="<%= HtmlUtil.escape(csrfToken) %>">
                                    <input type="hidden" name="orderId" value="<%= o.getOrderId() %>">
                                    <select name="paymentStatus" class="form-control" style="padding:0.25rem 0.4rem; font-size:0.78rem; width:auto;">
                                        <% if ("UNPAID".equals(ps)) { %><option value="UNPAID" selected>UNPAID</option><% } else { %><option value="UNPAID">UNPAID</option><% } %>
                                        <% if ("PAID".equals(ps)) { %><option value="PAID" selected>PAID</option><% } else { %><option value="PAID">PAID</option><% } %>
                                        <% if ("REFUNDED".equals(ps)) { %><option value="REFUNDED" selected>REFUNDED</option><% } else { %><option value="REFUNDED">REFUNDED</option><% } %>
                                    </select>
                                    <button type="submit" class="btn btn-secondary btn-sm">Save</button>
                                </form>
                            <% } %>
                        </td>
                    </tr>
                <%  }
                   } else { %>
                    <tr><td colspan="8" style="text-align:center;">No orders found matching your filters.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/includes/footer.jsp" />
</body>
</html>
