package com.geberehub.controller;

import com.geberehub.config.DBConnection;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;

@WebServlet("/setup-database")
public class DatabaseSetupServlet extends HttpServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        response.setContentType("text/plain");

        String[] tables = {

            """
            CREATE TABLE IF NOT EXISTS users (
                user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                full_name TEXT NOT NULL,
                email TEXT NOT NULL UNIQUE,
                password_hash TEXT NOT NULL,
                phone TEXT,
                role TEXT NOT NULL
                    CHECK(role IN ('ADMIN','FARMER','BUYER')),
                account_status TEXT DEFAULT 'ACTIVE'
                    CHECK(account_status IN ('ACTIVE','SUSPENDED')),
                created_at TEXT DEFAULT CURRENT_TIMESTAMP
            )
            """,

            """
            CREATE TABLE IF NOT EXISTS farmers (
                farmer_id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL UNIQUE,
                farm_name TEXT NOT NULL,
                location TEXT NOT NULL,
                description TEXT,
                verification_status TEXT DEFAULT 'PENDING'
                    CHECK(verification_status IN
                    ('PENDING','APPROVED','REJECTED')),
                FOREIGN KEY(user_id) REFERENCES users(user_id)
            )
            """,

            """
            CREATE TABLE IF NOT EXISTS categories (
                category_id INTEGER PRIMARY KEY AUTOINCREMENT,
                category_name TEXT NOT NULL UNIQUE,
                description TEXT
            )
            """,

            """
            CREATE TABLE IF NOT EXISTS products (
                product_id INTEGER PRIMARY KEY AUTOINCREMENT,
                farmer_id INTEGER NOT NULL,
                category_id INTEGER,
                product_name TEXT NOT NULL,
                description TEXT,
                price REAL NOT NULL CHECK(price >= 0),
                quantity_available REAL NOT NULL
                    CHECK(quantity_available >= 0),
                unit TEXT NOT NULL,
                harvest_date TEXT,
                product_image TEXT,
                product_status TEXT DEFAULT 'AVAILABLE'
                    CHECK(product_status IN
                    ('AVAILABLE','SOLD_OUT','INACTIVE')),
                created_at TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY(farmer_id) REFERENCES farmers(farmer_id),
                FOREIGN KEY(category_id) REFERENCES categories(category_id)
            )
            """,

            """
            CREATE TABLE IF NOT EXISTS orders (
                order_id INTEGER PRIMARY KEY AUTOINCREMENT,
                buyer_id INTEGER NOT NULL,
                farmer_id INTEGER NOT NULL,
                order_date TEXT DEFAULT CURRENT_TIMESTAMP,
                total_amount REAL NOT NULL DEFAULT 0,
                order_status TEXT DEFAULT 'PENDING'
                    CHECK(order_status IN
                    ('PENDING','CONFIRMED','READY',
                     'SHIPPED','DELIVERED','CANCELLED')),
                delivery_address TEXT NOT NULL,
                FOREIGN KEY(buyer_id) REFERENCES users(user_id),
                FOREIGN KEY(farmer_id) REFERENCES farmers(farmer_id)
            )
            """,

            """
            CREATE TABLE IF NOT EXISTS order_items (
                order_item_id INTEGER PRIMARY KEY AUTOINCREMENT,
                order_id INTEGER NOT NULL,
                product_id INTEGER NOT NULL,
                quantity REAL NOT NULL CHECK(quantity > 0),
                unit_price REAL NOT NULL,
                subtotal REAL NOT NULL,
                FOREIGN KEY(order_id) REFERENCES orders(order_id),
                FOREIGN KEY(product_id) REFERENCES products(product_id)
            )
            """,

            """
            CREATE TABLE IF NOT EXISTS deliveries (
                delivery_id INTEGER PRIMARY KEY AUTOINCREMENT,
                order_id INTEGER NOT NULL UNIQUE,
                delivery_status TEXT DEFAULT 'PENDING',
                expected_date TEXT,
                delivered_at TEXT,
                FOREIGN KEY(order_id) REFERENCES orders(order_id)
            )
            """,

            """
            CREATE TABLE IF NOT EXISTS payments (
                payment_id INTEGER PRIMARY KEY AUTOINCREMENT,
                order_id INTEGER NOT NULL UNIQUE,
                amount REAL NOT NULL,
                payment_method TEXT DEFAULT 'CASH',
                payment_status TEXT DEFAULT 'UNPAID'
                    CHECK(payment_status IN
                    ('UNPAID','PAID','REFUNDED')),
                payment_date TEXT,
                FOREIGN KEY(order_id) REFERENCES orders(order_id)
            )
            """,

            """
            CREATE TABLE IF NOT EXISTS product_images (
                image_id INTEGER PRIMARY KEY AUTOINCREMENT,
                product_id INTEGER NOT NULL,
                image_path TEXT NOT NULL,
                is_primary INTEGER NOT NULL DEFAULT 0,
                display_order INTEGER NOT NULL DEFAULT 0,
                created_at TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY(product_id) REFERENCES products(product_id) ON DELETE CASCADE
            )
            """
        };

        String[][] categories = {
            {"Vegetables", "Fresh seasonal greens, tomatoes, onions, potatoes, and root crops."},
            {"Fruits", "Orchard and tropical produce including avocados, mangoes, bananas, and citrus."},
            {"Grains", "Teff, wheat, barley, maize, sorghum, and other staple cereals."},
            {"Dairy", "Fresh milk, butter, cottage cheese, and fermented dairy products."},
            {"Poultry", "Farm-fresh eggs and ethically raised poultry products."},
            {"Legumes", "Chickpeas, lentils, fava beans, haricot beans, and field peas."}
        };

        String[] indexes = {
            "CREATE INDEX IF NOT EXISTS idx_users_role_status ON users(role, account_status)",
            "CREATE INDEX IF NOT EXISTS idx_farmers_status ON farmers(verification_status)",
            "CREATE INDEX IF NOT EXISTS idx_products_farmer ON products(farmer_id)",
            "CREATE INDEX IF NOT EXISTS idx_products_category ON products(category_id)",
            "CREATE INDEX IF NOT EXISTS idx_products_status ON products(product_status)",
            "CREATE INDEX IF NOT EXISTS idx_orders_buyer ON orders(buyer_id)",
            "CREATE INDEX IF NOT EXISTS idx_orders_farmer ON orders(farmer_id)",
            "CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(order_status)",
            "CREATE INDEX IF NOT EXISTS idx_order_items_order ON order_items(order_id)",
            "CREATE INDEX IF NOT EXISTS idx_product_images_product ON product_images(product_id)"
        };

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement()) {

            for (String sql : tables) {
                statement.execute(sql);
            }

            for (String idxSql : indexes) {
                statement.execute(idxSql);
            }

            try (PreparedStatement insertCat = connection.prepareStatement(
                    "INSERT OR IGNORE INTO categories(category_name, description) VALUES (?, ?)");
                 PreparedStatement updateDesc = connection.prepareStatement(
                    "UPDATE categories SET description = ? WHERE category_name = ? AND (description IS NULL OR TRIM(description) = '')")) {
                for (String[] category : categories) {
                    insertCat.setString(1, category[0]);
                    insertCat.setString(2, category[1]);
                    insertCat.executeUpdate();

                    updateDesc.setString(1, category[1]);
                    updateDesc.setString(2, category[0]);
                    updateDesc.executeUpdate();
                }
            }

            response.getWriter().println(
                "Geberehub database tables, indexes, and categories verified successfully!"
            );

        } catch (Exception e) {

            response.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );

            response.getWriter().println(
                "Database setup failed. Check server logs for details."
            );

            e.printStackTrace();
        }
    }
}