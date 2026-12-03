CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY.
    username VARCHAR(30) NOT NULL UNIQUE,
    password_hash VARCHAR(30) NOT NULL,
    role ENUM('CASHIER', 'SUPERVISOR', 'ADMIN') NOT NULL,
);

CREATE TABLE products (
    product_id
)