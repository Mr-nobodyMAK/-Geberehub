package com.geberehub.dao;

import com.geberehub.config.DBConnection;
import com.geberehub.model.OrderItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for order_items.
 */
public class OrderItemDAO {

    public int addOrderItem(OrderItem item) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return addOrderItem(conn, item);
        }
    }

    public int addOrderItem(Connection conn, OrderItem item) throws SQLException {
        String sql = "INSERT INTO order_items(order_id, product_id, quantity, unit_price, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, item.getOrderId());
            ps.setInt(2, item.getProductId());
            ps.setDouble(3, item.getQuantity());
            ps.setDouble(4, item.getUnitPrice());
            ps.setDouble(5, item.getSubtotal());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    item.setOrderItemId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public List<OrderItem> findByOrderId(int orderId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return findByOrderId(conn, orderId);
        }
    }

    public List<OrderItem> findByOrderId(Connection conn, int orderId) throws SQLException {
        String sql = "SELECT oi.order_item_id, oi.order_id, oi.product_id, oi.quantity, oi.unit_price, oi.subtotal, "
                + "p.product_name, p.unit, p.harvest_date, p.product_image "
                + "FROM order_items oi "
                + "JOIN products p ON oi.product_id = p.product_id "
                + "WHERE oi.order_id = ? "
                + "ORDER BY oi.order_item_id ASC";
        List<OrderItem> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setOrderItemId(rs.getInt("order_item_id"));
                    item.setOrderId(rs.getInt("order_id"));
                    item.setProductId(rs.getInt("product_id"));
                    item.setQuantity(rs.getDouble("quantity"));
                    item.setUnitPrice(rs.getDouble("unit_price"));
                    item.setSubtotal(rs.getDouble("subtotal"));
                    item.setProductName(rs.getString("product_name"));
                    item.setUnit(rs.getString("unit"));
                    item.setHarvestDate(rs.getString("harvest_date"));
                    item.setProductImage(rs.getString("product_image"));
                    list.add(item);
                }
            }
        }
        return list;
    }
}
