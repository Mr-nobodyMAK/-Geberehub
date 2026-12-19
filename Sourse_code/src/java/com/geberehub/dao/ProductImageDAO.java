package com.geberehub.dao;

import com.geberehub.config.DBConnection;
import com.geberehub.model.ProductImage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for product_images (multi-image product gallery).
 */
public class ProductImageDAO {

    public void addImages(int productId, List<String> imagePaths) throws SQLException {
        if (imagePaths == null || imagePaths.isEmpty()) {
            return;
        }
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                addImages(conn, productId, imagePaths);
                syncPrimaryProductImage(conn, productId);
                conn.commit();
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

    public void addImages(Connection conn, int productId, List<String> imagePaths) throws SQLException {
        if (imagePaths == null || imagePaths.isEmpty()) {
            return;
        }
        int existingCount = countByProductId(conn, productId);
        boolean hasPrimary = hasPrimaryImage(conn, productId);

        String sql = "INSERT INTO product_images(product_id, image_path, is_primary, display_order) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            int order = existingCount;
            for (int i = 0; i < imagePaths.size(); i++) {
                String path = imagePaths.get(i);
                boolean primary = !hasPrimary && i == 0;
                ps.setInt(1, productId);
                ps.setString(2, path);
                ps.setInt(3, primary ? 1 : 0);
                ps.setInt(4, order++);
                ps.executeUpdate();
            }
        }
    }

    public List<ProductImage> findByProductId(int productId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return findByProductId(conn, productId);
        }
    }

    public List<ProductImage> findByProductId(Connection conn, int productId) throws SQLException {
        String sql = "SELECT image_id, product_id, image_path, is_primary, display_order, created_at "
                + "FROM product_images WHERE product_id = ? "
                + "ORDER BY is_primary DESC, display_order ASC, image_id ASC";
        List<ProductImage> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public ProductImage findById(int imageId) throws SQLException {
        String sql = "SELECT image_id, product_id, image_path, is_primary, display_order, created_at "
                + "FROM product_images WHERE image_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, imageId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public int countByProductId(int productId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return countByProductId(conn, productId);
        }
    }

    public int countByProductId(Connection conn, int productId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM product_images WHERE product_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * Deletes a specific product image (verifying farmer ownership via products table)
     * and re-syncs products.product_image with the next available image.
     * Returns the deleted image_path so the caller can remove the file on disk.
     */
    public String deleteImage(int imageId, int productId, int farmerId) throws SQLException {
        String verifySql = "SELECT pi.image_path FROM product_images pi "
                + "JOIN products p ON pi.product_id = p.product_id "
                + "WHERE pi.image_id = ? AND pi.product_id = ? AND p.farmer_id = ?";
        String deleteSql = "DELETE FROM product_images WHERE image_id = ? AND product_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String pathToDelete = null;
                try (PreparedStatement ps = conn.prepareStatement(verifySql)) {
                    ps.setInt(1, imageId);
                    ps.setInt(2, productId);
                    ps.setInt(3, farmerId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            pathToDelete = rs.getString("image_path");
                        }
                    }
                }
                if (pathToDelete == null) {
                    conn.rollback();
                    return null;
                }

                try (PreparedStatement delPs = conn.prepareStatement(deleteSql)) {
                    delPs.setInt(1, imageId);
                    delPs.setInt(2, productId);
                    delPs.executeUpdate();
                }

                syncPrimaryProductImage(conn, productId);
                conn.commit();
                return pathToDelete;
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

    public boolean setPrimaryImage(int imageId, int productId, int farmerId) throws SQLException {
        String verifySql = "SELECT pi.image_path FROM product_images pi "
                + "JOIN products p ON pi.product_id = p.product_id "
                + "WHERE pi.image_id = ? AND pi.product_id = ? AND p.farmer_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String chosenPath = null;
                try (PreparedStatement ps = conn.prepareStatement(verifySql)) {
                    ps.setInt(1, imageId);
                    ps.setInt(2, productId);
                    ps.setInt(3, farmerId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            chosenPath = rs.getString("image_path");
                        }
                    }
                }
                if (chosenPath == null) {
                    conn.rollback();
                    return false;
                }

                try (PreparedStatement clearPs = conn.prepareStatement(
                        "UPDATE product_images SET is_primary = 0 WHERE product_id = ?")) {
                    clearPs.setInt(1, productId);
                    clearPs.executeUpdate();
                }
                try (PreparedStatement setPs = conn.prepareStatement(
                        "UPDATE product_images SET is_primary = 1 WHERE image_id = ? AND product_id = ?")) {
                    setPs.setInt(1, imageId);
                    setPs.setInt(2, productId);
                    setPs.executeUpdate();
                }
                try (PreparedStatement prodPs = conn.prepareStatement(
                        "UPDATE products SET product_image = ? WHERE product_id = ?")) {
                    prodPs.setString(1, chosenPath);
                    prodPs.setInt(2, productId);
                    prodPs.executeUpdate();
                }

                conn.commit();
                return true;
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

    public void syncPrimaryProductImage(Connection conn, int productId) throws SQLException {
        String findSql = "SELECT image_id, image_path, is_primary FROM product_images "
                + "WHERE product_id = ? ORDER BY is_primary DESC, display_order ASC, image_id ASC LIMIT 1";
        Integer primaryId = null;
        String primaryPath = null;
        boolean alreadyPrimary = false;

        try (PreparedStatement ps = conn.prepareStatement(findSql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    primaryId = rs.getInt("image_id");
                    primaryPath = rs.getString("image_path");
                    alreadyPrimary = rs.getInt("is_primary") == 1;
                }
            }
        }

        if (primaryId != null && !alreadyPrimary) {
            try (PreparedStatement setPs = conn.prepareStatement(
                    "UPDATE product_images SET is_primary = 1 WHERE image_id = ?")) {
                setPs.setInt(1, primaryId);
                setPs.executeUpdate();
            }
        }

        try (PreparedStatement updPs = conn.prepareStatement(
                "UPDATE products SET product_image = ? WHERE product_id = ?")) {
            updPs.setString(1, primaryPath);
            updPs.setInt(2, productId);
            updPs.executeUpdate();
        }
    }

    private boolean hasPrimaryImage(Connection conn, int productId) throws SQLException {
        String sql = "SELECT 1 FROM product_images WHERE product_id = ? AND is_primary = 1 LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private ProductImage mapRow(ResultSet rs) throws SQLException {
        ProductImage img = new ProductImage();
        img.setImageId(rs.getInt("image_id"));
        img.setProductId(rs.getInt("product_id"));
        img.setImagePath(rs.getString("image_path"));
        img.setPrimary(rs.getInt("is_primary") == 1);
        img.setDisplayOrder(rs.getInt("display_order"));
        img.setCreatedAt(rs.getString("created_at"));
        return img;
    }
}
