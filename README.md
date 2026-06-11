# 📦 POS SaaS System — Master Knowledge Base

> **Purpose:** Complete reference document for continued development of the Multi-Tenant SaaS POS System.
> **Stack:** Spring Boot · PostgreSQL · JWT · Role-Based Access Control
> **Last Updated:** 10-06-2026

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Architecture](#2-architecture)
3. [Module Structure](#3-module-structure)
4. [Authentication & Security](#4-authentication--security)
5. [User System](#5-user-system)
6. [Company Module](#6-company-module)
7. [Branch Module](#7-branch-module)
8. [Product Module](#8-product-module)
9. [Billing Module](#9-billing-module)
10. [Dashboard Module](#10-dashboard-module)
11. [Inventory Module (Future)](#11-inventory-module-future)
12. [Reports Module (Future)](#12-reports-module-future)
13. [Full API Reference](#13-full-api-reference)
14. [File Structure](#14-file-structure)
15. [Known Issues & Fixes](#15-known-issues--fixes)
16. [Development Roadmap](#16-development-roadmap)

---

## 1. Project Overview

A **Multi-Tenant SaaS Point of Sale (POS) System** that supports multiple companies (tenants), each with multiple branches. All data is fully isolated per tenant.

### Key Characteristics

- Multi-tenant with company-level isolation
- Branch-level scoping for products, bills, and users
- Role-based access control (4 levels)
- JWT-based stateless authentication
- DTO-based API responses to prevent serialization issues
- Invoice number generation per branch

---

## 2. Architecture

### Role Hierarchy

```
SUPER_ADMIN
    └── ADMIN (Company Owner)
            └── BRANCH_MANAGER
                    └── CASHIER
```

### Tenant Isolation Model

```
SUPER_ADMIN
    └── Company (Tenant Root)
            ├── Admins
            └── Branch(es)
                    ├── Branch Managers
                    ├── Cashiers
                    ├── Products
                    └── Bills
```

### Core Scoping Rule

> All **Products**, **Bills**, and **Users** (except ADMIN) are always scoped by:
> `Company + Branch`

### Layered Architecture

```
Controller → Service → Repository → Entity
```

- DTOs used for all API request/response objects
- No direct entity serialization in API responses

---

## 3. Module Structure

| Module       | Status      | Description                          |
|--------------|-------------|--------------------------------------|
| `auth`       | ✅ Done     | JWT auth, role management, user creation |
| `company`    | ✅ Done     | Tenant root, SUPER_ADMIN managed     |
| `branch`     | ✅ Done     | Branch management per company        |
| `product`    | ✅ Done     | Branch-scoped product catalogue      |
| `billing`    | ✅ Done     | Full billing engine with invoice gen |
| `dashboard`  | ✅ Done     | Role-aware analytics dashboards      |
| `inventory`  | 🔲 Planned  | Stock movement history & adjustments |
| `report`     | 🔲 Planned  | Daily/monthly sales, profit reports  |
| `customer`   | 🔲 Planned  | CRM, loyalty points, purchase history|
| `expense`    | 🔲 Planned  | Branch expenses, profit calculation  |

---

## 4. Authentication & Security

### Implementation

- **Filter:** `JwtAuthFilter.java` — intercepts every request
- **Service:** `JwtService.java` — token generation & validation
- **Config:** `SecurityConfig.java` — Spring Security configuration
- **Seeder:** `AdminSeeder.java` — bootstraps the default SUPER_ADMIN

### JWT Token Payload

```json
{
  "userId": "...",
  "email": "...",
  "role": "ADMIN | BRANCH_MANAGER | CASHIER | SUPER_ADMIN",
  "companyId": "...",
  "branchId": "..."
}
```

### Authentication Flow

```
POST /auth/login
  → Validate email + password
  → Generate JWT with above claims
  → Return LoginResponse (token + user info)
```

### Important Fix Applied

Direct principal casting caused a runtime error. Fixed by:
```java
// ❌ Before
(User) authentication.getPrincipal();

// ✅ After
String email = authentication.getName();
User user = userRepository.findByEmail(email);
```

### DTOs

| DTO                          | Direction | Purpose                      |
|------------------------------|-----------|------------------------------|
| `LoginRequest`               | Request   | Email + password             |
| `LoginResponse`              | Response  | JWT token + user details     |
| `CreateAdminRequest`         | Request   | SUPER_ADMIN creates admin    |
| `CreateUserRequest`          | Request   | Create cashier               |
| `CreateBranchManagerRequest` | Request   | Create branch manager        |

---

## 5. User System

### User Types & Capabilities

| Role             | Scope               | Creates                        | Data Access              |
|------------------|---------------------|--------------------------------|--------------------------|
| `SUPER_ADMIN`    | System-wide         | Admins, Companies              | Everything               |
| `ADMIN`          | Company-wide        | Branch Managers, Cashiers      | All branches in company  |
| `BRANCH_MANAGER` | Branch-wide         | Cashiers                       | Own branch only          |
| `CASHIER`        | Transaction-level   | Bills only                     | Own transactions         |

### User Entity Fields

```
userId
email
password (hashed)
role (ENUM)
companyId (FK)
branchId (FK, nullable for ADMIN)
createdAt
```

### User Creation Rules

**Admin creates Cashier:**
- `companyId` → auto-assigned from Admin's company
- `branchId` → manually selected by Admin

**Branch Manager creates Cashier:**
- `companyId` → auto-assigned
- `branchId` → auto-assigned (manager's branch)

---

## 6. Company Module

### Overview

- Each company is the **root tenant**
- Created exclusively by `SUPER_ADMIN`
- A default company is auto-created for system-level users

### Company Entity Fields

```
companyId       → format: CMP-ROOT (or generated)
companyName
companyAddress
description
contactNumbers  → (List/Array)
email
licenseDueDate
createdDate
```

### API

| Method | Endpoint     | Role        | Description        |
|--------|--------------|-------------|--------------------|
| POST   | `/companies` | SUPER_ADMIN | Create new company |

### DTOs

| DTO                    | Purpose              |
|------------------------|----------------------|
| `CreateCompanyRequest` | New company payload  |

---

## 7. Branch Module

### Overview

- Each company can have multiple branches
- Branch codes are auto-generated sequentially: `BR001`, `BR002`, ...
- Branches are the fundamental data isolation unit

### Branch Entity Fields

```
branchId
branchCode      → auto-generated (BR001, BR002, ...)
branchName
address
contactNumber
companyId       → FK to Company
```

### API

| Method | Endpoint    | Role  | Description                  |
|--------|-------------|-------|------------------------------|
| POST   | `/branches` | ADMIN | Create new branch            |
| GET    | `/branches` | ADMIN | Get all branches for company |

### DTOs

| DTO                   | Purpose             |
|-----------------------|---------------------|
| `CreateBranchRequest` | New branch payload  |

---

## 8. Product Module

### Overview

- Products are scoped to `Company + Branch`
- Barcode must be **unique per branch** (same barcode allowed across different branches)
- Stock quantity tracked; decrements on bill creation

### Unique Constraint

```sql
UNIQUE (barcode, branch_id)
```

### Product Entity Fields

```
productId
productName
barcode         → unique per branch
category
price
stockQuantity
companyId       → FK
branchId        → FK
createdBy       → userId (Admin or Branch Manager)
createdAt
```

### Product Creation Rules

| Creator           | Company       | Branch            | `createdBy`        |
|-------------------|---------------|-------------------|--------------------|
| ADMIN             | Auto-assigned | Manually selected | admin_id           |
| BRANCH_MANAGER    | Auto-assigned | Auto-assigned     | branch_manager_id  |

### Low Stock Threshold

```java
LOW_STOCK_THRESHOLD = 5
```

### API

| Method | Endpoint                        | Role                             | Description              |
|--------|---------------------------------|----------------------------------|--------------------------|
| POST   | `/products`                     | ADMIN / BRANCH_MANAGER           | Create product           |
| GET    | `/products`                     | ADMIN / BRANCH_MANAGER / CASHIER | Get all branch products  |
| GET    | `/products/barcode/{code}`      | ALL                              | Lookup by barcode        |
| GET    | `/products/category/{category}` | ALL                              | Filter by category       |
| GET    | `/products/categories`          | ALL                              | List all categories      |
| PUT    | `/products/{id}`                | ADMIN / BRANCH_MANAGER           | Update product           |
| DELETE | `/products/{id}`                | ADMIN / BRANCH_MANAGER           | Delete product           |

### DTOs

| DTO                  | Direction | Purpose             |
|----------------------|-----------|---------------------|
| `PosProductResponse` | Response  | Product data for UI |

---

## 9. Billing Module

### Overview

- Fully multi-tenant and branch-aware
- Each bill is assigned to a cashier
- Stock is automatically decremented on bill creation
- Invoice numbers are unique and human-readable

### Invoice Number Format

```
{COMPANY_ID}-{BRANCH_CODE}-INV-{TIMESTAMP}

Example: CMP-ROOT-BR001-INV-17490456789
```

### Bill Entity Fields

```
billId
invoiceNumber   → auto-generated
totalAmount
cashierId       → FK to User
branchId        → FK to Branch
companyId       → FK to Company
createdAt
items           → List<BillItem>
```

### BillItem Entity Fields

```
billItemId
billId          → FK
productId       → FK
productName     → snapshot at time of sale
quantity
unitPrice       → snapshot at time of sale
subtotal
```

> **Note:** Product name and price are snapshotted on the BillItem to preserve historical accuracy even if the product is later updated.

### API

| Method | Endpoint                         | Role                             | Description           |
|--------|----------------------------------|----------------------------------|-----------------------|
| POST   | `/bills`                         | ADMIN / BRANCH_MANAGER / CASHIER | Create bill           |
| GET    | `/bills`                         | ADMIN / BRANCH_MANAGER           | Get all bills         |
| GET    | `/bills/{id}`                    | ADMIN / BRANCH_MANAGER           | Get bill by ID        |
| GET    | `/bills/invoice/{invoiceNumber}` | ADMIN / BRANCH_MANAGER           | Get by invoice number |
| GET    | `/bills/today`                   | ADMIN / BRANCH_MANAGER           | Today's bills         |
| GET    | `/bills/branch/{branchId}`       | ADMIN / BRANCH_MANAGER           | Bills by branch       |

### DTOs

| DTO                    | Direction | Purpose                              |
|------------------------|-----------|--------------------------------------|
| `BillRequest`          | Request   | Create bill payload                  |
| `BillItemRequest`      | Request   | Line items within a bill             |
| `BillResponse`         | Response  | Full bill with items                 |
| `BillItemResponse`     | Response  | Individual line item                 |
| `CashierResponse`      | Response  | Cashier info embedded in bill        |
| `ProductSummaryResponse` | Response | Product snapshot in bill item      |

---

## 10. Dashboard Module

### Company Dashboard (`ADMIN`)

**Endpoint:** `GET /dashboard/company`

Metrics returned:
- Total Revenue (company-wide)
- Total Bills (company-wide)
- Total Products (across all branches)
- Total Cashiers (across all branches)
- Low Stock Products list

**DTO:** `CompanyDashboardResponse`

---

### Branch Dashboard (`ADMIN` / `BRANCH_MANAGER`)

**Endpoint:** `GET /dashboard/branch`

Metrics returned:
- Branch Revenue
- Branch Bills count
- Branch Products count
- Branch Cashiers count
- Low Stock Products list (branch-scoped)

**DTO:** `BranchDashboardResponse`

---

### Cashier Dashboard (`CASHIER`)

**Endpoint:** `GET /dashboard/cashier`

Metrics returned:
- Personal sales total
- Bills created by this cashier

**DTO:** `CashierDashboardResponse`

---

### Supporting DTO

| DTO                  | Purpose                       |
|----------------------|-------------------------------|
| `LowStockResponse`   | Product name, stock quantity  |

---

## 11. Inventory Module (Future)

### Planned Features

- Stock movement history per product
- Manual stock adjustment logs (stock-in / stock-out)
- Audit trail with reason codes

### Planned API

| Method | Endpoint                | Description            |
|--------|-------------------------|------------------------|
| POST   | `/inventory/stock-in`   | Add stock to product   |
| POST   | `/inventory/stock-out`  | Reduce stock manually  |
| GET    | `/inventory/history`    | View stock movements   |

### Planned Entities

```
StockMovement
  movementId
  productId
  branchId
  companyId
  movementType  → STOCK_IN | STOCK_OUT | SALE | ADJUSTMENT
  quantity
  reason
  performedBy   → userId
  createdAt
```

---

## 12. Reports Module (Future)

### Planned Features

- Daily sales report
- Monthly sales report
- Top selling products
- Top performing branches
- Top cashiers by sales
- Profit analysis (requires Expense module)

### Planned API

| Method | Endpoint                  | Description              |
|--------|---------------------------|--------------------------|
| GET    | `/reports/daily-sales`    | Sales for today          |
| GET    | `/reports/monthly-sales`  | Sales for current month  |
| GET    | `/reports/top-products`   | Best selling products    |
| GET    | `/reports/top-branches`   | Best performing branches |
| GET    | `/reports/top-cashiers`   | Top cashiers by revenue  |
| GET    | `/reports/profit`         | Profit analysis          |

---

## 13. Full API Reference

### Auth

| Method | Endpoint                             | Role                   | Description             |
|--------|--------------------------------------|------------------------|-------------------------|
| POST   | `/auth/login`                        | Public                 | Login and get JWT       |
| POST   | `/auth/admin/create-admin`           | SUPER_ADMIN            | Create company admin    |
| POST   | `/auth/admin/create-cashier`         | ADMIN / BRANCH_MANAGER | Create cashier          |
| POST   | `/auth/admin/create-branch-manager`  | ADMIN                  | Create branch manager   |

### Company

| Method | Endpoint     | Role        | Description        |
|--------|--------------|-------------|--------------------|
| POST   | `/companies` | SUPER_ADMIN | Create new company |

### Branch

| Method | Endpoint    | Role  | Description                  |
|--------|-------------|-------|------------------------------|
| POST   | `/branches` | ADMIN | Create branch                |
| GET    | `/branches` | ADMIN | Get all branches for company |

### Products

| Method | Endpoint                        | Role                             | Description              |
|--------|---------------------------------|----------------------------------|--------------------------|
| POST   | `/products`                     | ADMIN / BRANCH_MANAGER           | Create product           |
| GET    | `/products`                     | ADMIN / BRANCH_MANAGER / CASHIER | Get all products         |
| GET    | `/products/barcode/{code}`      | ALL                              | Get by barcode           |
| GET    | `/products/category/{category}` | ALL                              | Get by category          |
| GET    | `/products/categories`          | ALL                              | List all categories      |
| PUT    | `/products/{id}`                | ADMIN / BRANCH_MANAGER           | Update product           |
| DELETE | `/products/{id}`                | ADMIN / BRANCH_MANAGER           | Delete product           |

### Bills

| Method | Endpoint                         | Role                             | Description           |
|--------|----------------------------------|----------------------------------|-----------------------|
| POST   | `/bills`                         | ADMIN / BRANCH_MANAGER / CASHIER | Create bill           |
| GET    | `/bills`                         | ADMIN / BRANCH_MANAGER           | Get all bills         |
| GET    | `/bills/{id}`                    | ADMIN / BRANCH_MANAGER           | Get bill by ID        |
| GET    | `/bills/invoice/{invoiceNumber}` | ADMIN / BRANCH_MANAGER           | Get by invoice number |
| GET    | `/bills/today`                   | ADMIN / BRANCH_MANAGER           | Today's bills         |
| GET    | `/bills/branch/{branchId}`       | ADMIN / BRANCH_MANAGER           | Bills by branch       |

### Dashboard

| Method | Endpoint             | Role                   | Description             |
|--------|----------------------|------------------------|-------------------------|
| GET    | `/dashboard/company` | ADMIN                  | Company-level dashboard |
| GET    | `/dashboard/branch`  | ADMIN / BRANCH_MANAGER | Branch dashboard        |
| GET    | `/dashboard/cashier` | CASHIER                | Cashier dashboard       |

---

## 14. File Structure

```
pos-system/
└── src/main/java/com/pos/pos_system/
    │
    ├── auth/
    │   ├── config/
    │   │   ├── SecurityConfig.java
    │   │   ├── JwtAuthFilter.java
    │   │   ├── JwtService.java
    │   │   └── AdminSeeder.java
    │   ├── controller/
    │   │   └── AuthController.java
    │   ├── dto/
    │   │   ├── LoginRequest.java
    │   │   ├── LoginResponse.java
    │   │   ├── CreateBranchManagerRequest.java
    │   │   ├── CreateAdminRequest.java
    │   │   └── CreateUserRequest.java
    │   ├── entity/
    │   │   ├── User.java
    │   │   └── Role.java
    │   ├── repository/
    │   │   └── UserRepository.java
    │   └── service/
    │       └── AuthService.java
    │
    ├── company/
    │   ├── controller/  CompanyController.java
    │   ├── dto/         CreateCompanyRequest.java
    │   ├── entity/      Company.java
    │   ├── repository/  CompanyRepository.java
    │   └── service/     CompanyService.java
    │
    ├── branch/
    │   ├── controller/  BranchController.java
    │   ├── dto/         CreateBranchRequest.java
    │   ├── entity/      Branch.java
    │   ├── repository/  BranchRepository.java
    │   └── service/     BranchService.java
    │
    ├── product/
    │   ├── controller/  ProductController.java
    │   ├── dto/         PosProductResponse.java
    │   ├── entity/      Product.java
    │   ├── repository/  ProductRepository.java
    │   └── service/     ProductService.java
    │
    ├── billing/
    │   ├── controller/  BillController.java
    │   ├── dto/
    │   │   ├── BillRequest.java
    │   │   ├── BillItemRequest.java
    │   │   └── response/
    │   │       ├── BillResponse.java
    │   │       ├── BillItemResponse.java
    │   │       ├── CashierResponse.java
    │   │       └── ProductSummaryResponse.java
    │   ├── entity/
    │   │   ├── Bill.java
    │   │   └── BillItem.java
    │   ├── repository/
    │   │   ├── BillRepository.java
    │   │   └── BillItemRepository.java
    │   └── service/     BillService.java
    │
    ├── dashboard/
    │   ├── controller/  DashboardController.java
    │   ├── dto/
    │   │   ├── CompanyDashboardResponse.java
    │   │   ├── BranchDashboardResponse.java
    │   │   ├── CashierDashboardResponse.java
    │   │   └── LowStockResponse.java
    │   └── service/     DashboardService.java
    │
    ├── inventory/        ← FUTURE MODULE
    │   ├── controller/
    │   ├── service/
    │   ├── entity/
    │   └── repository/
    │
    ├── report/           ← FUTURE MODULE
    │   ├── controller/
    │   ├── service/
    │   ├── dto/
    │   └── repository/
    │
    └── common/
        ├── exception/
        │   ├── GlobalExceptionHandler.java
        │   └── ApiException.java
        ├── util/
        │   ├── JwtUtil.java
        │   └── DateUtil.java
        └── response/
            └── ApiResponse.java
```

---

## 15. Known Issues & Fixes

### Fix 1 — Authentication Principal Casting Error

**Problem:** Casting `authentication.getPrincipal()` directly to `User` caused a `ClassCastException`.

**Fix:**
```java
// Extract email string from principal
String email = authentication.getName();
// Then load user from DB
User user = userRepository.findByEmail(email).orElseThrow(...);
```

---

### Fix 2 — Infinite JSON Recursion on Bill Serialization

**Problem:** Jackson serialized circular references between `Bill → BillItem → Product → Bill`, causing a `StackOverflowError`.

**Fix:** Introduced dedicated DTO layer:
- `BillResponse` (no entity references)
- `BillItemResponse`
- `ProductSummaryResponse`

> **Rule:** Never return JPA entity objects directly in REST responses where bidirectional relationships exist.

---

### Fix 3 — Multi-Tenant Data Leakage

**Problem:** Some queries returned data across companies/branches.

**Fix:** Every repository query now filters by both `companyId` AND `branchId` where applicable. All service methods extract tenant context from the JWT claims, never from user input.

---

## 16. Development Roadmap

### Phase 1 — Inventory Movement System *(Recommended Next)*

Adds real SaaS-grade stock management. Builds directly on the existing `product.stockQuantity` field.

- [ ] `StockMovement` entity
- [ ] `POST /inventory/stock-in`
- [ ] `POST /inventory/stock-out`
- [ ] `GET /inventory/history` (filterable by product, date range)
- [ ] Audit log with `performedBy` user reference

---

### Phase 2 — Reports Module

- [ ] Daily sales report (`/reports/daily-sales`)
- [ ] Monthly sales report (`/reports/monthly-sales`)
- [ ] Top products by revenue
- [ ] Top branches by revenue
- [ ] Top cashiers by sales
- [ ] Export to PDF/CSV (future)

---

### Phase 3 — Customer Module (CRM)

- [ ] `Customer` entity (name, email, phone)
- [ ] Link customers to bills (optional)
- [ ] Loyalty points system
- [ ] Purchase history per customer

---

### Phase 4 — Expense Module

- [ ] `Expense` entity (category, amount, branch, date)
- [ ] `POST /expenses` — record expense
- [ ] `GET /expenses` — filter by branch/date
- [ ] Profit calculation = Revenue − Expenses (feeds into Reports)

---

### Phase 5 — Frontend (React)

Planned pages:

| Page                  | Primary Role        |
|-----------------------|---------------------|
| Login                 | All roles           |
| Company Dashboard     | ADMIN               |
| Branch Dashboard      | ADMIN / BRANCH_MGR  |
| Product Management    | ADMIN / BRANCH_MGR  |
| POS Billing Screen    | CASHIER             |
| Bill History          | ADMIN / BRANCH_MGR  |
| Reports               | ADMIN               |
| Inventory Management  | ADMIN / BRANCH_MGR  |

---

## Quick Start for New Chat

Paste this file and begin with:

> "Continue POS Spring Boot SaaS development from knowledge base. Current status: [describe what you want to build next]."

---

*End of Knowledge Base*