package com.geberehub.dao;

import com.geberehub.config.DBConnection;
import com.geberehub.model.Delivery;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Data Access Object for deliveries.
 */
public class DeliveryDAO {

    public int createDelivery(Delivery delivery) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return createDelivery(conn, delivery);
        }
    }

    public int createDelivery(Connection conn, Delivery delivery) throws SQLException {
        String sql = "INSERT INTO deliveries(order_id, delivery_status, expected_date, delivered_at) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, delivery.getOrderId());
            ps.setString(2, delivery.getDeliveryStatus() != null ? delivery.getDeliveryStatus() : "PENDING");
            ps.setString(3, delivery.getExpectedDate());
            ps.setString(4, delivery.getDeliveredAt());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    delivery.setDeliveryId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean updateDeliveryStatus(int orderId, String deliveryStatus, String expectedDate) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return updateDeliveryStatus(conn, orderId, deliveryStatus, expectedDate);
        }
    }

    public boolean updateDeliveryStatus(Connection conn, int orderId, String deliveryStatus, String expectedDate)
            throws SQLException {
        boolean isDelivered = "DELIVERED".equals(deliveryStatus);
        String sql = "UPDATE deliveries SET delivery_status = ?, "
                + "expected_date = COALESCE(?, expected_date), "
                + "delivered_at = CASE WHEN ? THEN CURRENT_TIMESTAMP ELSE delivered_at END "
                + "WHERE order_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, deliveryStatus);
            ps.setString(2, expectedDate);
            ps.setInt(3, isDelivered ? 1 : 0);
            ps.setInt(4, orderId);
            return ps.executeUpdate() > 0;
        }
    }

    public Delivery findByOrderId(int orderId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return findByOrderId(conn, orderId);
        }
    }

    public Delivery findByOrderId(Connection conn, int orderId) throws SQLException {
        String sql = "SELECT delivery_id, order_id, delivery_status, expected_date, delivered_at "
                + "FROM deliveries WHERE order_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Delivery d = new Delivery();
                    d.setDeliveryId(rs.getInt("delivery_id"));
                    d.setOrderId(rs.getInt("order_id"));
                    d.setDeliveryStatus(rs.getString("delivery_status"));
                    d.setExpectedDate(rs.getString("expected_date"));
                    d.setDeliveredAt(rs.getString("delivered_at"));
                    return d;
                }
            }
        }
        return null;
    }
}
