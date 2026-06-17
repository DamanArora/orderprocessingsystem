# Order Processing System

A Spring Boot backend for e-commerce order processing. Customers can place multi-item orders, track status, list orders, and cancel pending orders. A background scheduler automatically promotes `PENDING` orders to `PROCESSING` every 5 minutes.

## Tech Stack

- Java 21
- Spring Boot 4.1
- Spring Data JPA
- H2 in-memory database
- Gradle

## Getting Started

### Prerequisites

- JDK 21+
- No external database required (H2 runs in-memory)

### Run the application

```bash
./gradlew bootRun
```

The API is available at `http://localhost:8080`.

### Run tests

```bash
./gradlew test
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/orders` | Create a new order with multiple items |
| `GET` | `/api/orders/{orderId}` | Retrieve order details by ID |
| `GET` | `/api/orders?status=PENDING` | List all orders, optionally filtered by status |
| `PUT` | `/api/orders/{orderId}/status` | Update order status |
| `DELETE` | `/api/orders/{orderId}` | Cancel an order (PENDING only) |

### Order Statuses

`PENDING` → `PROCESSING` → `SHIPPED` → `DELIVERED`

Orders can also move from `PENDING` → `CANCELLED` via the cancel endpoint.

### Example: Create an order

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-123",
    "items": [
      {
        "productId": "prod-1",
        "productName": "Widget",
        "quantity": 2,
        "unitPrice": 19.99
      },
      {
        "productId": "prod-2",
        "productName": "Gadget",
        "quantity": 1,
        "unitPrice": 49.50
      }
    ]
  }'
```

### Example: Get order by ID

```bash
curl http://localhost:8080/api/orders/1
```

### Example: List orders by status

```bash
curl "http://localhost:8080/api/orders?status=PENDING"
```

### Example: Update status

```bash
curl -X PUT http://localhost:8080/api/orders/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "SHIPPED"}'
```

### Example: Cancel order

```bash
curl -X DELETE http://localhost:8080/api/orders/1
```

## Background Job

`OrderProcessingScheduler` runs every 5 minutes (configurable via `order.scheduler.pending-to-processing-interval-ms` in `application.yaml`) and moves all `PENDING` orders to `PROCESSING`.

## Project Structure

```
src/main/java/OrderProcessingSystem/
├── controller/     REST API endpoints
├── dto/            Request/response objects
├── exception/      Custom exceptions and global handler
├── mapper/         Entity ↔ DTO mapping
├── model/          JPA entities and OrderStatus enum
├── repository/     Spring Data JPA repositories
├── scheduler/      Background status promotion job
└── service/        Business logic and status transition rules
```

## AI Tool Usage (Cursor)

This project was built with extensive use of Cursor AI. Below is a summary of how it was used, issues encountered, and how they were addressed.

| Area | How Cursor was used | Issues found | Resolution |
|------|---------------------|--------------|------------|
| **Scaffolding** | Generated domain model, DTOs, repository, service, and controller from the assignment requirements | Initial scaffold included `session-jdbc` instead of data persistence dependencies | Replaced with `spring-boot-starter-data-jpa`, H2, and validation |
| **Status transitions** | Designed allowed transition map (`PENDING→PROCESSING/CANCELLED`, etc.) | Needed clear rules for manual updates vs. scheduler | Encoded transitions in `OrderService` with validation; scheduler only handles `PENDING→PROCESSING` |
| **Lazy loading** | Mapped entities to DTOs inside `@Transactional` service methods | Risk of `LazyInitializationException` when accessing order items | Kept all read/mapping logic inside transactional service layer |
| **Scheduler** | Implemented `@Scheduled` job with configurable interval | Hard-coded 5-minute interval not test-friendly | Externalized to `application.yaml`; test profile uses 1-second interval |
| **Tests** | Generated service and controller integration tests | MockMvc not auto-wired in Spring Boot 4 test setup | Used `@SpringBootTest` with `@Autowired MockMvc` (provided by `spring-boot-starter-webmvc-test`) |
| **Cancel logic** | Separate cancel endpoint enforcing PENDING-only rule | Cancel could be confused with status update API | Dedicated `DELETE /api/orders/{id}` with explicit validation message |

## Design Decisions

- **H2 in-memory DB** — Keeps setup zero-config for reviewers while using real JPA persistence.
- **Explicit status transition rules** — Prevents invalid jumps (e.g., `PENDING` directly to `DELIVERED`).
- **Separate cancel endpoint** — Clearer API semantics than overloading the status update endpoint.
- **DTO layer** — Keeps JPA entities out of the REST contract and supports validation annotations.
# orderprocessingsystem
# orderprocessingsystem
# orderprocessingsystem
# orderprocessingsystem
# orderprocessingsystem
