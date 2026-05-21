SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+08:00";
SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci;

DROP DATABASE IF EXISTS `itp4511_db`;
CREATE DATABASE IF NOT EXISTS `itp4511_db` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `itp4511_db`;

DROP TABLE IF EXISTS `borrow_requests`;
DROP TABLE IF EXISTS `reserve`;
DROP TABLE IF EXISTS `stock`;
DROP TABLE IF EXISTS `fruit`;
DROP TABLE IF EXISTS `shop`;
DROP TABLE IF EXISTS `warehouse`;
DROP TABLE IF EXISTS `city`;
DROP TABLE IF EXISTS `country`;
DROP TABLE IF EXISTS `user`;

CREATE TABLE `borrow_requests` (
  `request_id` char(5) NOT NULL,
  `from_shop_id` char(5) NOT NULL,
  `to_shop_id` char(5) NOT NULL,
  `fruit_id` char(5) NOT NULL,
  `quantity` int NOT NULL,
  `request_date` date NOT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'Pending',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP
) ;

INSERT INTO `borrow_requests` (`request_id`, `from_shop_id`, `to_shop_id`, `fruit_id`, `quantity`, `request_date`, `status`, `created_at`) VALUES
('B001', 'S001', 'S003', 'F001', 20, '2025-05-12', 'Pending', '2025-05-13 01:50:40'),
('B002', 'S003', 'S004', 'F002', 15, '2025-05-13', 'Approved', '2025-05-13 01:50:40'),
('B003', 'S004', 'S006', 'F003', 10, '2025-05-14', 'Pending', '2025-05-13 01:50:40'),
('B004', 'S006', 'S001', 'F004', 25, '2025-05-15', 'Rejected', '2025-05-13 01:50:40'),
('B005', 'S002', 'S005', 'F005', 30, '2025-05-16', 'Pending', '2025-05-13 01:50:40'),
('B006', 'S005', 'S006', 'F006', 18, '2025-05-17', 'Approved', '2025-05-13 01:50:40'),
('B007', 'S007', 'S001', 'F011', 20, '2025-05-18', 'Pending', '2025-05-13 01:50:40'),
('B008', 'S008', 'S003', 'F012', 15, '2025-05-19', 'Approved', '2025-05-13 01:50:40'),
('B009', 'S009', 'S010', 'F013', 15, '2025-05-20', 'Pending', '2025-05-13 01:50:40'),
('B010', 'S010', 'S011', 'F014', 10, '2025-05-21', 'Approved', '2025-05-13 01:50:40'),
('B011', 'S011', 'S012', 'F015', 20, '2025-05-22', 'Rejected', '2025-05-13 01:50:40'),
('B012', 'S012', 'S013', 'F016', 25, '2025-05-23', 'Pending', '2025-05-13 01:50:40'),
('B013', 'S013', 'S014', 'F017', 15, '2025-05-24', 'Approved', '2025-05-13 01:50:40'),
('B014', 'S014', 'S015', 'F018', 10, '2025-05-25', 'Pending', '2025-05-13 01:50:40'),
('B015', 'S015', 'S016', 'F019', 20, '2025-05-26', 'Rejected', '2025-05-13 01:50:40'),
('B016', 'S016', 'S001', 'F020', 15, '2025-05-27', 'Pending', '2025-05-13 01:50:40'),
('B017', 'S001', 'S002', 'F013', 10, '2025-05-28', 'Approved', '2025-05-13 01:50:40'),
('B018', 'S003', 'S004', 'F014', 25, '2025-05-29', 'Pending', '2025-05-13 01:50:40'),
('B019', 'S005', 'S006', 'F015', 20, '2025-05-30', 'Rejected', '2025-05-13 01:50:40'),
('B020', 'S007', 'S008', 'F016', 15, '2025-05-31', 'Pending', '2025-05-13 01:50:40');

CREATE TABLE `city` (
  `city_id` char(5) NOT NULL,
  `city_name` varchar(100) NOT NULL,
  `country_id` char(5) NOT NULL
) ;

INSERT INTO `city` (`city_id`, `city_name`, `country_id`) VALUES
('CT001', 'New York', 'C001'),
('CT002', 'Los Angeles', 'C001'),
('CT003', 'São Paulo', 'C002'),
('CT004', 'Rio de Janeiro', 'C002'),
('CT005', 'Sydney', 'C003'),
('CT006', 'Tokyo', 'C004'),
('CT007', 'Rome', 'C005'),
('CT008', 'Bangkok', 'C006');

