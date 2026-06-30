# Assumptions and Design Decisions

## Assumptions

- Warehouse `capacity` represents the maximum total quantity of all products that can be stored in that warehouse.
- Product `totalStock` is treated as master/catalog-level stock information. Operational allocation is performed against `warehouse_inventory.available_quantity`.
- Allocation means stock is reserved or dispatched from a warehouse, so available inventory is reduced.
- Automatic warehouse selection chooses the active warehouse with enough stock and the highest available quantity for the requested product.
- Deactivated warehouses cannot be used for new allocations or stock transfers.
- Soft-deleted warehouses are hidden from normal warehouse listing and cannot be used.
- Allocation history is append-only for audit purposes.
- MySQL is used for easy local execution. The schema is compatible with relational databases and can be adapted to PostgreSQL/MySQL.

## Design Decisions

- The application follows clean layered architecture:
  - Controller layer handles HTTP requests.
  - Service layer contains business rules.
  - Repository layer handles persistence.
  - DTOs isolate API contracts from JPA entities.
- `WarehouseInventory` has a `@Version` column for optimistic locking, which helps protect concurrent allocation requests from overwriting each other.
- Business rule failures return HTTP `400 Bad Request`.
- Missing records return HTTP `404 Not Found`.
- Optimistic locking conflicts return HTTP `409 Conflict`.
- Allocation and stock transfer actions are logged with `AUDIT` messages for traceability.
- Warehouse deletion is implemented as status `DELETED` plus `deleted_at`, not physical deletion.
- Swagger/OpenAPI is generated automatically through `springdoc-openapi`.
- Pagination and sorting use Spring Data `Pageable`.

## Performance Notes

- Allocation queries filter active warehouses and required stock in the database.
- Allocation search uses indexes on product, warehouse, and allocation date.
- The expected response time target of less than 500ms is realistic for normal indexed database usage and local/network latency.

## Test Coverage Plan

- Unit tests cover allocation success, automatic warehouse selection, insufficient stock, and capacity validation.
- JaCoCo is configured in `pom.xml` so coverage can be reviewed with `mvn test`.
- Additional integration tests can be added for controller and repository behavior in a production setting.
