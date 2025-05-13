SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

CREATE DATABASE IF NOT EXISTS `itp4511_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `itp4511_db`;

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
('B001', 'L001', 'L003', 'F001', 20, '2025-05-12', 'Pending', '2025-05-13 01:50:40'),
('B002', 'L003', 'L004', 'F002', 15, '2025-05-13', 'Approved', '2025-05-13 01:50:40'),
('B003', 'L004', 'L006', 'F003', 10, '2025-05-14', 'Pending', '2025-05-13 01:50:40'),
('B004', 'L006', 'L001', 'F004', 25, '2025-05-15', 'Rejected', '2025-05-13 01:50:40'),
('B005', 'L002', 'L005', 'F005', 30, '2025-05-16', 'Pending', '2025-05-13 01:50:40'),
('B006', 'L005', 'L006', 'F006', 18, '2025-05-17', 'Approved', '2025-05-13 01:50:40'),
('B007', 'L007', 'L001', 'F011', 20, '2025-05-18', 'Pending', '2025-05-13 01:50:40'),
('B008', 'L008', 'L003', 'F012', 15, '2025-05-19', 'Approved', '2025-05-13 01:50:40'),
('B009', 'L009', 'L010', 'F013', 15, '2025-05-20', 'Pending', '2025-05-13 01:50:40'),
('B010', 'L010', 'L011', 'F014', 10, '2025-05-21', 'Approved', '2025-05-13 01:50:40'),
('B011', 'L011', 'L012', 'F015', 20, '2025-05-22', 'Rejected', '2025-05-13 01:50:40'),
('B012', 'L012', 'L013', 'F016', 25, '2025-05-23', 'Pending', '2025-05-13 01:50:40'),
('B013', 'L013', 'L014', 'F017', 15, '2025-05-24', 'Approved', '2025-05-13 01:50:40'),
('B014', 'L014', 'L015', 'F018', 10, '2025-05-25', 'Pending', '2025-05-13 01:50:40'),
('B015', 'L015', 'L016', 'F019', 20, '2025-05-26', 'Rejected', '2025-05-13 01:50:40'),
('B016', 'L016', 'L001', 'F020', 15, '2025-05-27', 'Pending', '2025-05-13 01:50:40'),
('B017', 'L001', 'L002', 'F013', 10, '2025-05-28', 'Approved', '2025-05-13 01:50:40'),
('B018', 'L003', 'L004', 'F014', 25, '2025-05-29', 'Pending', '2025-05-13 01:50:40'),
('B019', 'L005', 'L006', 'F015', 20, '2025-05-30', 'Rejected', '2025-05-13 01:50:40'),
('B020', 'L007', 'L008', 'F016', 15, '2025-05-31', 'Pending', '2025-05-13 01:50:40');

CREATE TABLE `city` (
  `city_id` char(5) NOT NULL,
  `city_name` varchar(100) NOT NULL,
  `country_id` char(5) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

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
('R001', 'F001', 'L001', 50, '2025-05-12', 'Pending', '2025-05-13 01:50:40'),
('R002', 'F002', 'L003', 30, '2025-05-13', 'Approved', '2025-05-13 01:50:40'),
('R003', 'F003', 'L004', 20, '2025-05-14', 'Pending', '2025-05-13 01:50:40'),
('R004', 'F004', 'L006', 40, '2025-05-15', 'Rejected', '2025-05-13 01:50:40'),
('R005', 'F005', 'L002', 60, '2025-05-16', 'Pending', '2025-05-13 01:50:40'),
('R006', 'F006', 'L005', 25, '2025-05-17', 'Approved', '2025-05-13 01:50:40'),
('R007', 'F007', 'L003', 35, '2025-05-18', 'Pending', '2025-05-13 01:50:40'),
('R008', 'F008', 'L004', 45, '2025-05-19', 'Rejected', '2025-05-13 01:50:40'),
('R009', 'F009', 'L007', 50, '2025-05-20', 'Pending', '2025-05-13 01:50:40'),
('R010', 'F010', 'L008', 30, '2025-05-21', 'Approved', '2025-05-13 01:50:40'),
('R011', 'F013', 'L009', 40, '2025-05-22', 'Pending', '2025-05-13 01:50:40'),
('R012', 'F014', 'L010', 35, '2025-05-23', 'Approved', '2025-05-13 01:50:40'),
('R013', 'F015', 'L011', 25, '2025-05-24', 'Rejected', '2025-05-13 01:50:40'),
('R014', 'F016', 'L012', 30, '2025-05-25', 'Pending', '2025-05-13 01:50:40'),
('R015', 'F017', 'L013', 45, '2025-05-26', 'Approved', '2025-05-13 01:50:40'),
('R016', 'F018', 'L014', 20, '2025-05-27', 'Pending', '2025-05-13 01:50:40'),
('R017', 'F019', 'L015', 15, '2025-05-28', 'Rejected', '2025-05-13 01:50:40'),
('R018', 'F020', 'L016', 55, '2025-05-29', 'Pending', '2025-05-13 01:50:40'),
('R019', 'F013', 'L001', 25, '2025-05-30', 'Approved', '2025-05-13 01:50:40'),
('R020', 'F014', 'L003', 30, '2025-05-31', 'Pending', '2025-05-13 01:50:40');

CREATE TABLE `shop` (
  `shop_id` char(5) NOT NULL,
  `shop_name` varchar(100) NOT NULL,
  `city_id` char(5) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `shop` (`shop_id`, `shop_name`, `city_id`) VALUES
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

CREATE TABLE `stock` (
  `stock_id` char(5) NOT NULL,
  `location_type` varchar(20) NOT NULL,
  `location_id` char(5) NOT NULL,
  `fruit_id` char(5) NOT NULL,
  `quantity` int NOT NULL DEFAULT '0',
  `level` varchar(20) DEFAULT NULL
) ;

INSERT INTO `stock` (`stock_id`, `location_type`, `location_id`, `fruit_id`, `quantity`, `level`) VALUES
('S001', 'Shop', 'L001', 'F001', 100, 'Medium'),
('S002', 'Warehouse', 'W002', 'F002', 200, 'Medium'),
('S003', 'Shop', 'L003', 'F003', 150, 'High'),
('S004', 'Shop', 'L004', 'F004', 80, 'Medium'),
('S005', 'Warehouse', 'W005', 'F005', 300, 'High'),
('S006', 'Shop', 'L006', 'F006', 120, 'High'),
('S007', 'Shop', 'L001', 'F002', 50, 'Low'),
('S008', 'Warehouse', 'W002', 'F003', 180, 'Medium'),
('S009', 'Shop', 'L003', 'F007', 90, 'Medium'),
('S010', 'Warehouse', 'W005', 'F008', 250, 'High'),
('S011', 'Shop', 'L004', 'F009', 110, 'High'),
('S012', 'Shop', 'L006', 'F010', 70, 'Medium'),
('S013', 'Warehouse', 'W002', 'F007', 200, 'Medium'),
('S014', 'Shop', 'L001', 'F008', 60, 'Low'),
('S015', 'Shop', 'L007', 'F011', 85, 'Low'),
('S016', 'Warehouse', 'W008', 'F012', 400, 'High'),
('S017', 'Shop', 'L007', 'F001', 120, 'Medium'),
('S018', 'Shop', 'L008', 'F002', 65, 'Low'),
('S019', 'Shop', 'L009', 'F013', 75, 'Medium'),
('S020', 'Shop', 'L010', 'F014', 120, 'High'),
('S021', 'Shop', 'L011', 'F015', 60, 'Low'),
('S022', 'Shop', 'L012', 'F016', 90, 'Medium'),
('S023', 'Shop', 'L013', 'F017', 110, 'High'),
('S024', 'Shop', 'L014', 'F018', 85, 'Medium'),
('S025', 'Shop', 'L015', 'F019', 65, 'Low'),
('S026', 'Shop', 'L016', 'F020', 130, 'High'),
('S027', 'Warehouse', 'W001', 'F013', 250, 'High'),
('S028', 'Warehouse', 'W002', 'F014', 300, 'High'),
('S029', 'Warehouse', 'W003', 'F015', 180, 'Medium'),
('S030', 'Warehouse', 'W004', 'F016', 220, 'Medium'),
('S031', 'Warehouse', 'W005', 'F017', 270, 'High'),
('S032', 'Warehouse', 'W006', 'F018', 190, 'Medium'),
('S033', 'Warehouse', 'W007', 'F019', 210, 'Medium'),
('S034', 'Warehouse', 'W008', 'F020', 320, 'High'),
('S035', 'Shop', 'L001', 'F015', 50, 'Low'),
('S036', 'Shop', 'L003', 'F016', 60, 'Low'),
('S037', 'Shop', 'L005', 'F013', 70, 'Medium'),
('S038', 'Shop', 'L007', 'F014', 45, 'Low'),
('S039', 'Warehouse', 'W001', 'F019', 150, 'Medium'),
('S040', 'Warehouse', 'W003', 'F020', 180, 'Medium'),
('S041', 'Warehouse', 'W005', 'F018', 200, 'High'),
('S042', 'Warehouse', 'W007', 'F017', 160, 'Medium'),
('S043', 'Shop', 'L013', 'F021', 40, 'Low'),
('S044', 'Shop', 'L014', 'F022', 55, 'Medium'),
('S045', 'Shop', 'L009', 'F023', 30, 'Low'),
('S046', 'Shop', 'L015', 'F024', 65, 'Medium'),
('S047', 'Warehouse', 'W006', 'F021', 150, 'Medium'),
('S048', 'Warehouse', 'W007', 'F022', 200, 'High'),
('S049', 'Warehouse', 'W001', 'F023', 120, 'Medium'),
('S050', 'Warehouse', 'W008', 'F024', 180, 'Medium');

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
(7, 'shopuser1', 'shoppass123', 'StoreStaff', 'L001', NULL, '2025-05-13 01:50:40'),
(8, 'shopuser2', 'shoppass123', 'StoreStaff', 'L003', NULL, '2025-05-13 01:50:40'),
(9, 'shopuser3', 'shoppass123', 'StoreStaff', 'L004', NULL, '2025-05-13 01:50:40'),
(10, 'shopuser4', 'shoppass123', 'StoreStaff', 'L006', NULL, '2025-05-13 01:50:40'),
(11, 'shopuser5', 'shoppass123', 'StoreStaff', 'L005', NULL, '2025-05-13 01:50:40'),
(12, 'shopuser6', 'shoppass123', 'StoreStaff', 'L002', NULL, '2025-05-13 01:50:40'),
(13, 'shopuser7', 'shop7pass', 'StoreStaff', 'L009', NULL, '2025-05-13 01:50:40'),
(14, 'shopuser8', 'shop8pass', 'StoreStaff', 'L010', NULL, '2025-05-13 01:50:40'),
(15, 'shopuser9', 'shop9pass', 'StoreStaff', 'L011', NULL, '2025-05-13 01:50:40'),
(16, 'shopuser10', 'shop10pass', 'StoreStaff', 'L012', NULL, '2025-05-13 01:50:40'),
(17, 'shopuser11', 'shop11pass', 'StoreStaff', 'L013', NULL, '2025-05-13 01:50:40'),
(18, 'shopuser12', 'shop12pass', 'StoreStaff', 'L014', NULL, '2025-05-13 01:50:40'),
(19, 'shopuser13', 'shop13pass', 'StoreStaff', 'L015', NULL, '2025-05-13 01:50:40'),
(20, 'shopuser14', 'shop14pass', 'StoreStaff', 'L016', NULL, '2025-05-13 01:50:40'),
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
(32, 'warehouseuser12', 'ware12pass', 'WarehouseStaff', NULL, 'W008', '2025-05-13 01:50:40');

CREATE TABLE `warehouse` (
  `warehouse_id` char(5) NOT NULL,
  `warehouse_name` varchar(100) NOT NULL,
  `city_id` char(5) NOT NULL,
  `is_central` tinyint(1) DEFAULT '0'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `warehouse` (`warehouse_id`, `warehouse_name`, `city_id`, `is_central`) VALUES
('W001', 'Central NY Warehouse', 'CT001', 1),
('W002', 'LA Distribution Center', 'CT002', 0),
('W003', 'São Paulo Logistics Hub', 'CT003', 1),
('W004', 'Rio Storage Facility', 'CT004', 0),
('W005', 'Sydney Warehouse Complex', 'CT005', 1),
('W006', 'Tokyo Distribution Center', 'CT006', 0),
('W007', 'Rome Logistics Center', 'CT007', 1),
('W008', 'Bangkok Fruit Storage', 'CT008', 0);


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

ALTER TABLE `reserve`
  ADD PRIMARY KEY (`reservation_id`),
  ADD KEY `fruit_id` (`fruit_id`),
  ADD KEY `idx_reserve_status` (`status`),
  ADD KEY `idx_reserve_date` (`reserve_date`),
  ADD KEY `idx_reserve_shop` (`shop_id`);

ALTER TABLE `shop`
  ADD PRIMARY KEY (`shop_id`),
  ADD KEY `idx_shop_name` (`shop_name`),
  ADD KEY `idx_shop_city` (`city_id`);

ALTER TABLE `stock`
  ADD PRIMARY KEY (`stock_id`),
  ADD KEY `idx_stock_location` (`location_type`,`location_id`),
  ADD KEY `idx_stock_fruit` (`fruit_id`);

ALTER TABLE `user`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`),
  ADD KEY `idx_user_role` (`role`),
  ADD KEY `idx_user_store` (`store_id`),
  ADD KEY `idx_user_warehouse` (`warehouse_id`);

ALTER TABLE `warehouse`
  ADD PRIMARY KEY (`warehouse_id`),
  ADD KEY `idx_warehouse_name` (`warehouse_name`),
  ADD KEY `idx_warehouse_city` (`city_id`);


ALTER TABLE `user`
  MODIFY `id` int NOT NULL AUTO_INCREMENT;


ALTER TABLE `borrow_requests`
  ADD CONSTRAINT `borrow_requests_ibfk_1` FOREIGN KEY (`from_shop_id`) REFERENCES `shop` (`shop_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  ADD CONSTRAINT `borrow_requests_ibfk_2` FOREIGN KEY (`to_shop_id`) REFERENCES `shop` (`shop_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  ADD CONSTRAINT `borrow_requests_ibfk_3` FOREIGN KEY (`fruit_id`) REFERENCES `fruit` (`fruit_id`) ON DELETE RESTRICT ON UPDATE CASCADE;

ALTER TABLE `city`
  ADD CONSTRAINT `city_ibfk_1` FOREIGN KEY (`country_id`) REFERENCES `country` (`country_id`) ON DELETE RESTRICT ON UPDATE CASCADE;

ALTER TABLE `fruit`
  ADD CONSTRAINT `fruit_ibfk_1` FOREIGN KEY (`source_city_id`) REFERENCES `city` (`city_id`) ON DELETE RESTRICT ON UPDATE CASCADE;

ALTER TABLE `reserve`
  ADD CONSTRAINT `reserve_ibfk_1` FOREIGN KEY (`fruit_id`) REFERENCES `fruit` (`fruit_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  ADD CONSTRAINT `reserve_ibfk_2` FOREIGN KEY (`shop_id`) REFERENCES `shop` (`shop_id`) ON DELETE RESTRICT ON UPDATE CASCADE;

ALTER TABLE `shop`
  ADD CONSTRAINT `shop_ibfk_1` FOREIGN KEY (`city_id`) REFERENCES `city` (`city_id`) ON DELETE RESTRICT ON UPDATE CASCADE;

ALTER TABLE `stock`
  ADD CONSTRAINT `stock_ibfk_1` FOREIGN KEY (`fruit_id`) REFERENCES `fruit` (`fruit_id`) ON DELETE RESTRICT ON UPDATE CASCADE;

ALTER TABLE `user`
  ADD CONSTRAINT `user_ibfk_1` FOREIGN KEY (`store_id`) REFERENCES `shop` (`shop_id`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `user_ibfk_2` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouse` (`warehouse_id`) ON DELETE SET NULL ON UPDATE CASCADE;

ALTER TABLE `warehouse`
  ADD CONSTRAINT `warehouse_ibfk_1` FOREIGN KEY (`city_id`) REFERENCES `city` (`city_id`) ON DELETE RESTRICT ON UPDATE CASCADE;
COMMIT;