CREATE TABLE `country` (
  `country_id` char(5) NOT NULL,
  `country_name` varchar(100) NOT NULL
) ;

INSERT INTO `country` (`country_id`, `country_name`) VALUES
('C003', 'Australia'),
('C002', 'Brazil'),
('C005', 'Italy'),
('C004', 'Japan'),
('C006', 'Thailand'),
('C001', 'USA');

CREATE TABLE `fruit` (
  `fruit_id` char(5) NOT NULL,
  `fruit_name` varchar(100) NOT NULL,
  `source_city_id` char(5) NOT NULL
) ;

INSERT INTO `fruit` (`fruit_id`, `fruit_name`, `source_city_id`) VALUES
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
('F013', 'Watermelon', 'CT003'),
('F014', 'Blueberry', 'CT001'),
('F015', 'Papaya', 'CT008'),
('F016', 'Dragonfruit', 'CT006'),
('F017', 'Passion Fruit', 'CT004'),
('F018', 'Avocado', 'CT002'),
('F019', 'Cherry', 'CT007'),
('F020', 'Coconut', 'CT008'),
('F021', 'Persimmon', 'CT006'),
('F022', 'Pomegranate', 'CT007'),
('F023', 'Cranberry', 'CT001'),
('F024', 'Lychee', 'CT008');

CREATE TABLE `reserve` (
  `reservation_id` char(5) NOT NULL,
  `fruit_id` char(5) NOT NULL,
  `shop_id` char(5) NOT NULL,
  `quantity` int NOT NULL,
  `reserve_date` date NOT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'Pending',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP
) ;

INSERT INTO `reserve` (`reservation_id`, `fruit_id`, `shop_id`, `quantity`, `reserve_date`, `status`, `created_at`) VALUES
('R001', 'F001', 'S001', 50, '2025-05-12', 'Pending', '2025-05-13 01:50:40'),
('R002', 'F002', 'S003', 30, '2025-05-13', 'Approved', '2025-05-13 01:50:40'),
('R003', 'F003', 'S004', 20, '2025-05-14', 'Pending', '2025-05-13 01:50:40'),
('R004', 'F004', 'S006', 40, '2025-05-15', 'Rejected', '2025-05-13 01:50:40'),
('R005', 'F005', 'S002', 60, '2025-05-16', 'Pending', '2025-05-13 01:50:40'),
('R006', 'F006', 'S005', 25, '2025-05-17', 'Approved', '2025-05-13 01:50:40'),
('R007', 'F007', 'S003', 35, '2025-05-18', 'Pending', '2025-05-13 01:50:40'),
('R008', 'F008', 'S004', 45, '2025-05-19', 'Rejected', '2025-05-13 01:50:40'),
('R009', 'F009', 'S007', 50, '2025-05-20', 'Pending', '2025-05-13 01:50:40'),
('R010', 'F010', 'S008', 30, '2025-05-21', 'Approved', '2025-05-13 01:50:40'),
('R011', 'F013', 'S009', 40, '2025-05-22', 'Pending', '2025-05-13 01:50:40'),
('R012', 'F014', 'S010', 35, '2025-05-23', 'Approved', '2025-05-13 01:50:40'),
('R013', 'F015', 'S011', 25, '2025-05-24', 'Rejected', '2025-05-13 01:50:40'),
('R014', 'F016', 'S012', 30, '2025-05-25', 'Pending', '2025-05-13 01:50:40'),
('R015', 'F017', 'S013', 45, '2025-05-26', 'Approved', '2025-05-13 01:50:40'),
('R016', 'F018', 'S014', 20, '2025-05-27', 'Pending', '2025-05-13 01:50:40'),
('R017', 'F019', 'S015', 15, '2025-05-28', 'Rejected', '2025-05-13 01:50:40'),
('R018', 'F020', 'S016', 55, '2025-05-29', 'Pending', '2025-05-13 01:50:40'),
('R019', 'F013', 'S001', 25, '2025-05-30', 'Approved', '2025-05-13 01:50:40'),
('R020', 'F014', 'S003', 30, '2025-05-31', 'Pending', '2025-05-13 01:50:40');

CREATE TABLE `shop` (
  `shop_id` char(5) NOT NULL,
  `shop_name` varchar(100) NOT NULL,
  `city_id` char(5) NOT NULL
) ;

