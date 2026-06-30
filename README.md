# Warehouse Allocation System

Enterprise-level Spring Boot application for managing warehouse stock allocation, automatic warehouse selection, stock transfers, allocation history, and warehouse soft deletion.

## Technology Stack

- Java 17
- Spring Boot 3.3.5
- Spring Web
- Spring Data JPA
- Bean Validation
- MySQL 8.0+ database
- Swagger/OpenAPI using springdoc-openapi
- JUnit 5, Mockito, AssertJ
- JaCoCo test coverage report

## Main Features

- Warehouse CRUD operations
- Activate, deactivate, and soft delete warehouses
- Product creation and listing
- Warehouse inventory upsert
- Allocate product stock from a selected warehouse
- Automatically allocate from the active warehouse with the highest available stock
- Prevent negative stock allocation
- Capacity validation when creating or changing inventory and transferring stock
- Stock transfer between warehouses
- Allocation history with timestamps
- Search allocation history by product, warehouse, and date range
- Pagination and sorting for allocation search
- Optimistic locking on inventory records using `@Version`
- Centralized exception handling
- Audit logs for allocation and stock transfer operations
- Swagger UI documentation

## Run the Application

### Prerequisites

- MySQL 8.0+ installed and running
- Java 17+
- Maven 3.6+

### Database Setup

```bash
# Create database
mysql -u root -p
CREATE DATABASE warehouse_data;
EXIT;
```

### Start Application

```bash
mvn spring-boot:run
```

The application starts on:

```text
http://localhost:8080
```

## Swagger Documentation

Open:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON:

```text
http://localhost:8080/api-docs
```

## MySQL Database Configuration

Connection Details (default):

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/warehouse_data
spring.datasource.username=root
spring.datasource.password=Venky@133
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

**Note**: Update credentials in `src/main/resources/application.properties` as needed.

## Verify Database

```sql
USE warehouse_data;
SHOW TABLES;
SELECT COUNT(*) as warehouse_count FROM warehouses;
SELECT COUNT(*) as product_count FROM products;
SELECT COUNT(*) as inventory_count FROM warehouse_inventory;
```

## Run Tests and Coverage

```bash
mvn test
```

JaCoCo report:

```text
target/site/jacoco/index.html
```

## Important API Examples

Create warehouse:

```http
POST /api/warehouses
Content-Type: application/json

{
  "name": "East Distribution Center",
  "location": "Kolkata",
  "capacity": 700
}
```

Create product:

```http
POST /api/products
Content-Type: application/json

{
  "name": "Mouse",
  "sku": "MOU-400",
  "totalStock": 300
}
```

Create or update inventory:

```http
POST /api/inventory
Content-Type: application/json

{
  "warehouseId": 1,
  "productId": 1,
  "availableQuantity": 150
}
```

Allocate from a specific warehouse:

```http
POST /api/allocations
Content-Type: application/json

{
  "productId": 1,
  "quantity": 20,
  "warehouseId": 1
}
```

Automatic allocation:

```http
POST /api/allocations
Content-Type: application/json

{
  "productId": 1,
  "quantity": 20
}
```

Search allocation history:

```http
GET /api/allocations?productId=1&warehouseId=1&page=0&size=10&sort=allocatedAt,desc
```

Stock transfer:

```http
POST /api/transfers
Content-Type: application/json

{
  "sourceWarehouseId": 1,
  "targetWarehouseId": 2,
  "productId": 1,
  "quantity": 25
}
```

## Project Structure

```text
src/main/java/com/example/warehouse
  config      OpenAPI configuration
  controller  REST API controllers
  dto         Request and response DTOs
  exception   Centralized API error handling
  model       JPA entities and enums
  repository  Spring Data repositories
  service     Business logic
src/main/resources
  schema.sql  Database schema script
  data.sql    Sample seed data
src/test/java
  Unit tests
postman
  Postman collection
docs
  Assumptions and design decisions
```
