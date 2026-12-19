# Geberehub — Local Farm-to-Table Supply Chain and Pre-Order Hub

Geberehub is a Java EE (Jakarta EE 10) web application built with **Java Servlets, JSP, JDBC, and SQLite** on **Apache Tomcat 10.1**. It connects verified local farmers directly with restaurants, retailers, and individual buyers through transparent harvest listings and pre-order reservations.

---

## 1. Project Overview

Agricultural producers often face post-harvest spoilage and fragmented market access, while restaurants, retailers, and households struggle to find reliable local supply with clear harvest schedules. **Geberehub** bridges this gap by enabling farmers to publish upcoming harvests (with quantity, measurement unit, price, and expected harvest date) and enabling buyers to reserve stock ahead of harvest and track fulfillment end-to-end.

## 2. Problem Statement

- Local farmers lack direct visibility to committed buyers prior to harvest.
- Buyers have difficulty discovering verified farms, comparing prices, and securing guaranteed quantities in advance.
- Supply coordination, delivery expectations, and payment tracking are frequently informal and error-prone.

## 3. Project Objectives

1. Provide a clean, responsive marketplace for browsing and searching local agricultural produce.
2. Enable farmers to register farm profiles, undergo administrator verification, and manage upcoming harvest listings.
3. Enable buyers to place atomic pre-orders with server-side stock validation, total calculation, and order tracking.
4. Provide administrators with platform-wide oversight of users, farmer approvals, categories, products, orders, deliveries, and payment records.
5. Enforce secure authentication, role-based authorization, input validation, and SQLite foreign-key integrity.

## 4. Functional Requirements

- **Public Visitor**: View homepage, featured produce, categories, search/filter marketplace, view product and farm details, and register as Buyer or Farmer.
- **Buyer**: Register/login, browse and filter produce, place pre-orders with delivery address and payment method, cancel `PENDING` orders (with automatic stock restoration), view order history, track delivery stages, and update profile/password.
- **Farmer**: Register with farm details (`PENDING` verification), wait for admin approval before publishing products, create/edit/deactivate/delete products with image upload, confirm/reject/prepare/ship/deliver incoming orders, update expected delivery dates, mark payments as paid, and manage farm profile.
- **Administrator**: Complete secure one-time initial admin bootstrap (`/admin-setup`), view platform statistics and reports, approve/reject farmer verification applications, suspend/reactivate user accounts, monitor/moderate products, manage categories, and monitor orders, deliveries, and payment statuses.

## 5. Non-Functional Requirements

- **Security**: PBKDF2WithHmacSHA256 password hashing (65,536 iterations + 16-byte random salt), session ID regeneration on login, per-session CSRF token validation, `AuthFilter` account-status re-verification, `RoleFilter` RBAC, HTML escaping (`HtmlUtil.escape`) against XSS, parameterized `PreparedStatement` queries, and magic-byte validation on image uploads.
- **Data Integrity**: `PRAGMA foreign_keys = ON` and `PRAGMA busy_timeout = 5000` on every SQLite connection; ACID transactions (`setAutoCommit(false)`) for farmer registration, pre-order stock deduction, and order cancellation/rejection stock restoration.
- **Usability & Responsiveness**: Responsive layout across desktop, tablet, and mobile viewports with accessible navigation and clear status badges.

## 6. System Architecture & 7. MVC Architecture

Geberehub follows a strict **MVC + DAO** layered architecture:

- **Model (`com.geberehub.model`)**: `User`, `Farmer`, `Category`, `Product`, `Order`, `OrderItem`, `Delivery`, `Payment`, `DashboardStats`.
- **View (`web/` & `web/WEB-INF/views/`)**: JSP views strictly separated from SQL; data is prepared by Servlets and rendered via `HtmlUtil` escaping.
- **Controller (`com.geberehub.controller`)**: Jakarta Servlets handling `GET`/`POST`, input validation, CSRF checks, PRG redirects, and view forwarding.
- **DAO (`com.geberehub.dao`)**: JDBC `PreparedStatement` operations and multi-table transactions.
- **Config (`com.geberehub.config`)**: `DBConnection` centralizing SQLite connection, foreign-key pragma, and upload directory configuration.
- **Filter (`com.geberehub.filter`)**: `SecurityHeadersFilter`, `AuthFilter`, `RoleFilter` ordered in `web/WEB-INF/web.xml`.
- **Util (`com.geberehub.util`)**: `PasswordUtil`, `ValidationUtil`, `HtmlUtil`, `CsrfUtil`, `FileUploadUtil`, `AdminSetupManager`, `AdminSetupCLI`.

## 8. Database Design & 9. Database Relationships

SQLite database path: `C:\Users\KALEAB\Documents\Farmhub\AdvproSql\farmhub.db` (overrideable via `-Dgeberehub.db.path=...` or `GEBEREHUB_DB_PATH` for testing).

Eight tables and their relationships:
1. `users` (`user_id` PK, `full_name`, `email` UNIQUE, `password_hash`, `phone`, `role`, `account_status`, `created_at`)
2. `farmers` (`farmer_id` PK, `user_id` FK -> `users.user_id` UNIQUE, `farm_name`, `location`, `description`, `verification_status`)
3. `categories` (`category_id` PK, `category_name` UNIQUE, `description`)
4. `products` (`product_id` PK, `farmer_id` FK -> `farmers.farmer_id`, `category_id` FK -> `categories.category_id`, `product_name`, `description`, `price`, `quantity_available`, `unit`, `harvest_date`, `product_image`, `product_status`, `created_at`)
5. `orders` (`order_id` PK, `buyer_id` FK -> `users.user_id`, `farmer_id` FK -> `farmers.farmer_id`, `order_date`, `total_amount`, `order_status`, `delivery_address`)
6. `order_items` (`order_item_id` PK, `order_id` FK -> `orders.order_id`, `product_id` FK -> `products.product_id`, `quantity`, `unit_price`, `subtotal`)
7. `deliveries` (`delivery_id` PK, `order_id` FK -> `orders.order_id` UNIQUE, `delivery_status`, `expected_date`, `delivered_at`)
8. `payments` (`payment_id` PK, `order_id` FK -> `orders.order_id` UNIQUE, `amount`, `payment_method`, `payment_status`, `payment_date`)

