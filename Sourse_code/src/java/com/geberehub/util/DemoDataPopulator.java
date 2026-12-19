package com.geberehub.util;

import com.geberehub.config.DBConnection;
import com.geberehub.dao.CategoryDAO;
import com.geberehub.dao.FarmerDAO;
import com.geberehub.dao.OrderDAO;
import com.geberehub.dao.ProductDAO;
import com.geberehub.dao.ProductImageDAO;
import com.geberehub.dao.UserDAO;
import com.geberehub.model.Category;
import com.geberehub.model.Farmer;
import com.geberehub.model.Product;
import com.geberehub.model.User;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Repeatable, idempotent demo data populator using the application's DAO,
 * hashing, validation, and transactional order services.
 * Never overwrites or duplicates existing records.
 */
public final class DemoDataPopulator {

    private static final String DEFAULT_DEMO_ASSETS_DIR =
            "C:\\Users\\KALEAB\\Documents\\NetBeansProjects\\Geberehub\\demo-assets";

    private DemoDataPopulator() {
    }

    public static void main(String[] args) throws Exception {
        File assetsDir = resolveDemoAssetsDir(null);
        Summary s = populate(assetsDir);
        System.out.println("DemoDataPopulator complete: farmers=" + s.farmersCreated
                + ", buyers=" + s.buyersCreated
                + ", products=" + s.productsCreated
                + ", images=" + s.imagesAdded
                + ", orders=" + s.ordersCreated);
    }

    public static File resolveDemoAssetsDir(String fallbackPath) {
        String prop = System.getProperty("geberehub.demo.assets.dir");
        if (prop != null && !prop.trim().isEmpty()) {
            File f = new File(prop.trim());
            if (f.isDirectory()) return f;
        }
        if (fallbackPath != null && !fallbackPath.trim().isEmpty()) {
            File f = new File(fallbackPath.trim());
            if (f.isDirectory()) return f;
        }
        File def = new File(DEFAULT_DEMO_ASSETS_DIR);
        if (def.isDirectory()) return def;
        return new File("demo-assets");
    }

