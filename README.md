Pos integrating barcode scanning react + springboot

src/main/java/com/pos/possystem
│
├── PosSystemApplication.java   (main class)
│
├── controller/                👉 API layer (handles requests)
│   └── ProductController.java
│
├── service/                   👉 Business logic
│   └── ProductService.java
│
├── repository/                👉 Database access
│   └── ProductRepository.java
│
├── entity/                    👉 Database models (tables)
│   └── Product.java, Bill.java
│
├── dto/                       👉 (Optional for now)
│
├── config/                    👉 (Later use)
│
├── exception/                 👉 (Later use)
│
└── util/                      👉 (Helper classes, optional)

**Flow

Client (React)
↓
Controller
↓
Service
↓
Repository
↓
Database (PostgreSQL)


GET /products/barcode/123
↓
ProductController
↓
ProductService
↓
ProductRepository
↓
PostgreSQL