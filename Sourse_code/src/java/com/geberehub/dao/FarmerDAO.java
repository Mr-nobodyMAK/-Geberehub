package com.geberehub.dao;

import com.geberehub.config.DBConnection;
import com.geberehub.model.Farmer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the farmers table.
 */
public class FarmerDAO {

    private static final String BASE_SELECT =
            "SELECT f.farmer_id, f.user_id, f.farm_name, f.location, f.description, f.verification_status, f.farm_image, "
            + "u.full_name, u.email, u.phone, u.account_status, u.profile_image, u.created_at "
            + "FROM farmers f JOIN users u ON f.user_id = u.user_id ";

    public int createProfile(Farmer farmer) throws SQLException {
        String sql = "INSERT INTO farmers(user_id, farm_name, location, description, verification_status) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, farmer.getUserId());
            ps.setString(2, farmer.getFarmName());
            ps.setString(3, farmer.getLocation());
            ps.setString(4, farmer.getDescription());
            ps.setString(5, farmer.getVerificationStatus() != null ? farmer.getVerificationStatus() : "PENDING");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    farmer.setFarmerId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public Farmer findByUserId(int userId) throws SQLException {
        String sql = BASE_SELECT + "WHERE f.user_id = ?";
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

    public Farmer findByFarmerId(int farmerId) throws SQLException {
        String sql = BASE_SELECT + "WHERE f.farmer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, farmerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Farmer> findAll() throws SQLException {
        return findAll(null, null);
    }

    public List<Farmer> findAll(String statusFilter, String search) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT + "WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (statusFilter != null && !statusFilter.trim().isEmpty()) {
            sql.append(" AND f.verification_status = ?");
            params.add(statusFilter.trim());
        }
        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (LOWER(f.farm_name) LIKE LOWER(?) OR LOWER(f.location) LIKE LOWER(?) "
                    + "OR LOWER(u.full_name) LIKE LOWER(?) OR LOWER(u.email) LIKE LOWER(?))");
            String like = "%" + search.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY CASE f.verification_status WHEN 'PENDING' THEN 0 WHEN 'APPROVED' THEN 1 ELSE 2 END, f.farmer_id DESC");

        List<Farmer> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean updateVerificationStatus(int farmerId, String status) throws SQLException {
        String sql = "UPDATE farmers SET verification_status = ? WHERE farmer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, farmerId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateProfile(int farmerId, String farmName, String location, String description) throws SQLException {
        String sql = "UPDATE farmers SET farm_name = ?, location = ?, description = ? WHERE farmer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, farmName);
            ps.setString(2, location);
            ps.setString(3, description);
            ps.setInt(4, farmerId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateFarmImage(int farmerId, String farmImage) throws SQLException {
        String sql = "UPDATE farmers SET farm_image = ? WHERE farmer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, farmImage);
            ps.setInt(2, farmerId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM farmers";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countByVerificationStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM farmers WHERE verification_status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Farmer mapRow(ResultSet rs) throws SQLException {
        Farmer f = new Farmer();
        f.setFarmerId(rs.getInt("farmer_id"));
        f.setUserId(rs.getInt("user_id"));
        f.setFarmName(rs.getString("farm_name"));
        f.setLocation(rs.getString("location"));
        f.setDescription(rs.getString("description"));
        f.setVerificationStatus(rs.getString("verification_status"));
        f.setFarmImage(rs.getString("farm_image"));
        f.setFullName(rs.getString("full_name"));
        f.setEmail(rs.getString("email"));
        f.setPhone(rs.getString("phone"));
        f.setAccountStatus(rs.getString("account_status"));
        f.setProfileImage(rs.getString("profile_image"));
        f.setCreatedAt(rs.getString("created_at"));
        return f;
    }
}
