# Geberehub Database

**Geberehub – Local Farm-to-Table Supply Chain and Pre-Order Hub**
Adama Science and Technology University · Department of Software Engineering

## 1. Database Overview

This folder contains the database used by Geberehub, a web platform that connects local farmers with buyers and allows buyers to pre-order farm products. The database stores user accounts, farmer profiles, product listings, orders, deliveries, and payments.

## 2. Database Technology

The project uses **SQLite**, a lightweight, file-based relational database. SQLite requires no separate database server, which makes the project easy to set up, share, and run on any development machine. The Java backend uses it as the single data store for all application records.

## 3. Database File

| Item | Value |
|------|-------|
| File name | `farmhub.db` |
| Location | `Database/farmhub.db` |
| Format | SQLite 3 |

The file holds the complete schema (tables, constraints, and indexes) together with the stored data.

## 4. Database Structure

| Table | Purpose |
|-------|---------|
| `users` | Stores all accounts: full name, email, hashed password, phone, role (`ADMIN`, `FARMER`, `BUYER`), and account status (`ACTIVE`, `SUSPENDED`). |
| `farmers` | Stores farm profiles for users with the farmer role: farm name, location, description, and verification status (`PENDING`, `APPROVED`, `REJECTED`). |
| `categories` | Stores product categories (name and description). |
| `products` | Stores farm product listings: price, available quantity, unit, harvest date, image, and status (`AVAILABLE`, `SOLD_OUT`, `INACTIVE`). |
| `orders` | Stores buyer pre-orders: order date, total amount, delivery address, and order status (`PENDING`, `CONFIRMED`, `READY`, `SHIPPED`, `DELIVERED`, `CANCELLED`). |
| `order_items` | Stores the individual products in each order, with quantity, unit price, and subtotal. |
| `deliveries` | Tracks delivery status, expected date, and delivery time for an order. |
| `payments` | Tracks the payment amount, method (default `CASH`), status (`UNPAID`, `PAID`, `REFUNDED`), and date for an order. |

SQLite also maintains an internal table, `sqlite_sequence`, for auto-increment counters. It is not part of the application design.

## 5. Relationships

- `farmers.user_id` → `users.user_id` (one-to-one): each farmer profile belongs to exactly one user.
- `products.farmer_id` → `farmers.farmer_id` (many-to-one): a farmer can list many products.
- `products.category_id` → `categories.category_id` (many-to-one): each product belongs to one category.
- `orders.buyer_id` → `users.user_id` (many-to-one): a buyer can place many orders.
- `orders.farmer_id` → `farmers.farmer_id` (many-to-one): each order is fulfilled by one farmer.
- `order_items.order_id` → `orders.order_id` (many-to-one): an order contains one or more items.
- `order_items.product_id` → `products.product_id` (many-to-one): each item refers to one product.
- `deliveries.order_id` → `orders.order_id` (one-to-one): each order has at most one delivery record.
- `payments.order_id` → `orders.order_id` (one-to-one): each order has at most one payment record.

Indexes exist on `products(farmer_id)`, `products(category_id)`, `orders(buyer_id)`, and `orders(farmer_id)` to speed up common queries.

## 6. Database Connection

The Java backend (Jakarta Servlets and JSP) connects to the database through **JDBC** using the SQLite JDBC driver. A typical connection URL has the form:

```
jdbc:sqlite:<path-to-project>/Database/farmhub.db
```

All reads and writes from the servlets go through this connection.

## 7. Setup Instructions

1. Make sure `farmhub.db` is located in the `Database/` folder of the project.
2. Add the SQLite JDBC driver to the project's dependencies (for example, as a Maven dependency or a library JAR on the classpath).
3. Set the database path in the application's connection configuration so that it points to `Database/farmhub.db`.
4. Make sure the application has read and write permission on the file and on its folder, because SQLite needs to create temporary files when writing.
5. Start the application and confirm that it can read data, for example the list of categories.

## 8. Important Notes

- Do **not** rename or move `farmhub.db` without updating the connection path in the application configuration. Otherwise the application will fail to connect, or SQLite may create a new, empty database file.
- Foreign key enforcement in SQLite must be enabled per connection (`PRAGMA foreign_keys = ON;`) if the application relies on it.
- Passwords are stored only as hashes in `users.password_hash`. Never store plain-text passwords.
- Keep a backup copy of `farmhub.db` before making schema changes or testing with large amounts of data.