INSERT INTO `shop` (`shop_id`, `shop_name`, `city_id`) VALUES
('S001', 'Downtown Market', 'CT001'),
('S002', 'West Coast Fruits', 'CT002'),
('S003', 'Fruit Plaza', 'CT003'),
('S004', 'Beachside Store', 'CT004'),
('S005', 'Harbor Shop', 'CT005'),
('S006', 'City Fruit Hub', 'CT006'),
('S007', 'Roman Market', 'CT007'),
('S008', 'Tropical Store', 'CT008'),
('S009', 'Uptown Fruit Market', 'CT001'),
('S010', 'West Side Grocers', 'CT002'),
('S011', 'Riverside Fruit Shop', 'CT003'),
('S012', 'Beach Avenue Store', 'CT005'),
('S013', 'Downtown Tokyo Shop', 'CT006'),
('S014', 'Historic District Market', 'CT007'),
('S015', 'Chinatown Fruit Center', 'CT008'),
('S016', 'East Village Grocer', 'CT001');

CREATE TABLE `stock` (
  `stock_id` char(5) NOT NULL,
  `location_type` varchar(20) NOT NULL,
  `location_id` char(5) NOT NULL,
  `fruit_id` char(5) NOT NULL,
  `quantity` int NOT NULL DEFAULT '0',
  `level` varchar(20) DEFAULT NULL
) ;

INSERT INTO `stock` (`stock_id`, `location_type`, `location_id`, `fruit_id`, `quantity`, `level`) VALUES
('I001', 'Shop', 'S001', 'F001', 100, 'Medium'),
('I002', 'Warehouse', 'W002', 'F002', 200, 'Medium'),
('I003', 'Shop', 'S003', 'F003', 150, 'High'),
('I004', 'Shop', 'S004', 'F004', 80, 'Medium'),
('I005', 'Warehouse', 'W005', 'F005', 300, 'High'),
('I006', 'Shop', 'S006', 'F006', 120, 'High'),
('I007', 'Shop', 'S001', 'F002', 50, 'Low'),
('I008', 'Warehouse', 'W002', 'F003', 180, 'Medium'),
('I009', 'Shop', 'S003', 'F007', 90, 'Medium'),
('I010', 'Warehouse', 'W005', 'F008', 250, 'High'),
('I011', 'Shop', 'S004', 'F009', 110, 'High'),
('I012', 'Shop', 'S006', 'F010', 70, 'Medium'),
('I013', 'Warehouse', 'W002', 'F007', 200, 'Medium'),
('I014', 'Shop', 'S001', 'F008', 60, 'Low'),
('I015', 'Shop', 'S007', 'F011', 85, 'Low'),
('I016', 'Warehouse', 'W008', 'F012', 400, 'High'),
('I017', 'Shop', 'S007', 'F001', 120, 'Medium'),
('I018', 'Shop', 'S008', 'F002', 65, 'Low'),
('I019', 'Shop', 'S009', 'F013', 75, 'Medium'),
('I020', 'Shop', 'S010', 'F014', 120, 'High'),
('I021', 'Shop', 'S011', 'F015', 60, 'Low'),
('I022', 'Shop', 'S012', 'F016', 90, 'Medium'),
('I023', 'Shop', 'S013', 'F017', 110, 'High'),
('I024', 'Shop', 'S014', 'F018', 85, 'Medium'),
('I025', 'Shop', 'S015', 'F019', 65, 'Low'),
('I026', 'Shop', 'S016', 'F020', 130, 'High'),
('I027', 'Warehouse', 'W001', 'F013', 250, 'High'),
('I028', 'Warehouse', 'W002', 'F014', 300, 'High'),
('I029', 'Warehouse', 'W003', 'F015', 180, 'Medium'),
('I030', 'Warehouse', 'W004', 'F016', 220, 'Medium'),
('I031', 'Warehouse', 'W005', 'F017', 270, 'High'),
('I032', 'Warehouse', 'W006', 'F018', 190, 'Medium'),
('I033', 'Warehouse', 'W007', 'F019', 210, 'Medium'),
('I034', 'Warehouse', 'W008', 'F020', 320, 'High'),
('I035', 'Shop', 'S001', 'F015', 50, 'Low'),
('I036', 'Shop', 'S003', 'F016', 60, 'Low'),
('I037', 'Shop', 'S005', 'F013', 70, 'Medium'),
('I038', 'Shop', 'S007', 'F014', 45, 'Low'),
('I039', 'Warehouse', 'W001', 'F019', 150, 'Medium'),
('I040', 'Warehouse', 'W003', 'F020', 180, 'Medium'),
('I041', 'Warehouse', 'W005', 'F018', 200, 'High'),
('I042', 'Warehouse', 'W007', 'F017', 160, 'Medium'),
('I043', 'Shop', 'S013', 'F021', 40, 'Low'),
('I044', 'Shop', 'S014', 'F022', 55, 'Medium'),
('I045', 'Shop', 'S009', 'F023', 30, 'Low'),
('I046', 'Shop', 'S015', 'F024', 65, 'Medium'),
('I047', 'Warehouse', 'W006', 'F021', 150, 'Medium'),
('I048', 'Warehouse', 'W007', 'F022', 200, 'High'),
('I049', 'Warehouse', 'W001', 'F023', 120, 'Medium'),
('I050', 'Warehouse', 'W008', 'F024', 180, 'Medium');