    public static Summary populate(File demoAssetsDir) throws SQLException, IOException {
        Summary summary = new Summary();
        UserDAO userDAO = new UserDAO();
        FarmerDAO farmerDAO = new FarmerDAO();
        CategoryDAO categoryDAO = new CategoryDAO();
        ProductDAO productDAO = new ProductDAO();
        ProductImageDAO productImageDAO = new ProductImageDAO();
        OrderDAO orderDAO = new OrderDAO();

        ensureCategories(categoryDAO);
        Map<String, Integer> categoryMap = new HashMap<>();
        for (Category c : categoryDAO.findAll()) {
            categoryMap.put(c.getCategoryName().trim().toLowerCase(), c.getCategoryId());
        }

        // 1. Three Fictional Farmers
        FarmerSpec[] farmerSpecs = {
            new FarmerSpec("abebe.demo@geberehub.test", "FarmerDemo#1", "Abebe Dinku (Demo)", "+251911200101",
                "Rift Valley Fresh Farm", "Bishoftu, Oromia",
                "Demo testing farm specializing in irrigated vegetables and tropical orchard fruits.",
                "profiles/farmer_abebe.png", "farms/farm_rift_valley.jpg"),
            new FarmerSpec("tigist.demo@geberehub.test", "FarmerDemo#2", "Tigist Bekele (Demo)", "+251911200102",
                "Menagesha Highland Harvest", "Holeta, Oromia",
                "Demo testing highland farm producing white magna teff, food barley, and legumes.",
                "profiles/farmer_tigist.jpg", "farms/farm_menagesha_highland.png"),
            new FarmerSpec("samuel.demo@geberehub.test", "FarmerDemo#3", "Samuel Girma (Demo)", "+251911200103",
                "Awash Sun Orchard & Dairy", "Adama, Oromia",
                "Demo testing mixed orchard, free-range poultry, and artisanal dairy farm.",
                "profiles/farmer_samuel.png", "farms/farm_awash_orchard.jpg")
        };

        Map<String, Farmer> farmersByEmail = new HashMap<>();
        for (FarmerSpec spec : farmerSpecs) {
            User existingUser = userDAO.findByEmail(spec.email);
            Farmer farmer;
            if (existingUser == null) {
                User u = new User(spec.fullName, spec.email, PasswordUtil.hashPassword(spec.password), spec.phone, "FARMER");
                u.setAccountStatus("ACTIVE");
                Farmer f = new Farmer(0, spec.farmName, spec.location, spec.description);
                int userId = userDAO.registerFarmerAccount(u, f);
                farmerDAO.updateVerificationStatus(f.getFarmerId(), "APPROVED");
                String profPath = copyDemoAsset(demoAssetsDir, spec.profileAsset, "profiles", "farmer");
                if (profPath != null) {
                    userDAO.updateProfileImage(userId, profPath);
                }
                String farmPath = copyDemoAsset(demoAssetsDir, spec.farmAsset, "farms", "farm");
                if (farmPath != null) {
                    farmerDAO.updateFarmImage(f.getFarmerId(), farmPath);
                }
                farmer = farmerDAO.findByUserId(userId);
                summary.farmersCreated++;
            } else {
                farmer = farmerDAO.findByUserId(existingUser.getUserId());
                if (farmer != null && !"APPROVED".equals(farmer.getVerificationStatus())) {
                    farmerDAO.updateVerificationStatus(farmer.getFarmerId(), "APPROVED");
                }
                if (existingUser.getProfileImage() == null) {
                    String profPath = copyDemoAsset(demoAssetsDir, spec.profileAsset, "profiles", "farmer");
                    if (profPath != null) userDAO.updateProfileImage(existingUser.getUserId(), profPath);
                }
                if (farmer != null && farmer.getFarmImage() == null) {
                    String farmPath = copyDemoAsset(demoAssetsDir, spec.farmAsset, "farms", "farm");
                    if (farmPath != null) farmerDAO.updateFarmImage(farmer.getFarmerId(), farmPath);
                }
            }
            if (farmer != null) {
                farmersByEmail.put(spec.email, farmer);
            }
        }

        // 2. Three Fictional Buyers
        BuyerSpec[] buyerSpecs = {
            new BuyerSpec("addistable.demo@geberehub.test", "BuyerDemo#1", "Dawit Mekonnen (Demo)", "+251922300201",
                "RESTAURANT", "Addis Table Bistro (Demo)", "Bole Medhanialem, Near Edna Mall, Addis Ababa",
                "profiles/buyer_addis_table.png"),
            new BuyerSpec("greenbasket.demo@geberehub.test", "BuyerDemo#2", "Selamawit Tesfaye (Demo)", "+251922300202",
                "RETAILER", "Green Basket Market (Demo)", "Kazanchis, Tito Street, Addis Ababa",
                "profiles/buyer_green_basket.jpg"),
            new BuyerSpec("hana.demo@geberehub.test", "BuyerDemo#3", "Hana Mulugeta (Demo)", "+251922300203",
                "INDIVIDUAL", null, "CMC Michael, Block 14, Addis Ababa",
                "profiles/buyer_hana.png")
        };

        Map<String, User> buyersByEmail = new HashMap<>();
        for (BuyerSpec spec : buyerSpecs) {
            User buyer = userDAO.findByEmail(spec.email);
            if (buyer == null) {
                User u = new User(spec.fullName, spec.email, PasswordUtil.hashPassword(spec.password), spec.phone, "BUYER");
                u.setAccountStatus("ACTIVE");
                u.setBuyerType(spec.buyerType);
                u.setBusinessName(spec.businessName);
                u.setAddress(spec.address);
                int uid = userDAO.registerUser(u);
                String logoPath = copyDemoAsset(demoAssetsDir, spec.logoAsset, "profiles", "buyer");
                if (logoPath != null) {
                    userDAO.updateProfileImage(uid, logoPath);
                }
                buyer = userDAO.findById(uid);
                summary.buyersCreated++;
            } else if (buyer.getProfileImage() == null) {
                String logoPath = copyDemoAsset(demoAssetsDir, spec.logoAsset, "profiles", "buyer");
                if (logoPath != null) userDAO.updateProfileImage(buyer.getUserId(), logoPath);
            }
            buyersByEmail.put(spec.email, buyer);
        }

        // 3. Twelve Products across all 6 categories (4 per farmer, 2 gallery images each)
        ProductSpec[] productSpecs = {
            new ProductSpec("abebe.demo@geberehub.test", "Organic Roma Tomatoes", "vegetables",
                "Vine-ripened heirloom Roma tomatoes grown in drip-irrigated Bishoftu greenhouses.",
                55.0, 250.0, "kg", "2027-01-12", "products/roma_tomatoes_1.jpg", "products/roma_tomatoes_2.png"),
            new ProductSpec("abebe.demo@geberehub.test", "Bishoftu Red Onions", "vegetables",
                "Aromatic cured red shallots ideal for restaurants and household kitchens.",
                48.0, 320.0, "kg", "2027-01-18", "products/red_onions_1.jpg", "products/red_onions_2.png"),
            new ProductSpec("abebe.demo@geberehub.test", "Hass Avocados", "fruits",
                "Creamy high-oil Hass avocados hand-picked at optimal maturity.",
                95.0, 180.0, "kg", "2027-01-20", "products/hass_avocados_1.jpg", "products/hass_avocados_2.png"),
            new ProductSpec("abebe.demo@geberehub.test", "Golden Keitt Mangoes", "fruits",
                "Sweet fiberless sun-ripened Rift Valley mangoes packed in ventilated crates.",
                780.0, 90.0, "crate", "2027-01-25", "products/mango_golden_1.jpg", "products/mango_golden_2.png"),

            new ProductSpec("tigist.demo@geberehub.test", "White Magna Teff", "grains",
                "Stone-cleaned premium highland white magna teff harvested in Holeta.",
                9800.0, 35.0, "quintal", "2027-01-15", "products/magna_teff_1.jpg", "products/magna_teff_2.png"),
            new ProductSpec("tigist.demo@geberehub.test", "Highland Food Barley", "grains",
                "Nutritious hulled highland barley suitable for kolo, besobela, and traditional bread.",
                5400.0, 42.0, "quintal", "2027-01-22", "products/highland_barley_1.jpg", "products/highland_barley_2.png"),
            new ProductSpec("tigist.demo@geberehub.test", "Split Red Lentils", "legumes",
                "Clean split red lentils (misir) sorted for rapid cooking and rich flavor.",
                135.0, 210.0, "kg", "2027-01-14", "products/red_lentils_1.jpg", "products/red_lentils_2.png"),
            new ProductSpec("tigist.demo@geberehub.test", "Kabuli Chickpeas", "legumes",
                "Large cream-colored chickpeas dried naturally on highland threshing floors.",
                110.0, 260.0, "kg", "2027-01-28", "products/kabuli_chickpeas_1.jpg", "products/kabuli_chickpeas_2.png"),

            new ProductSpec("samuel.demo@geberehub.test", "Raw Highland Cow Milk", "dairy",
                "Chilled morning-milked whole cow milk transported in sanitized stainless cans.",
                85.0, 160.0, "liter", "2027-01-05", "products/fresh_milk_1.jpg", "products/fresh_milk_2.png"),
            new ProductSpec("samuel.demo@geberehub.test", "Artisanal Farm Butter", "dairy",
                "Freshly churned unsalted cultured farm butter packed in food-grade tubs.",
                720.0, 65.0, "kg", "2027-01-08", "products/spiced_butter_1.jpg", "products/spiced_butter_2.png"),
            new ProductSpec("samuel.demo@geberehub.test", "Free-Range Brown Eggs", "poultry",
                "Rich-yolk pasture-fed hen eggs packed 30 eggs per reinforced crate tray.",
                420.0, 110.0, "crate", "2027-01-06", "products/free_range_eggs_1.jpg", "products/free_range_eggs_2.png"),
            new ProductSpec("samuel.demo@geberehub.test", "Pasture-Raised Poultry", "poultry",
                "Ethically raised whole dressed chicken chilled immediately after processing.",
                580.0, 75.0, "piece", "2027-01-10", "products/broiler_chicken_1.jpg", "products/broiler_chicken_2.png")
        };

        Map<String, Product> productsByName = new HashMap<>();
        for (ProductSpec ps : productSpecs) {
            Farmer farmer = farmersByEmail.get(ps.farmerEmail);
            Integer catId = categoryMap.get(ps.categoryKey);
            if (farmer == null || catId == null) {
                continue;
            }
            Product existing = findFarmerProductByName(productDAO, farmer.getFarmerId(), ps.name);
            if (existing == null) {
                List<String> savedImgs = new ArrayList<>();
                String img1 = copyDemoAsset(demoAssetsDir, ps.img1, "products", "prod");
                String img2 = copyDemoAsset(demoAssetsDir, ps.img2, "products", "prod");
                if (img1 != null) savedImgs.add(img1);
                if (img2 != null) savedImgs.add(img2);

                Product p = new Product(farmer.getFarmerId(), catId, ps.name, ps.description,
                        ps.price, ps.qty, ps.unit, ps.harvestDate);
                if (!savedImgs.isEmpty()) {
                    p.setProductImage(savedImgs.get(0));
                }
                int pid = productDAO.addProduct(p);
                if (pid > 0 && !savedImgs.isEmpty()) {
                    productImageDAO.addImages(pid, savedImgs);
                }
                existing = productDAO.findById(pid);
                summary.productsCreated++;
                summary.imagesAdded += savedImgs.size();
            }
            if (existing != null) {
                productsByName.put(ps.name, existing);
            }
        }

        // 4. Six Realistic Pre-Orders across the 3 buyers
        OrderSpec[] orderSpecs = {
            new OrderSpec("addistable.demo@geberehub.test", "abebe.demo@geberehub.test", "Organic Roma Tomatoes", 25.0,
                "MOBILE_MONEY", "Addis Table Bistro, Bole Medhanialem, Addis Ababa",
                "[DEMO-ORD-1] Morning kitchen delivery before 9:00 AM",
                new String[]{"CONFIRMED", "READY", "SHIPPED", "DELIVERED"}, true, false),
            new OrderSpec("addistable.demo@geberehub.test", "tigist.demo@geberehub.test", "White Magna Teff", 2.0,
                "BANK_TRANSFER", "Addis Table Bistro Dry Store, Bole, Addis Ababa",
                "[DEMO-ORD-2] Packed in 50kg moisture-proof sacks",
                new String[]{"CONFIRMED"}, false, false),
            new OrderSpec("greenbasket.demo@geberehub.test", "abebe.demo@geberehub.test", "Hass Avocados", 30.0,
                "MOBILE_MONEY", "Green Basket Market, Kazanchis, Addis Ababa",
                "[DEMO-ORD-3] Select firm green fruits for shelf display",
                new String[]{"CONFIRMED", "READY"}, false, false),
            new OrderSpec("greenbasket.demo@geberehub.test", "samuel.demo@geberehub.test", "Free-Range Brown Eggs", 15.0,
                "CASH", "Green Basket Receiving Bay, Kazanchis, Addis Ababa",
                "[DEMO-ORD-4] Deliver in reinforced egg crates",
                new String[]{"CONFIRMED", "READY", "SHIPPED"}, true, false),
            new OrderSpec("hana.demo@geberehub.test", "samuel.demo@geberehub.test", "Raw Highland Cow Milk", 6.0,
                "CASH", "CMC Michael, Block 14, Apt 204, Addis Ababa",
                "[DEMO-ORD-5] Call upon arrival at Block 14 gate",
                new String[]{}, false, false),
            new OrderSpec("hana.demo@geberehub.test", "tigist.demo@geberehub.test", "Split Red Lentils", 5.0,
                "CASH", "CMC Michael, Block 14, Apt 204, Addis Ababa",
                "[DEMO-ORD-6] Cancelled pre-order demonstration",
                new String[]{}, false, true)
        };

        for (OrderSpec os : orderSpecs) {
            if (orderWithNotesExists(os.notes)) {
                continue;
            }
            User buyer = buyersByEmail.get(os.buyerEmail);
            Farmer farmer = farmersByEmail.get(os.farmerEmail);
            Product product = productsByName.get(os.productName);
            if (buyer == null || farmer == null || product == null) {
                continue;
            }
            int orderId = orderDAO.createOrder(buyer.getUserId(), product.getProductId(),
                    os.qty, os.address, os.paymentMethod, os.notes);
            summary.ordersCreated++;

            if (os.cancelByBuyer) {
                orderDAO.cancelOrderByBuyer(orderId, buyer.getUserId());
            } else {
                for (String st : os.flow) {
                    orderDAO.updateStatusByFarmer(orderId, farmer.getFarmerId(), st, "2027-01-16");
                }
                if (os.markPaid) {
                    orderDAO.updatePaymentStatusByFarmer(orderId, farmer.getFarmerId(), "PAID");
                }
            }
        }

        return summary;
    }

