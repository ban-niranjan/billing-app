-- @name: insert_customer
INSERT INTO customers (customer_name, email, phone, city)
VALUES (?, ?, ?, ?)
RETURNING customer_id;

-- @name: select_customers
SELECT customer_id, customer_name, email, phone, city
FROM customers
ORDER BY customer_id;

-- @name: update_customer
UPDATE customers
SET phone = ?, city = ?
WHERE customer_id = ?;

-- @name: delete_customer
DELETE FROM customers
WHERE customer_id = ?;

-- @name: find_customer_by_id
SELECT customer_name
FROM customers
WHERE customer_id = ?;

-- @name: insert_order
INSERT INTO orders (customer_id, status)
VALUES (?, 'PENDING')
RETURNING order_id;

-- @name: insert_order_item
INSERT INTO order_items (order_id, product_name, quantity, unit_price)
VALUES (?, ?, ?, ?);

-- @name: select_orders_summary
SELECT
    c.customer_name,
    o.order_id,
    o.status,
    COALESCE(SUM(oi.quantity * oi.unit_price), 0) AS total
FROM customers c
JOIN orders o ON c.customer_id = o.customer_id
LEFT JOIN order_items oi ON o.order_id = oi.order_id
GROUP BY c.customer_name, o.order_id, o.status
ORDER BY o.order_id;

-- @name: select_order_items
SELECT
    item_id,
    product_name,
    quantity,
    unit_price,
    (quantity * unit_price) AS line_total
FROM order_items
WHERE order_id = ?
ORDER BY item_id;

-- @name: update_order_status
UPDATE orders
SET status = ?
WHERE order_id = ?;

-- @name: delete_order
DELETE FROM orders
WHERE order_id = ?;