CREATE TABLE `user` (
  `id` int NOT NULL,
  `username` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` varchar(50) NOT NULL,
  `store_id` char(5) DEFAULT NULL,
  `warehouse_id` char(5) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP
) ;

INSERT INTO `user` (`id`, `username`, `password`, `role`, `store_id`, `warehouse_id`, `created_at`) VALUES
(1, 'admin1', 'adminpass123', 'Admin', NULL, NULL, '2025-05-13 01:50:40'),
(2, 'admin2', 'adminpass456', 'Admin', NULL, NULL, '2025-05-13 01:50:40'),
(3, 'admin3', 'adminpass789', 'Admin', NULL, NULL, '2025-05-13 01:50:40'),
(4, 'admin4', 'adminpass012', 'Admin', NULL, NULL, '2025-05-13 01:50:40'),
(5, 'admin5', 'admin5pass', 'Admin', NULL, NULL, '2025-05-13 01:50:40'),
(6, 'admin6', 'admin6pass', 'Admin', NULL, NULL, '2025-05-13 01:50:40'),
(7, 'shopuser1', 'shoppass123', 'StoreStaff', 'S001', NULL, '2025-05-13 01:50:40'),
(8, 'shopuser2', 'shoppass123', 'StoreStaff', 'S003', NULL, '2025-05-13 01:50:40'),
(9, 'shopuser3', 'shoppass123', 'StoreStaff', 'S004', NULL, '2025-05-13 01:50:40'),
(10, 'shopuser4', 'shoppass123', 'StoreStaff', 'S006', NULL, '2025-05-13 01:50:40'),
(11, 'shopuser5', 'shoppass123', 'StoreStaff', 'S005', NULL, '2025-05-13 01:50:40'),
(12, 'shopuser6', 'shoppass123', 'StoreStaff', 'S002', NULL, '2025-05-13 01:50:40'),
(13, 'shopuser7', 'shop7pass', 'StoreStaff', 'S009', NULL, '2025-05-13 01:50:40'),
(14, 'shopuser8', 'shop8pass', 'StoreStaff', 'S010', NULL, '2025-05-13 01:50:40'),
(15, 'shopuser9', 'shop9pass', 'StoreStaff', 'S011', NULL, '2025-05-13 01:50:40'),
(16, 'shopuser10', 'shop10pass', 'StoreStaff', 'S012', NULL, '2025-05-13 01:50:40'),
(17, 'shopuser11', 'shop11pass', 'StoreStaff', 'S013', NULL, '2025-05-13 01:50:40'),
(18, 'shopuser12', 'shop12pass', 'StoreStaff', 'S014', NULL, '2025-05-13 01:50:40'),
(19, 'shopuser13', 'shop13pass', 'StoreStaff', 'S015', NULL, '2025-05-13 01:50:40'),
(20, 'shopuser14', 'shop14pass', 'StoreStaff', 'S016', NULL, '2025-05-13 01:50:40'),
(21, 'warehouseuser1', 'warepass123', 'WarehouseStaff', NULL, 'W002', '2025-05-13 01:50:40'),
(22, 'warehouseuser2', 'warepass123', 'WarehouseStaff', NULL, 'W005', '2025-05-13 01:50:40'),
(23, 'warehouseuser3', 'warepass123', 'WarehouseStaff', NULL, 'W002', '2025-05-13 01:50:40'),
(24, 'warehouseuser4', 'warepass123', 'WarehouseStaff', NULL, 'W005', '2025-05-13 01:50:40'),
(25, 'warehouseuser5', 'ware5pass', 'WarehouseStaff', NULL, 'W001', '2025-05-13 01:50:40'),
(26, 'warehouseuser6', 'ware6pass', 'WarehouseStaff', NULL, 'W002', '2025-05-13 01:50:40'),
(27, 'warehouseuser7', 'ware7pass', 'WarehouseStaff', NULL, 'W003', '2025-05-13 01:50:40'),
(28, 'warehouseuser8', 'ware8pass', 'WarehouseStaff', NULL, 'W004', '2025-05-13 01:50:40'),
(29, 'warehouseuser9', 'ware9pass', 'WarehouseStaff', NULL, 'W005', '2025-05-13 01:50:40'),
(30, 'warehouseuser10', 'ware10pass', 'WarehouseStaff', NULL, 'W006', '2025-05-13 01:50:40'),
(31, 'warehouseuser11', 'ware11pass', 'WarehouseStaff', NULL, 'W007', '2025-05-13 01:50:40'),
(32, 'warehouseuser12', 'ware12pass', 'WarehouseStaff', NULL, 'W008', '2025-05-13 01:50:40'),
(33, 'warehouse', 'warehouse', 'WarehouseStaff', NULL, 'W009', '2025-05-13 01:50:40'),
(34, 'admin', 'admin', 'Admin', NULL, NULL, '2025-05-13 01:50:40'),
(35, 'shopA', 'shopA', 'StoreStaff', NULL, 'S001', '2025-05-13 01:50:40'),
(38, 'shopB', 'shopB', 'StoreStaff', NULL, 'S003', '2025-05-13 01:50:40'),
(36, 'bigwarhouse', 'bigwarhouse', 'WarehouseStaff', NULL, 'W001', CURRENT_TIMESTAMP),
(37, 'warhouse', 'warhouse', 'WarehouseStaff', NULL, 'W002', CURRENT_TIMESTAMP);

CREATE TABLE `delivery` (
  `delivery_id` varchar(20) NOT NULL,
  `type` varchar(20) NOT NULL,
  `reference_id` char(5) NOT NULL,
  `fruit_id` char(5) NOT NULL,
  `from_location` varchar(50) DEFAULT NULL,
  `to_location` varchar(50) DEFAULT NULL,
  `delivered_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `delivered_time` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `delivery` (`delivery_id`, `type`, `reference_id`, `fruit_id`, `from_location`, `to_location`, `delivered_at`, `delivered_time`) VALUES
('D24463', 'Reservation', 'R011', 'F013', 'W003', 'S009', '2025-05-13 09:00:53', '2025-05-13 17:03:20'),
('D27277', 'Reservation', 'R014', 'F016', 'Warehouse', 'S012', '2025-05-13 06:40:27', NULL),
('D37725', 'Borrow', 'B008', 'F012', 'S008', 'S003', '2025-05-13 06:40:37', NULL),
('D48869', 'Reservation', 'R009', 'F009', 'Warehouse', 'S007', '2025-05-13 06:09:08', NULL),
('D49825', 'Borrow', 'B017', 'F013', 'S001', 'S002', '2025-05-13 07:17:29', '2025-05-13 16:12:12'),
('D53037', 'Borrow', 'B010', 'F014', 'S010', 'S011', '2025-05-13 06:54:13', NULL),
('D60001', 'Reservation', 'R020', 'F014', 'W002', 'S003', '2025-05-14 08:30:00', '2025-05-14 15:45:00'),
('D60002', 'Borrow', 'B020', 'F016', 'S007', 'S008', '2025-05-14 09:15:00', NULL),
('D60003', 'Reservation', 'R018', 'F020', 'W008', 'S016', '2025-05-14 10:00:00', '2025-05-14 18:00:00'),
('D60004', 'Borrow', 'B015', 'F019', 'S015', 'S016', '2025-05-14 11:45:00', NULL),
('D60005', 'Reservation', 'R005', 'F005', 'W005', 'S002', '2025-05-14 12:30:00', '2025-05-14 19:30:00'),
('D60006', 'Borrow', 'B003', 'F003', 'S004', 'S006', '2025-05-14 13:15:00', NULL);

CREATE TABLE `warehouse` (
  `warehouse_id` char(5) NOT NULL,
  `warehouse_name` varchar(100) NOT NULL,
  `city_id` char(5) NOT NULL,
  `is_central` tinyint(1) DEFAULT '0'
) ;

INSERT INTO `warehouse` (`warehouse_id`, `warehouse_name`, `city_id`, `is_central`) VALUES
('W001', 'Central NY Warehouse', 'CT001', 1),
('W002', 'LA Distribution Center', 'CT002', 0),
('W003', 'São Paulo Logistics Hub', 'CT003', 1),
('W004', 'Rio Storage Facility', 'CT004', 0),
('W005', 'Sydney Warehouse Complex', 'CT005', 1),
('W006', 'Tokyo Distribution Center', 'CT006', 0),
('W007', 'Rome Logistics Center', 'CT007', 1),
('W008', 'Bangkok Fruit Storage', 'CT008', 0),
('W009', 'New York Secondary Warehouse', 'CT001', 0),
('W010', 'Los Angeles Central Hub', 'CT002', 1);

ALTER TABLE `borrow_requests`
  ADD PRIMARY KEY (`request_id`),
  ADD KEY `fruit_id` (`fruit_id`),
  ADD KEY `idx_borrow_status` (`status`),
  ADD KEY `idx_borrow_date` (`request_date`),
  ADD KEY `idx_borrow_from` (`from_shop_id`),
  ADD KEY `idx_borrow_to` (`to_shop_id`);

ALTER TABLE `city`
  ADD PRIMARY KEY (`city_id`),
  ADD KEY `idx_city_name` (`city_name`),
  ADD KEY `idx_city_country` (`country_id`);

ALTER TABLE `country`
  ADD PRIMARY KEY (`country_id`),
  ADD KEY `idx_country_name` (`country_name`);

ALTER TABLE `fruit`
  ADD PRIMARY KEY (`fruit_id`),
  ADD KEY `source_city_id` (`source_city_id`),
  ADD KEY `idx_fruit_name` (`fruit_name`);


ALTER TABLE `shop`
  ADD PRIMARY KEY (`shop_id`),
  ADD KEY `idx_shop_city` (`city_id`);

ALTER TABLE `stock`
  ADD PRIMARY KEY (`stock_id`),
  ADD KEY `idx_stock_fruit` (`fruit_id`);

ALTER TABLE `user`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`);

ALTER TABLE `warehouse`
  ADD PRIMARY KEY (`warehouse_id`),
  ADD KEY `idx_warehouse_city` (`city_id`);

ALTER TABLE `user`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=36;

ALTER TABLE `borrow_requests`
  ADD CONSTRAINT `borrow_requests_ibfk_1` FOREIGN KEY (`from_shop_id`) REFERENCES `shop` (`shop_id`) ON DELETE CASCADE,
  ADD CONSTRAINT `borrow_requests_ibfk_2` FOREIGN KEY (`to_shop_id`) REFERENCES `shop` (`shop_id`) ON DELETE CASCADE,
  ADD CONSTRAINT `borrow_requests_ibfk_3` FOREIGN KEY (`fruit_id`) REFERENCES `fruit` (`fruit_id`) ON DELETE CASCADE;

ALTER TABLE `city`
  ADD CONSTRAINT `city_ibfk_1` FOREIGN KEY (`country_id`) REFERENCES `country` (`country_id`) ON DELETE CASCADE;

ALTER TABLE `fruit`
  ADD CONSTRAINT `fruit_ibfk_1` FOREIGN KEY (`source_city_id`) REFERENCES `city` (`city_id`) ON DELETE CASCADE;

ALTER TABLE `reserve`
  ADD CONSTRAINT `reserve_ibfk_1` FOREIGN KEY (`fruit_id`) REFERENCES `fruit` (`fruit_id`) ON DELETE CASCADE,
  ADD CONSTRAINT `reserve_ibfk_2` FOREIGN KEY (`shop_id`) REFERENCES `shop` (`shop_id`) ON DELETE CASCADE;

ALTER TABLE `reserve`
  ADD PRIMARY KEY (`reservation_id`),
  ADD KEY `idx_reserve_shop` (`shop_id`);

ALTER TABLE `delivery`
  ADD PRIMARY KEY (`delivery_id`),
  ADD KEY `idx_delivery_reference` (`reference_id`),
  ADD KEY `idx_delivery_fruit` (`fruit_id`),
  ADD KEY `idx_delivery_type` (`type`);

ALTER TABLE `shop`
  ADD CONSTRAINT `shop_ibfk_1` FOREIGN KEY (`city_id`) REFERENCES `city` (`city_id`) ON DELETE CASCADE;

ALTER TABLE `stock`
  ADD CONSTRAINT `stock_ibfk_1` FOREIGN KEY (`fruit_id`) REFERENCES `fruit` (`fruit_id`) ON DELETE CASCADE;

ALTER TABLE `warehouse`
  ADD CONSTRAINT `warehouse_ibfk_1` FOREIGN KEY (`city_id`) REFERENCES `city` (`city_id`) ON DELETE CASCADE;

COMMIT;
