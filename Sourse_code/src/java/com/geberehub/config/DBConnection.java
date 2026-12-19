package com.geberehub.config;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;

/**
 * Central database and path configuration for Geberehub.
 * Enforces SQLite foreign keys, busy timeout, and idempotent schema upgrades.
 */
public class DBConnection {

    private static final String DEFAULT_DB_PATH =
            "C:\\Users\\KALEAB\\Documents\\Farmhub\\AdvproSql\\farmhub.db";

    private static final String DEFAULT_UPLOAD_ROOT =
            "C:\\Users\\KALEAB\\Documents\\NetBeansProjects\\Geberehub\\uploads";

    private static final String LEGACY_PRODUCT_UPLOAD_DIR =
            "C:\\Users\\KALEAB\\Documents\\Farmhub\\uploads\\products";

    private static final Set<String> INITIALIZED_DBS = new HashSet<>();

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("SQLite JDBC driver not found: " + e.getMessage());
        }
    }

    public static String getDatabasePath() {
        String prop = System.getProperty("geberehub.db.path");
        if (prop != null && !prop.trim().isEmpty()) {
            return prop.trim();
        }
        String env = System.getenv("GEBEREHUB_DB_PATH");
        if (env != null && !env.trim().isEmpty()) {
            return env.trim();
        }
        return DEFAULT_DB_PATH;
    }

    public static String getDatabaseUrl() {
        return "jdbc:sqlite:" + getDatabasePath();
    }

    public static File getUploadRootDir() {
        String prop = System.getProperty("geberehub.upload.dir");
        String env = System.getenv("GEBEREHUB_UPLOAD_DIR");
        String dirPath;
        if (prop != null && !prop.trim().isEmpty()) {
            dirPath = prop.trim();
        } else if (env != null && !env.trim().isEmpty()) {
            dirPath = env.trim();
        } else {
            dirPath = DEFAULT_UPLOAD_ROOT;
        }
        File dir = new File(dirPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    public static File getUploadSubDir(String subDir) {
        File dir = new File(getUploadRootDir(), subDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    public static File getProductUploadDir() {
        return getUploadSubDir("products");
    }

    public static File getLegacyProductUploadDir() {
        return new File(LEGACY_PRODUCT_UPLOAD_DIR);
    }

    public static Connection getConnection() throws SQLException {
        String dbPath = getDatabasePath();
        Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
            stmt.execute("PRAGMA busy_timeout = 5000");
        } catch (SQLException e) {
            conn.close();
            throw e;
        }
        ensureSchemaUpgradesIfNeeded(conn, dbPath);
        return conn;
    }

    private static void ensureSchemaUpgradesIfNeeded(Connection conn, String dbPath) throws SQLException {
        synchronized (INITIALIZED_DBS) {
            if (INITIALIZED_DBS.contains(dbPath)) {
                return;
            }
            if (tableExists(conn, "users")) {
                if (!columnExists(conn, "users", "profile_image")) {
                    try (Statement st = conn.createStatement()) {
                        st.execute("ALTER TABLE users ADD COLUMN profile_image TEXT");
                    }
                }
                if (!columnExists(conn, "users", "buyer_type")) {
                    try (Statement st = conn.createStatement()) {
                        st.execute("ALTER TABLE users ADD COLUMN buyer_type TEXT");
                    }
                }
                if (!columnExists(conn, "users", "business_name")) {
                    try (Statement st = conn.createStatement()) {
                        st.execute("ALTER TABLE users ADD COLUMN business_name TEXT");
                    }
                }
                if (!columnExists(conn, "users", "address")) {
                    try (Statement st = conn.createStatement()) {
                        st.execute("ALTER TABLE users ADD COLUMN address TEXT");
                    }
                }
            }
            if (tableExists(conn, "farmers") && !columnExists(conn, "farmers", "farm_image")) {
                try (Statement st = conn.createStatement()) {
                    st.execute("ALTER TABLE farmers ADD COLUMN farm_image TEXT");
                }
            }
            if (tableExists(conn, "orders") && !columnExists(conn, "orders", "order_notes")) {
                try (Statement st = conn.createStatement()) {
                    st.execute("ALTER TABLE orders ADD COLUMN order_notes TEXT");
                }
            }
            if (tableExists(conn, "products") && !tableExists(conn, "product_images")) {
                try (Statement st = conn.createStatement()) {
                    st.execute("CREATE TABLE IF NOT EXISTS product_images ("
                            + "image_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                            + "product_id INTEGER NOT NULL, "
                            + "image_path TEXT NOT NULL, "
                            + "is_primary INTEGER NOT NULL DEFAULT 0, "
                            + "display_order INTEGER NOT NULL DEFAULT 0, "
                            + "created_at TEXT DEFAULT CURRENT_TIMESTAMP, "
                            + "FOREIGN KEY(product_id) REFERENCES products(product_id) ON DELETE CASCADE)");
                    st.execute("CREATE INDEX IF NOT EXISTS idx_product_images_product ON product_images(product_id)");
                    st.execute("INSERT INTO product_images(product_id, image_path, is_primary, display_order) "
                            + "SELECT product_id, product_image, 1, 0 FROM products "
                            + "WHERE product_image IS NOT NULL AND TRIM(product_image) != ''");
                }
            }
            if (tableExists(conn, "users") && tableExists(conn, "farmers") && tableExists(conn, "product_images")) {
                INITIALIZED_DBS.add(dbPath);
            }
        }
    }

    public static void resetSchemaCache() {
        synchronized (INITIALIZED_DBS) {
            INITIALIZED_DBS.clear();
        }
    }

    private static boolean tableExists(Connection conn, String tableName) throws SQLException {
        String sql = "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tableName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static boolean columnExists(Connection conn, String tableName, String columnName) throws SQLException {
        String sql = "PRAGMA table_info(" + tableName + ")";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                if (columnName.equalsIgnoreCase(rs.getString("name"))) {
                    return true;
                }
            }
        }
        return false;
    }
}
