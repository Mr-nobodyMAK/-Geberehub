package com.geberehub;

import com.geberehub.config.DBConnection;
import com.geberehub.dao.CategoryDAO;
import com.geberehub.dao.FarmerDAO;
import com.geberehub.dao.OrderDAO;
import com.geberehub.dao.ProductDAO;
import com.geberehub.dao.ProductImageDAO;
import com.geberehub.dao.UserDAO;
import com.geberehub.model.Category;
import com.geberehub.model.DashboardStats;
import com.geberehub.model.Farmer;
import com.geberehub.model.Order;
import com.geberehub.model.Product;
import com.geberehub.model.ProductImage;
import com.geberehub.model.User;
import com.geberehub.util.AdminSetupManager;
import com.geberehub.util.DemoDataPopulator;
import com.geberehub.util.HtmlUtil;
import com.geberehub.util.PasswordUtil;
import com.geberehub.util.ValidationUtil;

import java.io.File;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/**
 * Self-contained integration test suite verifying schema, foreign keys,
 * password hashing, validation, DAO transactions, stock management, and RBAC rules
 * against an isolated temporary SQLite database.
 */
public class GeberehubIntegrationTest {

    private static int passed = 0;

    public static void main(String[] args) throws Exception {
        File tempDb = new File("build/test-farmhub.db");
        File tempUploads = new File("build/test-uploads");
        if (tempDb.getParentFile() != null) {
            tempDb.getParentFile().mkdirs();
        }
        if (tempDb.exists()) {
            tempDb.delete();
        }
        deleteDir(tempUploads);
        System.setProperty("geberehub.db.path", tempDb.getAbsolutePath());
        System.setProperty("geberehub.upload.dir", tempUploads.getAbsolutePath());
        DBConnection.resetSchemaCache();

        initTestSchema();

        testForeignKeysEnabled();
        testPasswordHashing();
        testValidationAndEscaping();
        testAdminSetupToken();
        testRegistrationAndAuth();
        testFarmerVerificationAndProducts();
        testMultiImageGalleryAndProfiles();
        testPreOrderTransactionsAndStock();
        testOrderCancellationAndRestoration();
        testDemoDataPopulatorAndIdempotency();

        deleteDir(tempUploads);
        if (tempDb.exists()) {
            tempDb.delete();
        }
        System.out.println("ALL TESTS PASSED: " + passed + " assertions verified.");
    }

