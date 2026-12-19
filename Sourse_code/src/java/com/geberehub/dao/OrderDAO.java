package com.geberehub.dao;

import com.geberehub.config.DBConnection;
import com.geberehub.model.DashboardStats;
import com.geberehub.model.Delivery;
import com.geberehub.model.Order;
import com.geberehub.model.OrderItem;
import com.geberehub.model.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Data Access Object for orders, transactional pre-order placement,
 * order lifecycle state transitions, stock restoration, and dashboard analytics.
 */
public class OrderDAO {

    private static final String BASE_SELECT =
            "SELECT o.order_id, o.buyer_id, o.farmer_id, o.order_date, o.total_amount, o.order_status, o.delivery_address, o.order_notes, "
            + "bu.full_name AS buyer_name, bu.email AS buyer_email, bu.phone AS buyer_phone, "
            + "bu.buyer_type AS buyer_type, bu.business_name AS buyer_business_name, bu.profile_image AS buyer_profile_image, "
            + "f.farm_name, f.location AS farmer_location, f.farm_image, fu.full_name AS farmer_name, fu.phone AS farmer_phone "
            + "FROM orders o "
            + "JOIN users bu ON o.buyer_id = bu.user_id "
            + "JOIN farmers f ON o.farmer_id = f.farmer_id "
            + "JOIN users fu ON f.user_id = fu.user_id ";

    private static final Map<String, Set<String>> FARMER_TRANSITIONS = new HashMap<>();

    static {
        FARMER_TRANSITIONS.put("PENDING", new HashSet<>(Arrays.asList("CONFIRMED", "CANCELLED")));
        FARMER_TRANSITIONS.put("CONFIRMED", new HashSet<>(Arrays.asList("READY", "CANCELLED")));
        FARMER_TRANSITIONS.put("READY", new HashSet<>(Arrays.asList("SHIPPED", "DELIVERED", "CANCELLED")));
        FARMER_TRANSITIONS.put("SHIPPED", new HashSet<>(Collections.singletonList("DELIVERED")));
        FARMER_TRANSITIONS.put("DELIVERED", Collections.emptySet());
        FARMER_TRANSITIONS.put("CANCELLED", Collections.emptySet());
    }

    private final OrderItemDAO orderItemDAO = new OrderItemDAO();
    private final DeliveryDAO deliveryDAO = new DeliveryDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();

    /**
     * Creates a single-product pre-order atomically:
     * validates product availability and farmer approval, computes price & total on the server,
     * deducts stock safely, inserts order, order_item, delivery, and payment records.
     */
    public int createOrder(int buyerId, int productId, double quantity,
                           String deliveryAddress, String paymentMethod) throws SQLException {
        return createOrder(buyerId, productId, quantity, deliveryAddress, paymentMethod, null);
    }

    public int createOrder(int buyerId, int productId, double quantity,
                           String deliveryAddress, String paymentMethod, String orderNotes) throws SQLException {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Order quantity must be greater than zero.");
        }

        String productSql = "SELECT p.product_id, p.farmer_id, p.price, p.quantity_available, p.harvest_date, "
                + "p.product_status, f.verification_status, u.account_status "
                + "FROM products p "
                + "JOIN farmers f ON p.farmer_id = f.farmer_id "
                + "JOIN users u ON f.user_id = u.user_id "
                + "WHERE p.product_id = ?";

        String deductSql = "UPDATE products SET "
                + "quantity_available = ROUND(quantity_available - ?, 4), "
                + "product_status = CASE WHEN ROUND(quantity_available - ?, 4) <= 0 THEN 'SOLD_OUT' ELSE product_status END "
                + "WHERE product_id = ? AND product_status = 'AVAILABLE' AND quantity_available >= ?";

        String insertOrderSql = "INSERT INTO orders(buyer_id, farmer_id, total_amount, order_status, delivery_address, order_notes) "
                + "VALUES (?, ?, ?, 'PENDING', ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int farmerId;
                double unitPrice;
                double available;
                String harvestDate;
                String productStatus;
                String verificationStatus;
                String farmerAccountStatus;

