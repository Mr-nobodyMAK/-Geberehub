# Geberehub

**Local Farm-to-Table Supply Chain and Pre-Order Hub**

Adama Science and Technology University · Department of Software Engineering · Advanced Programming Project

Geberehub is a Java web application that connects verified local farmers directly with restaurants, retailers, and individual buyers. Farmers publish upcoming harvests (quantity, unit, price, expected harvest date), and buyers reserve stock ahead of harvest and track each order through delivery and payment.

---

## Table of Contents

1. [Features](#features)
2. [Technology Stack](#technology-stack)
3. [Architecture](#architecture)
4. [Project Structure](#project-structure)
5. [Database](#database)
6. [Getting Started](#getting-started)
7. [Configuration](#configuration)
8. [First Run: Admin Setup](#first-run-admin-setup)
9. [Typical Workflow](#typical-workflow)
10. [Security](#security)
11. [Testing](#testing)
12. [Documentation and Diagrams](#documentation-and-diagrams)
13. [Limitations and Future Work](#limitations-and-future-work)
14. [Team](#team)

---

## Features

The system has three user roles.

**Administrator**
- One-time secure admin bootstrap (`/admin-setup`)
- Dashboard with platform statistics and reports
- Approve or reject farmer verification applications
- Suspend and reactivate user accounts
- Manage categories and moderate products
- Monitor orders, deliveries, and payments

**Farmer**
- Register a farm profile (starts as `PENDING` until approved by an admin)
- Create, edit, deactivate, and delete product listings with image upload
- Confirm, reject, prepare, ship, and deliver incoming orders
- Update expected delivery dates and mark payments as paid

**Buyer**
- Register, log in, and manage a profile
- Browse, search, and filter produce; view product and farm details
- Place pre-orders with a delivery address and payment method
- Cancel `PENDING` orders (stock is restored automatically)
- View order history and track delivery status

**Public visitors** can browse the marketplace and register as a Buyer or Farmer.

## Technology Stack

| Layer | Technology |
|-------|------------|
| Language | Java |
| Web | Jakarta Servlet 6.0, JSP, HTML5, CSS3, vanilla JavaScript |
| Server | Apache Tomcat 10.1 |
| Database | SQLite via JDBC (`sqlite-jdbc`) |
| IDE / build | NetBeans (Ant-based web project) |
| Pattern | MVC with the DAO pattern |

## Architecture

Geberehub follows a layered **MVC + DAO** design.

| Package | Responsibility |
|---------|----------------|
| `com.geberehub.model` | Entity classes (`User`, `Farmer`, `Category`, `Product`, `Order`, `OrderItem`, `Delivery`, `Payment`, `ProductImage`, `DashboardStats`) |
| `com.geberehub.controller` | Servlets handling requests, validation, CSRF checks, and forwarding to views |
| `com.geberehub.dao` | JDBC data access using `PreparedStatement` and transactions |
| `com.geberehub.filter` | `SecurityHeadersFilter`, `AuthFilter`, `RoleFilter` |
| `com.geberehub.config` | `DBConnection` (database and upload path configuration) |
| `com.geberehub.util` | Password hashing, validation, HTML escaping, CSRF, file upload, admin setup, demo data |
| `web/WEB-INF/views` | JSP views, kept separate from SQL |

## Project Structure

```
Geberehub/
├── README.md
├── .gitignore
├── Database/            SQLite database (farmhub.db) and its notes
├── Diagrams/            Architecture, ER, DFD, use case, sequence, and activity diagrams (PNG)
├── Documentation/       Project documentation (DOCX and PDF)
└── Source_Code/         NetBeans web project
    ├── src/java/        Java source (model, controller, dao, filter, config, util)
    ├── web/             JSP pages, CSS, JavaScript, images, web.xml
    ├── test/            Integration test suite
    ├── demo-assets/     Placeholder images used by the demo data
    ├── nbproject/       NetBeans project configuration
    └── build.xml
```

## Database

Geberehub uses a single SQLite file, `Database/farmhub.db`, with eight tables:

`users`, `farmers`, `categories`, `products`, `orders`, `order_items`, `deliveries`, `payments`

Main relationships:
- `farmers.user_id` → `users.user_id` (one-to-one)
- `products.farmer_id` → `farmers.farmer_id`, `products.category_id` → `categories.category_id`
- `orders.buyer_id` → `users.user_id`, `orders.farmer_id` → `farmers.farmer_id`
- `order_items` links an order to its products
- `deliveries` and `payments` each have a one-to-one link to an order

Every connection enables `PRAGMA foreign_keys = ON` and a 5-second busy timeout. See `Diagrams/ER_Diagram.png` for the full diagram.

## Getting Started

### Prerequisites

- JDK 17 or newer
- NetBeans with Apache Tomcat 10.1 configured as a server
- The SQLite JDBC driver (`sqlite-jdbc` JAR), added to the project libraries

### Setup

1. Open the `Source_Code` folder as a project in NetBeans.
2. Add the `sqlite-jdbc` JAR under **Project Properties → Libraries**, and select **Apache Tomcat 10.1** under **Run**.
3. Point the application at the database (see [Configuration](#configuration)).
4. Right-click the project, choose **Clean and Build**, then **Run**. The app is served at `http://localhost:8080/`.
5. Verify the connection at `http://localhost:8080/database-test`.
6. On a fresh database, visit `http://localhost:8080/setup-database` once to create the tables, indexes, and default categories.
7. Optionally visit `http://localhost:8080/setup-demo` to load demo farmers, buyers, products, and orders.

### Command-line build (optional)

```
ant -Djavac.source=17 -Djavac.target=17 clean dist
```

This produces `dist/Geberehub.war`, which can be deployed to Tomcat 10.1.

## Configuration

The default database and upload paths in `DBConnection.java` are absolute paths on the original developer's machine. **Change them on your machine** using either a JVM property or an environment variable (no code changes needed):

| Setting | JVM property | Environment variable |
|---------|--------------|----------------------|
| Database file | `-Dgeberehub.db.path=...` | `GEBEREHUB_DB_PATH` |
| Upload folder | `-Dgeberehub.upload.dir=...` | `GEBEREHUB_UPLOAD_DIR` |
| Admin setup token | n/a | `GEBEREHUB_ADMIN_SETUP_KEY` |

Example (Windows):

```
set GEBEREHUB_DB_PATH=C:\path\to\Geberehub\Database\farmhub.db
set GEBEREHUB_UPLOAD_DIR=C:\path\to\Geberehub\Source_Code\uploads
```

Make sure the application has read and write permission on the database file and its folder, because SQLite creates temporary files while writing.

## First Run: Admin Setup

There are no hardcoded admin credentials. If no administrator exists:

1. Open `http://localhost:8080/admin-setup`.
2. Enter the setup token:
   - the value of `GEBEREHUB_ADMIN_SETUP_KEY`, if you set it; otherwise
   - the one-time token printed in the **Tomcat console/log**.
3. Create the administrator account.

After the first admin is created, `/admin-setup` is permanently locked (`403 Forbidden`). The `AdminSetupCLI` utility can also be run locally as an alternative.

## Typical Workflow

1. A farmer registers at `/register/farmer`; the profile is saved as `PENDING`.
2. The administrator approves the farmer from the admin dashboard.
3. The farmer publishes products, which then appear in the marketplace at `/products`.
4. A buyer places a pre-order. The server validates stock, deducts quantity, and creates the order, items, delivery, and payment records.
5. The farmer moves the order through `CONFIRMED` → `READY` → `SHIPPED` → `DELIVERED` and marks the payment as `PAID`.

## Security

- PBKDF2WithHmacSHA256 password hashing with a random salt
- Session ID regeneration on login and per-session CSRF tokens
- `AuthFilter` re-checks account status on every protected request; `RoleFilter` enforces role-based access
- HTML escaping against XSS and parameterized queries against SQL injection
- Image uploads limited to 5 MB, allow-listed extensions, magic-byte validation, and random filenames
- Security headers applied through `SecurityHeadersFilter`

## Testing

An integration test suite is in `Source_Code/test/com/geberehub/GeberehubIntegrationTest.java`. It runs against an isolated temporary SQLite database and covers foreign key enforcement, password hashing, validation and escaping, admin setup, buyer and farmer registration, farmer approval gating, order totals, stock deduction, the order lifecycle, payments, and order cancellation with stock restoration.

## Documentation and Diagrams

- `Documentation/` contains the full project documentation in DOCX and PDF.
- `Diagrams/` contains the architecture diagram, ER diagram, DFD (levels 0 and 1), use case diagram, sequence diagrams (authentication, order), and activity diagrams (product management, buyer order, farmer registration).

## Limitations and Future Work

- Each order belongs to a single farmer; splitting a multi-farmer cart into per-farmer orders is a planned improvement.
- Payments record method and status only; a real gateway (for example Telebirr or Chapa) is not integrated.
- Email/SMS notifications for farmer approval and order updates are not implemented.

## Team

| Name | Role |
|------|------|
| _Add name_ | _Add role_ |
| _Add name_ | _Add role_ |

Supervisor / Instructor: _Add name_
