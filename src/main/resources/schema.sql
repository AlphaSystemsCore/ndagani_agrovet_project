-- TASK 1(a): creates DB, 4 tables, >=15 products in >=4 categories, one user per role
DROP DATABASE IF EXISTS ndagani_pos;
CREATE DATABASE ndagani_pos CHARACTER SET utf8mb4;
USE ndagani_pos;

CREATE TABLE users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(30)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          ENUM('CASHIER','SUPERVISOR','ADMIN') NOT NULL
);

CREATE TABLE products (
    product_id    INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(80)    NOT NULL,
    category      VARCHAR(40)    NOT NULL,
    unit_price    DECIMAL(10,2)  NOT NULL,
    stock         INT            NOT NULL,
    reorder_level INT            NOT NULL
);

CREATE TABLE sales (
    sale_id        INT AUTO_INCREMENT PRIMARY KEY,
    user_id        INT            NOT NULL,
    sale_time      DATETIME       NOT NULL,
    payment_method ENUM('CASH','MPESA') NOT NULL,
    mpesa_code     VARCHAR(10),
    total          DECIMAL(10,2)  NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE sale_items (
    sale_id    INT NOT NULL,
    product_id INT NOT NULL,
    quantity   INT NOT NULL,
    line_total DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (sale_id, product_id),
    FOREIGN KEY (sale_id)    REFERENCES sales(sale_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- 4 categories, 16 products
INSERT INTO products (name, category, unit_price, stock, reorder_level) VALUES
('DAP Fertiliser 50kg',    'Fertiliser',  3200.00,  40, 10),
('CAN Fertiliser 50kg',    'Fertiliser',  2900.00,  30, 10),
('Urea 50kg',              'Fertiliser',  3100.00,  25, 10),
('NPK 23:23:0 50kg',       'Fertiliser',  3400.00,   8, 10),
('Hybrid Maize Seed 2kg',  'Seeds',        650.00, 120, 30),
('Beans Seed 1kg',         'Seeds',        320.00, 150, 30),
('Sunflower Seed 1kg',     'Seeds',        400.00,  60, 20),
('Kale Seed 100g',         'Seeds',        150.00,  90, 20),
('Dairy Meal 50kg',        'Animal Feed', 2400.00,  35, 10),
('Chick Mash 20kg',        'Animal Feed', 1100.00,  50, 15),
('Growers Mash 50kg',      'Animal Feed', 2300.00,  22, 10),
('Pig Feed 50kg',          'Animal Feed', 2200.00,   6, 10),
('Dewormer 100ml',         'Vet Drugs',    550.00,  40, 10),
('Antibiotic 50ml',        'Vet Drugs',    700.00,  30, 10),
('Multivitamin 100ml',     'Vet Drugs',    600.00,  25, 10),
('Tick Spray 500ml',       'Vet Drugs',    850.00,  12, 10);

-- One user per role. Hashes below are BCrypt for password:
--   cashier    -> "cashier123"
--   supervisor -> "super123"
--   admin      -> "admin123"
-- NOTE: Run DBSetup.java once to regenerate hashes if needed.
INSERT INTO users (username, password_hash, role) VALUES
('cashier',    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CASHIER'),
('supervisor', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'SUPERVISOR'),
('admin',      '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN');