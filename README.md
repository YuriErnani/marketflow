# MarketFlow

An e-commerce backend built as **microservices** with Java 21, Spring Boot 4 and Spring Cloud, focused on data consistency across services, concurrency control and asynchronous messaging.

[![CI](https://github.com/YuriErnani/marketflow/actions/workflows/ci.yml/badge.svg)](https://github.com/YuriErnani/marketflow/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-21-4F46E5?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2-4F46E5?logo=springboot&logoColor=white)
![Spring Cloud](https://img.shields.io/badge/Spring_Cloud-2026.0-4F46E5?logo=spring&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-4F46E5?logo=postgresql&logoColor=white)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-4-4F46E5?logo=rabbitmq&logoColor=white)
![Docker](https://img.shields.io/badge/Docker_Compose-ready-4F46E5?logo=docker&logoColor=white)

[Getting started](#getting-started) · [Architecture](#architecture) · [API reference](#api-reference) · [Engineering decisions](#engineering-decisions)

> [!NOTE]
> This project is the microservices evolution of [MarketFlow API](https://github.com/YuriErnani/marketflow-api), a modular monolith. The business rules are the same; what changes is how the system is split, how the services talk to each other and how consistency is kept without a single database.

## Table of contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Purchase flow](#purchase-flow)
- [Order lifecycle](#order-lifecycle)
- [Engineering decisions](#engineering-decisions)
- [Tech stack](#tech-stack)
- [Getting started](#getting-started)
- [Configuration](#configuration)
- [API reference](#api-reference)
- [Testing](#testing)
- [Project structure](#project-structure)
- [From monolith to microservices](#from-monolith-to-microservices)
- [Known limitations](#known-limitations)

## Overview

MarketFlow covers the full purchase flow of an online store. Customers browse the catalog, manage a cart, place orders and pay for them. Administrators manage categories, products, stock and order fulfillment.

The project goes beyond CRUD and addresses problems that distributed systems face:

- **Consistency without a shared database.** Each service owns its data. Checkout, payment and cancellation coordinate three services and never leave the order and the stock out of sync in the normal flow.
- **Concurrency.** Two customers buying the last unit never oversell the stock, and a double click never creates two orders or two charges.
- **Idempotency.** Every operation that crosses a service boundary can be safely retried: events, stock reservations and payments.
- **Messaging.** Creating a product publishes an event, and the stock is created asynchronously by another service.
- **Security.** Stateless JWT authentication for users, a separate internal key for service-to-service calls, and internal routes that are never exposed by the gateway.

| Service | Capabilities |
| :--- | :--- |
| **user-service** | Customer sign-up, JWT issuing (2-hour tokens), account management and deactivation, admin bootstrap from environment variables |
| **catalog-service** | Categories and products with paginated search, filters by name, category and price range, sorting, and the `ProductCreated` event |
| **inventory-service** | Available and reserved quantities, stock entries, movement history, low-stock report, and internal reservation, release and confirmation |
| **order-service** | One cart per customer with live prices, checkout with price snapshots and stock reservation, payment, cancellation and status changes |
| **payment-service** | Simulated payment approval or decline, idempotent by order, and the payment history |
| **api-gateway** | Single entry point that routes every public request to the right service |

## Architecture

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/architecture-dark.svg">
  <img alt="The HTTP client calls the API Gateway, which routes requests to five services. The order-service calls the catalog, inventory and payment services over internal HTTP. The catalog-service publishes a ProductCreated event to RabbitMQ, consumed by the inventory-service. Each service has its own PostgreSQL database." src="docs/images/architecture-light.svg">
</picture>

| Service | Port | Database | Talks to |
| :--- | :---: | :--- | :--- |
| api-gateway | `8080` | | every service, for public routes |
| user-service | `8081` | `user_db` | |
| catalog-service | `8082` | `catalog_db` | RabbitMQ (publishes) |
| inventory-service | `8083` | `inventory_db` | RabbitMQ (consumes) |
| order-service | `8084` | `order_db` | catalog, inventory and payment, over internal HTTP |
| payment-service | `8085` | `payment_db` | |

The services communicate in three ways:

| Style | Used for | Technology |
| :--- | :--- | :--- |
| **Public HTTP** | Every client request, always through the gateway | Spring Cloud Gateway Server Web MVC |
| **Internal HTTP** | Steps that need an immediate answer, such as reserving stock during checkout | Spring Cloud OpenFeign, with an internal API key |
| **Events** | Reactions that can happen a moment later, such as creating the stock of a new product | RabbitMQ topic exchange `catalog.events` |

Each service follows the same internal layout: `controller`, `service`, `repository`, `entity`, `dto`, `exception` and `security`, plus `client` for Feign clients and `event` for messaging.

## Purchase flow

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/purchase-flow-dark.svg">
  <img alt="Sequence of the checkout and the payment. Checkout: the order-service locks the cart, gets current prices from the catalog-service, creates a pending order, reserves the stock in the inventory-service and empties the cart. Payment: the order-service locks the order, charges the total in the payment-service and, if approved, confirms the reservation and marks the order as paid. If declined, the order stays pending." src="docs/images/purchase-flow-light.svg">
</picture>

If any step of the checkout fails, the order is not created, the cart is kept and no stock is reserved.

## Order lifecycle

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/order-lifecycle-dark.svg">
  <img alt="Order states: pending, paid, shipped and delivered. A pending order can be canceled by the customer or an admin, and a declined payment keeps the order pending." src="docs/images/order-lifecycle-light.svg">
</picture>

| Transition | Who | Effect on the stock |
| :--- | :--- | :--- |
| checkout → `PENDING` | Customer | Reserved: available decreases, reserved increases |
| `PENDING` → `PAID` | Customer, through payment | Confirmed: the reserved units leave the stock |
| `PAID` → `SHIPPED` → `DELIVERED` | Admin | None |
| `PENDING` → `CANCELED` | Customer (own orders) or admin | Released: the reserved units return to available |

The allowed transitions live in a single place, the `OrderStatus` enum, and the entity rejects any other change with `409 Conflict`.

## Engineering decisions

| Problem | Decision |
| :--- | :--- |
| Services sharing data | **Database per service.** One PostgreSQL server with five databases. Services keep only IDs of other services' data, never foreign keys |
| Two customers buying the last unit at the same time | Pessimistic locking (`SELECT ... FOR UPDATE`) on stock rows. The second reservation waits and gets `409 Conflict` |
| Deadlocks between orders with several products | Stock rows are always locked in the same order, by product ID |
| A double click on checkout | The cart rows are locked. The second request waits, finds the cart empty and gets `400 Bad Request` |
| Paying and canceling the same order at the same time | The order row is locked before any external call. Optimistic locking (`@Version`) was rejected: it detects the conflict only at the end, after the customer has already been charged |
| Duplicate calls between services | Reservation, release and confirmation are idempotent by order ID. The stock is locked **before** checking whether the operation was already done |
| Charging an order twice | The payment-service returns the existing approval for an order that is already paid. A partial unique index allows many declined attempts but only one approved payment per order |
| An event published for data that was rolled back | Events are published only after the commit, with `@TransactionalEventListener(AFTER_COMMIT)` |
| The same event delivered twice | RabbitMQ delivers at least once, so the consumer is idempotent and checks whether the stock already exists |
| Service-to-service authentication | An internal API key in the `X-Internal-Api-Key` header, compared in constant time, granting a `SERVICE` role that no user has. Internal routes live under `/internal` and are not routed by the gateway |
| Validating users in every service | Only the user-service issues JWTs. The other services validate the signature locally, with no call per request |
| A slow or unavailable service | Feign timeouts of 2 seconds to connect and 5 seconds to respond. Downstream errors are translated into domain errors, or into `503 Service Unavailable` |
| Prices changing after a purchase | Order items keep a snapshot of the product name and price. The cart, on the other hand, always shows current prices |
| Clients sending tampered amounts | The payment amount is always the order total calculated on the server |
| Probing for other customers' orders | `404 Not Found` instead of `403 Forbidden`, so the existence of an order is not disclosed |
| Code shared between services | Small classes, such as the token validation, are copied on purpose instead of extracted into a shared library, so services can evolve and deploy independently |
| Schema evolution | Versioned Flyway migrations per service, with Hibernate set to `ddl-auto=validate` |
| Monetary precision | `BigDecimal` in the application and `NUMERIC` in the database |
| Consistent error responses | Problem Details (RFC 9457) for every error, including `401` and `403` raised by the security filter chain |
| BCrypt's 72-byte input limit | A custom validator that limits passwords by bytes, not characters |

## Tech stack

| Area | Technology |
| :--- | :--- |
| Language | Java 21 |
| Framework | Spring Boot 4.2 (Web MVC, Data JPA, Security, Validation, Actuator) |
| Microservices | Spring Cloud 2026.0 (Gateway Server Web MVC, OpenFeign) |
| Messaging | RabbitMQ 4, Spring AMQP, Jackson 3 |
| Authentication | Spring Security, JWT (`java-jwt`), BCrypt |
| Persistence | PostgreSQL 17, Hibernate, Flyway |
| Documentation | springdoc-openapi (OpenAPI 3, Swagger UI) |
| Build | Maven, Lombok |
| Containers | Docker (multi-stage builds, non-root user), Docker Compose |
| CI | GitHub Actions |
| API testing | Postman |

## Getting started

### Prerequisites

- Git
- [Docker Desktop](https://www.docker.com/products/docker-desktop/)
- To run a single service from an IDE: JDK 21

### 1. Clone the repository

```bash
git clone https://github.com/YuriErnani/marketflow.git
cd marketflow
```

### 2. Create the environment file

```bash
cp .env.example .env
```

On Windows, use `copy .env.example .env`. Then fill in the values described in [Configuration](#configuration).

> [!IMPORTANT]
> `.env` contains secrets and is ignored by Git. Never commit it.

### 3. Start everything

```bash
docker compose up -d --build
```

This starts eight containers: PostgreSQL, RabbitMQ, the five services and the gateway. On the first start, PostgreSQL creates the five databases, Flyway creates each schema and the first administrator is created.

```bash
docker compose ps                        # container status
docker compose logs -f order-service     # logs of one service
docker compose stop                      # stop the containers and keep the data
```

### 4. Verify

```bash
curl http://localhost:8080/actuator/health
```

```json
{"status":"UP"}
```

The RabbitMQ management UI is available at `http://localhost:15672`, with the credentials from `.env`.

### Running a service from the IDE

Each service reads `../.env` and defaults to `localhost`, so a single service can run from the IDE while the rest runs in Docker:

```bash
docker compose stop order-service
# then run OrderServiceApplication from the IDE
```

> [!TIP]
> Inside a container, `localhost` is the container itself. That is why `docker-compose.yml` sets every address explicitly, such as `INVENTORY_SERVICE_URL=http://inventory-service:8083`.

## Configuration

All secrets are provided through environment variables, loaded from `.env`.

| Variable | Required | Description |
| :--- | :---: | :--- |
| `POSTGRES_USER` | Yes | PostgreSQL user, shared by all services |
| `POSTGRES_PASSWORD` | Yes | PostgreSQL password |
| `RABBITMQ_USER` | Yes | RabbitMQ user |
| `RABBITMQ_PASSWORD` | Yes | RabbitMQ password |
| `JWT_SECRET` | Yes | Secret used to sign tokens in the user-service and validate them in the others |
| `INTERNAL_API_KEY` | Yes | Key required by `/internal` endpoints |
| `ADMIN_EMAIL` | No | Email of the first administrator |
| `ADMIN_PASSWORD` | No | Password of the first administrator |

The administrator is created only when both `ADMIN_EMAIL` and `ADMIN_PASSWORD` are set and no administrator exists yet.

The addresses between containers (`DB_HOST`, `RABBITMQ_HOST` and the `*_SERVICE_URL` variables) are already set in `docker-compose.yml`.

To generate a random secret for `JWT_SECRET` and `INTERNAL_API_KEY`:

```bash
openssl rand -base64 32
```

```powershell
# PowerShell
$bytes = New-Object byte[] 32
[Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
[Convert]::ToBase64String($bytes)
```

### Exposed ports

| Port | Component |
| :---: | :--- |
| `8080` | API Gateway, the entry point for clients |
| `8081` to `8085` | Services, exposed for local testing |
| `5433` | PostgreSQL (mapped from `5432` to avoid conflicts with a local installation) |
| `5672`, `15672` | RabbitMQ and its management UI |

## API reference

Each service documents its own endpoints with Swagger UI:

| Service | Swagger UI |
| :--- | :--- |
| user-service | `http://localhost:8081/swagger-ui.html` |
| catalog-service | `http://localhost:8082/swagger-ui.html` |
| inventory-service | `http://localhost:8083/swagger-ui.html` |
| order-service | `http://localhost:8084/swagger-ui.html` |
| payment-service | `http://localhost:8085/swagger-ui.html` |

Clients use the gateway, at `http://localhost:8080`. All public endpoints are prefixed with `/api/v1`.

### Authentication

Protected endpoints require a bearer token obtained from the login endpoint:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "customer@example.com", "password": "your-password"}'
```

```json
{
  "token": "eyJhbGciOiJIUzI1NiIs...",
  "type": "Bearer"
}
```

```bash
curl http://localhost:8080/api/v1/cart \
  -H "Authorization: Bearer <token>"
```

### Endpoints

**Access:** Public, Authenticated (any signed-in user), Customer, Admin.

| Method | Endpoint | Service | Access | Description |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/auth/register` | user | Public | Register a customer |
| `POST` | `/auth/login` | user | Public | Log in and receive a JWT |
| `GET` | `/users/me` | user | Authenticated | Get your account |
| `PUT` | `/users/me` | user | Authenticated | Update name and email |
| `PUT` | `/users/me/password` | user | Authenticated | Change your password |
| `DELETE` | `/users/me` | user | Authenticated | Deactivate your account |
| `GET` | `/categories` | catalog | Public | List categories |
| `GET` | `/categories/{id}` | catalog | Public | Get a category |
| `POST` | `/categories` | catalog | Admin | Create a category |
| `PUT` | `/categories/{id}` | catalog | Admin | Update a category |
| `GET` | `/products` | catalog | Public | Search products (paginated) |
| `GET` | `/products/{id}` | catalog | Public | Get a product |
| `POST` | `/products` | catalog | Admin | Create a product and publish `ProductCreated` |
| `PUT` | `/products/{id}` | catalog | Admin | Update a product |
| `PATCH` | `/products/{id}/status` | catalog | Admin | Activate or deactivate a product |
| `GET` | `/stocks/{productId}` | inventory | Admin | Get available and reserved quantities |
| `POST` | `/stocks/{productId}/entries` | inventory | Admin | Add stock |
| `GET` | `/stocks/{productId}/movements` | inventory | Admin | Get the movement history, newest first (paginated) |
| `GET` | `/stocks/low` | inventory | Admin | List products at or below a threshold (default `5`) |
| `GET` | `/cart` | order | Customer | Get the cart with current prices, subtotals and total |
| `POST` | `/cart/items` | order | Customer | Add a product, or increase its quantity |
| `PUT` | `/cart/items/{productId}` | order | Customer | Set an item's quantity (1 to 100) |
| `DELETE` | `/cart/items/{productId}` | order | Customer | Remove an item |
| `POST` | `/orders` | order | Customer | Check out the cart |
| `GET` | `/orders` | order | Authenticated | List orders, newest first. Customers see their own and admins see all |
| `GET` | `/orders/{id}` | order | Authenticated | Get an order with its items |
| `POST` | `/orders/{id}/pay` | order | Customer | Pay for a pending order |
| `POST` | `/orders/{id}/cancel` | order | Authenticated | Cancel a pending order and release its stock |
| `PATCH` | `/orders/{id}/status` | order | Admin | Change the status to `SHIPPED` or `DELIVERED` |
| `GET` | `/payments` | payment | Admin | List all payments (paginated) |
| `GET` | `/payments/orders/{orderId}` | payment | Admin | List the payment attempts of an order |

### Internal endpoints

These endpoints are used only between services. They require the `X-Internal-Api-Key` header and are **not** routed by the gateway.

| Method | Endpoint | Service | Called by | Description |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/internal/v1/reservations` | inventory | order | Reserve the stock of an order, all or nothing |
| `POST` | `/internal/v1/reservations/{orderId}/release` | inventory | order | Release a reservation when an order is canceled |
| `POST` | `/internal/v1/reservations/{orderId}/confirm` | inventory | order | Write off a reservation when an order is paid |
| `POST` | `/internal/v1/payments` | payment | order | Charge an order |

### Product search

`GET /products` accepts the following query parameters, all optional:

| Parameter | Description |
| :--- | :--- |
| `name` | Case-insensitive name search |
| `categoryId` | Category filter |
| `minPrice`, `maxPrice` | Price range |
| `page`, `size` | Zero-based page number and page size (default `10`, maximum `50`) |
| `sort` | `name` (default), `price` or `createdAt`, for example `price,desc` |

### Simulated payments

The payment-service approves every payment up to a configurable limit, `payment.simulation.approval-limit` (default `5000.00`), and declines the ones above it. This makes both paths easy to test.

| Scenario | Response from `POST /orders/{id}/pay` |
| :--- | :--- |
| Approved | `200 OK`, order `PAID` |
| Declined | `402 Payment Required`, order stays `PENDING` and can be paid again or canceled |
| Order not pending | `409 Conflict` |
| Payment service unavailable | `503 Service Unavailable`. Retrying is safe: an approved payment is never charged twice |

### Errors

Every error response follows the Problem Details format ([RFC 9457](https://www.rfc-editor.org/rfc/rfc9457)), with extra fields when they help the client:

```json
{
  "type": "about:blank",
  "title": "Insufficient Stock",
  "status": 409,
  "detail": "Product 23 does not have enough stock.",
  "instance": "/api/v1/orders",
  "productId": 23
}
```

## Testing

### End-to-end tests

The [`postman`](postman) folder contains one collection per service and a shared environment, with hundreds of automated assertions. Each run creates its own data, so the collections can be executed repeatedly without resetting the databases.

| Collection | What it covers | Services it needs |
| :--- | :--- | :--- |
| `user-service` | Sign-up, login, account management, validation | user |
| `catalog-service` | Categories, products, search, and the `ProductCreated` message in RabbitMQ | user, catalog, RabbitMQ |
| `inventory-service` | Stock, movements, low stock, and internal reservation, release and confirmation | user, catalog, inventory, RabbitMQ |
| `order-service` | Cart, checkout, queries, cancellation, payment and the full order lifecycle | all services |
| `payment-service` | Approvals, declines, idempotency and payment history | user, payment |
| `api-gateway` | Routing to every service and blocking of internal routes | all services |

1. Import the collections and `postman/marketflow-microservices-local.postman_environment.json` into Postman.
2. In the environment, fill in the **current value** of `adminEmail`, `adminPassword`, `rabbitUser`, `rabbitPassword` and `internalApiKey`, matching your `.env`.
3. Select the environment and run a collection in the **Collection Runner**.

> [!WARNING]
> Run the collections only against a local environment. They create users, products and orders.

### Continuous integration

On every push and pull request to `main`, the [CI workflow](.github/workflows/ci.yml) runs once for each service, in parallel:

1. Starts temporary PostgreSQL and RabbitMQ containers and creates the five databases.
2. Builds and verifies the service. Its startup test applies every Flyway migration to an empty database and validates the entity mappings against it.
3. Builds the service's Docker image.

## Project structure

```text
marketflow
├── .github/workflows/ci.yml       # CI pipeline
├── api-gateway/                   # Spring Cloud Gateway: routes for every service
├── user-service/                  # Users and JWT issuing
├── catalog-service/               # Categories, products and the ProductCreated event
├── inventory-service/             # Stock, movements, reservations
├── order-service/                 # Cart, checkout, orders and payment orchestration
├── payment-service/               # Simulated payments
├── infra/postgres/                # Script that creates the five databases
├── docs/images/                   # README diagrams
├── postman/                       # End-to-end test collections
├── .env.example
└── docker-compose.yml
```

Each service is an independent Spring Boot project, with its own `pom.xml`, `Dockerfile` and Flyway migrations:

```text
order-service
├── src/main/java/br/com/marketflow/order
│   ├── client/                    # Feign clients for catalog, inventory and payment
│   ├── config/                    # OpenAPI configuration
│   ├── controller/
│   ├── dto/
│   ├── entity/
│   ├── exception/
│   ├── repository/
│   ├── security/                  # JWT validation
│   └── service/
├── src/main/resources
│   ├── db/migration/              # Flyway migrations
│   └── application.properties
├── Dockerfile
└── pom.xml
```

## From monolith to microservices

| Aspect | [Monolith](https://github.com/YuriErnani/marketflow-api) | Microservices |
| :--- | :--- | :--- |
| Deployment | One application | Five services and a gateway |
| Database | One database, with foreign keys between modules | Five databases, linked only by IDs |
| Communication | Method calls inside one transaction | HTTP (OpenFeign) and events (RabbitMQ) |
| Consistency | One ACID transaction for the whole checkout | Local transactions, all-or-nothing reservations, idempotent operations and locks |
| Authentication | Token issued and validated by the same application | Issued by the user-service, validated locally by every service |
| Stock creation | In the same transaction as the product | Asynchronously, from the `ProductCreated` event |

## Known limitations

- **No distributed transactions.** Checkout and payment span several databases. In rare failure cases, such as the order commit failing right after the stock was reserved, or a call timing out after the other service has already completed it, a reservation can be left without an order. A Saga with compensation would close this gap.
- **No refunds.** A paid order cannot be canceled.
- **Events can be lost.** If RabbitMQ is down when a product is created, the `ProductCreated` event is not sent and the product has no stock record. The Outbox pattern would guarantee delivery.
- **Deactivated accounts** keep access to the other services until their token expires, because those services validate the token without calling the user-service.
- **Every service port is exposed** in Docker Compose for local testing. In production, only the gateway should be reachable.
- **Payments are simulated.**

## Author

**Yuri Ernani** · [GitHub](https://github.com/YuriErnani)
