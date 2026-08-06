# E-Commerce Backend (Spring Boot + Java + Maven)

A complete, working REST API backend for an e-commerce application, built with **Java 17**, **Spring Boot 3.3**, and **Maven** (`pom.xml`).

## Features

- **JWT Authentication** — register/login, stateless token-based auth
- **Role-based access** — `CUSTOMER` and `ADMIN` roles
- **Product catalog** — CRUD, category filtering, search, pagination
- **Categories** — CRUD (admin-only writes)
- **Shopping cart** — add/update/remove items, per-user cart
- **Orders** — place order from cart, stock deduction, order history, admin order management
- **H2 in-memory DB** for instant local run (MySQL config included, just uncomment)
- **Sample data** auto-seeded on startup (products, categories, an admin user)
- **Global exception handling** with clean JSON error responses

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.3.4 |
| Build tool | Maven (`pom.xml`) |
| Security | Spring Security + JJWT (JWT) |
| Persistence | Spring Data JPA / Hibernate |
| Database | H2 (dev) / MySQL (prod-ready) |
| Boilerplate | Lombok |

## Project Structure

```
ecommerce-backend/
├── pom.xml
└── src/main/java/com/example/ecommerce/
    ├── EcommerceBackendApplication.java
    ├── config/          # Security, CORS, data seeder
    ├── controller/       # REST endpoints
    ├── dto/              # Request/response objects
    ├── exception/        # Custom exceptions + global handler
    ├── model/             # JPA entities
    ├── repository/       # Spring Data JPA repositories
    ├── security/          # JWT filter, util, user details service
    └── service/            # Business logic
```

## Running the Project

### Prerequisites
- JDK 17+
- Maven 3.6+ (or use the included `mvnw` if you generate one via `mvn -N wrapper:wrapper`)

### Steps
```bash
cd ecommerce-backend
mvn spring-boot:run
```

The API will start on **http://localhost:8080**.

On first run, sample data is auto-seeded:
- 3 categories (Electronics, Clothing, Books) with 5 products
- An admin user: **username: `admin`**, **password: `admin123`**

H2 console (dev only): `http://localhost:8080/h2-console`
(JDBC URL: `jdbc:h2:mem:ecommercedb`, user: `sa`, no password)

### Switching to MySQL
In `application.properties`, comment out the H2 block and uncomment/configure the MySQL block, then update credentials.

## API Endpoints

### Auth (public)
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new customer |
| POST | `/api/auth/login` | Login, returns JWT |

### Products
| Method | Endpoint | Auth |
|---|---|---|
| GET | `/api/products` | Public (supports `?categoryId=`, `?search=`, pagination) |
| GET | `/api/products/{id}` | Public |
| POST | `/api/products` | Admin |
| PUT | `/api/products/{id}` | Admin |
| DELETE | `/api/products/{id}` | Admin |

### Categories
| Method | Endpoint | Auth |
|---|---|---|
| GET | `/api/categories` | Public |
| GET | `/api/categories/{id}` | Public |
| POST / PUT / DELETE | `/api/categories/**` | Admin |

### Cart (requires login)
| Method | Endpoint |
|---|---|
| GET | `/api/cart` |
| POST | `/api/cart/items` |
| PUT | `/api/cart/items/{itemId}?quantity=` |
| DELETE | `/api/cart/items/{itemId}` |
| DELETE | `/api/cart` |

### Orders (requires login)
| Method | Endpoint | Auth |
|---|---|---|
| POST | `/api/orders` | Customer — place order from cart |
| GET | `/api/orders` | Customer — my order history |
| GET | `/api/orders/{id}` | Customer — order detail |
| GET | `/api/orders/admin/all` | Admin — all orders |
| PATCH | `/api/orders/admin/{id}/status?status=` | Admin — update status |

## Authentication Flow

1. `POST /api/auth/register` or `/api/auth/login` → returns a JWT `token`
2. Include it on subsequent requests: `Authorization: Bearer <token>`

### Example: Register
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"john","email":"john@example.com","password":"secret123","fullName":"John Doe"}'
```

### Example: Add to cart
```bash
curl -X POST http://localhost:8080/api/cart/items \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"productId":1,"quantity":2}'
```

### Example: Place order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"shippingAddress":"221B Baker Street, London"}'
```

## Notes

- JWT secret and expiry are in `application.properties` — change `app.jwt.secret` before deploying anywhere real.
- `spring.jpa.hibernate.ddl-auto=update` is fine for dev; use migrations (Flyway/Liquibase) for production.
