# POS System Backend Reference (Frontend Development Guide)

# Project Overview

This POS (Point of Sale) system is a mobile-focused web application built with:

- Frontend: React + Tailwind CSS
- Backend: Spring Boot
- Database: PostgreSQL
- Authentication: JWT

The system supports:

- Super Admin
- Admin
- Cashier
- Product management
- Barcode scanning
- Billing system
- Dashboard analytics
- Stock management

The backend architecture is modular and organized by feature.

---

# Backend Architecture

Backend package:

```text
com.pos.pos_system
```

Modules:

```text
auth/
product/
billing/
dashboard/
exception/
```

Each module follows:

```text
controller/
service/
repository/
entity/
dto/
```

---

# Authentication System

Authentication uses:

- JWT Token Authentication
- BCrypt password encryption
- Spring Security
- Role-based authorization

---

# User Roles

## SUPER_ADMIN
Can:
- Create admins

---

## ADMIN
Can:
- Create cashiers
- Manage products
- View dashboard
- Create bills
- Manage inventory

Products belong to admins.

---

## CASHIER
Can:
- Scan products
- Create bills
- View cashier dashboard
- Access product list

Cashiers belong to admins.

---

# Authentication Flow

```text
Login
→ Receive JWT token
→ Store token in frontend
→ Send token in Authorization header
→ Access protected APIs
```

---

# JWT Authorization Header

All protected APIs require:

```http
Authorization: Bearer JWT_TOKEN
```

Example:

```http
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

---

# API Base URL

Example local backend:

```text
http://localhost:8080
```

---

# AUTH APIs

Base path:

```text
/auth/admin
```

---

## 1. Login

### Endpoint

```http
POST /auth/admin/login
```

### Access

Public

### Request Body

```json
{
  "email": "admin@pos.com",
  "password": "admin123"
}
```

### Response

```json
{
  "token": "JWT_TOKEN",
  "role": "ADMIN"
}
```

### Frontend Usage

- Save token in localStorage
- Save role
- Redirect based on role

Example:

```text
ADMIN → admin dashboard
CASHIER → cashier POS page
```

---

## 2. Create Admin

### Endpoint

```http
POST /auth/admin/create-admin
```

### Access

SUPER_ADMIN only

### Request Body

```json
{
  "name": "Shop Admin",
  "email": "admin@pos.com",
  "password": "admin123"
}
```

---

## 3. Create Cashier

### Endpoint

```http
POST /auth/admin/create-cashier
```

### Access

ADMIN only

### Request Body

```json
{
  "name": "John Cashier",
  "email": "cashier1@pos.com",
  "password": "123456"
}
```

### Frontend Usage

Admin panel:
- Create cashier form
- Manage cashiers

---

# PRODUCT MODULE

Base path:

```text
/products
```

Products are owned by admins.

Cashiers can only access products under their admin.

---

# Product Entity Structure

```json
{
  "id": 1,
  "name": "Pepsi",
  "company": "Pepsi",
  "price": 120,
  "quantity": 30,
  "barcode": "111222333",
  "imageUrls": [
    "https://example.com/image1.jpg"
  ]
}
```

---

## 1. Add Product

### Endpoint

```http
POST /products
```

### Access

ADMIN only

### Request Body

```json
{
  "name": "Pepsi",
  "company": "Pepsi",
  "price": 120,
  "quantity": 30,
  "barcode": "111222333",
  "imageUrls": [
    "https://example.com/img1.jpg",
    "https://example.com/img2.jpg"
  ]
}
```

### Frontend Usage

Admin product creation screen:

Flow:

```text
Scan barcode
→ Fill product details
→ Upload images to Cloudinary/S3
→ Save image URLs
→ Create product
```

---

## 2. Get Products

### Endpoint

```http
GET /products
```

### Access

ADMIN / CASHIER

### Response

```json
[
  {
    "id": 1,
    "name": "Pepsi",
    "price": 120,
    "quantity": 30,
    "barcode": "111222333"
  }
]
```

### Frontend Usage

- Product listing
- Inventory page
- POS item search

---

## 3. Get Product by Barcode

### Endpoint

```http
GET /products/barcode/{code}
```

Example:

```http
GET /products/barcode/111222333
```

### Access

ADMIN / CASHIER

---

## 4. Scan Barcode

### Endpoint

```http
GET /products/scan/{barcode}
```

### Access

ADMIN / CASHIER

### Example

```http
GET /products/scan/111222333
```

### Response

```json
{
  "id": 1,
  "name": "Pepsi",
  "price": 120,
  "quantity": 30,
  "barcode": "111222333",
  "imageUrls": []
}
```

### Frontend Usage

Main POS flow:

```text
Scan barcode
→ Fetch product
→ Add to cart
→ Update quantity
→ Checkout
```

---

## 5. Update Product

### Endpoint

```http
PUT /products/{id}
```

### Access

ADMIN only

### Frontend Usage

- Edit product page
- Update stock
- Update images

---

## 6. Delete Product

### Endpoint

```http
DELETE /products/{id}
```

### Access

ADMIN only

---

# BILLING MODULE

Base path:

```text
/bills
```

Billing automatically:

- Creates invoice
- Calculates totals
- Deducts stock
- Tracks cashier
- Stores bill items

---

# Bill Request Structure

```json
{
  "items": [
    {
      "productId": 1,
      "quantity": 2
    },
    {
      "productId": 2,
      "quantity": 1
    }
  ]
}
```

---

## 1. Create Bill

### Endpoint

```http
POST /bills
```

### Access

ADMIN / CASHIER

### Request Body

```json
{
  "items": [
    {
      "productId": 1,
      "quantity": 2
    }
  ]
}
```

### Response

```json
{
  "invoiceNumber": "INV-123456789",
  "totalAmount": 240,
  "createdAt": "2026-05-11T10:30:00"
}
```

---

# Billing Flow

```text
Scan barcode
→ Add items to frontend cart
→ Checkout
→ POST /bills
→ Backend deducts stock
→ Invoice generated
```

---

# DASHBOARD MODULE

Base path:

```text
/dashboard
```

Dashboard uses optimized PostgreSQL aggregation queries.

---

# 1. Admin Dashboard

### Endpoint

```http
GET /dashboard/admin
```

### Access

ADMIN only

### Response

```json
{
  "totalRevenue": 4500.0,
  "totalBills": 12,
  "todayRevenue": 1500.0
}
```

### Frontend Usage

Admin analytics cards:

- Total Revenue
- Total Bills
- Today's Revenue

---

# 2. Cashier Dashboard

### Endpoint

```http
GET /dashboard/cashier
```

### Access

CASHIER only

### Response

```json
{
  "totalRevenue": 2300.0,
  "totalBills": 6
}
```

### Frontend Usage

Cashier analytics:

- Personal sales
- Bills count

---

# 3. Low Stock Products

### Endpoint

```http
GET /dashboard/low-stock
```

### Access

ADMIN only

### Response

```json
[
  {
    "productId": 1,
    "name": "Pepsi",
    "quantity": 2
  }
]
```

### Frontend Usage

Inventory alerts:

```text
Low stock warnings
Out of stock monitoring
```

---

# Complete API Endpoint Table

| Module | Method | Endpoint | Access Role | Purpose |
|---|---|---|---|---|
| Auth | POST | `/auth/admin/login` | Public | Login and get JWT token |
| Auth | POST | `/auth/admin/create-admin` | SUPER_ADMIN | Create admin |
| Auth | POST | `/auth/admin/create-cashier` | ADMIN | Create cashier |
| Product | POST | `/products` | ADMIN | Add product |
| Product | GET | `/products` | ADMIN / CASHIER | Get products |
| Product | GET | `/products/barcode/{code}` | ADMIN / CASHIER | Find product by barcode |
| Product | GET | `/products/scan/{barcode}` | ADMIN / CASHIER | Scan product barcode |
| Product | PUT | `/products/{id}` | ADMIN | Update product |
| Product | DELETE | `/products/{id}` | ADMIN | Delete product |
| Billing | POST | `/bills` | ADMIN / CASHIER | Create bill |
| Dashboard | GET | `/dashboard/admin` | ADMIN | Admin dashboard analytics |
| Dashboard | GET | `/dashboard/cashier` | CASHIER | Cashier dashboard analytics |
| Dashboard | GET | `/dashboard/low-stock` | ADMIN | Get low stock products |

---

# Frontend Development Recommendations

# React Pages

Recommended pages:

```text
Login Page
Admin Dashboard
Cashier Dashboard
Products Page
Add Product Page
POS Billing Page
Inventory Page
```

---

# Recommended Frontend Structure

```text
src/
 ├── api/
 ├── pages/
 ├── components/
 ├── layouts/
 ├── hooks/
 ├── context/
 ├── routes/
 └── utils/
```

---

# Suggested Frontend Features

## Admin

- Dashboard analytics
- Product management
- Cashier management
- Inventory management

---

## Cashier

- Barcode scanner
- Cart system
- Checkout system
- Bill generation

---

# Barcode Scanner Recommendation

For React:

Recommended libraries:

```text
html5-qrcode
react-qr-barcode-scanner
```

Mobile camera barcode scanning can be integrated directly.

---

# Image Upload Recommendation

Recommended flow:

```text
Frontend uploads image to Cloudinary/S3
→ Receive image URL
→ Send URL to backend
→ Backend stores URLs only
```

Backend does NOT store image files directly.

---

# Current Backend Completion Status

## Completed

```text
✔ JWT Authentication
✔ Role-based Authorization
✔ Product Management
✔ Barcode Scanning APIs
✔ Billing System
✔ Stock Deduction
✔ Dashboard Analytics
✔ Low Stock Detection
✔ Multi-role Architecture
✔ PostgreSQL Integration
✔ Spring Security
```

---

# Remaining Future Improvements

Possible future improvements:

```text
Cart persistence
PDF invoice generation
Sales reports export
Real barcode hardware integration
Cloud deployment
Docker deployment
AWS deployment
Microservice architecture
Notifications
Receipt printing
```

---

# Final System Status

Current backend state:

```text
Production-style POS backend foundation completed.
Frontend development can now begin.
```

