package com.geberehub.dao;

import com.geberehub.config.DBConnection;
import com.geberehub.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for agricultural products.
 */
public class ProductDAO {

    private static final String BASE_SELECT =
            "SELECT p.product_id, p.farmer_id, p.category_id, p.product_name, p.description, "
            + "p.price, p.quantity_available, p.unit, p.harvest_date, p.product_image, "
            + "p.product_status, p.created_at, "
            + "c.category_name, f.farm_name, f.location AS farmer_location, f.farm_image, "
            + "u.full_name AS farmer_name, u.phone AS farmer_phone, u.profile_image AS farmer_profile_image "
            + "FROM products p "
            + "LEFT JOIN categories c ON p.category_id = c.category_id "
            + "JOIN farmers f ON p.farmer_id = f.farmer_id "
            + "JOIN users u ON f.user_id = u.user_id ";

    private final ProductImageDAO productImageDAO = new ProductImageDAO();

    public int addProduct(Product product) throws SQLException {
        String sql = "INSERT INTO products(farmer_id, category_id, product_name, description, "
                + "price, quantity_available, unit, harvest_date, product_image, product_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, product.getFarmerId());
            if (product.getCategoryId() > 0) {
                ps.setInt(2, product.getCategoryId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, product.getProductName());
            ps.setString(4, product.getDescription());
            ps.setDouble(5, product.getPrice());
            ps.setDouble(6, product.getQuantityAvailable());
            ps.setString(7, product.getUnit());
            ps.setString(8, product.getHarvestDate());
            ps.setString(9, product.getProductImage());
            String status = product.getQuantityAvailable() <= 0 ? "SOLD_OUT"
                    : (product.getProductStatus() != null ? product.getProductStatus() : "AVAILABLE");
            ps.setString(10, status);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    product.setProductId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean updateProduct(Product product) throws SQLException {
        String sql = "UPDATE products SET category_id = ?, product_name = ?, description = ?, "
                + "price = ?, quantity_available = ?, unit = ?, harvest_date = ?, "
                + "product_image = ?, product_status = ? "
                + "WHERE product_id = ? AND farmer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (product.getCategoryId() > 0) {
                ps.setInt(1, product.getCategoryId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, product.getProductName());
            ps.setString(3, product.getDescription());
            ps.setDouble(4, product.getPrice());
            ps.setDouble(5, product.getQuantityAvailable());
            ps.setString(6, product.getUnit());
            ps.setString(7, product.getHarvestDate());
            ps.setString(8, product.getProductImage());
            String status = product.getProductStatus();
            if (product.getQuantityAvailable() <= 0 && "AVAILABLE".equals(status)) {
                status = "SOLD_OUT";
            }
            ps.setString(9, status);
            ps.setInt(10, product.getProductId());
            ps.setInt(11, product.getFarmerId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean isProductInOrders(int productId) throws SQLException {
        String sql = "SELECT 1 FROM order_items WHERE product_id = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean deleteProduct(int productId, int farmerId) throws SQLException {
        String sql = "DELETE FROM products WHERE product_id = ? AND farmer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.setInt(2, farmerId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateProductStatusByFarmer(int productId, int farmerId, String status) throws SQLException {
        String sql = "UPDATE products SET product_status = ? WHERE product_id = ? AND farmer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, productId);
            ps.setInt(3, farmerId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateProductStatusByAdmin(int productId, String status) throws SQLException {
        String sql = "UPDATE products SET product_status = ? WHERE product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, productId);
            return ps.executeUpdate() > 0;
        }
    }

    public Product findById(int productId) throws SQLException {
        String sql = BASE_SELECT + "WHERE p.product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Product p = mapRow(rs);
                    p.setImages(productImageDAO.findByProductId(conn, productId));
                    return p;
                }
            }
        }
        return null;
    }

    /**
     * Publicly visible product lookup: requires AVAILABLE, qty > 0, APPROVED farmer, ACTIVE user.
     */
    public Product findPublicAvailableById(int productId) throws SQLException {
        String sql = BASE_SELECT
                + "WHERE p.product_id = ? AND p.product_status = 'AVAILABLE' "
                + "AND f.verification_status = 'APPROVED' AND u.account_status = 'ACTIVE'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Product p = mapRow(rs);
                    p.setImages(productImageDAO.findByProductId(conn, productId));
                    return p;
                }
            }
        }
        return null;
    }

    public List<Product> findAllAvailable() throws SQLException {
        return searchProducts(null, null, "newest", 0);
    }

    public List<Product> findFeaturedAvailable(int limit) throws SQLException {
        return searchProducts(null, null, "newest", limit);
    }

    public List<Product> findByCategory(int categoryId) throws SQLException {
        return searchProducts(null, categoryId, "newest", 0);
    }

    public List<Product> searchProducts(String keyword, Integer categoryId) throws SQLException {
        return searchProducts(keyword, categoryId, "newest", 0);
    }

    public List<Product> searchProducts(String keyword, Integer categoryId, String sortBy, int limit) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT
                + "WHERE p.product_status = 'AVAILABLE' AND p.quantity_available > 0 "
                + "AND f.verification_status = 'APPROVED' AND u.account_status = 'ACTIVE'");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (LOWER(p.product_name) LIKE LOWER(?) "
                    + "OR LOWER(COALESCE(p.description, '')) LIKE LOWER(?) "
                    + "OR LOWER(f.farm_name) LIKE LOWER(?) "
                    + "OR LOWER(f.location) LIKE LOWER(?))");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }

        if (categoryId != null && categoryId > 0) {
            sql.append(" AND p.category_id = ?");
            params.add(categoryId);
        }

        if ("price_asc".equals(sortBy)) {
            sql.append(" ORDER BY p.price ASC, p.product_id DESC");
        } else if ("price_desc".equals(sortBy)) {
            sql.append(" ORDER BY p.price DESC, p.product_id DESC");
        } else if ("harvest_asc".equals(sortBy)) {
            sql.append(" ORDER BY COALESCE(p.harvest_date, '9999-12-31') ASC, p.product_id DESC");
        } else {
            sql.append(" ORDER BY p.product_id DESC");
        }

        if (limit > 0) {
            sql.append(" LIMIT ?");
            params.add(limit);
        }

        List<Product> list = new ArrayList<>();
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

    public List<Product> findByFarmerId(int farmerId) throws SQLException {
        String sql = BASE_SELECT + "WHERE p.farmer_id = ? ORDER BY p.product_id DESC";
        List<Product> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, farmerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Product> findAllForAdmin(String search, Integer categoryId, String statusFilter) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT + "WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (LOWER(p.product_name) LIKE LOWER(?) OR LOWER(f.farm_name) LIKE LOWER(?) OR LOWER(u.full_name) LIKE LOWER(?))");
            String like = "%" + search.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (categoryId != null && categoryId > 0) {
            sql.append(" AND p.category_id = ?");
            params.add(categoryId);
        }
        if (statusFilter != null && !statusFilter.trim().isEmpty()) {
            sql.append(" AND p.product_status = ?");
            params.add(statusFilter.trim());
        }
        sql.append(" ORDER BY p.product_id DESC");

        List<Product> list = new ArrayList<>();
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

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM products";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countAvailable() throws SQLException {
        String sql = "SELECT COUNT(*) FROM products p "
                + "JOIN farmers f ON p.farmer_id = f.farmer_id "
                + "JOIN users u ON f.user_id = u.user_id "
                + "WHERE p.product_status = 'AVAILABLE' AND p.quantity_available > 0 "
                + "AND f.verification_status = 'APPROVED' AND u.account_status = 'ACTIVE'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countByFarmerId(int farmerId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM products WHERE farmer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, farmerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setProductId(rs.getInt("product_id"));
        p.setFarmerId(rs.getInt("farmer_id"));
        p.setCategoryId(rs.getInt("category_id"));
        p.setProductName(rs.getString("product_name"));
        p.setDescription(rs.getString("description"));
        p.setPrice(rs.getDouble("price"));
        p.setQuantityAvailable(rs.getDouble("quantity_available"));
        p.setUnit(rs.getString("unit"));
        p.setHarvestDate(rs.getString("harvest_date"));
        p.setProductImage(rs.getString("product_image"));
        p.setProductStatus(rs.getString("product_status"));
        p.setCreatedAt(rs.getString("created_at"));
        p.setCategoryName(rs.getString("category_name"));
        p.setFarmName(rs.getString("farm_name"));
        p.setFarmerLocation(rs.getString("farmer_location"));
        p.setFarmerName(rs.getString("farmer_name"));
        p.setFarmerPhone(rs.getString("farmer_phone"));
        p.setFarmImage(rs.getString("farm_image"));
        p.setFarmerProfileImage(rs.getString("farmer_profile_image"));
        return p;
    }
}
