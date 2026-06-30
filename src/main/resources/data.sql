-- Delete existing test data to ensure idempotent behavior
DELETE FROM stock_transfers WHERE 1=1;
DELETE FROM allocations WHERE 1=1;
DELETE FROM warehouse_inventory WHERE 1=1;
DELETE FROM products WHERE 1=1;
DELETE FROM warehouses WHERE 1=1;

INSERT INTO warehouses (id, name, location, capacity, status, created_at)
VALUES
    (1, 'North Distribution Center', 'Delhi', 1000, 'ACTIVE', NOW()),
    (2, 'South Fulfillment Hub', 'Bengaluru', 800, 'ACTIVE', NOW()),
    (3, 'West Reserve Warehouse', 'Mumbai', 500, 'INACTIVE', NOW());

INSERT INTO products (id, name, sku, total_stock, created_at)
VALUES
    (1, 'Laptop', 'LAP-100', 350, NOW()),
    (2, 'Keyboard', 'KEY-200', 900, NOW()),
    (3, 'Monitor', 'MON-300', 240, NOW());

INSERT INTO warehouse_inventory (id, warehouse_id, product_id, available_quantity, version)
VALUES
    (1, 1, 1, 150, 0),
    (2, 2, 1, 200, 0),
    (3, 1, 2, 500, 0),
    (4, 2, 2, 400, 0),
    (5, 1, 3, 100, 0),
    (6, 2, 3, 140, 0);

ALTER TABLE warehouses AUTO_INCREMENT = 4;
ALTER TABLE products AUTO_INCREMENT = 4;
ALTER TABLE warehouse_inventory AUTO_INCREMENT = 7;
ALTER TABLE allocations AUTO_INCREMENT = 1;
ALTER TABLE stock_transfers AUTO_INCREMENT = 1;
