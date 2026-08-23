# 🛒 Enterprise Order & Inventory Management System

A robust, enterprise-grade Java web application built with **Spring Boot**, **Spring Security (TOTP/MFA)**, **Spring Data JPA**, **MySQL**, and **Thymeleaf**. Designed with a multi-layered security architecture, real-time inventory management, shopping cart operations, and event-driven foundation.

---

## 📋 Table of Contents
- [Key Features](#-key-features)
- [Technology Stack](#-technology-stack)
- [System Architecture](#-system-architecture)
- [Security & MFA Architecture](#-security--mfa-architecture)
- [Domain Modules](#-domain-modules)
- [Database & Entity Structure](#-database--entity-structure)
- [Getting Started](#-getting-started)
- [Route & Endpoint Map](#-route--endpoint-map)
- [Future Goals & Roadmap](#-future-goals--roadmap)

---

## ✨ Key Features

### 🔐 Authentication & Multi-Factor Security
- **Role-Based Access Control (RBAC)**: Distinguishes between standard `USER` and `ADMIN` roles.
- **Two-Factor Authentication (TOTP/MFA)**: Admin operations require Time-based One-Time Password verification via Google Authenticator, Authy, or Aegis.
- **Dynamic Security Authorization Manager**: Custom `AdminTotpAuthorizationManager` enforces step-up authorization (`ROLE_ADMIN` + `FACTOR_TOTP`) for critical routes.
- **Custom Access Control**: Styled, professional 403 Access Restricted page for unauthorized users.

### 📦 Product & Inventory Management
- **Product Catalog**: Full CRUD operations for product attributes (Name, SKU, Category, Price, Description).
- **Inventory Tracking**: Manages total available quantity and reserved quantity per product.
- **Validation Controls**: Ensures reserved stock never exceeds total quantity and prevents overselling.

### 🛒 Shopping Cart System
- **User-Specific Carts**: Persisted shopping carts tied to individual user accounts.
- **Dynamic Subtotals & Totals**: Calculates item subtotals and overall cart totals cleanly.
- **Cart Operations**: Real-time item additions, quantity adjustments, and removals.

---

## 🛠 Technology Stack

- **Core**: Java 21, Spring Boot 3 / 4
- **Security**: Spring Security 6 / 7, `dev.samstevens.totp` (TOTP Generator/Verifier), ZXing QR Generator
- **Persistence**: Spring Data JPA, Hibernate ORM, MySQL
- **Presentation**: HTML5, Vanilla CSS3, Thymeleaf 3
- **Messaging (Foundation)**: Spring Kafka
- **Build & Tools**: Maven, Lombok

---

## 🏗 System Architecture

The application follows a clean 3-tier Layered Architecture:

```
┌─────────────────────────────────────────────────────────────┐
│                    Presentation Layer                       │
│      Thymeleaf Templates (Auth, Products, Cart, Admin)     │
└──────────────────────────────┬──────────────────────────────┘
                               │
┌──────────────────────────────▼──────────────────────────────┐
│                     Security & Controller                   │
│   Spring Security Filters | Custom Authorization Manager    │
│   Controllers (User, Product, Cart, Inventory, MFA)         │
└──────────────────────────────┬──────────────────────────────┘
                               │
┌──────────────────────────────▼──────────────────────────────┐
│                        Service Layer                        │
│   UserService | ProductService | CartService | Inventory    │
└──────────────────────────────┬──────────────────────────────┘
                               │
┌──────────────────────────────▼──────────────────────────────┐
│                      Data Access Layer                      │
│   Spring Data JPA Repositories | MySQL Database             │
└─────────────────────────────────────────────────────────────┘
```

---

## 🔐 Security & MFA Architecture

```
[ User Request ] ──► [ Spring Security Filter Chain ]
                             │
            ┌────────────────┴────────────────┐
            ▼                                 ▼
   Public / User Routes             Admin Protected Routes
   (/login, /products)              (/inventory, /products/new)
            │                                 │
     Allow / Verify                ┌──────────▼──────────┐
      User Session                 │ AdminTotpAuthManager│
                                   └──────────┬──────────┘
                                              │
                              Is ROLE_ADMIN + FACTOR_TOTP ?
                                      ╱               ╲
                                  [ YES ]           [ NO ]
                                     │                │
                             Access Granted    Redirect /access-denied
```

---

## 🗃 Domain Modules

| Module | Location | Description |
| :--- | :--- | :--- |
| **User & Auth** | `com.example.ordermanagement.user` | User registration, authentication, roles, password encoding |
| **Security & MFA** | `com.example.ordermanagement.security` | Custom success handler, TOTP QR generation, 2FA authorization manager |
| **Product** | `com.example.ordermanagement.product` | Catalog management, product creation, editing, and listing |
| **Inventory** | `com.example.ordermanagement.inventory` | Stock level tracking, reserved quantity verification |
| **Cart** | `com.example.ordermanagement.cart` | Persistent user shopping carts, cart items, subtotals |

---

## ⚡ Route & Endpoint Map

### Public & Authentication
- `GET /login` – Sign in page
- `GET /register` | `POST /register` – Account registration
- `GET /access-denied` – Custom 403 Forbidden page

### User Features (`ROLE_USER` / `ROLE_ADMIN`)
- `GET /products` – Browse product catalog
- `GET /cart` – View shopping cart
- `POST /cart/items` – Add item to cart
- `POST /cart/items/{productId}` – Update item quantity
- `POST /cart/items/{productId}/remove` – Remove item from cart

### Admin MFA & Verification (`ROLE_ADMIN`)
- `GET /admin/mfa/setup` | `POST /admin/mfa/verify-setup` – Scan QR code and enable 2FA
- `GET /admin/totp` | `POST /admin/totp/verify` – TOTP 6-digit challenge prompt

### Administrative Operations (`ROLE_ADMIN` + `FACTOR_TOTP`)
- `GET /products/new` | `POST /products/save` – Create new products
- `GET /products/{id}/edit` | `POST /products/{id}/delete` – Edit / delete products
- `GET /inventory` | `POST /inventory/save` – Manage stock levels

---

## 🚀 Getting Started

### Prerequisites
- **JDK 21** or higher
- **MySQL 8.0+**
- **Maven 3.8+**

### Database Setup
1. Create a MySQL database:
   ```sql
   CREATE DATABASE order_management;
   ```
2. Update database credentials in `src/main/resources/application.yaml`:
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/order_management
       username: YOUR_USERNAME
       password: YOUR_PASSWORD
   ```

### Running the Application
```bash
mvn clean spring-boot:run
```
Access the application at `http://localhost:8080`.

---

## 🔮 Future Goals & Roadmap

- [ ] **Order Lifecycle Management**: Complete checkout workflow (Order creation, Order status transitions: `PENDING` $\rightarrow$ `CONFIRMED` $\rightarrow$ `SHIPPED` $\rightarrow$ `DELIVERED`).
- [ ] **Kafka Event-Driven Integration**: Asynchronous publishing of domain events (`OrderPlacedEvent`, `StockReservedEvent`, `NotificationEvent`).
- [ ] **Payment Gateway Integration**: Integration with Stripe or PayPal for secure online payments.
- [ ] **RESTful API & Open API / Swagger Documentation**: Expose secure REST endpoints for mobile application integration.
- [ ] **Automated Testing Suite**: Expand unit and integration test coverage with JUnit 5, Mockito, and Testcontainers.
- [ ] **Docker & Containerization**: Multi-stage Dockerfile and `docker-compose` setup for local and production deployment.
