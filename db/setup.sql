CREATE DATABASE IF NOT EXISTS itp4511_db;

USE itp4511_db;

CREATE TABLE IF NOT EXISTS country
(
    country_id   CHAR(5)      NOT NULL PRIMARY KEY,
    country_name VARCHAR(100) NOT NULL
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS city
(
    city_id    CHAR(5)      NOT NULL PRIMARY KEY,
    city_name  VARCHAR(100) NOT NULL,
    country_id CHAR(5)      NOT NULL,
    FOREIGN KEY (country_id) REFERENCES country (country_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS shop
(
    shop_id   CHAR(5)      NOT NULL PRIMARY KEY,
    shop_name VARCHAR(100) NOT NULL,
    city_id   CHAR(5)      NOT NULL,
    FOREIGN KEY (city_id) REFERENCES city (city_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS fruit
(
    fruit_id       CHAR(5)      NOT NULL PRIMARY KEY,
    fruit_name     VARCHAR(100) NOT NULL,
    source_city_id CHAR(5)      NOT NULL,
    FOREIGN KEY (source_city_id) REFERENCES city (city_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS stock
(
    stock_id      CHAR(5)     NOT NULL PRIMARY KEY,
    location_type VARCHAR(20) NOT NULL,
    location_id   CHAR(5)     NOT NULL,
    fruit_id      CHAR(5)     NOT NULL,
    quantity      INT         NOT NULL,
    level         VARCHAR(20),
    FOREIGN KEY (fruit_id) REFERENCES fruit (fruit_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS user
(
    id           INT          NOT NULL AUTO_INCREMENT,
    username     VARCHAR(100) NOT NULL UNIQUE,
    password     VARCHAR(255) NOT NULL,
    role         VARCHAR(50),
    store_id     VARCHAR(50),
    warehouse_id VARCHAR(50),
    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS reserve
(
    reservation_id CHAR(5) PRIMARY KEY,
    fruit_id       CHAR(5) NOT NULL,
    shop_id        CHAR(5) NOT NULL,
    quantity       INT     NOT NULL,
    reserve_date   DATE    NOT NULL,
    status         VARCHAR(20),
    FOREIGN KEY (fruit_id) REFERENCES fruit (fruit_id),
    FOREIGN KEY (shop_id) REFERENCES shop (shop_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS borrow_requests
(
    request_id   CHAR(5) PRIMARY KEY,
    from_shop_id CHAR(5) NOT NULL,
    to_shop_id   CHAR(5) NOT NULL,
    fruit_id     CHAR(5) NOT NULL,
    quantity     INT     NOT NULL,
    request_date DATE    NOT NULL,
    status       VARCHAR(20),
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (from_shop_id) REFERENCES shop (shop_id),
    FOREIGN KEY (to_shop_id) REFERENCES shop (shop_id),
    FOREIGN KEY (fruit_id) REFERENCES fruit (fruit_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

CREATE TABLE warehouse (
    warehouse_id CHAR(5) NOT NULL,
    warehouse_name VARCHAR(100) NOT NULL,
    city_id CHAR(5) NOT NULL,
    is_central TINYINT(1),
    PRIMARY KEY (warehouse_id),
    KEY idx_city_id (city_id)
);

INSERT INTO country (country_id, country_name)
VALUES ('C001', 'USA'),
       ('C002', 'Brazil'),
       ('C003', 'Australia'),
       ('C004', 'Japan');

INSERT INTO city (city_id, city_name, country_id)
VALUES ('CT001', 'New York', 'C001'),
       ('CT002', 'Los Angeles', 'C001'),
       ('CT003', 'São Paulo', 'C002'),
       ('CT004', 'Rio de Janeiro', 'C002'),
       ('CT005', 'Sydney', 'C003'),
       ('CT006', 'Tokyo', 'C004');

INSERT INTO shop (shop_id, shop_name, city_id)
VALUES ('L001', 'Downtown Market', 'CT001'),
       ('L002', 'Central Warehouse', 'CT002'),
       ('L003', 'Fruit Plaza', 'CT003'),
       ('L004', 'Beachside Store', 'CT004'),
       ('L005', 'Harbor Shop', 'CT005'),
       ('L006', 'City Fruit Hub', 'CT006');

INSERT INTO fruit (fruit_id, fruit_name, source_city_id)
VALUES ('F001', 'Apple', 'CT001'),
       ('F002', 'Banana', 'CT003'),
       ('F003', 'Mango', 'CT004'),
       ('F004', 'Orange', 'CT002'),
       ('F005', 'Pineapple', 'CT005'),
       ('F006', 'Kiwi', 'CT006');

INSERT INTO stock (stock_id, location_type, location_id, fruit_id, quantity)
VALUES ('S001', 'Shop', 'L001', 'F001', 100),
       ('S002', 'Warehouse', 'L002', 'F002', 200),
       ('S003', 'Shop', 'L003', 'F003', 150),
       ('S004', 'Shop', 'L004', 'F004', 80),
       ('S005', 'Warehouse', 'L005', 'F005', 300),
       ('S006', 'Shop', 'L006', 'F006', 120),
       ('S007', 'Shop', 'L001', 'F002', 50),
       ('S008', 'Warehouse', 'L002', 'F003', 180);

INSERT INTO user (username, password, role, store_id, warehouse_id)
VALUES ('admin1', 'adminpass123', 'Admin', NULL, NULL),
       ('shopuser1', 'shoppass123', 'StoreStaff', 'L001', NULL),
       ('shopuser2', 'shoppass123', 'StoreStaff', 'L003', NULL),
       ('warehouseuser1', 'warepass123', 'WarehouseStaff', NULL, 'L002'),
       ('warehouseuser2', 'warepass123', 'WarehouseStaff', NULL, 'L005'),
       ('admin2', 'adminpass456', 'Admin', NULL, NULL);

INSERT INTO reserve (reservation_id, fruit_id, shop_id, quantity, reserve_date, status)
VALUES ('R001', 'F001', 'L001', 50, '2025-05-12', 'Pending'),
       ('R002', 'F002', 'L003', 30, '2025-05-13', 'Approved'),
       ('R003', 'F003', 'L004', 20, '2025-05-14', 'Pending'),
       ('R004', 'F004', 'L006', 40, '2025-05-15', 'Rejected');

INSERT INTO borrow_requests (request_id, from_shop_id, to_shop_id, fruit_id, quantity, request_date, status)
VALUES ('B001', 'L001', 'L003', 'F001', 20, '2025-05-12', 'Pending'),
       ('B002', 'L003', 'L004', 'F002', 15, '2025-05-13', 'Approved'),
       ('B003', 'L004', 'L006', 'F003', 10, '2025-05-14', 'Pending'),
       ('B004', 'L006', 'L001', 'F004', 25, '2025-05-15', 'Rejected'),
       ('B005', 'L002', 'L005', 'F005', 30, '2025-05-16', 'Pending'),
       ('B006', 'L005', 'L006', 'F006', 18, '2025-05-17', 'Approved');

INSERT INTO fruit (fruit_id, fruit_name, source_city_id)
VALUES ('F007', 'Grape', 'CT002'),
       ('F008', 'Strawberry', 'CT005'),
       ('F009', 'Peach', 'CT003'),
       ('F010', 'Pear', 'CT006');

INSERT INTO stock (stock_id, location_type, location_id, fruit_id, quantity)
VALUES ('S009', 'Shop', 'L003', 'F007', 90),
       ('S010', 'Warehouse', 'L005', 'F008', 250),
       ('S011', 'Shop', 'L004', 'F009', 110),
       ('S012', 'Shop', 'L006', 'F010', 70),
       ('S013', 'Warehouse', 'L002', 'F007', 200),
       ('S014', 'Shop', 'L001', 'F008', 60);

INSERT INTO reserve (reservation_id, fruit_id, shop_id, quantity, reserve_date, status)
VALUES ('R005', 'F005', 'L002', 60, '2025-05-16', 'Pending'),
       ('R006', 'F006', 'L005', 25, '2025-05-17', 'Approved'),
       ('R007', 'F007', 'L003', 35, '2025-05-18', 'Pending'),
       ('R008', 'F008', 'L004', 45, '2025-05-19', 'Rejected');

INSERT INTO user (username, password, role, store_id, warehouse_id)
VALUES ('shopuser3', 'shoppass123', 'StoreStaff', 'L004', NULL),
       ('shopuser4', 'shoppass123', 'StoreStaff', 'L006', NULL),
       ('warehouseuser3', 'warepass123', 'WarehouseStaff', NULL, 'L002'),
       ('admin3', 'adminpass789', 'Admin', NULL, NULL),
       ('shopuser5', 'shoppass123', 'StoreStaff', 'L005', NULL),
       ('shopuser6', 'shoppass123', 'StoreStaff', 'L002', NULL),
       ('warehouseuser4', 'warepass123', 'WarehouseStaff', NULL, 'L005'),
       ('admin4', 'adminpass012', 'Admin', NULL, NULL);

INSERT INTO country (country_id, country_name)
VALUES ('C005', 'Italy'),
       ('C006', 'Thailand');

INSERT INTO city (city_id, city_name, country_id)
VALUES ('CT007', 'Rome', 'C005'),
       ('CT008', 'Bangkok', 'C006');

INSERT INTO shop (shop_id, shop_name, city_id)
VALUES ('L007', 'Roman Market', 'CT007'),
       ('L008', 'Tropical Store', 'CT008');

INSERT INTO fruit (fruit_id, fruit_name, source_city_id)
VALUES ('F011', 'Lemon', 'CT007'),
       ('F012', 'Durian', 'CT008');

INSERT INTO stock (stock_id, location_type, location_id, fruit_id, quantity, level)
VALUES ('S015', 'Shop', 'L007', 'F011', 85, 'Low'),
       ('S016', 'Warehouse', 'L008', 'F012', 400, 'Medium'),
       ('S017', 'Shop', 'L007', 'F001', 120, 'Medium'),
       ('S018', 'Shop', 'L008', 'F002', 65, 'Low');

INSERT INTO reserve (reservation_id, fruit_id, shop_id, quantity, reserve_date, status)
VALUES ('R009', 'F009', 'L007', 50, '2025-05-20', 'Pending'),
       ('R010', 'F010', 'L008', 30, '2025-05-21', 'Approved');

INSERT INTO borrow_requests (request_id, from_shop_id, to_shop_id, fruit_id, quantity, request_date, status)
VALUES ('B007', 'L007', 'L001', 'F011', 20, '2025-05-18', 'Pending'),
       ('B008', 'L008', 'L003', 'F012', 15, '2025-05-19', 'Approved');
