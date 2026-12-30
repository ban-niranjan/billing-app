-- CREATE (Insert a new row)
INSERT INTO customers (customer_name, email, phone, city)
VALUES ('Aarav Sharma', 'aarav@example.com', '9876543210', 'Hyderabad');

-- READ (Fetch rows)
SELECT * FROM customers;
SELECT * FROM customers WHERE city = 'Hyderabad';

-- UPDATE (Modify an existing row)
UPDATE customers
SET city = 'Bengaluru', phone = '9999988888'
WHERE email = 'aarav@example.com';

-- READ again to see the update
SELECT * FROM customers;

-- DELETE (Remove a row)
DELETE FROM customers
WHERE email = 'aarav@example.com';
