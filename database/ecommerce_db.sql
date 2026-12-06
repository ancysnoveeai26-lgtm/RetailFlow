CREATE DATABASE IF NOT EXISTS ecommerce_admin;
USE ecommerce_admin;

DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS sales_orders;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS categories;

CREATE TABLE categories (
  category_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  category_name VARCHAR(100) NOT NULL UNIQUE,
  description VARCHAR(500),
  active BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE products (
  product_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  sku VARCHAR(40) NOT NULL UNIQUE,
  product_name VARCHAR(150) NOT NULL,
  category_id BIGINT NOT NULL,
  unit_price DECIMAL(12,2) NOT NULL,
  stock_quantity INT NOT NULL DEFAULT 0,
  description VARCHAR(1000),
  active BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES categories(category_id),
  CONSTRAINT chk_product_price CHECK (unit_price >= 0),
  CONSTRAINT chk_product_stock CHECK (stock_quantity >= 0)
) ENGINE=InnoDB;

CREATE TABLE customers (
  customer_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  customer_code VARCHAR(40) NOT NULL UNIQUE,
  full_name VARCHAR(150) NOT NULL,
  email VARCHAR(150),
  phone VARCHAR(25),
  billing_address VARCHAR(500),
  shipping_address VARCHAR(500)
) ENGINE=InnoDB;

CREATE TABLE sales_orders (
  order_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_number VARCHAR(40) NOT NULL UNIQUE,
  customer_id BIGINT NOT NULL,
  order_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  order_status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
  subtotal DECIMAL(12,2) NOT NULL DEFAULT 0,
  tax_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
  grand_total DECIMAL(12,2) NOT NULL DEFAULT 0,
  CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
) ENGINE=InnoDB;

CREATE TABLE order_items (
  order_item_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  quantity INT NOT NULL,
  unit_price DECIMAL(12,2) NOT NULL,
  line_total DECIMAL(12,2) NOT NULL,
  CONSTRAINT fk_item_order FOREIGN KEY (order_id) REFERENCES sales_orders(order_id),
  CONSTRAINT fk_item_product FOREIGN KEY (product_id) REFERENCES products(product_id),
  CONSTRAINT chk_item_quantity CHECK (quantity > 0)
) ENGINE=InnoDB;

INSERT INTO categories(category_name, description) VALUES
('Electronics','Electronic accessories and devices'),
('Stationery','Office and study supplies'),
('Home','Useful home products');

INSERT INTO products(sku, product_name, category_id, unit_price, stock_quantity, description) VALUES
('ELEC-001','Wireless Mouse',1,599.00,35,'Wireless optical mouse'),
('ELEC-002','USB-C Cable',1,249.00,60,'1 metre charging cable'),
('STAT-001','Notebook',2,89.00,100,'A5 ruled notebook'),
('HOME-001','Desk Lamp',3,899.00,18,'LED study desk lamp');

INSERT INTO customers(customer_code, full_name, email, phone, billing_address, shipping_address) VALUES
('CUS-1001','Aarav Sharma','aarav@example.com','9876500001','Bengaluru','Bengaluru'),
('CUS-1002','Diya Rao','diya@example.com','9876500002','Mysuru','Mysuru'),
('CUS-1003','Kabir Nair','kabir@example.com','9876500003','Bengaluru','Bengaluru');
