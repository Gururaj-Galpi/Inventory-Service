# Inventory Service - Microservice

A Spring Boot microservice for managing product inventory with batch tracking and expiry date management.

## Table of Contents
- [Overview](#overview)
- [Features](#features)
- [Architecture](#architecture)
- [Technology Stack](#technology-stack)
- [Project Setup](#project-setup)
- [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)
- [Testing](#testing)
- [Database Schema](#database-schema)

## Overview

This microservice manages inventory of products across multiple batches with different expiry dates. It implements a FIFO (First In, First Out) strategy for inventory deduction based on expiry dates, ensuring products with earlier expiry dates are consumed first.

## Features

- ✅ **Product Inventory Management** - Track inventory across multiple products
- ✅ **Batch Tracking** - Each product can have multiple batches with different expiry dates
- ✅ **FIFO Strategy** - Automatic deduction from batches with earliest expiry dates
- ✅ **Factory Design Pattern** - Extensible inventory handling strategies (FIFO/LIFO)
- ✅ **REST API** - Two essential endpoints for inventory operations
- ✅ **H2 In-Memory Database** - Quick setup with embedded database
- ✅ **Liquibase Integration** - Automated schema creation and data loading
- ✅ **Comprehensive Testing** - Unit tests and integration tests
- ✅ **API Documentation** - Swagger/OpenAPI documentation
- ✅ **Exception Handling** - Global exception handler with proper error responses

## Architecture

### Design Patterns Used

1. **Factory Pattern** - `InventoryHandlerFactory` creates different inventory handling strategies
2. **Strategy Pattern** - Different inventory handlers (FIFO, LIFO) implement common interface
3. **Repository Pattern** - Data access abstraction with Spring Data JPA
4. **DTO Pattern** - Separation of entity and API models

### Project Structure

```
src/main/java/com/inventory/inventory/
├── controller/           # REST API controllers
├── dto/                  # Data Transfer Objects
├── entity/               # JPA entities
├── exception/            # Custom exceptions and global handler
├── repository/           # Spring Data JPA repositories
├── service/              # Business logic layer
│   └── handler/          # Factory pattern implementations
└── InventoryApplication.java

src/main/resources/
├── db/changelog/         # Liquibase changelogs
│   ├── changes/          # Schema and data loading scripts
│   └── data/             # CSV data files
└── application.yml       # Application configuration

src/test/java/
├── controller/           # Integration tests
└── service/              # Unit tests
```

## Technology Stack

- **Java 17**
- **Spring Boot 3.5.9**
- **Spring Data JPA**
- **Spring Validation**
- **H2 Database** (in-memory)
- **Liquibase** (database migration)
- **Lombok** (reduce boilerplate)
- **JUnit 5** (testing)
- **Mockito** (mocking framework)
- **SpringDoc OpenAPI 2.3.0** (API documentation)
- **Maven** (build tool)

## Project Setup

### Prerequisites

- Java 17 or higher
- Maven 3.6+

### Installation

1. Clone the repository:
```bash
git clone <repository-url>
cd inventory
```

2. Build the project:
```bash
mvn clean install
```

## Running the Application

### Using Maven

```bash
mvn spring-boot:run
```

### Using JAR

```bash
mvn clean package
java -jar target/inventory-0.0.1-SNAPSHOT.jar
```

The application will start on **port 8081**.

### Accessing the Application

- **Application URL**: http://localhost:8081
- **H2 Console**: http://localhost:8081/h2-console
  - JDBC URL: `jdbc:h2:mem:inventorydb`
  - Username: `sa`
  - Password: (leave empty)
- **Swagger UI**: http://localhost:8081/swagger-ui.html
- **API Docs**: http://localhost:8081/api-docs

## API Documentation

### Endpoints

#### 1. Get Inventory Batches by Product ID
```http
GET /inventory/{productId}
```

**Description:** Returns product inventory with batches sorted by expiry date for a given product.

**Response:**
```json
{
  "productId": 1001,
  "productName": "Laptop",
  "batches": [
    {
      "batchId": 1,
      "quantity": 68,
      "expiryDate": "2026-06-25"
    },
    {
      "batchId": 2,
      "quantity": 30,
      "expiryDate": "2026-08-15"
    }
  ]
}
```

#### 2. Update Inventory (After Order)
```http
POST /inventory/update
Content-Type: application/json

{
  "productId": 1001,
  "quantity": 10
}
```

**Description:** Updates inventory after an order is placed using FIFO strategy.

**Response:**
```json
{
  "success": true,
  "message": "Inventory updated successfully for product ID: 1001",
  "remainingQuantity": 58
}
```

#### 3. Check Inventory Availability
```http
POST /inventory/check-availability
Content-Type: application/json

{
  "productId": 1001,
  "quantity": 10
}
```

**Description:** Checks if sufficient inventory is available for a product. Used by other services to communicate with Inventory Service.

**Response (Available):**
```json
{
  "available": true,
  "message": "Inventory available for product ID: 1001",
  "availableQuantity": 68,
  "requestedQuantity": 10,
  "productId": 1001
}
```

**Response (Unavailable):**
```json
{
  "available": false,
  "message": "Insufficient inventory for product ID: 1001. Required: 100, Available: 68",
  "availableQuantity": 68,
  "requestedQuantity": 100,
  "productId": 1001
}
```

**Response (Product Not Found):**
```json
{
  "available": false,
  "message": "Product not found with ID: 9999",
  "availableQuantity": 0,
  "requestedQuantity": 10,
  "productId": 9999
}
```

### Error Responses

#### Product Not Found (404)
```json
{
  "status": 404,
  "message": "Product not found with ID: 9999",
  "timestamp": "2026-01-21T06:30:00"
}
```

#### Insufficient Inventory (400)
```json
{
  "status": 400,
  "message": "Insufficient inventory for product ID: 1001. Required: 100, Available: 68",
  "timestamp": "2026-01-21T06:30:00"
}
```

#### Validation Error (400)
```json
{
  "status": 400,
  "errors": {
    "productId": "Product ID is required",
    "quantity": "Quantity must be positive"
  },
  "timestamp": "2026-01-21T06:30:00"
}
```

## Testing

### Run All Tests

```bash
mvn test
```

### Run Specific Test Class

```bash
mvn test -Dtest=InventoryServiceTest
```

### Test Coverage

The project includes:
- **Unit Tests** - Service layer and handler logic with Mockito
- **Integration Tests** - Full REST API testing with MockMvc

### Sample Test Execution

```bash
# Run unit tests
mvn test -Dtest=*Test

# Run integration tests
mvn test -Dtest=*IntegrationTest

# Generate test report
mvn surefire-report:report
```

## Database Schema

### Products Table

| Column       | Type         | Constraints    |
|-------------|--------------|----------------|
| product_id  | BIGINT       | PRIMARY KEY    |
| product_name| VARCHAR(255) | NOT NULL       |

### Inventory Batches Table

| Column       | Type    | Constraints                    |
|-------------|---------|--------------------------------|
| batch_id    | BIGINT  | PRIMARY KEY                    |
| product_id  | BIGINT  | FOREIGN KEY → products         |
| quantity    | INT     | NOT NULL                       |
| expiry_date | DATE    | NOT NULL                       |

### Sample Data

**Products:**
- 1001 - Laptop
- 1002 - Smartphone
- 1003 - Tablet
- 1004 - Headphones
- 1005 - Smartwatch

**Inventory Batches:**
```
batch_id | product_id | quantity | expiry_date
---------|------------|----------|-------------
1        | 1001       | 68       | 2026-06-25
2        | 1005       | 52       | 2026-05-30
3        | 1004       | 20       | 2026-08-12
...
```

## FIFO Inventory Strategy

The service uses **FIFO (First In, First Out)** based on expiry dates:

1. When an order is placed, batches are sorted by expiry date (earliest first)
2. Inventory is deducted from the batch with the earliest expiry date
3. If a batch is depleted, the next batch is used
4. This ensures products with earlier expiry dates are consumed first

### Example:

**Initial State:**
- Batch 1: 30 units, expires 2026-03-15
- Batch 2: 50 units, expires 2026-06-20

**Order: 40 units**

**Result:**
- Batch 1: 0 units (fully depleted)
- Batch 2: 40 units (10 units deducted)

## Factory Pattern Implementation

The `InventoryHandlerFactory` allows easy extension with new inventory strategies:

```java
// Get FIFO handler
InventoryHandler fifoHandler = factory.getHandler("fifoInventoryHandler");

// Get LIFO handler
InventoryHandler lifoHandler = factory.getHandler("lifoInventoryHandler");
```

### Adding New Strategies

1. Implement `InventoryHandler` interface
2. Annotate with `@Component("strategyName")`
3. Factory automatically registers the new strategy

## Configuration

### Application Properties

Key configurations in `application.properties`:

```properties
server.port=8081

spring.datasource.url=jdbc:h2:mem:inventorydb
spring.datasource.username=sa
spring.datasource.password=

spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

spring.liquibase.change-log=classpath:db/changelog/db.changelog-master.xml

springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
```

## Troubleshooting

### H2 Console Not Accessible

Ensure H2 console is enabled in `application.properties`:
```properties
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

### Liquibase Errors

Check that all changelog files exist:
- `db/changelog/db.changelog-master.xml`
- `db/changelog/changes/*.xml`
- `db/changelog/data/*.csv`

### Port Already in Use

Change the port in `application.properties`:
```properties
server.port=8082
```

## Future Enhancements

- [ ] Add authentication and authorization
- [ ] Implement batch expiry notifications
- [ ] Add inventory reservation for pending orders
- [ ] Support for multiple warehouses
- [ ] Real-time inventory updates via WebSocket
- [ ] Inventory analytics and reporting

## License

This project is created for educational purposes as part of a Java Microservices Assignment.
