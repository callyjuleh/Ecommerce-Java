-- ============================================================
-- FRESH SCHEMA: ecommerce (drops and recreates ALL tables)
-- ============================================================

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS sale_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS brands;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;

SET FOREIGN_KEY_CHECKS = 1;

-- ── users ─────────────────────────────────────────────────
CREATE TABLE users (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    role             ENUM('customer', 'seller') NOT NULL DEFAULT 'customer',
    username         VARCHAR(100)  NOT NULL UNIQUE,
    password         VARCHAR(255)  NOT NULL,
    first_name       VARCHAR(100)  NOT NULL,
    middle_name      VARCHAR(100)           DEFAULT NULL,
    last_name        VARCHAR(100)  NOT NULL,
    birthdate        DATE                   DEFAULT NULL,
    location_address TEXT                   DEFAULT NULL,
    contact_number   VARCHAR(20)            DEFAULT NULL
);

-- ── brands ────────────────────────────────────────────────
CREATE TABLE brands (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description TEXT
);

-- ── categories ────────────────────────────────────────────
CREATE TABLE categories (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description TEXT
);

-- ── products ──────────────────────────────────────────────
CREATE TABLE products (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(150)  NOT NULL,
    category_id INT           NOT NULL,
    brand_id    INT           NOT NULL,
    price       DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    quantity    INT           NOT NULL DEFAULT 0,
    is_active   TINYINT(1)    NOT NULL DEFAULT 1,
    date_added  DATE          NOT NULL,
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES categories(id),
    CONSTRAINT fk_product_brand    FOREIGN KEY (brand_id)    REFERENCES brands(id)
);

-- ── orders ────────────────────────────────────────────────
CREATE TABLE orders (
    id                 INT AUTO_INCREMENT PRIMARY KEY,
    transaction_number VARCHAR(50)   NOT NULL UNIQUE,
    user_id            INT           NOT NULL,
    datetime           DATETIME      NOT NULL,
    subtotal           DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    tax                DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total              DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_order_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- ── sale_items ────────────────────────────────────────────
CREATE TABLE sale_items (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    sale_id    INT           NOT NULL,
    user_id    INT           NOT NULL,
    product_id INT           NOT NULL,
    price      DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    subtotal   DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_saleitem_order   FOREIGN KEY (sale_id)    REFERENCES orders(id),
    CONSTRAINT fk_saleitem_user    FOREIGN KEY (user_id)    REFERENCES users(id),
    CONSTRAINT fk_saleitem_product FOREIGN KEY (product_id) REFERENCES products(id)
);