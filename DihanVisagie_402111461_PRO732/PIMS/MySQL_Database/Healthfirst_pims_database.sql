-- HealthFirst Pharmacy - Pharmacy Inventory Management System
-- database.sql : creates the database, tables and sample data

DROP DATABASE IF EXISTS Healthfirst_pims;
CREATE DATABASE Healthfirst_pims;
USE Healthfirst_pims;

-- Table 1: Users

CREATE TABLE users (
                       user_id     INT AUTO_INCREMENT PRIMARY KEY,
                       username    VARCHAR(50)  NOT NULL UNIQUE,
                       password    VARCHAR(255) NOT NULL,
                       role        ENUM('Admin', 'Cashier') NOT NULL,
                       full_name   VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

-- Table 2: Suppliers

CREATE TABLE suppliers (
                           supplier_id     INT AUTO_INCREMENT PRIMARY KEY,
                           name            VARCHAR(100) NOT NULL,
                           contact_person  VARCHAR(100),
                           phone           VARCHAR(20),
                           email           VARCHAR(100),
                           address         TEXT
) ENGINE=InnoDB;

-- Table 3: Medicines

CREATE TABLE medicines (
                           medicine_id       INT AUTO_INCREMENT PRIMARY KEY,
                           name              VARCHAR(150) NOT NULL,
                           company           VARCHAR(100),
                           medicine_type     VARCHAR(50),
                           price             DECIMAL(10,2) NOT NULL,
                           quantity_in_stock INT NOT NULL DEFAULT 0,
                           reorder_level     INT NOT NULL DEFAULT 0,
                           expiry_date       DATE NOT NULL,
                           supplier_id       INT,
                           CONSTRAINT fk_medicine_supplier
                               FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id)
) ENGINE=InnoDB;

-- Table 4: Sales (transaction header)

CREATE TABLE sales (
                       sale_id       INT AUTO_INCREMENT PRIMARY KEY,
                       sale_date     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       total_amount  DECIMAL(10,2) NOT NULL,
                       user_id       INT NOT NULL,
                       CONSTRAINT fk_sale_user
                           FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB;

-- Table 5: Sale_Items (line items, normalized)

CREATE TABLE sale_items (
                            sale_item_id   INT AUTO_INCREMENT PRIMARY KEY,
                            sale_id        INT NOT NULL,
                            medicine_id    INT NOT NULL,
                            quantity_sold  INT NOT NULL,
                            price_at_sale  DECIMAL(10,2) NOT NULL,
                            CONSTRAINT fk_item_sale
                                FOREIGN KEY (sale_id) REFERENCES sales(sale_id),
                            CONSTRAINT fk_item_medicine
                                FOREIGN KEY (medicine_id) REFERENCES medicines(medicine_id)
) ENGINE=InnoDB;

-- SAMPLE DATA

-- Users (passwords are stored as SHA-256 hashes)
-- Admin:   Admin / admin123
-- Cashier: Cashier / cash123

INSERT INTO users (user_id, username, password, role, full_name)
VALUES (1, 'Admin', SHA2('admin123', 256)
           , 'Admin',
        'System Administrator'),
       (2, 'Cashier', SHA2('cash123', 256), 'Cashier',
        'Default Cashier');

-- Suppliers

INSERT INTO suppliers (supplier_id, name, contact_person, phone, email, address)
VALUES (1, 'MediSupply Distributors', 'Thabo Mokoena',
        '0115550101', 'orders@medisupply.co.za',
        '12 Industrial Road, Johannesburg'),
       (2, 'PharmaLink Wholesale', 'Sarah Naidoo',
        '0315550202', 'sales@pharmalink.co.za', '45 Harbour Street, Durban'),
       (3, 'CapeCare Health Supplies', 'Johan van Wyk',
        '0215550303', 'info@capecare.co.za',
        '8 Bree Street, Cape Town');

-- Medicines (expiry dates are relative to today so the Expiry report
-- always has data to show; two items are also below reorder level)

INSERT INTO medicines
(medicine_id, name, company, medicine_type, price, quantity_in_stock, reorder_level, expiry_date, supplier_id)
VALUES (1, 'Paracetamol 500mg', 'Adcock Ingram', 'Tablet',
        25.00, 200, 50, DATE_ADD(CURDATE(), INTERVAL 18 MONTH), 1),
       (2, 'Amoxicillin 250mg', 'Cipla', 'Capsule',
        65.50, 120, 40, DATE_ADD(CURDATE(), INTERVAL 10 MONTH), 2),
       (3, 'Dry Cough Syrup 100ml', 'Adcock Ingram', 'Syrup',
        48.00, 8, 20, DATE_ADD(CURDATE(), INTERVAL 3 MONTH), 1),
       (4, 'Vitamin C 1000mg', 'Cipla', 'Tablet', 30.00,
        90, 30, DATE_ADD(CURDATE(), INTERVAL 20 DAY), 3),
       (5, 'Ibuprofen 400mg', 'Cipla', 'Tablet', 38.75,
        15, 30, DATE_ADD(CURDATE(), INTERVAL 14 MONTH), 2),
       (6, 'Hydrocortisone Cream 15g', 'Aspen', 'Cream',
        55.00, 60, 15, DATE_ADD(CURDATE(), INTERVAL 25 DAY), 3),
       (7, 'Vitamin B12 Injection', 'Aspen', 'Injection',
        89.90, 25, 10, DATE_ADD(CURDATE(), INTERVAL 8 MONTH), 3);

-- Sample sales so the Sales and Item-Wise reports show data

INSERT INTO sales (sale_id, sale_date, total_amount, user_id)
VALUES (1, DATE_SUB(NOW(), INTERVAL 2 DAY), 115.50, 2),
       (2, DATE_SUB(NOW(), INTERVAL 1 DAY), 138.00, 2);

INSERT INTO sale_items (sale_id, medicine_id, quantity_sold, price_at_sale)
VALUES (1, 1, 2, 25.00), -- 2 x Paracetamol
       (1, 2, 1, 65.50), -- 1 x Amoxicillin
       (2, 3, 1, 48.00), -- 1 x Cough Syrup
       (2, 4, 3, 30.00); -- 3 x Vitamin C