    private static void deleteDir(File dir) {
        if (dir == null || !dir.exists()) return;
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                deleteDir(f);
            }
        }
        dir.delete();
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError("FAILED: " + msg);
        }
        passed++;
    }

    private static void assertEquals(Object expected, Object actual, String msg) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError("FAILED: " + msg + " | expected=" + expected + " actual=" + actual);
        }
        passed++;
    }

    private static void initTestSchema() throws SQLException {
        String[] ddl = {
            "CREATE TABLE users (user_id INTEGER PRIMARY KEY AUTOINCREMENT, full_name TEXT NOT NULL, email TEXT NOT NULL UNIQUE, password_hash TEXT NOT NULL, phone TEXT, role TEXT NOT NULL CHECK(role IN ('ADMIN','FARMER','BUYER')), account_status TEXT DEFAULT 'ACTIVE' CHECK(account_status IN ('ACTIVE','SUSPENDED')), created_at TEXT DEFAULT CURRENT_TIMESTAMP)",
            "CREATE TABLE farmers (farmer_id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL UNIQUE, farm_name TEXT NOT NULL, location TEXT NOT NULL, description TEXT, verification_status TEXT DEFAULT 'PENDING' CHECK(verification_status IN ('PENDING','APPROVED','REJECTED')), FOREIGN KEY(user_id) REFERENCES users(user_id))",
            "CREATE TABLE categories (category_id INTEGER PRIMARY KEY AUTOINCREMENT, category_name TEXT NOT NULL UNIQUE, description TEXT)",
            "CREATE TABLE products (product_id INTEGER PRIMARY KEY AUTOINCREMENT, farmer_id INTEGER NOT NULL, category_id INTEGER, product_name TEXT NOT NULL, description TEXT, price REAL NOT NULL CHECK(price >= 0), quantity_available REAL NOT NULL CHECK(quantity_available >= 0), unit TEXT NOT NULL, harvest_date TEXT, product_image TEXT, product_status TEXT DEFAULT 'AVAILABLE' CHECK(product_status IN ('AVAILABLE','SOLD_OUT','INACTIVE')), created_at TEXT DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY(farmer_id) REFERENCES farmers(farmer_id), FOREIGN KEY(category_id) REFERENCES categories(category_id))",
            "CREATE TABLE orders (order_id INTEGER PRIMARY KEY AUTOINCREMENT, buyer_id INTEGER NOT NULL, farmer_id INTEGER NOT NULL, order_date TEXT DEFAULT CURRENT_TIMESTAMP, total_amount REAL NOT NULL DEFAULT 0, order_status TEXT DEFAULT 'PENDING' CHECK(order_status IN ('PENDING','CONFIRMED','READY','SHIPPED','DELIVERED','CANCELLED')), delivery_address TEXT NOT NULL, FOREIGN KEY(buyer_id) REFERENCES users(user_id), FOREIGN KEY(farmer_id) REFERENCES farmers(farmer_id))",
            "CREATE TABLE order_items (order_item_id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL, product_id INTEGER NOT NULL, quantity REAL NOT NULL CHECK(quantity > 0), unit_price REAL NOT NULL, subtotal REAL NOT NULL, FOREIGN KEY(order_id) REFERENCES orders(order_id), FOREIGN KEY(product_id) REFERENCES products(product_id))",
            "CREATE TABLE deliveries (delivery_id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL UNIQUE, delivery_status TEXT DEFAULT 'PENDING', expected_date TEXT, delivered_at TEXT, FOREIGN KEY(order_id) REFERENCES orders(order_id))",
            "CREATE TABLE payments (payment_id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL UNIQUE, amount REAL NOT NULL, payment_method TEXT DEFAULT 'CASH', payment_status TEXT DEFAULT 'UNPAID' CHECK(payment_status IN ('UNPAID','PAID','REFUNDED')), payment_date TEXT, FOREIGN KEY(order_id) REFERENCES orders(order_id))"
        };
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement()) {
            for (String s : ddl) {
                st.execute(s);
            }
            st.executeUpdate("INSERT INTO categories(category_name, description) VALUES ('Vegetables', 'Fresh veg'), ('Grains', 'Staple grains')");
        }
    }

    private static void testForeignKeysEnabled() throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA foreign_keys")) {
            assertTrue(rs.next() && rs.getInt(1) == 1, "PRAGMA foreign_keys must be ON");
        }
        boolean fkFailed = false;
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate("INSERT INTO farmers(user_id, farm_name, location) VALUES (9999, 'Ghost', 'Nowhere')");
        } catch (SQLException expected) {
            fkFailed = true;
        }
        assertTrue(fkFailed, "Foreign key violation should throw SQLException");
    }

    private static void testPasswordHashing() {
        String h1 = PasswordUtil.hashPassword("FarmPass2026");
        String h2 = PasswordUtil.hashPassword("FarmPass2026");
        assertTrue(h1.startsWith("pbkdf2$65536$"), "PBKDF2 prefix");
        assertTrue(!h1.equals(h2), "Unique random salt per hash");
        assertTrue(PasswordUtil.verifyPassword("FarmPass2026", h1), "Valid password matches");
        assertTrue(!PasswordUtil.verifyPassword("WrongPass123", h1), "Wrong password rejected");
    }

    private static void testValidationAndEscaping() {
        assertTrue(ValidationUtil.isValidEmail("farmer@geberehub.et"), "Valid email");
        assertTrue(!ValidationUtil.isValidEmail("not-an-email"), "Invalid email");
        assertTrue(ValidationUtil.isStrongPassword("Secret123"), "Strong password");
        assertTrue(!ValidationUtil.isStrongPassword("weak"), "Weak password rejected");
        assertEquals("&lt;script&gt;alert(1)&lt;&#x2F;script&gt;",
                HtmlUtil.escape("<script>alert(1)</script>"), "XSS escaped");
    }

    private static void testAdminSetupToken() {
        String token = AdminSetupManager.ensureSetupToken();
        assertTrue(token != null && token.length() >= 16, "Setup token generated");
        assertTrue(AdminSetupManager.verifySetupToken(token), "Valid token accepted");
        assertTrue(!AdminSetupManager.verifySetupToken("INVALID-TOKEN"), "Invalid token rejected");
    }

    private static void testRegistrationAndAuth() throws SQLException {
        UserDAO userDAO = new UserDAO();
        assertTrue(!userDAO.hasAnyAdmin(), "No admin initially");

        User admin = new User("System Admin", "admin@geberehub.et", PasswordUtil.hashPassword("AdminPass1"), "+251911000001", "ADMIN");
        admin.setAccountStatus("ACTIVE");
        userDAO.registerUser(admin);
        assertTrue(userDAO.hasAnyAdmin(), "Admin exists after registration");

        User buyer = new User("Addis Bistro", "buyer@geberehub.et", PasswordUtil.hashPassword("BuyerPass1"), "+251911000002", "BUYER");
        buyer.setAccountStatus("ACTIVE");
        int buyerId = userDAO.registerUser(buyer);
        assertTrue(buyerId > 0, "Buyer registered");

        boolean dupRejected = false;
        try {
            userDAO.registerUser(new User("Dup", "BUYER@geberehub.et", PasswordUtil.hashPassword("BuyerPass1"), "0911", "BUYER"));
        } catch (SQLException e) {
            dupRejected = true;
        }
        assertTrue(dupRejected, "Duplicate case-insensitive email rejected");

        User loggedIn = userDAO.login("buyer@geberehub.et", "BuyerPass1");
        assertTrue(loggedIn != null && "BUYER".equals(loggedIn.getRole()), "Buyer login succeeds");
        assertTrue(userDAO.login("buyer@geberehub.et", "WrongPass1") == null, "Wrong password fails login");

        User farmerUser = new User("Dawit Farm", "farmer@geberehub.et", PasswordUtil.hashPassword("FarmerPass1"), "+251911000003", "FARMER");
        Farmer farmer = new Farmer(0, "Green Valley", "Bishoftu", "Fresh organic produce");
        int farmerUserId = userDAO.registerFarmerAccount(farmerUser, farmer);
        assertTrue(farmerUserId > 0 && farmer.getFarmerId() > 0, "Transactional farmer registration succeeds");
    }

    private static void testFarmerVerificationAndProducts() throws SQLException {
        FarmerDAO farmerDAO = new FarmerDAO();
        ProductDAO productDAO = new ProductDAO();
        CategoryDAO categoryDAO = new CategoryDAO();

        List<Farmer> pending = farmerDAO.findAll("PENDING", null);
        assertEquals(1, pending.size(), "One pending farmer");
        Farmer farmer = pending.get(0);

        List<Category> cats = categoryDAO.findAll();
        assertEquals(2, cats.size(), "Two seeded categories");

        Product p = new Product(farmer.getFarmerId(), cats.get(0).getCategoryId(),
                "Roma Tomatoes", "Vine ripened tomatoes", 45.0, 100.0, "kg", "2026-12-28");
        int prodId = productDAO.addProduct(p);
        assertTrue(prodId > 0, "Product created");

        // Should NOT be publicly visible while farmer is PENDING
        assertEquals(0, productDAO.findAllAvailable().size(), "Unapproved farmer products hidden from marketplace");

        // Admin approves farmer
        assertTrue(farmerDAO.updateVerificationStatus(farmer.getFarmerId(), "APPROVED"), "Admin approves farmer");
        assertEquals(1, productDAO.findAllAvailable().size(), "Approved farmer product now visible");

        // Search and filter
        assertEquals(1, productDAO.searchProducts("Tomato", null).size(), "Search by keyword");
        assertEquals(0, productDAO.searchProducts("Coffee", null).size(), "Search non-matching keyword");
    }

    private static void testMultiImageGalleryAndProfiles() throws SQLException {
        UserDAO userDAO = new UserDAO();
        FarmerDAO farmerDAO = new FarmerDAO();
        ProductDAO productDAO = new ProductDAO();
        ProductImageDAO imageDAO = new ProductImageDAO();

        User buyer = userDAO.findByEmail("buyer@geberehub.et");
        assertTrue(userDAO.updateBuyerProfile(buyer.getUserId(), "Addis Bistro", "+251911000002",
                "RESTAURANT", "Addis Bistro PLC", "Bole Medhanialem"), "Update buyer profile fields");
        assertTrue(userDAO.updateProfileImage(buyer.getUserId(), "profiles/buyer_test.png"), "Update buyer logo");
        User reloadedBuyer = userDAO.findById(buyer.getUserId());
        assertEquals("RESTAURANT", reloadedBuyer.getBuyerType(), "Buyer type persisted");
        assertEquals("profiles/buyer_test.png", reloadedBuyer.getProfileImage(), "Buyer profile image persisted");

        Farmer farmer = farmerDAO.findAll("APPROVED", null).get(0);
        assertTrue(farmerDAO.updateFarmImage(farmer.getFarmerId(), "farms/farm_test.jpg"), "Update farm image");
        Farmer reloadedFarmer = farmerDAO.findByFarmerId(farmer.getFarmerId());
        assertEquals("farms/farm_test.jpg", reloadedFarmer.getFarmImage(), "Farm image persisted");

        Product product = productDAO.findByFarmerId(farmer.getFarmerId()).get(0);
        imageDAO.addImages(product.getProductId(), java.util.Arrays.asList("products/p1.jpg", "products/p2.png"));
        Product withGallery = productDAO.findById(product.getProductId());
        assertEquals(2, withGallery.getImages().size(), "Two product images persisted");
        assertEquals("products/p1.jpg", withGallery.getProductImage(), "Primary product_image synced");

        int secondImgId = withGallery.getImages().get(1).getImageId();
        assertTrue(imageDAO.setPrimaryImage(secondImgId, product.getProductId(), farmer.getFarmerId()), "Set second image primary");
        assertEquals("products/p2.png", productDAO.findById(product.getProductId()).getProductImage(), "Primary product_image updated");

        String deletedPath = imageDAO.deleteImage(secondImgId, product.getProductId(), farmer.getFarmerId());
        assertEquals("products/p2.png", deletedPath, "Deleted image path returned");
        assertEquals("products/p1.jpg", productDAO.findById(product.getProductId()).getProductImage(), "Primary fell back to remaining image");
    }

    private static void testPreOrderTransactionsAndStock() throws SQLException {
        UserDAO userDAO = new UserDAO();
        FarmerDAO farmerDAO = new FarmerDAO();
        ProductDAO productDAO = new ProductDAO();
        OrderDAO orderDAO = new OrderDAO();

        User buyer = userDAO.findByEmail("buyer@geberehub.et");
        Farmer farmer = farmerDAO.findAll("APPROVED", null).get(0);
        Product product = productDAO.findByFarmerId(farmer.getFarmerId()).get(0);

        // Attempt over-ordering (>100 kg)
        boolean overOrderBlocked = false;
        try {
            orderDAO.createOrder(buyer.getUserId(), product.getProductId(), 150.0, "Bole, Addis Ababa", "CASH");
        } catch (IllegalArgumentException e) {
            overOrderBlocked = true;
        }
        assertTrue(overOrderBlocked, "Ordering more than stock is blocked");

        // Valid pre-order of 30 kg at 45 ETB = 1350 ETB
        int orderId = orderDAO.createOrder(buyer.getUserId(), product.getProductId(), 30.0, "Bole, Addis Ababa", "MOBILE_MONEY", "Deliver before 10 AM");
        assertTrue(orderId > 0, "Pre-order created");

        Product afterOrder = productDAO.findById(product.getProductId());
        assertEquals(70.0, afterOrder.getQuantityAvailable(), "Stock deducted accurately");

        Order loaded = orderDAO.findById(orderId);
        assertEquals(1350.0, loaded.getTotalAmount(), "Server calculated total amount");
        assertEquals("Deliver before 10 AM", loaded.getOrderNotes(), "Order notes persisted");
        assertEquals("PENDING", loaded.getOrderStatus(), "Order starts PENDING");
        assertEquals("PENDING", loaded.getDelivery().getDeliveryStatus(), "Delivery starts PENDING");
        assertEquals("UNPAID", loaded.getPayment().getPaymentStatus(), "Payment starts UNPAID");
        assertEquals("MOBILE_MONEY", loaded.getPayment().getPaymentMethod(), "Payment method recorded");

        // Farmer lifecycle progression
        assertTrue(orderDAO.updateStatusByFarmer(orderId, farmer.getFarmerId(), "CONFIRMED", "2026-12-29"), "CONFIRMED");
        assertTrue(orderDAO.updateStatusByFarmer(orderId, farmer.getFarmerId(), "READY", null), "READY");
        assertTrue(orderDAO.updateStatusByFarmer(orderId, farmer.getFarmerId(), "SHIPPED", null), "SHIPPED");
        assertTrue(orderDAO.updateStatusByFarmer(orderId, farmer.getFarmerId(), "DELIVERED", null), "DELIVERED");
        assertTrue(orderDAO.updatePaymentStatusByFarmer(orderId, farmer.getFarmerId(), "PAID"), "Payment marked PAID");

        Order completed = orderDAO.findById(orderId);
        assertEquals("DELIVERED", completed.getOrderStatus(), "Final order status DELIVERED");
        assertEquals("DELIVERED", completed.getDelivery().getDeliveryStatus(), "Delivery status DELIVERED");
        assertEquals("PAID", completed.getPayment().getPaymentStatus(), "Payment status PAID");

        DashboardStats stats = orderDAO.getAdminStats();
        assertEquals(1, stats.getCompletedOrders(), "Completed orders stat = 1");
        assertEquals(1350.0, stats.getPaidRevenue(), "Paid revenue = 1350");
    }

    private static void testOrderCancellationAndRestoration() throws SQLException {
        UserDAO userDAO = new UserDAO();
        FarmerDAO farmerDAO = new FarmerDAO();
        ProductDAO productDAO = new ProductDAO();
        OrderDAO orderDAO = new OrderDAO();

        User buyer = userDAO.findByEmail("buyer@geberehub.et");
        Farmer farmer = farmerDAO.findAll("APPROVED", null).get(0);
        Product product = productDAO.findByFarmerId(farmer.getFarmerId()).get(0);

        // Order all remaining 70 kg -> product becomes SOLD_OUT
        int orderId = orderDAO.createOrder(buyer.getUserId(), product.getProductId(), 70.0, "Kazanchis, Addis", "CASH");
        Product soldOut = productDAO.findById(product.getProductId());
        assertEquals(0.0, soldOut.getQuantityAvailable(), "Stock down to 0");
        assertEquals("SOLD_OUT", soldOut.getProductStatus(), "Status transitions to SOLD_OUT");

        // Buyer cancels PENDING order -> stock restored to 70 and status back to AVAILABLE
        assertTrue(orderDAO.cancelOrderByBuyer(orderId, buyer.getUserId()), "Buyer cancels pending order");
        Product restored = productDAO.findById(product.getProductId());
        assertEquals(70.0, restored.getQuantityAvailable(), "Stock restored to 70");
        assertEquals("AVAILABLE", restored.getProductStatus(), "Status restored to AVAILABLE");
    }

    private static void testDemoDataPopulatorAndIdempotency() throws Exception {
        File demoDir = new File("demo-assets");
        assertTrue(demoDir.isDirectory(), "demo-assets directory exists");

        DemoDataPopulator.Summary s1 = DemoDataPopulator.populate(demoDir);
        assertEquals(3, s1.farmersCreated, "3 demo farmers created");
        assertEquals(3, s1.buyersCreated, "3 demo buyers created");
        assertEquals(12, s1.productsCreated, "12 demo products created");
        assertEquals(24, s1.imagesAdded, "24 demo product images copied");
        assertEquals(6, s1.ordersCreated, "6 demo orders created");

        // Second run must be strictly idempotent (zero duplicates)
        DemoDataPopulator.Summary s2 = DemoDataPopulator.populate(demoDir);
        assertEquals(0, s2.farmersCreated, "Idempotent: 0 farmers duplicated");
        assertEquals(0, s2.buyersCreated, "Idempotent: 0 buyers duplicated");
        assertEquals(0, s2.productsCreated, "Idempotent: 0 products duplicated");
        assertEquals(0, s2.ordersCreated, "Idempotent: 0 orders duplicated");

        // Verify HTML placeholder & uploaded URLs
        assertEquals("/ctx/assets/images/default-avatar.svg", HtmlUtil.profileImageUrl("/ctx", null), "Default avatar fallback");
        assertEquals("/ctx/assets/images/default-farm.svg", HtmlUtil.farmImageUrl("/ctx", null), "Default farm fallback");
        assertEquals("/ctx/uploads/profiles/a.png", HtmlUtil.profileImageUrl("/ctx", "profiles/a.png"), "Uploaded profile URL");

        // Verify copied upload files exist on disk
        File uploadRoot = DBConnection.getUploadRootDir();
        FarmerDAO farmerDAO = new FarmerDAO();
        UserDAO userDAO = new UserDAO();
        ProductDAO productDAO = new ProductDAO();

        User f1 = userDAO.findByEmail("abebe.demo@geberehub.test");
        assertTrue(f1 != null && f1.getProfileImage() != null && new File(uploadRoot, f1.getProfileImage()).exists(), "Farmer 1 profile image exists on disk");
        Farmer farmer1 = farmerDAO.findByUserId(f1.getUserId());
        assertTrue(farmer1 != null && farmer1.getFarmImage() != null && new File(uploadRoot, farmer1.getFarmImage()).exists(), "Farmer 1 farm image exists on disk");
        assertEquals(4, productDAO.findByFarmerId(farmer1.getFarmerId()).size(), "Farmer 1 has 4 products");
        int firstProdId = productDAO.findByFarmerId(farmer1.getFarmerId()).get(0).getProductId();
        assertEquals(2, productDAO.findById(firstProdId).getImages().size(), "Product has 2 gallery images");
    }
}
