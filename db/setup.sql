-- FreshChain Database Setup Script
-- This script creates the database schema and populates it with sample data

-- Create database if it doesn't exist
CREATE DATABASE IF NOT EXISTS itp4511_db;

-- Select the database
USE itp4511_db;

-- -----------------------------------------------------
-- Table structure section
-- -----------------------------------------------------

-- Country table
CREATE TABLE IF NOT EXISTS country (
    country_id   CHAR(5)      NOT NULL PRIMARY KEY,
    country_name VARCHAR(100) NOT NULL,
    INDEX idx_country_name (country_name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- City table
CREATE TABLE IF NOT EXISTS city (
    city_id    CHAR(5)      NOT NULL PRIMARY KEY,
    city_name  VARCHAR(100) NOT NULL,
    country_id CHAR(5)      NOT NULL,
    FOREIGN KEY (country_id) REFERENCES country (country_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_city_name (city_name),
    INDEX idx_city_country (country_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Shop table
CREATE TABLE IF NOT EXISTS shop (
    shop_id   CHAR(5)      NOT NULL PRIMARY KEY,
    shop_name VARCHAR(100) NOT NULL,
    city_id   CHAR(5)      NOT NULL,
    FOREIGN KEY (city_id) REFERENCES city (city_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_shop_name (shop_name),
    INDEX idx_shop_city (city_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Warehouse table with proper constraints
CREATE TABLE IF NOT EXISTS warehouse (
    warehouse_id   CHAR(5)      NOT NULL PRIMARY KEY,
    warehouse_name VARCHAR(100) NOT NULL,
    city_id        CHAR(5)      NOT NULL,
    is_central     TINYINT(1)   DEFAULT 0,
    FOREIGN KEY (city_id) REFERENCES city (city_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_warehouse_name (warehouse_name),
    INDEX idx_warehouse_city (city_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Fruit table
CREATE TABLE IF NOT EXISTS fruit (
    fruit_id       CHAR(5)      NOT NULL PRIMARY KEY,
    fruit_name     VARCHAR(100) NOT NULL,
    source_city_id CHAR(5)      NOT NULL,
    FOREIGN KEY (source_city_id) REFERENCES city (city_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_fruit_name (fruit_name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Stock table
CREATE TABLE IF NOT EXISTS stock (
    stock_id      CHAR(5)     NOT NULL PRIMARY KEY,
    location_type VARCHAR(20) NOT NULL CHECK (location_type IN ('Shop', 'Warehouse')),
    location_id   CHAR(5)     NOT NULL,
    fruit_id      CHAR(5)     NOT NULL,
    quantity      INT         NOT NULL DEFAULT 0 CHECK (quantity >= 0),
    level         VARCHAR(20) CHECK (level IN ('Low', 'Medium', 'High')),
    FOREIGN KEY (fruit_id) REFERENCES fruit (fruit_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_stock_location (location_type, location_id),
    INDEX idx_stock_fruit (fruit_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- User table
CREATE TABLE IF NOT EXISTS user (
    id           INT          NOT NULL AUTO_INCREMENT PRIMARY KEY,
    username     VARCHAR(100) NOT NULL UNIQUE,
    password     VARCHAR(255) NOT NULL,
    role         VARCHAR(50)  NOT NULL CHECK (role IN ('Admin', 'StoreStaff', 'WarehouseStaff')),
    store_id     CHAR(5)      NULL,
    warehouse_id CHAR(5)      NULL,
    created_at   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (store_id) REFERENCES shop (shop_id) ON UPDATE CASCADE ON DELETE SET NULL,
    FOREIGN KEY (warehouse_id) REFERENCES warehouse (warehouse_id) ON UPDATE CASCADE ON DELETE SET NULL,
    INDEX idx_user_role (role),
    INDEX idx_user_store (store_id),
    INDEX idx_user_warehouse (warehouse_id),
    CONSTRAINT chk_user_location CHECK ((role = 'Admin' AND store_id IS NULL AND warehouse_id IS NULL) OR 
                                       (role = 'StoreStaff' AND store_id IS NOT NULL AND warehouse_id IS NULL) OR 
                                       (role = 'WarehouseStaff' AND warehouse_id IS NOT NULL AND store_id IS NULL))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Reservation table
CREATE TABLE IF NOT EXISTS reserve (
    reservation_id CHAR(5)     NOT NULL PRIMARY KEY,
    fruit_id       CHAR(5)     NOT NULL,
    shop_id        CHAR(5)     NOT NULL,
    quantity       INT         NOT NULL CHECK (quantity > 0),
    reserve_date   DATE        NOT NULL,
    status         VARCHAR(20) NOT NULL DEFAULT 'Pending' CHECK (status IN ('Pending', 'Approved', 'Rejected', 'Completed')),
    created_at     TIMESTAMP   DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (fruit_id) REFERENCES fruit (fruit_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (shop_id) REFERENCES shop (shop_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_reserve_status (status),
    INDEX idx_reserve_date (reserve_date),
    INDEX idx_reserve_shop (shop_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- Borrow requests table
CREATE TABLE IF NOT EXISTS borrow_requests (
    request_id   CHAR(5)     NOT NULL PRIMARY KEY,
    from_shop_id CHAR(5)     NOT NULL,
    to_shop_id   CHAR(5)     NOT NULL,
    fruit_id     CHAR(5)     NOT NULL,
    quantity     INT         NOT NULL CHECK (quantity > 0),
    request_date DATE        NOT NULL,
    status       VARCHAR(20) NOT NULL DEFAULT 'Pending' CHECK (status IN ('Pending', 'Approved', 'Rejected', 'Completed')),
    created_at   TIMESTAMP   DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (from_shop_id) REFERENCES shop (shop_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (to_shop_id) REFERENCES shop (shop_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (fruit_id) REFERENCES fruit (fruit_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_borrow_status (status),
    INDEX idx_borrow_date (request_date),
    INDEX idx_borrow_from (from_shop_id),
    INDEX idx_borrow_to (to_shop_id),
    CONSTRAINT chk_different_shops CHECK (from_shop_id <> to_shop_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- -----------------------------------------------------
-- Sample data section
-- -----------------------------------------------------

-- Clear existing data to prevent duplicates during development 
-- (Comment these lines in production)
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE borrow_requests;
TRUNCATE TABLE reserve;
TRUNCATE TABLE user;
TRUNCATE TABLE stock;
TRUNCATE TABLE fruit;
TRUNCATE TABLE warehouse;
TRUNCATE TABLE shop;
TRUNCATE TABLE city;
TRUNCATE TABLE country;
SET FOREIGN_KEY_CHECKS = 1;

-- -----------------------------------------------------
-- 1. Insert basic location data (countries, cities)
-- -----------------------------------------------------
INSERT INTO country (country_id, country_name) VALUES
('C001', 'USA'),
('C002', 'Brazil'),
('C003', 'Australia'),
('C004', 'Japan'),
('C005', 'Italy'),
('C006', 'Thailand');

INSERT INTO city (city_id, city_name, country_id) VALUES
('CT001', 'New York', 'C001'),
('CT002', 'Los Angeles', 'C001'),
('CT003', 'São Paulo', 'C002'),
('CT004', 'Rio de Janeiro', 'C002'),
('CT005', 'Sydney', 'C003'),
('CT006', 'Tokyo', 'C004'),
('CT007', 'Rome', 'C005'),
('CT008', 'Bangkok', 'C006');

-- -----------------------------------------------------
-- 2. Insert distribution locations (shops & warehouses)
-- -----------------------------------------------------
-- Shops
INSERT INTO shop (shop_id, shop_name, city_id) VALUES
('L001', 'Downtown Market', 'CT001'),
('L002', 'West Coast Fruits', 'CT002'),
('L003', 'Fruit Plaza', 'CT003'),
('L004', 'Beachside Store', 'CT004'),
('L005', 'Harbor Shop', 'CT005'),
('L006', 'City Fruit Hub', 'CT006'),
('L007', 'Roman Market', 'CT007'),
('L008', 'Tropical Store', 'CT008'),
('L009', 'Uptown Fruit Market', 'CT001'),
('L010', 'West Side Grocers', 'CT002'),
('L011', 'Riverside Fruit Shop', 'CT003'),
('L012', 'Beach Avenue Store', 'CT005'),
('L013', 'Downtown Tokyo Shop', 'CT006'),
('L014', 'Historic District Market', 'CT007'),
('L015', 'Chinatown Fruit Center', 'CT008'),
('L016', 'East Village Grocer', 'CT001');

-- Warehouses
INSERT INTO warehouse (warehouse_id, warehouse_name, city_id, is_central) VALUES
('W001', 'Central NY Warehouse', 'CT001', 1),
('W002', 'LA Distribution Center', 'CT002', 0),
('W003', 'São Paulo Logistics Hub', 'CT003', 1),
('W004', 'Rio Storage Facility', 'CT004', 0),
('W005', 'Sydney Warehouse Complex', 'CT005', 1),
('W006', 'Tokyo Distribution Center', 'CT006', 0),
('W007', 'Rome Logistics Center', 'CT007', 1),
('W008', 'Bangkok Fruit Storage', 'CT008', 0);

-- -----------------------------------------------------
-- 3. Insert products (fruits)
-- -----------------------------------------------------
INSERT INTO fruit (fruit_id, fruit_name, source_city_id) VALUES
-- Common fruits
('F001', 'Apple', 'CT001'),
('F002', 'Banana', 'CT003'),
('F003', 'Mango', 'CT004'),
('F004', 'Orange', 'CT002'),
('F005', 'Pineapple', 'CT005'),
('F006', 'Kiwi', 'CT006'),
('F007', 'Grape', 'CT002'),
('F008', 'Strawberry', 'CT005'),
('F009', 'Peach', 'CT003'),
('F010', 'Pear', 'CT006'),
('F011', 'Lemon', 'CT007'),
('F012', 'Durian', 'CT008'),
-- Additional fruits
('F013', 'Watermelon', 'CT003'),
('F014', 'Blueberry', 'CT001'),
('F015', 'Papaya', 'CT008'),
('F016', 'Dragonfruit', 'CT006'),
('F017', 'Passion Fruit', 'CT004'),
('F018', 'Avocado', 'CT002'),
('F019', 'Cherry', 'CT007'),
('F020', 'Coconut', 'CT008'),
-- Seasonal fruits
('F021', 'Persimmon', 'CT006'),
('F022', 'Pomegranate', 'CT007'),
('F023', 'Cranberry', 'CT001'),
('F024', 'Lychee', 'CT008');

-- -----------------------------------------------------
-- 4. Insert inventory (stock)
-- -----------------------------------------------------
-- Shop inventory
INSERT INTO stock (stock_id, location_type, location_id, fruit_id, quantity, level) VALUES
-- Original stock entries
('S001', 'Shop', 'L001', 'F001', 100, 'Medium'),
('S003', 'Shop', 'L003', 'F003', 150, 'High'),
('S004', 'Shop', 'L004', 'F004', 80, 'Medium'),
('S006', 'Shop', 'L006', 'F006', 120, 'High'),
('S007', 'Shop', 'L001', 'F002', 50, 'Low'),
('S009', 'Shop', 'L003', 'F007', 90, 'Medium'),
('S011', 'Shop', 'L004', 'F009', 110, 'High'),
('S012', 'Shop', 'L006', 'F010', 70, 'Medium'),
('S014', 'Shop', 'L001', 'F008', 60, 'Low'),
('S015', 'Shop', 'L007', 'F011', 85, 'Low'),
('S017', 'Shop', 'L007', 'F001', 120, 'Medium'),
('S018', 'Shop', 'L008', 'F002', 65, 'Low'),
-- Additional shop stock
('S019', 'Shop', 'L009', 'F013', 75, 'Medium'),
('S020', 'Shop', 'L010', 'F014', 120, 'High'),
('S021', 'Shop', 'L011', 'F015', 60, 'Low'),
('S022', 'Shop', 'L012', 'F016', 90, 'Medium'),
('S023', 'Shop', 'L013', 'F017', 110, 'High'),
('S024', 'Shop', 'L014', 'F018', 85, 'Medium'),
('S025', 'Shop', 'L015', 'F019', 65, 'Low'),
('S026', 'Shop', 'L016', 'F020', 130, 'High'),
-- Cross-stocks in shops
('S035', 'Shop', 'L001', 'F015', 50, 'Low'),
('S036', 'Shop', 'L003', 'F016', 60, 'Low'),
('S037', 'Shop', 'L005', 'F013', 70, 'Medium'),
('S038', 'Shop', 'L007', 'F014', 45, 'Low'),
-- Seasonal fruit stock in shops
('S043', 'Shop', 'L013', 'F021', 40, 'Low'),
('S044', 'Shop', 'L014', 'F022', 55, 'Medium'),
('S045', 'Shop', 'L009', 'F023', 30, 'Low'),
('S046', 'Shop', 'L015', 'F024', 65, 'Medium');

-- Warehouse inventory
INSERT INTO stock (stock_id, location_type, location_id, fruit_id, quantity, level) VALUES
-- Original warehouse stock
('S002', 'Warehouse', 'W002', 'F002', 200, 'Medium'),
('S005', 'Warehouse', 'W005', 'F005', 300, 'High'),
('S008', 'Warehouse', 'W002', 'F003', 180, 'Medium'),
('S010', 'Warehouse', 'W005', 'F008', 250, 'High'),
('S013', 'Warehouse', 'W002', 'F007', 200, 'Medium'),
('S016', 'Warehouse', 'W008', 'F012', 400, 'High'),
-- Additional warehouse stock
('S027', 'Warehouse', 'W001', 'F013', 250, 'High'),
('S028', 'Warehouse', 'W002', 'F014', 300, 'High'),
('S029', 'Warehouse', 'W003', 'F015', 180, 'Medium'),
('S030', 'Warehouse', 'W004', 'F016', 220, 'Medium'),
('S031', 'Warehouse', 'W005', 'F017', 270, 'High'),
('S032', 'Warehouse', 'W006', 'F018', 190, 'Medium'),
('S033', 'Warehouse', 'W007', 'F019', 210, 'Medium'),
('S034', 'Warehouse', 'W008', 'F020', 320, 'High'),
-- Cross-stocks in warehouses
('S039', 'Warehouse', 'W001', 'F019', 150, 'Medium'),
('S040', 'Warehouse', 'W003', 'F020', 180, 'Medium'),
('S041', 'Warehouse', 'W005', 'F018', 200, 'High'),
('S042', 'Warehouse', 'W007', 'F017', 160, 'Medium'),
-- Seasonal fruit stock in warehouses
('S047', 'Warehouse', 'W006', 'F021', 150, 'Medium'),
('S048', 'Warehouse', 'W007', 'F022', 200, 'High'),
('S049', 'Warehouse', 'W001', 'F023', 120, 'Medium'),
('S050', 'Warehouse', 'W008', 'F024', 180, 'Medium');

-- -----------------------------------------------------
-- 5. Insert users (staff accounts)
-- -----------------------------------------------------
-- Admin users
INSERT INTO user (username, password, role, store_id, warehouse_id) VALUES
('admin1', 'adminpass123', 'Admin', NULL, NULL),
('admin2', 'adminpass456', 'Admin', NULL, NULL),
('admin3', 'adminpass789', 'Admin', NULL, NULL),
('admin4', 'adminpass012', 'Admin', NULL, NULL),
('admin5', 'admin5pass', 'Admin', NULL, NULL),
('admin6', 'admin6pass', 'Admin', NULL, NULL);

-- Store staff users
INSERT INTO user (username, password, role, store_id, warehouse_id) VALUES
('shopuser1', 'shoppass123', 'StoreStaff', 'L001', NULL),
('shopuser2', 'shoppass123', 'StoreStaff', 'L003', NULL),
('shopuser3', 'shoppass123', 'StoreStaff', 'L004', NULL),
('shopuser4', 'shoppass123', 'StoreStaff', 'L006', NULL),
('shopuser5', 'shoppass123', 'StoreStaff', 'L005', NULL),
('shopuser6', 'shoppass123', 'StoreStaff', 'L002', NULL),
('shopuser7', 'shop7pass', 'StoreStaff', 'L009', NULL),
('shopuser8', 'shop8pass', 'StoreStaff', 'L010', NULL),
('shopuser9', 'shop9pass', 'StoreStaff', 'L011', NULL),
('shopuser10', 'shop10pass', 'StoreStaff', 'L012', NULL),
('shopuser11', 'shop11pass', 'StoreStaff', 'L013', NULL),
('shopuser12', 'shop12pass', 'StoreStaff', 'L014', NULL),
('shopuser13', 'shop13pass', 'StoreStaff', 'L015', NULL),
('shopuser14', 'shop14pass', 'StoreStaff', 'L016', NULL);

-- Warehouse staff users
INSERT INTO user (username, password, role, store_id, warehouse_id) VALUES
('warehouseuser1', 'warepass123', 'WarehouseStaff', NULL, 'W002'),
('warehouseuser2', 'warepass123', 'WarehouseStaff', NULL, 'W005'),
('warehouseuser3', 'warepass123', 'WarehouseStaff', NULL, 'W002'),
('warehouseuser4', 'warepass123', 'WarehouseStaff', NULL, 'W005'),
('warehouseuser5', 'ware5pass', 'WarehouseStaff', NULL, 'W001'),
('warehouseuser6', 'ware6pass', 'WarehouseStaff', NULL, 'W002'),
('warehouseuser7', 'ware7pass', 'WarehouseStaff', NULL, 'W003'),
('warehouseuser8', 'ware8pass', 'WarehouseStaff', NULL, 'W004'),
('warehouseuser9', 'ware9pass', 'WarehouseStaff', NULL, 'W005'),
('warehouseuser10', 'ware10pass', 'WarehouseStaff', NULL, 'W006'),
('warehouseuser11', 'ware11pass', 'WarehouseStaff', NULL, 'W007'),
('warehouseuser12', 'ware12pass', 'WarehouseStaff', NULL, 'W008');

-- -----------------------------------------------------
-- 6. Insert transactions (reservations)
-- -----------------------------------------------------
INSERT INTO reserve (reservation_id, fruit_id, shop_id, quantity, reserve_date, status) VALUES
-- Initial reservations
('R001', 'F001', 'L001', 50, '2025-05-12', 'Pending'),
('R002', 'F002', 'L003', 30, '2025-05-13', 'Approved'),
('R003', 'F003', 'L004', 20, '2025-05-14', 'Pending'),
('R004', 'F004', 'L006', 40, '2025-05-15', 'Rejected'),
('R005', 'F005', 'L002', 60, '2025-05-16', 'Pending'),
('R006', 'F006', 'L005', 25, '2025-05-17', 'Approved'),
('R007', 'F007', 'L003', 35, '2025-05-18', 'Pending'),
('R008', 'F008', 'L004', 45, '2025-05-19', 'Rejected'),
('R009', 'F009', 'L007', 50, '2025-05-20', 'Pending'),
('R010', 'F010', 'L008', 30, '2025-05-21', 'Approved'),
-- Additional reservations
('R011', 'F013', 'L009', 40, '2025-05-22', 'Pending'),
('R012', 'F014', 'L010', 35, '2025-05-23', 'Approved'),
('R013', 'F015', 'L011', 25, '2025-05-24', 'Rejected'),
('R014', 'F016', 'L012', 30, '2025-05-25', 'Pending'),
('R015', 'F017', 'L013', 45, '2025-05-26', 'Approved'),
('R016', 'F018', 'L014', 20, '2025-05-27', 'Pending'),
('R017', 'F019', 'L015', 15, '2025-05-28', 'Rejected'),
('R018', 'F020', 'L016', 55, '2025-05-29', 'Pending'),
('R019', 'F013', 'L001', 25, '2025-05-30', 'Approved'),
('R020', 'F014', 'L003', 30, '2025-05-31', 'Pending');

-- -----------------------------------------------------
-- 7. Insert borrow requests between shops
-- -----------------------------------------------------
INSERT INTO borrow_requests (request_id, from_shop_id, to_shop_id, fruit_id, quantity, request_date, status) VALUES
-- Initial borrow requests
('B001', 'L001', 'L003', 'F001', 20, '2025-05-12', 'Pending'),
('B002', 'L003', 'L004', 'F002', 15, '2025-05-13', 'Approved'),
('B003', 'L004', 'L006', 'F003', 10, '2025-05-14', 'Pending'),
('B004', 'L006', 'L001', 'F004', 25, '2025-05-15', 'Rejected'),
('B005', 'L002', 'L005', 'F005', 30, '2025-05-16', 'Pending'),
('B006', 'L005', 'L006', 'F006', 18, '2025-05-17', 'Approved'),
('B007', 'L007', 'L001', 'F011', 20, '2025-05-18', 'Pending'),
('B008', 'L008', 'L003', 'F012', 15, '2025-05-19', 'Approved'),
-- Additional borrow requests
('B009', 'L009', 'L010', 'F013', 15, '2025-05-20', 'Pending'),
('B010', 'L010', 'L011', 'F014', 10, '2025-05-21', 'Approved'),
('B011', 'L011', 'L012', 'F015', 20, '2025-05-22', 'Rejected'),
('B012', 'L012', 'L013', 'F016', 25, '2025-05-23', 'Pending'),
('B013', 'L013', 'L014', 'F017', 15, '2025-05-24', 'Approved'),
('B014', 'L014', 'L015', 'F018', 10, '2025-05-25', 'Pending'),
('B015', 'L015', 'L016', 'F019', 20, '2025-05-26', 'Rejected'),
('B016', 'L016', 'L001', 'F020', 15, '2025-05-27', 'Pending'),
('B017', 'L001', 'L002', 'F013', 10, '2025-05-28', 'Approved'),
('B018', 'L003', 'L004', 'F014', 25, '2025-05-29', 'Pending'),
('B019', 'L005', 'L006', 'F015', 20, '2025-05-30', 'Rejected'),
('B020', 'L007', 'L008', 'F016', 15, '2025-05-31', 'Pending');
