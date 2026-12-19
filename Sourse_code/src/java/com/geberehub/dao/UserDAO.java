package com.geberehub.dao;

import com.geberehub.config.DBConnection;
import com.geberehub.model.Farmer;
import com.geberehub.model.User;
import com.geberehub.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the users table and transactional farmer registration.
 */
public class UserDAO {

    public int registerUser(User user) throws SQLException {
        String sql = "INSERT INTO users(full_name, email, password_hash, phone, role, account_status, buyer_type, business_name, address) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail().toLowerCase());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getRole());
            ps.setString(6, user.getAccountStatus() != null ? user.getAccountStatus() : "ACTIVE");
            ps.setString(7, user.getBuyerType());
            ps.setString(8, user.getBusinessName());
            ps.setString(9, user.getAddress());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    user.setUserId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    /**
     * Atomically creates a FARMER user and their farmer profile in a single transaction.
     */
    public int registerFarmerAccount(User user, Farmer farmer) throws SQLException {
        String userSql = "INSERT INTO users(full_name, email, password_hash, phone, role, account_status) "
                + "VALUES (?, ?, ?, ?, 'FARMER', 'ACTIVE')";
        String farmerSql = "INSERT INTO farmers(user_id, farm_name, location, description, verification_status) "
                + "VALUES (?, ?, ?, ?, 'PENDING')";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement userPs = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS)) {
                userPs.setString(1, user.getFullName());
                userPs.setString(2, user.getEmail().toLowerCase());
                userPs.setString(3, user.getPasswordHash());
                userPs.setString(4, user.getPhone());
                userPs.executeUpdate();

                int userId;
                try (ResultSet keys = userPs.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Failed to retrieve generated user ID.");
                    }
                    userId = keys.getInt(1);
                }
                user.setUserId(userId);
                farmer.setUserId(userId);

                try (PreparedStatement farmerPs = conn.prepareStatement(farmerSql, Statement.RETURN_GENERATED_KEYS)) {
                    farmerPs.setInt(1, userId);
                    farmerPs.setString(2, farmer.getFarmName());
                    farmerPs.setString(3, farmer.getLocation());
                    farmerPs.setString(4, farmer.getDescription());
                    farmerPs.executeUpdate();
                    try (ResultSet fKeys = farmerPs.getGeneratedKeys()) {
                        if (fKeys.next()) {
                            farmer.setFarmerId(fKeys.getInt(1));
                        }
                    }
                }

                conn.commit();
                return userId;
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    e.addSuppressed(ex);
                }
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public User findByEmail(String email) throws SQLException {
        if (email == null) {
            return null;
        }
        String sql = "SELECT user_id, full_name, email, password_hash, phone, role, account_status, profile_image, buyer_type, business_name, address, created_at "
                + "FROM users WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public User findById(int userId) throws SQLException {
        String sql = "SELECT user_id, full_name, email, password_hash, phone, role, account_status, profile_image, buyer_type, business_name, address, created_at "
                + "FROM users WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public User login(String email, String plainPassword) throws SQLException {
        User user = findByEmail(email);
        if (user == null) {
            return null;
        }
        if (!PasswordUtil.verifyPassword(plainPassword, user.getPasswordHash())) {
            return null;
        }
        return user;
    }

    public boolean hasAnyAdmin() throws SQLException {
        String sql = "SELECT 1 FROM users WHERE role = 'ADMIN' LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    }

    public List<User> findAll(String search, String roleFilter, String statusFilter) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT user_id, full_name, email, password_hash, phone, role, account_status, profile_image, buyer_type, business_name, address, created_at "
                + "FROM users WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (LOWER(full_name) LIKE LOWER(?) OR LOWER(email) LIKE LOWER(?) OR LOWER(COALESCE(phone, '')) LIKE LOWER(?))");
            String like = "%" + search.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (roleFilter != null && !roleFilter.trim().isEmpty()) {
            sql.append(" AND role = ?");
            params.add(roleFilter.trim());
        }
        if (statusFilter != null && !statusFilter.trim().isEmpty()) {
            sql.append(" AND account_status = ?");
            params.add(statusFilter.trim());
        }
        sql.append(" ORDER BY user_id DESC");

        List<User> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    User u = mapRow(rs);
                    u.setPasswordHash(null); // never leak hash to views
                    list.add(u);
                }
            }
        }
        return list;
    }

    public boolean updateAccountStatus(int userId, String status) throws SQLException {
        String sql = "UPDATE users SET account_status = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateProfile(int userId, String fullName, String phone) throws SQLException {
        String sql = "UPDATE users SET full_name = ?, phone = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, phone);
            ps.setInt(3, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateBuyerProfile(int userId, String fullName, String phone,
                                      String buyerType, String businessName, String address) throws SQLException {
        String sql = "UPDATE users SET full_name = ?, phone = ?, buyer_type = ?, business_name = ?, address = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, phone);
            ps.setString(3, buyerType);
            ps.setString(4, businessName);
            ps.setString(5, address);
            ps.setInt(6, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateProfileImage(int userId, String profileImage) throws SQLException {
        String sql = "UPDATE users SET profile_image = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, profileImage);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updatePassword(int userId, String passwordHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countUsers() throws SQLException {
        String sql = "SELECT COUNT(*) FROM users";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countByRole(String role) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE role = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, role);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setPhone(rs.getString("phone"));
        u.setRole(rs.getString("role"));
        u.setAccountStatus(rs.getString("account_status"));
        u.setProfileImage(rs.getString("profile_image"));
        u.setBuyerType(rs.getString("buyer_type"));
        u.setBusinessName(rs.getString("business_name"));
        u.setAddress(rs.getString("address"));
        u.setCreatedAt(rs.getString("created_at"));
        return u;
    }
}
