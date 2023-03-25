# E-Commerce Backend

A comprehensive e-commerce backend built with Spring Boot 3.0, featuring product management, order processing, payment integration, and more.

## Tech Stack

- **Java 17** + **Spring Boot 3.0.2**
- **PostgreSQL** - Primary database
- **Redis** - Caching layer
- **Flyway** - Database migrations
- **JWT** - Authentication
- **Stripe** - Payment processing
- **Docker** - Containerization

## Features

- User authentication & authorization (JWT)
- Product catalog with search & filtering
- Category management with hierarchy
- Shopping cart
- Order management with status tracking
- Payment processing (Stripe)
- Product reviews & ratings
- Wishlist
- User address management
- Coupon & discount system
- Inventory management
- Shipping & tracking
- Email notifications (async)
- Seller management & dashboard
- Admin dashboard & analytics
- Product image management
- Redis caching
- Recently viewed products
- Product recommendations
- Bulk operations & CSV import/export
- Prometheus metrics

## Getting Started

### Prerequisites

- Java 17
- Maven 3.8+
- PostgreSQL 15
- Redis 7

### Development Setup

1. Start infrastructure services:
```bash
docker-compose -f docker-compose.dev.yml up -d
```

2. Run the application:
```bash
mvn spring-boot:run
```

### Docker Setup

```bash
docker-compose up -d
```

The application will be available at `http://localhost:8080`

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login

### Products
- `GET /api/products` - List products (paginated)
- `GET /api/products/{id}` - Get product
- `GET /api/products/featured` - Featured products
- `GET /api/products/search?keyword=` - Search
- `POST /api/products` - Create product (SELLER/ADMIN)
- `PUT /api/products/{id}` - Update product
- `DELETE /api/products/{id}` - Delete product (ADMIN)

### Categories
- `GET /api/categories` - List categories
- `GET /api/categories/tree` - Category tree
- `GET /api/categories/{id}/breadcrumb` - Breadcrumb

### Cart
- `GET /api/cart` - Get cart
- `POST /api/cart/items` - Add item
- `PUT /api/cart/items/{id}` - Update quantity
- `DELETE /api/cart/items/{id}` - Remove item

### Orders
- `POST /api/orders` - Create from cart
- `GET /api/orders` - My orders
- `GET /api/orders/{id}` - Order detail
- `POST /api/orders/{id}/cancel` - Cancel order

### Payments
- `POST /api/payments/create-intent` - Create payment
- `POST /api/payments/confirm` - Confirm payment
- `POST /api/payments/refund` - Refund (ADMIN)

### Search
- `GET /api/search?q=&categoryId=&minPrice=&maxPrice=&minRating=&sortBy=`

### Admin
- `GET /api/admin/dashboard` - Dashboard
- `GET /api/admin/reports/sales?startDate=&endDate=` - Sales report

## Project Structure

```
src/main/java/com/daoninhthai/ecommerce/
├── config/          # Configuration classes
├── controller/      # REST controllers
├── dto/             # Data Transfer Objects
├── entity/          # JPA entities
├── exception/       # Exception handling
├── repository/      # Data repositories
├── security/        # JWT & security
└── service/         # Business logic
```

## License

MIT