## 10. Use Cases & 11. User Workflows

- **Farmer Onboarding**: Register at `/register/farmer` -> profile saved as `PENDING` -> Admin approves at `/admin/farmers` -> Farmer adds products at `/farmer/products/add` -> listings appear in `/products`.
- **Pre-Order Lifecycle**: Buyer browses `/products` or `/buyer/products` -> views `/buyer/product?id=...` -> submits pre-order -> server validates stock, deducts quantity, creates `orders`, `order_items`, `deliveries`, `payments` (`PENDING` / `UNPAID`) -> Farmer progresses order `CONFIRMED` -> `READY` -> `SHIPPED` -> `DELIVERED` and updates payment `PAID`.
- **Cancellation**: Buyer can cancel `PENDING` orders (or Farmer can reject/cancel before shipment), automatically restoring `products.quantity_available` and `AVAILABLE` status.

## 12. Security Implementation

- **No hardcoded admin credentials**: When no `ADMIN` exists in `users`, visit `http://localhost:8080/admin-setup`.
  - If environment variable `GEBEREHUB_ADMIN_SETUP_KEY` is set, enter that value as the Setup Token.
  - Otherwise, `AdminSetupManager` generates a random one-time token and prints it to the **Apache Tomcat server console/log**.
  - Once the initial admin is created, `/admin-setup` permanently locks (`403 Forbidden`).
  - Alternatively, run `com.geberehub.util.AdminSetupCLI` locally.
- **Access Control**: `AuthFilter` verifies active session & live DB `account_status = 'ACTIVE'` on every `/admin/*`, `/farmer/*`, `/buyer/*` request; `RoleFilter` restricts each prefix to its corresponding role.
- **File Uploads**: `FileUploadUtil` enforces 5 MB max size, extension allow-list (`.jpg`, `.jpeg`, `.png`, `.gif`, `.webp`), magic-byte verification, UUID filenames, and safe storage in `C:\Users\KALEAB\Documents\Farmhub\uploads\products` served via `/uploads/*`.

## 13. Technologies Used

- Java (JDK 17+ compatible; NetBeans 32 project)
- Jakarta Servlet 6.0 / JSP (`jakarta.servlet.*`)
- Apache Tomcat 10.1.62
- SQLite + `sqlite-jdbc-3.55.0.0.jar`
- HTML5, CSS3, Vanilla JavaScript, local SVG category illustrations

## 14. Installation and Configuration

1. Open `C:\Users\KALEAB\Documents\NetBeansProjects\Geberehub` in NetBeans 32.
2. Confirm `sqlite-jdbc-3.55.0.0.jar` is linked in Project Properties -> Libraries and Apache Tomcat 10.1 is selected under Run.
3. Ensure `C:\Users\KALEAB\Documents\Farmhub\AdvproSql\farmhub.db` is initialized (visit `/setup-database` once if creating tables/indexes on a fresh database).

## 15. How to Run the Application

1. Right-click **Geberehub** in NetBeans and select **Clean and Build**, then **Run** (deploys to `http://localhost:8080/`).
2. Verify database connectivity at `http://localhost:8080/database-test` and ensure indexes/categories via `http://localhost:8080/setup-database`.
3. If no admin exists yet, visit `http://localhost:8080/admin-setup` and check the Tomcat output console for the one-time setup token (or set `GEBEREHUB_ADMIN_SETUP_KEY` beforehand).
4. Register a Farmer and a Buyer, approve the Farmer from the Admin dashboard, publish products, and test the full pre-order flow.

## 16. Testing Results

- **Automated Integration Test Suite** (`test/com/geberehub/GeberehubIntegrationTest.java`): Executed against an isolated temporary SQLite database (`build/test-farmhub.db`) — **52 assertions passed**, covering foreign key enforcement, PBKDF2 hashing, input validation & XSS escaping, one-time admin setup token verification, buyer & transactional farmer registration, duplicate email rejection, farmer approval gating public product visibility, server-side total calculation, over-order prevention, stock deduction, `SOLD_OUT` transition, full order lifecycle (`PENDING` -> `DELIVERED`), payment updates, and buyer order cancellation with stock restoration.
- **Full Project Build** (`ant -Djavac.source=17 -Djavac.target=17 clean dist`): Compiled all 50 Java source files and packaged `dist/Geberehub.war` with 0 errors.
- **Static JSP & Route Verification**: Verified balanced JSP/JSPF scriptlet tags, zero variable scope collisions across includes, and 100% matching `@WebServlet` URL mappings across all forms and links.
- **Manual/Live Tomcat Verification**: Live HTTP/browser walkthrough on `http://localhost:8080/` against the external `farmhub.db` should be executed in NetBeans/Tomcat 10.1 during deployment.

## 17. Limitations and Future Improvements

- Single-farmer-per-order schema preserved from the initial database design (multi-vendor cart splitting into per-farmer orders can be added in a future release).
- Payment integration records payment methods and settlement statuses (`UNPAID`, `PAID`, `REFUNDED`) for demonstration; real gateway webhooks (e.g., Telebirr / Chapa) can be integrated later.
- Email/SMS notifications on farmer approval and order status updates can be added as an asynchronous service.