    private static void ensureCategories(CategoryDAO categoryDAO) throws SQLException {
        String[][] defaults = {
            {"Vegetables", "Fresh seasonal greens, tomatoes, onions, potatoes, and root crops."},
            {"Fruits", "Orchard and tropical produce including avocados, mangoes, bananas, and citrus."},
            {"Grains", "Teff, wheat, barley, maize, sorghum, and other staple cereals."},
            {"Dairy", "Fresh milk, butter, cottage cheese, and fermented dairy products."},
            {"Poultry", "Farm-fresh eggs and ethically raised poultry products."},
            {"Legumes", "Chickpeas, lentils, fava beans, haricot beans, and field peas."}
        };
        Map<String, Category> existing = new HashMap<>();
        for (Category c : categoryDAO.findAll()) {
            existing.put(c.getCategoryName().trim().toLowerCase(), c);
        }
        for (String[] row : defaults) {
            if (!existing.containsKey(row[0].toLowerCase())) {
                categoryDAO.addCategory(new Category(row[0], row[1]));
            }
        }
    }

    private static Product findFarmerProductByName(ProductDAO productDAO, int farmerId, String name) throws SQLException {
        for (Product p : productDAO.findByFarmerId(farmerId)) {
            if (name.equalsIgnoreCase(p.getProductName())) {
                return p;
            }
        }
        return null;
    }