                try (PreparedStatement ps = conn.prepareStatement(productSql)) {
                    ps.setInt(1, productId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Selected product does not exist.");
                        }
                        farmerId = rs.getInt("farmer_id");
                        unitPrice = rs.getDouble("price");
                        available = rs.getDouble("quantity_available");
                        harvestDate = rs.getString("harvest_date");
                        productStatus = rs.getString("product_status");
                        verificationStatus = rs.getString("verification_status");
                        farmerAccountStatus = rs.getString("account_status");
                    }
                }

                if (!"APPROVED".equals(verificationStatus) || !"ACTIVE".equals(farmerAccountStatus)) {
                    throw new IllegalStateException("This farmer is not currently active or verified for orders.");
                }
                if (!"AVAILABLE".equals(productStatus) || available <= 0) {
                    throw new IllegalStateException("This product is currently not available for pre-order.");
                }
                if (quantity > available) {
                    throw new IllegalArgumentException("Requested quantity (" + quantity
                            + ") exceeds available stock (" + available + ").");
                }

                try (PreparedStatement deductPs = conn.prepareStatement(deductSql)) {
                    deductPs.setDouble(1, quantity);
                    deductPs.setDouble(2, quantity);
                    deductPs.setInt(3, productId);
                    deductPs.setDouble(4, quantity);
                    int updated = deductPs.executeUpdate();
                    if (updated != 1) {
                        throw new IllegalStateException("Insufficient stock available; please refresh and try again.");
                    }
                }

                // Server-side total calculation
                double subtotal = Math.round(unitPrice * quantity * 100.0) / 100.0;
                double totalAmount = subtotal;

                int orderId;
                try (PreparedStatement orderPs = conn.prepareStatement(insertOrderSql, Statement.RETURN_GENERATED_KEYS)) {
                    orderPs.setInt(1, buyerId);
                    orderPs.setInt(2, farmerId);
                    orderPs.setDouble(3, totalAmount);
                    orderPs.setString(4, deliveryAddress);
                    orderPs.setString(5, orderNotes);
                    orderPs.executeUpdate();
                    try (ResultSet keys = orderPs.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Failed to create order record.");
                        }
                        orderId = keys.getInt(1);
                    }
                }

                OrderItem item = new OrderItem(orderId, productId, quantity, unitPrice, subtotal);
                orderItemDAO.addOrderItem(conn, item);

                Delivery delivery = new Delivery(orderId, "PENDING", harvestDate);
                deliveryDAO.createDelivery(conn, delivery);

                String method = (paymentMethod != null && !paymentMethod.trim().isEmpty()) ? paymentMethod.trim() : "CASH";
                Payment payment = new Payment(orderId, totalAmount, method, "UNPAID");
                paymentDAO.createPayment(conn, payment);

                conn.commit();
                return orderId;
            } catch (Exception e) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    e.addSuppressed(ex);
                }
                if (e instanceof SQLException) {
                    throw (SQLException) e;
                }
                if (e instanceof RuntimeException) {
                    throw (RuntimeException) e;
                }
                throw new SQLException(e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public Order findById(int orderId) throws SQLException {
        String sql = BASE_SELECT + "WHERE o.order_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order order = mapRow(rs);
                    hydrateDetails(conn, order);
                    return order;
                }
            }
        }
        return null;
    }

    public List<Order> findByBuyerId(int buyerId) throws SQLException {
        String sql = BASE_SELECT + "WHERE o.buyer_id = ? ORDER BY o.order_id DESC";
        List<Order> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, buyerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = mapRow(rs);
                    hydrateDetails(conn, o);
                    list.add(o);
                }
            }
        }
        return list;
    }

    public List<Order> findByFarmerId(int farmerId) throws SQLException {
        return findByFarmerId(farmerId, null);
    }

    public List<Order> findByFarmerId(int farmerId, String statusFilter) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT + "WHERE o.farmer_id = ?");
        if (statusFilter != null && !statusFilter.trim().isEmpty()) {
            sql.append(" AND o.order_status = ?");
        }
        sql.append(" ORDER BY o.order_id DESC");

        List<Order> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setInt(1, farmerId);
            if (statusFilter != null && !statusFilter.trim().isEmpty()) {
                ps.setString(2, statusFilter.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = mapRow(rs);
                    hydrateDetails(conn, o);
                    list.add(o);
                }
            }
        }
        return list;
    }

    public List<Order> findAllForAdmin(String statusFilter, String search) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT + "WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (statusFilter != null && !statusFilter.trim().isEmpty()) {
            sql.append(" AND o.order_status = ?");
            params.add(statusFilter.trim());
        }
        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (CAST(o.order_id AS TEXT) = ? OR LOWER(bu.full_name) LIKE LOWER(?) "
                    + "OR LOWER(f.farm_name) LIKE LOWER(?) OR LOWER(o.delivery_address) LIKE LOWER(?))");
            String trimmed = search.trim();
            String like = "%" + trimmed + "%";
            params.add(trimmed);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY o.order_id DESC");

        List<Order> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = mapRow(rs);
                    hydrateDetails(conn, o);
                    list.add(o);
                }
            }
        }
        return list;
    }

    /**
     * Updates order status by the owning farmer in a transaction.
     * Automatically updates delivery status and restores stock if cancelled.
     */
    public boolean updateStatusByFarmer(int orderId, int farmerId, String newStatus, String expectedDate)
            throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String currentStatus = getOrderStatusForUpdate(conn, orderId, "farmer_id", farmerId);
                if (currentStatus == null) {
                    throw new IllegalArgumentException("Order not found or access denied.");
                }
                Set<String> allowed = FARMER_TRANSITIONS.getOrDefault(currentStatus, Collections.emptySet());
                if (!allowed.contains(newStatus)) {
                    throw new IllegalStateException("Cannot change order from " + currentStatus + " to " + newStatus + ".");
                }

                updateOrderStatusSql(conn, orderId, newStatus);

                if ("CANCELLED".equals(newStatus)) {
                    restoreOrderStock(conn, orderId);
                    deliveryDAO.updateDeliveryStatus(conn, orderId, "CANCELLED", null);
                    refundIfPaid(conn, orderId);
                } else {
                    String deliveryStatus = mapOrderStatusToDeliveryStatus(newStatus);
                    deliveryDAO.updateDeliveryStatus(conn, orderId, deliveryStatus, expectedDate);
                }

                conn.commit();
                return true;
            } catch (Exception e) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    e.addSuppressed(ex);
                }
                if (e instanceof SQLException) {
                    throw (SQLException) e;
                }
                if (e instanceof RuntimeException) {
                    throw (RuntimeException) e;
                }
                throw new SQLException(e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Allows a buyer to cancel their own PENDING order and restores stock atomically.
     */
    public boolean cancelOrderByBuyer(int orderId, int buyerId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String currentStatus = getOrderStatusForUpdate(conn, orderId, "buyer_id", buyerId);
                if (currentStatus == null) {
                    throw new IllegalArgumentException("Order not found or access denied.");
                }
                if (!"PENDING".equals(currentStatus)) {
                    throw new IllegalStateException("Only PENDING orders can be cancelled by the buyer.");
                }

                updateOrderStatusSql(conn, orderId, "CANCELLED");
                restoreOrderStock(conn, orderId);
                deliveryDAO.updateDeliveryStatus(conn, orderId, "CANCELLED", null);
                refundIfPaid(conn, orderId);

                conn.commit();
                return true;
            } catch (Exception e) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    e.addSuppressed(ex);
                }
                if (e instanceof SQLException) {
                    throw (SQLException) e;
                }
                if (e instanceof RuntimeException) {
                    throw (RuntimeException) e;
                }
                throw new SQLException(e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Updates payment status (e.g., farmer or admin marks payment PAID or REFUNDED) with ownership check.
     */
    public boolean updatePaymentStatusByFarmer(int orderId, int farmerId, String paymentStatus) throws SQLException {
        String checkSql = "SELECT 1 FROM orders WHERE order_id = ? AND farmer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, farmerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
            }
            return paymentDAO.updatePaymentStatus(conn, orderId, paymentStatus);
        }
    }

    public boolean updatePaymentStatusByAdmin(int orderId, String paymentStatus) throws SQLException {
        return paymentDAO.updatePaymentStatus(orderId, paymentStatus);
    }

    public DashboardStats getAdminStats() throws SQLException {
        DashboardStats stats = new DashboardStats();
        try (Connection conn = DBConnection.getConnection()) {
            stats.setTotalUsers(queryInt(conn, "SELECT COUNT(*) FROM users"));
            stats.setTotalBuyers(queryInt(conn, "SELECT COUNT(*) FROM users WHERE role = 'BUYER'"));
            stats.setTotalFarmers(queryInt(conn, "SELECT COUNT(*) FROM farmers"));
            stats.setPendingFarmers(queryInt(conn, "SELECT COUNT(*) FROM farmers WHERE verification_status = 'PENDING'"));
            stats.setApprovedFarmers(queryInt(conn, "SELECT COUNT(*) FROM farmers WHERE verification_status = 'APPROVED'"));
            stats.setTotalProducts(queryInt(conn, "SELECT COUNT(*) FROM products"));
            stats.setAvailableProducts(queryInt(conn,
                    "SELECT COUNT(*) FROM products p JOIN farmers f ON p.farmer_id = f.farmer_id "
                    + "JOIN users u ON f.user_id = u.user_id "
                    + "WHERE p.product_status = 'AVAILABLE' AND p.quantity_available > 0 "
                    + "AND f.verification_status = 'APPROVED' AND u.account_status = 'ACTIVE'"));
            stats.setTotalOrders(queryInt(conn, "SELECT COUNT(*) FROM orders"));
            stats.setPendingOrders(queryInt(conn, "SELECT COUNT(*) FROM orders WHERE order_status = 'PENDING'"));
            stats.setCompletedOrders(queryInt(conn, "SELECT COUNT(*) FROM orders WHERE order_status = 'DELIVERED'"));
            stats.setCancelledOrders(queryInt(conn, "SELECT COUNT(*) FROM orders WHERE order_status = 'CANCELLED'"));
            stats.setTotalRevenue(queryDouble(conn, "SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE order_status != 'CANCELLED'"));
            stats.setPaidRevenue(queryDouble(conn, "SELECT COALESCE(SUM(amount), 0) FROM payments WHERE payment_status = 'PAID'"));
        }
        return stats;
    }

    public DashboardStats getFarmerStats(int farmerId) throws SQLException {
        DashboardStats stats = new DashboardStats();
        try (Connection conn = DBConnection.getConnection()) {
            stats.setTotalProducts(queryInt(conn, "SELECT COUNT(*) FROM products WHERE farmer_id = ?", farmerId));
            stats.setAvailableProducts(queryInt(conn, "SELECT COUNT(*) FROM products WHERE farmer_id = ? AND product_status = 'AVAILABLE' AND quantity_available > 0", farmerId));
            stats.setTotalOrders(queryInt(conn, "SELECT COUNT(*) FROM orders WHERE farmer_id = ?", farmerId));
            stats.setPendingOrders(queryInt(conn, "SELECT COUNT(*) FROM orders WHERE farmer_id = ? AND order_status = 'PENDING'", farmerId));
            stats.setCompletedOrders(queryInt(conn, "SELECT COUNT(*) FROM orders WHERE farmer_id = ? AND order_status = 'DELIVERED'", farmerId));
            stats.setCancelledOrders(queryInt(conn, "SELECT COUNT(*) FROM orders WHERE farmer_id = ? AND order_status = 'CANCELLED'", farmerId));
            stats.setTotalRevenue(queryDouble(conn, "SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE farmer_id = ? AND order_status != 'CANCELLED'", farmerId));
            stats.setPaidRevenue(queryDouble(conn,
                    "SELECT COALESCE(SUM(p.amount), 0) FROM payments p JOIN orders o ON p.order_id = o.order_id "
                    + "WHERE o.farmer_id = ? AND p.payment_status = 'PAID'", farmerId));
        }
        return stats;
    }

    public DashboardStats getBuyerStats(int buyerId) throws SQLException {
        DashboardStats stats = new DashboardStats();
        try (Connection conn = DBConnection.getConnection()) {
            stats.setTotalOrders(queryInt(conn, "SELECT COUNT(*) FROM orders WHERE buyer_id = ?", buyerId));
            stats.setPendingOrders(queryInt(conn, "SELECT COUNT(*) FROM orders WHERE buyer_id = ? AND order_status IN ('PENDING','CONFIRMED','READY','SHIPPED')", buyerId));
            stats.setCompletedOrders(queryInt(conn, "SELECT COUNT(*) FROM orders WHERE buyer_id = ? AND order_status = 'DELIVERED'", buyerId));
            stats.setCancelledOrders(queryInt(conn, "SELECT COUNT(*) FROM orders WHERE buyer_id = ? AND order_status = 'CANCELLED'", buyerId));
            stats.setTotalRevenue(queryDouble(conn, "SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE buyer_id = ? AND order_status != 'CANCELLED'", buyerId));
        }
        return stats;
    }

    private String getOrderStatusForUpdate(Connection conn, int orderId, String ownerCol, int ownerId) throws SQLException {
        String sql = "SELECT order_status FROM orders WHERE order_id = ? AND " + ownerCol + " = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, ownerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("order_status") : null;
            }
        }
    }

    private void updateOrderStatusSql(Connection conn, int orderId, String newStatus) throws SQLException {
        String sql = "UPDATE orders SET order_status = ? WHERE order_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }

    private void restoreOrderStock(Connection conn, int orderId) throws SQLException {
        List<OrderItem> items = orderItemDAO.findByOrderId(conn, orderId);
        String restoreSql = "UPDATE products SET "
                + "quantity_available = ROUND(quantity_available + ?, 4), "
                + "product_status = CASE WHEN product_status = 'SOLD_OUT' THEN 'AVAILABLE' ELSE product_status END "
                + "WHERE product_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(restoreSql)) {
            for (OrderItem item : items) {
                ps.setDouble(1, item.getQuantity());
                ps.setInt(2, item.getProductId());
                ps.executeUpdate();
            }
        }
    }

    private void refundIfPaid(Connection conn, int orderId) throws SQLException {
        String sql = "UPDATE payments SET payment_status = 'REFUNDED' "
                + "WHERE order_id = ? AND payment_status = 'PAID'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.executeUpdate();
        }
    }

    private String mapOrderStatusToDeliveryStatus(String orderStatus) {
        switch (orderStatus) {
            case "CONFIRMED":
                return "PREPARING";
            case "READY":
                return "READY";
            case "SHIPPED":
                return "IN_TRANSIT";
            case "DELIVERED":
                return "DELIVERED";
            case "CANCELLED":
                return "CANCELLED";
            default:
                return "PENDING";
        }
    }

    private void hydrateDetails(Connection conn, Order order) throws SQLException {
        order.setItems(orderItemDAO.findByOrderId(conn, order.getOrderId()));
        order.setDelivery(deliveryDAO.findByOrderId(conn, order.getOrderId()));
        order.setPayment(paymentDAO.findByOrderId(conn, order.getOrderId()));
    }

    private Order mapRow(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setOrderId(rs.getInt("order_id"));
        o.setBuyerId(rs.getInt("buyer_id"));
        o.setFarmerId(rs.getInt("farmer_id"));
        o.setOrderDate(rs.getString("order_date"));
        o.setTotalAmount(rs.getDouble("total_amount"));
        o.setOrderStatus(rs.getString("order_status"));
        o.setDeliveryAddress(rs.getString("delivery_address"));
        o.setOrderNotes(rs.getString("order_notes"));
        o.setBuyerName(rs.getString("buyer_name"));
        o.setBuyerEmail(rs.getString("buyer_email"));
        o.setBuyerPhone(rs.getString("buyer_phone"));
        o.setBuyerType(rs.getString("buyer_type"));
        o.setBuyerBusinessName(rs.getString("buyer_business_name"));
        o.setBuyerProfileImage(rs.getString("buyer_profile_image"));
        o.setFarmName(rs.getString("farm_name"));
        o.setFarmerLocation(rs.getString("farmer_location"));
        o.setFarmImage(rs.getString("farm_image"));
        o.setFarmerName(rs.getString("farmer_name"));
        o.setFarmerPhone(rs.getString("farmer_phone"));
        return o;
    }

    private int queryInt(Connection conn, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private double queryDouble(Connection conn, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0.0;
            }
        }
    }
}
