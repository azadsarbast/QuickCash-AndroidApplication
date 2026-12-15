# QuickCash - Offline Point of Sale (POS) Android App

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com/)
[![Language](https://img.shields.io/badge/Language-Java-orange.svg)](https://www.java.com/)
[![Database](https://img.shields.io/badge/Database-SQLite-blue.svg)](https://www.sqlite.org/)
[![UI Toolkit](https://img.shields.io/badge/UI-Material%20Design-purple.svg)](https://material.io/)
[![License](https://img.shields.io/badge/License-MIT-brightgreen.svg)](LICENSE)

**QuickCash** is a fast, lightweight, and fully offline Point of Sale (POS) Android application designed for small businesses, retail shops, and standalone vendors. It provides real-time inventory management, cart calculation, cash and card checkout handling, automated stock updates, transaction receipts, and sales analytics.

---

## 📱 Screenshots

<div align="center">
  <table>
    <tr>
      <td align="center"><b>Home Dashboard</b></td>
      <td align="center"><b>New Sale / Cart</b></td>
      <td align="center"><b>Payment & Change</b></td>
    </tr>
    <tr>
      <td><img src="screenshots/home.png" width="230"/></td>
      <td><img src="screenshots/new_sale.png" width="230"/></td>
      <td><img src="screenshots/payment.png" width="230"/></td>
    </tr>
    <tr>
      <td align="center"><b>Digital Receipt</b></td>
      <td align="center"><b>Inventory Management</b></td>
      <td align="center"><b>Sales History</b></td>
    </tr>
    <tr>
      <td><img src="screenshots/receipt.png" width="230"/></td>
      <td><img src="screenshots/products.png" width="230"/></td>
      <td><img src="screenshots/history.png" width="230"/></td>
    </tr>
  </table>
</div>

---

## ✨ Features

- **Dashboard Overview**: Daily revenue tracking, transaction count, and quick access to recent sales.
- **Inventory & Stock Management**:
  - Add, search, and manage products with price, unit, category, and stock quantity.
  - Interactive swipe-to-delete with confirmation and UNDO action.
  - Automatic stock validation to prevent selling out-of-stock items.
- **Point of Sale (POS) & Cart**:
  - Live search across products.
  - Quantity controls (increment/decrement) with instant price calculation.
  - Automatic inventory deduction upon payment confirmation.
- **Payment & Checkout**:
  - Supports **Cash** and **Card** payment methods.
  - Live cash change calculator (`Change = Amount Received - Total Due`).
- **Digital Receipts**:
  - Auto-generated transaction codes (e.g., `#QC-0001`).
  - Itemized receipt view with sharing capabilities.
- **Sales History**:
  - Filter and search past transactions.
  - Revenue totals and transaction management.
- **100% Offline Ready**: Powered by SQLite database — no internet connection required.

---

## 🛠️ Tech Stack & Architecture

- **Language**: Java 11 / Android SDK
- **Architecture**: Model-View-Adapter (MVA) with Data Access Objects (DAO pattern)
- **Database**: SQLite (`SQLiteOpenHelper`)
- **UI Components**:
  - XML Layouts with Material Design 3
  - `RecyclerView` with `ItemTouchHelper` for swipe actions
  - `ConstraintLayout`, `RelativeLayout`, and Custom Drawables
- **Testing**: JUnit 4 & AndroidX Instrumentation Tests

---

## 🗄️ Database Schema

QuickCash relies on a relational SQLite database structure (`quickcash.db`):

```sql
-- Products Table
CREATE TABLE products (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    category TEXT,
    unit TEXT,
    price REAL NOT NULL,
    stock_quantity INTEGER NOT NULL
);

-- Sales Table
CREATE TABLE sales (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    transaction_code TEXT NOT NULL,
    date_time TEXT NOT NULL,
    total REAL NOT NULL,
    payment_method TEXT NOT NULL,
    amount_received REAL,
    change_returned REAL
);

-- Sale Items Table
CREATE TABLE sale_items (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    sale_id INTEGER NOT NULL,
    product_id INTEGER NOT NULL,
    product_name TEXT NOT NULL,
    quantity INTEGER NOT NULL,
    unit_price REAL NOT NULL,
    FOREIGN KEY(sale_id) REFERENCES sales(id),
    FOREIGN KEY(product_id) REFERENCES products(id)
);
```

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio**: Jellyfish (2023.3) or newer / Ladybug
- **Android SDK**: API 26 (Android 8.0) or higher
- **Gradle**: 8.x

### Build & Run
1. Clone the repository:
   ```bash
   git clone https://github.com/YOUR_GITHUB_USERNAME/QuickCash.git
   ```
2. Open the project in **Android Studio**.
3. Sync Gradle and build the project (`Build -> Make Project`).
4. Run on an Android Emulator or physical device (`Run -> Run 'app'`).

---

## 📄 License
This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
