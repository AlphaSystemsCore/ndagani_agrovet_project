CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(30) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('CASHIER', 'SUPERVISOR', 'ADMIN') NOT NULL
);

CREATE TABLE IF NOT EXISTS  products (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL,
    category VARCHAR(40) NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    stock INT NOT NULL, 
    reorder_level INT NOT NULL

);

CREATE TABLE  IF NOT EXISTS sales (
    sale_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    sale_time DATETIME NOT NULL,
    payment_method ENUM('CASH', 'MPESA') NOT NULL,
    mpesa_code VARCHAR(10),
    total DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY(user_id)  REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS  sale_items (
    sale_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    line_total DECIMAL(10, 2) NOT NULL,
    PRIMARY KEY (sale_id, product_id),
    FOREIGN KEY (sale_id) REFERENCES sales(sale_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)

);