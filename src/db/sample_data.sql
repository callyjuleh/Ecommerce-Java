-- Brands
INSERT INTO brands (name, description) VALUES
    ('Samsung',  'South Korean electronics giant'),
    ('Apple',    'American consumer technology company'),
    ('Sony',     'Japanese multinational conglomerate'),
    ('LG',       'South Korean electronics manufacturer'),
    ('Logitech', 'Swiss-American peripherals brand');

-- Categories
INSERT INTO categories (name, description) VALUES
    ('Smartphones',  'Mobile phones and accessories'),
    ('Laptops',      'Portable personal computers'),
    ('Audio',        'Headphones, speakers, and earbuds'),
    ('Peripherals',  'Keyboards, mice, and input devices'),
    ('Televisions',  'Smart TVs and displays');

-- Products  (category_id / brand_id reference rows inserted above)
INSERT INTO products (name, category_id, brand_id, price, quantity, is_active, date_added) VALUES
    ('Samsung Galaxy S24',     1, 1, 55000.00, 30, 1, '2024-01-20'),
    ('iPhone 15',              1, 2, 72000.00, 25, 1, '2024-01-22'),
    ('Sony WH-1000XM5',        3, 3, 18500.00, 40, 1, '2024-02-01'),
    ('LG 55" OLED TV',         5, 4, 89000.00, 10, 1, '2024-02-10'),
    ('Logitech MX Keys',       4, 5, 6500.00,  50, 1, '2024-03-05'),
    ('Samsung Galaxy Tab S9',  1, 1, 45000.00, 20, 1, '2024-03-15'),
    ('Sony Bravia 65"',        5, 3, 95000.00,  8, 1, '2024-04-01'),
    ('Logitech MX Master 3',   4, 5, 4800.00,  60, 1, '2024-04-10'),
    ('Apple AirPods Pro',      3, 2, 16000.00, 35, 1, '2024-04-20'),
    ('LG Gram 14 Laptop',      2, 4, 68000.00, 15, 1, '2024-05-01');

-- Users (password stored as plain text here — hash in production)
INSERT INTO users (role, username, password, first_name, middle_name, last_name,
                   birthdate, location_address, contact_number) VALUES
    ('seller',   'admin',    'admin123',   'Ana',   'B.',     'Reyes',    '1990-03-14', 'Makati City, Metro Manila',  '09171234567'),
    ('seller',   'jsmith',   'pass123',    'Juan',  'D.',     'Smith',    '1988-07-22', 'Quezon City, Metro Manila',  '09281234568'),
    ('customer', 'maria',    'maria2024',  'Maria', 'C.',     'Santos',   '1995-11-05', 'Pasig City, Metro Manila',   '09391234569'),
    ('customer', 'pedro',    'pedro2024',  'Pedro', NULL,     'Cruz',     '2000-01-30', 'Taguig City, Metro Manila',  '09501234570'),
    ('customer', 'liza',     'liza2024',   'Liza',  'M.',     'Villanueva','1993-06-18','Mandaluyong, Metro Manila',  '09611234571');