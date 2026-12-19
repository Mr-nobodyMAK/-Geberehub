package com.geberehub.dao;

import com.geberehub.config.DBConnection;
import com.geberehub.model.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Data Access Object for payments.
 */
public class PaymentDAO {

    public int createPayment(Payment payment) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return createPayment(conn, payment);
        }
    }

    public int createPayment(Connection conn, Payment payment) throws SQLException {
        String sql = "INSERT INTO payments(order_id, amount, payment_method, payment_status, payment_date) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, payment.getOrderId());
            ps.setDouble(2, payment.getAmount());
            ps.setString(3, payment.getPaymentMethod() != null ? payment.getPaymentMethod() : "CASH");
            ps.setString(4, payment.getPaymentStatus() != null ? payment.getPaymentStatus() : "UNPAID");
            ps.setString(5, payment.getPaymentDate());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    payment.setPaymentId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean updatePaymentStatus(int orderId, String paymentStatus) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return updatePaymentStatus(conn, orderId, paymentStatus);
        }
    }

    public boolean updatePaymentStatus(Connection conn, int orderId, String paymentStatus) throws SQLException {
        String sql = "UPDATE payments SET payment_status = ?, "
                + "payment_date = CASE WHEN ? = 'PAID' THEN COALESCE(payment_date, CURRENT_TIMESTAMP) ELSE payment_date END "
                + "WHERE order_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, paymentStatus);
            ps.setString(2, paymentStatus);
            ps.setInt(3, orderId);
            return ps.executeUpdate() > 0;
        }
    }

    public Payment findByOrderId(int orderId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return findByOrderId(conn, orderId);
        }
    }

    public Payment findByOrderId(Connection conn, int orderId) throws SQLException {
        String sql = "SELECT payment_id, order_id, amount, payment_method, payment_status, payment_date "
                + "FROM payments WHERE order_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Payment p = new Payment();
                    p.setPaymentId(rs.getInt("payment_id"));
                    p.setOrderId(rs.getInt("order_id"));
                    p.setAmount(rs.getDouble("amount"));
                    p.setPaymentMethod(rs.getString("payment_method"));
                    p.setPaymentStatus(rs.getString("payment_status"));
                    p.setPaymentDate(rs.getString("payment_date"));
                    return p;
                }
            }
        }
        return null;
    }
}
