# 💻 Laptop Selling System

A desktop-based e-commerce application built with **Java Swing + JDBC + MySQL**.

---

## 📁 Project Structure

```
Laptop Management System/
├── database/
│   └── schema.sql          ← Run this first in MySQL
├── backend/
│   ├── DBConnection.java   ← Singleton JDBC connection
│   ├── models/
│   │   ├── User.java
│   │   ├── Laptop.java
│   │   └── Order.java
│   └── dao/
│       ├── UserDAO.java
│       ├── LaptopDAO.java
│       ├── CartDAO.java
│       ├── WishlistDAO.java
│       └── OrderDAO.java
├── frontend/
│   ├── LoginFrame.java         ← Entry point (main method here)
│   ├── RegisterFrame.java
│   ├── CustomerDashboard.java
│   ├── AdminDashboard.java
│   ├── BuyNowFrame.java
│   ├── UpiPaymentFrame.java
│   ├── CartFrame.java
│   ├── WishlistFrame.java
│   └── MyOrdersFrame.java
├── images/                 ← Place laptop images here
├── lib/                    ← Place MySQL JDBC connector jar here
├── out/                    ← Auto-created on build (compiled .class files)
└── run.bat                 ← Double-click to compile & run
```

---

## 🚀 Setup Steps

### 1. Database Setup
```sql
-- Open MySQL and run:
source database/schema.sql
```

### 2. Add JDBC Driver
- Download **MySQL Connector/J** from https://dev.mysql.com/downloads/connector/j/
- Place the `.jar` file in the `lib/` folder  
  Example: `lib/mysql-connector-j-8.3.0.jar`

### 3. Add Images (optional)
- Place laptop images inside `images/` folder
- Recommended size: 400×250 px
- For UPI QR: place `images/upi_qr.png`

### 4. Run
```
Double-click run.bat
```  
or manually:
```bash
javac -cp "lib/*" -d out frontend\LoginFrame.java ... (all files)
java  -cp "out;lib/*" frontend.LoginFrame
```

---

## 👤 Default Admin Account
| Email | Password |
|-------|----------|
| admin@laptopstore.com | admin123 |

---

## 🔑 Features

### Customer
- Browse available laptops with images, description, price
- Search by Laptop ID or Name
- Add to Cart / Wishlist
- Buy Now → Delivery form → COD or Online (UPI QR)
- View order history

### Admin
- Add / Update / Delete laptops
- View pending orders with payment details
- Confirm orders (atomic transaction — marks order CONFIRMED + laptop SOLD)
- View all orders

---

## 🏗 Architecture

| Layer | Technology |
|-------|-----------|
| UI | Java Swing |
| Business Logic | Java Classes |
| Data Access | JDBC (PreparedStatement) |
| Database | MySQL 8+ |