    private static boolean orderWithNotesExists(String notes) throws SQLException {
        String sql = "SELECT 1 FROM orders WHERE order_notes = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, notes);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static String copyDemoAsset(File demoAssetsDir, String assetRelPath, String targetSubdir, String prefix)
            throws IOException {
        if (demoAssetsDir == null || assetRelPath == null) {
            return null;
        }
        File src = new File(demoAssetsDir, assetRelPath);
        if (!src.exists() || !src.isFile()) {
            return null;
        }
        String lower = src.getName().toLowerCase();
        String ext = lower.endsWith(".png") ? ".png" : (lower.endsWith(".webp") ? ".webp" : ".jpg");
        String fileName = prefix + "_" + UUID.randomUUID().toString().replace("-", "") + ext;
        File targetDir = DBConnection.getUploadSubDir(targetSubdir);
        File dest = new File(targetDir, fileName);
        Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return targetSubdir + "/" + fileName;
    }

    public static class Summary {
        public int farmersCreated;
        public int buyersCreated;
        public int productsCreated;
        public int imagesAdded;
        public int ordersCreated;
    }

    private static class FarmerSpec {
        final String email, password, fullName, phone, farmName, location, description, profileAsset, farmAsset;
        FarmerSpec(String email, String password, String fullName, String phone,
                   String farmName, String location, String description, String profileAsset, String farmAsset) {
            this.email = email; this.password = password; this.fullName = fullName; this.phone = phone;
            this.farmName = farmName; this.location = location; this.description = description;
            this.profileAsset = profileAsset; this.farmAsset = farmAsset;
        }
    }

    private static class BuyerSpec {
        final String email, password, fullName, phone, buyerType, businessName, address, logoAsset;
        BuyerSpec(String email, String password, String fullName, String phone,
                  String buyerType, String businessName, String address, String logoAsset) {
            this.email = email; this.password = password; this.fullName = fullName; this.phone = phone;
            this.buyerType = buyerType; this.businessName = businessName; this.address = address; this.logoAsset = logoAsset;
        }
    }

    private static class ProductSpec {
        final String farmerEmail, name, categoryKey, description, unit, harvestDate, img1, img2;
        final double price, qty;
        ProductSpec(String farmerEmail, String name, String categoryKey, String description,
                    double price, double qty, String unit, String harvestDate, String img1, String img2) {
            this.farmerEmail = farmerEmail; this.name = name; this.categoryKey = categoryKey;
            this.description = description; this.price = price; this.qty = qty;
            this.unit = unit; this.harvestDate = harvestDate; this.img1 = img1; this.img2 = img2;
        }
    }

    private static class OrderSpec {
        final String buyerEmail, farmerEmail, productName, paymentMethod, address, notes;
        final double qty;
        final String[] flow;
        final boolean markPaid, cancelByBuyer;
        OrderSpec(String buyerEmail, String farmerEmail, String productName, double qty,
                  String paymentMethod, String address, String notes,
                  String[] flow, boolean markPaid, boolean cancelByBuyer) {
            this.buyerEmail = buyerEmail; this.farmerEmail = farmerEmail; this.productName = productName;
            this.qty = qty; this.paymentMethod = paymentMethod; this.address = address; this.notes = notes;
            this.flow = flow; this.markPaid = markPaid; this.cancelByBuyer = cancelByBuyer;
        }
    }
}
