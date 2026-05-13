# Java String Literal Centralization Report

Generated from `src/main/java`.
Overall unique matches: centralized=103, raw=773.

Legend:
- `Centralized`: literal exists in one or more authority classes.
- `Raw`: literal not found in authority classes.

## com/freshchain/_project/JakartaRestConfiguration.java
- Unique literals: 1
- Centralized: 0
- Raw: 1

### Raw
- `"resources"`

## com/freshchain/_project/resources/JakartaEE10Resource.java
- Unique literals: 2
- Centralized: 0
- Raw: 2

### Raw
- `"jakartaee10"`
- `"ping Jakarta EE"`

## com/freshchain/admin/api/AdminApiServlet.java
- Unique literals: 3
- Centralized: 0
- Raw: 3

### Raw
- `"AdminApiServlet"`
- `"/api/v1/admin/*"`
- `"{\"module\":\"admin\",\"status\":\"ready\"}"`

## com/freshchain/admin/service/AdminCountryService.java
- Unique literals: 7
- Centralized: 0
- Raw: 7

### Raw
- `"C001"`
- `"\\D"`
- `""`
- `"C000"`
- `"\\d.*"`
- `"C"`
- `"%03d"`

## com/freshchain/admin/service/AdminShopService.java
- Unique literals: 2
- Centralized: 0
- Raw: 2

### Raw
- `"S"`
- `"%03d"`

## com/freshchain/admin/service/AdminWarehouseService.java
- Unique literals: 2
- Centralized: 0
- Raw: 2

### Raw
- `"W"`
- `"%03d"`

## com/freshchain/admin/web/HandleCityServlet.java
- Unique literals: 26
- Centralized: 3
- Raw: 23

### Centralized
- `"/city"` -> `WebRoutes`
- `"countryId"` -> `DomainKeys`
- `"cityId"` -> `DomainKeys`

### Raw
- `"HandleCityServlet"`
- `"add"`
- `"edit"`
- `"selectCountry"`
- `"createCity"`
- `"selectCountry-edit"`
- `"updateCity"`
- `"delete"`
- `"Unsupported action."`
- `"filterCountryId"`
- `"search"`
- `"cities"`
- `"countryMap"`
- `"countries"`
- `"id"`
- `"editCity"`
- `"newCityCountryId"`
- `"cityName"`
- `"Missing required information for city creation."`
- `"editCityId"`
- `"editCityName"`
- `"editCityCountryId"`
- `"Missing required information for city update."`

## com/freshchain/admin/web/HandleCountryServlet.java
- Unique literals: 14
- Centralized: 2
- Raw: 12

### Centralized
- `"/country"` -> `WebRoutes`
- `"countryId"` -> `DomainKeys`

### Raw
- `"HandleCountryServlet"`
- `"add"`
- `"edit"`
- `"create"`
- `"update"`
- `"delete"`
- `"Unsupported action."`
- `"id"`
- `"editCountry"`
- `"countryName"`
- `"search"`
- `"countries"`

## com/freshchain/admin/web/HandleShopServlet.java
- Unique literals: 23
- Centralized: 3
- Raw: 20

### Centralized
- `"Unsupported action"` -> `AppMessages`
- `"countryId"` -> `DomainKeys`
- `"cityId"` -> `DomainKeys`

### Raw
- `"HandleShopServlet"`
- `"default"`
- `"add"`
- `"edit"`
- `"create"`
- `"update"`
- `"delete"`
- `"search"`
- `"shops"`
- `"cityMap"`
- `"countryMap"`
- `"cityCountryMap"`
- `"countries"`
- `"cities"`
- `"shopName"`
- `"id"`
- `"editShop"`
- `"selectedCountryId"`
- `"Missing required information for shop creation."`
- `"Missing required information for shop update."`

## com/freshchain/admin/web/HandleWarehouseServlet.java
- Unique literals: 23
- Centralized: 2
- Raw: 21

### Centralized
- `"countryId"` -> `DomainKeys`
- `"cityId"` -> `DomainKeys`

### Raw
- `"HandleWarehouseServlet"`
- `"/warehouse"`
- `"isCentral"`
- `"search"`
- `"warehouses"`
- `"cityMap"`
- `"countryMap"`
- `"add"`
- `"countries"`
- `"cities"`
- `"warehouseName"`
- `"create"`
- `"Invalid request method for creating a warehouse. Please use the form to submit."`
- `"edit"`
- `"id"`
- `"editWarehouse"`
- `"Missing required information for warehouse creation."`
- `"update"`
- `"warehouseId"`
- `"Missing required information for warehouse update."`
- `"delete"`

## com/freshchain/admin/web/UserManagementServlet.java
- Unique literals: 40
- Centralized: 3
- Raw: 37

### Centralized
- `"/user"` -> `WebRoutes`
- `"countryId"` -> `DomainKeys`
- `"cityId"` -> `DomainKeys`

### Raw
- `"UserManagementServlet"`
- `"add"`
- `"edit"`
- `"delete"`
- `"selectRole"`
- `"selectCountry"`
- `"selectCity"`
- `"createUser"`
- `"selectRole-edit"`
- `"selectCountry-edit"`
- `"selectCity-edit"`
- `"updateUser"`
- `"Unsupported action."`
- `"userList"`
- `"roles"`
- `"username"`
- `"editUserUsername"`
- `"editUserPassword"`
- `"editUserRole"`
- `"id"`
- `"Failed to delete user."`
- `"password"`
- `"role"`
- `"newUserUsername"`
- `"newUserPassword"`
- `"newUserRole"`
- `"countries"`
- `"Failed to add user. Username may already exist."`
- `"newUserCountryId"`
- `"cities"`
- `"newUserCityId"`
- `"locations"`
- `"locationType"`
- `"locationId"`
- `"Failed to update user."`
- `"editUserCountryId"`
- `"editUserCityId"`

## com/freshchain/auth/api/AuthApiServlet.java
- Unique literals: 4
- Centralized: 0
- Raw: 4

### Raw
- `"AuthApiServlet"`
- `"/api/v1/auth/*"`
- `"{\"module\":\"auth\",\"authenticated\":"`
- `"}"`

## com/freshchain/auth/service/RoleRouteResolver.java
- Unique literals: 3
- Centralized: 1
- Raw: 2

### Centralized
- `"/warehouse/WarehouseStaffMain.jsp"` -> `WebRoutes`

### Raw
- `"/admin/AdminMain.jsp"`
- `"/store/StoreStaffMain.jsp"`

## com/freshchain/auth/web/LoginController.java
- Unique literals: 7
- Centralized: 1
- Raw: 6

### Centralized
- `"/login"` -> `WebRoutes`

### Raw
- `"LoginController"`
- `"authenticate"`
- `"logout"`
- `"username"`
- `"password"`
- `"?failed=true"`

## com/freshchain/bean/CountryFruitNeedBean.java
- Unique literals: 6
- Centralized: 0
- Raw: 6

### Raw
- `"CountryFruitNeedBean{"`
- `"countryId='"`
- `", countryName='"`
- `", fruitId='"`
- `", fruitName='"`
- `", quantity="`

## com/freshchain/bean/CountryFruitStockBean.java
- Unique literals: 7
- Centralized: 0
- Raw: 7

### Raw
- `"CountryFruitStockBean{"`
- `"countryId='"`
- `", countryName='"`
- `", fruitId='"`
- `", fruitName='"`
- `", quantity="`
- `", level='"`

## com/freshchain/bean/DeliveryBean.java
- Unique literals: 9
- Centralized: 0
- Raw: 9

### Raw
- `"DeliveryBean{"`
- `"deliveryId='"`
- `", type='"`
- `", referenceId='"`
- `", fromLocation='"`
- `", toLocation='"`
- `", deliveredAt="`
- `", deliveredTime="`
- `", fruitId='"`

## com/freshchain/bean/StockBean.java
- Unique literals: 7
- Centralized: 0
- Raw: 7

### Raw
- `"StockBean{"`
- `"stockId='"`
- `", locationType='"`
- `", locationId='"`
- `", fruitId='"`
- `", quantity="`
- `", level='"`

## com/freshchain/bean/WarehouseBean.java
- Unique literals: 7
- Centralized: 0
- Raw: 7

### Raw
- `"WarehouseBean{"`
- `"warehouseId='"`
- `", warehouseName='"`
- `", cityId='"`
- `", storeId='"`
- `", isCentral="`
- `", countryId='"`

## com/freshchain/db/CityDB.java
- Unique literals: 18
- Centralized: 0
- Raw: 18

### Raw
- `"com.mysql.cj.jdbc.Driver"`
- `"JDBC Driver not found"`
- `"CREATE TABLE IF NOT EXISTS city ("`
- `"city_id CHAR(5) NOT NULL PRIMARY KEY,"`
- `"city_name VARCHAR(100) NOT NULL,"`
- `"country_id CHAR(5) NOT NULL,"`
- `"FOREIGN KEY (country_id) REFERENCES country(country_id)"`
- `" ON DELETE CASCADE ON UPDATE CASCADE"`
- `") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"`
- `"INSERT INTO city (city_id, city_name, country_id) VALUES (?, ?, ?)"`
- `"SELECT * FROM city"`
- `"city_id"`
- `"city_name"`
- `"country_id"`
- `"SELECT * FROM city WHERE country_id = ?"`
- `"DELETE FROM city WHERE city_id = ?"`
- `"UPDATE city SET city_name = ?, country_id = ? WHERE city_id = ?"`
- `"SELECT * FROM city WHERE city_id = ?"`

## com/freshchain/db/CountryDB.java
- Unique literals: 13
- Centralized: 0
- Raw: 13

### Raw
- `"com.mysql.cj.jdbc.Driver"`
- `"JDBC Driver not found"`
- `"CREATE TABLE IF NOT EXISTS country ("`
- `"country_id CHAR(5) NOT NULL PRIMARY KEY,"`
- `"country_name VARCHAR(100) NOT NULL"`
- `") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"`
- `"INSERT INTO country (country_id, country_name) VALUES (?, ?)"`
- `"SELECT * FROM country"`
- `"country_id"`
- `"country_name"`
- `"DELETE FROM country WHERE country_id = ?"`
- `"UPDATE country SET country_name = ? WHERE country_id = ?"`
- `"SELECT * FROM country WHERE country_id = ?"`

## com/freshchain/db/DeliveryDB.java
- Unique literals: 14
- Centralized: 0
- Raw: 14

### Raw
- `"INSERT INTO delivery (delivery_id, type, reference_id, fruit_id, from_location, to_location, delivered_at) "`
- `"VALUES (?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)"`
- `"D"`
- `"SELECT * FROM delivery"`
- `"delivery_id"`
- `"type"`
- `"reference_id"`
- `"fruit_id"`
- `"from_location"`
- `"to_location"`
- `"delivered_at"`
- `"delivered_time"`
- `"DELETE FROM delivery WHERE delivery_id = ?"`
- `"UPDATE delivery SET delivered_time = NOW() WHERE type = ? AND reference_id = ?"`

## com/freshchain/db/FruitDB.java
- Unique literals: 39
- Centralized: 1
- Raw: 38

### Centralized
- `"fruitName"` -> `DomainKeys`

### Raw
- `"com.mysql.cj.jdbc.Driver"`
- `"JDBC Driver not found"`
- `"CREATE TABLE IF NOT EXISTS fruit ("`
- `"fruit_id CHAR(5) NOT NULL UNIQUE,"`
- `"fruit_name VARCHAR(100) NOT NULL,"`
- `"source_city_id VARCHAR(50),"`
- `"PRIMARY KEY (fruit_id))"`
- `"INSERT INTO fruit (fruit_id, fruit_name, source_city_id) VALUES (?, ?, ?)"`
- `"DELETE FROM fruit WHERE fruit_id = ?"`
- `"UPDATE fruit SET fruit_name = ?, source_city_id = ? WHERE fruit_id = ?"`
- `"SELECT * FROM fruit"`
- `"fruit_id"`
- `"fruit_name"`
- `"source_city_id"`
- `"SELECT f.fruit_id, f.fruit_name, c.city_name, co.country_name "`
- `"FROM fruit f "`
- `"JOIN city c ON f.source_city_id = c.city_id "`
- `"JOIN country co ON c.country_id = co.country_id"`
- `"city_name"`
- `"country_name"`
- `"SELECT city_id FROM store WHERE storeId = ?"`
- `"city_id"`
- `"SELECT st.stock_id, st.location_type, st.location_id, st.fruit_id, st.quantity, st.level, "`
- `"f.fruitName, s.storeName, s.cityName, s.countryName "`
- `"FROM stock st "`
- `"JOIN fruit f ON st.fruit_id = f.fruitId "`
- `"JOIN store s ON st.location_id = s.storeId "`
- `"WHERE st.location_type = 'store' "`
- `"AND s.city_id = ? "`
- `"AND s.storeId != ?"`
- `"stock_id"`
- `"location_type"`
- `"location_id"`
- `"quantity"`
- `"level"`
- `"storeName"`
- `"cityName"`
- `"countryName"`

## com/freshchain/db/ReserveDB.java
- Unique literals: 24
- Centralized: 0
- Raw: 24

### Raw
- `"com.mysql.cj.jdbc.Driver"`
- `"JDBC Driver not found"`
- `"CREATE TABLE IF NOT EXISTS reserve ("`
- `"reservation_id CHAR(5) PRIMARY KEY,"`
- `"fruit_id CHAR(5) NOT NULL,"`
- `"shop_id CHAR(5) NOT NULL,"`
- `"quantity INT NOT NULL,"`
- `"reserve_date DATE NOT NULL,"`
- `"status VARCHAR(20),"`
- `"FOREIGN KEY (fruit_id) REFERENCES fruit(fruit_id),"`
- `"FOREIGN KEY (shop_id) REFERENCES shop(shop_id)"`
- `")"`
- `"INSERT INTO reserve (reservation_id, fruit_id, shop_id, quantity, reserve_date, status) "`
- `"VALUES (?, ?, ?, ?, ?, ?)"`
- `"SELECT * FROM reserve WHERE shop_id = ?"`
- `"reservation_id"`
- `"fruit_id"`
- `"shop_id"`
- `"quantity"`
- `"reserve_date"`
- `"status"`
- `"SELECT r.* FROM reserve r JOIN shop s ON r.shop_id = s.shop_id JOIN city c ON s.city_id = c.city_id WHERE c.city_name = ?"`
- `"SELECT r.* FROM reserve r JOIN shop s ON r.shop_id = s.shop_id JOIN city c ON s.city_id = c.city_id JOIN country co ON c.country_id = co.country_id WHERE co.country_name = ?"`
- `"SELECT * FROM reserve"`

## com/freshchain/db/ShopDB.java
- Unique literals: 19
- Centralized: 0
- Raw: 19

### Raw
- `"com.mysql.jdbc.Driver"`
- `"JDBC Driver not found"`
- `"CREATE TABLE IF NOT EXISTS shop ("`
- `"shop_id CHAR(5) NOT NULL PRIMARY KEY,"`
- `"shop_name VARCHAR(100) NOT NULL,"`
- `"city_id CHAR(5) NOT NULL,"`
- `"FOREIGN KEY (city_id) REFERENCES city(city_id)"`
- `" ON DELETE CASCADE ON UPDATE CASCADE"`
- `") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"`
- `"INSERT INTO shop (shop_id, shop_name, city_id) VALUES (?, ?, ?)"`
- `"SELECT * FROM shop"`
- `"shop_id"`
- `"shop_name"`
- `"city_id"`
- `"SELECT city_id FROM shop WHERE shop_id = ?"`
- `"SELECT * FROM shop WHERE city_id = ?"`
- `"UPDATE shop SET shop_name = ?, city_id = ? WHERE shop_id = ?"`
- `"DELETE FROM shop WHERE shop_id = ?"`
- `"SELECT * FROM shop WHERE shop_id = ?"`

## com/freshchain/db/StockDB.java
- Unique literals: 116
- Centralized: 0
- Raw: 116

### Raw
- `"com.mysql.cj.jdbc.Driver"`
- `"JDBC Driver not found"`
- `"CREATE TABLE IF NOT EXISTS stock ("`
- `"stock_id CHAR(5) NOT NULL PRIMARY KEY,"`
- `"location_type VARCHAR(20) NOT NULL,"`
- `"location_id CHAR(5) NOT NULL,"`
- `"fruit_id CHAR(5) NOT NULL,"`
- `"quantity INT NOT NULL,"`
- `"FOREIGN KEY (fruit_id) REFERENCES fruit(fruit_id))"`
- `"Low"`
- `"Medium"`
- `"High"`
- `"INSERT INTO stock (stock_id, location_type, location_id, fruit_id, quantity) VALUES (?, ?, ?, ?, ?)"`
- `"UPDATE stock SET quantity = ? WHERE stock_id = ?"`
- `"DELETE FROM stock WHERE stock_id = ?"`
- `"all"`
- `"SELECT * FROM stock"`
- `"SELECT * FROM stock WHERE location_id = ?"`
- `"stock_id"`
- `"location_type"`
- `"location_id"`
- `"fruit_id"`
- `"quantity"`
- `"SELECT * FROM stock WHERE stock_id = ?"`
- `"SELECT st.stock_id, st.location_type, st.location_id, st.fruit_id, st.quantity "`
- `"FROM stock st "`
- `"JOIN shop s ON st.location_id = s.shop_id "`
- `"WHERE st.location_type = 'Shop' "`
- `"AND s.city_id = ? "`
- `"AND s.shop_id != ?"`
- `"SELECT * FROM borrow_requests ORDER BY created_at DESC"`
- `"request_id"`
- `"from_shop_id"`
- `"to_shop_id"`
- `"status"`
- `"created_at"`
- `"SELECT * FROM borrow_requests WHERE from_shop_id = ? OR to_shop_id = ? ORDER BY created_at DESC"`
- `"SELECT * FROM borrow_requests WHERE request_id = ?"`
- `"UPDATE borrow_requests SET status = ? WHERE request_id = ?"`
- `"Approved"`
- `"Rejected"`
- `"INSERT INTO borrow_requests (request_id, from_shop_id, to_shop_id, fruit_id, quantity, status) VALUES (?, ?, ?, ?, ?, 'Pending')"`
- `"SELECT co.country_id, co.country_name, f.fruit_id, f.fruit_name, SUM(s.quantity) AS total_quantity "`
- `"FROM stock s "`
- `"LEFT JOIN shop sh ON s.location_id = sh.shop_id AND s.location_type = 'Shop' "`
- `"LEFT JOIN warehouse w ON s.location_id = w.warehouse_id AND s.location_type = 'Warehouse' "`
- `"LEFT JOIN city c ON c.city_id = COALESCE(sh.city_id, w.city_id) "`
- `"LEFT JOIN country co ON co.country_id = c.country_id "`
- `"JOIN fruit f ON s.fruit_id = f.fruit_id "`
- `"GROUP BY co.country_id, f.fruit_id"`
- `"country_id"`
- `"country_name"`
- `"fruit_name"`
- `"total_quantity"`
- `"SELECT co.country_id, co.country_name, f.fruit_id, f.fruit_name, SUM(x.quantity) AS total_need "`
- `"FROM ( "`
- `"SELECT r.fruit_id, s.city_id, r.quantity "`
- `"FROM reserve r "`
- `"JOIN shop s ON r.shop_id = s.shop_id "`
- `"WHERE r.status = 'Pending' "`
- `"UNION ALL "`
- `"SELECT b.fruit_id, s.city_id, b.quantity "`
- `"FROM borrow_requests b "`
- `"JOIN shop s ON b.to_shop_id = s.shop_id "`
- `"WHERE b.status = 'Pending' "`
- `") x "`
- `"JOIN city c ON c.city_id = x.city_id "`
- `"JOIN country co ON co.country_id = c.country_id "`
- `"JOIN fruit f ON f.fruit_id = x.fruit_id "`
- `"total_need"`
- `"INSERT INTO delivery (delivery_id, type, reference_id, fruit_id, from_location, to_location, delivered_at) "`
- `"VALUES (?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)"`
- `"SELECT * FROM delivery"`
- `"delivery_id"`
- `"type"`
- `"reference_id"`
- `"from_location"`
- `"to_location"`
- `"delivered_at"`
- `"delivered_time"`
- `"UPDATE reserve SET status = 'Delivered' WHERE reservation_id = ?"`
- `"UPDATE borrow_requests SET status = 'Delivered' WHERE request_id = ?"`
- `"SELECT * FROM reserve WHERE status = 'Pending'"`
- `"reservation_id"`
- `"shop_id"`
- `"reserve_date"`
- `"SELECT * FROM borrow_requests WHERE status = 'Approved'"`
- `"UPDATE reservation SET status = 'Delivered' WHERE reservation_id = ?"`
- `"UPDATE borrow_request SET status = 'Delivered' WHERE request_id = ?"`
- `"UPDATE reserve SET status = ? WHERE reservation_id = ?"`
- `"SELECT shop_id FROM reserve WHERE reservation_id = ?"`
- `"SELECT from_shop_id, to_shop_id FROM borrow_requests WHERE request_id = ?"`
- `"SELECT status FROM reserve WHERE reservation_id = ?"`
- `"SELECT status FROM borrow_requests WHERE request_id = ?"`
- `"SELECT fruit_id FROM reserve WHERE reservation_id = ?"`
- `"SELECT fruit_id FROM borrow_requests WHERE request_id = ?"`
- `"SELECT quantity FROM stock WHERE location_type = ? AND location_id = ? AND fruit_id = ?"`
- `"UPDATE stock SET quantity = ? WHERE location_type = ? AND location_id = ? AND fruit_id = ?"`
- `"Updating stock: "`
- `" | "`
- `"Current Qty: "`
- `", Delta: "`
- `", New Qty: "`
- `"SELECT quantity FROM reserve WHERE reservation_id = ?"`
- `"SELECT quantity FROM borrow_requests WHERE request_id = ?"`
- `"SELECT w.warehouse_id "`
- `"FROM fruit f "`
- `"JOIN city c ON f.source_city_id = c.city_id "`
- `"JOIN country co ON c.country_id = co.country_id "`
- `"JOIN city wc ON wc.country_id = co.country_id "`
- `"JOIN warehouse w ON w.city_id = wc.city_id "`
- `"WHERE f.fruit_id = ? "`
- `"AND w.is_central = 1 "`
- `"LIMIT 1"`
- `"warehouse_id"`
- `"SELECT request_id FROM borrow_requests WHERE request_id = ?"`

## com/freshchain/db/UserDB.java
- Unique literals: 41
- Centralized: 0
- Raw: 41

### Raw
- `""`
- `"com.mysql.jdbc.Driver"`
- `"JDBC Driver not found"`
- `"CREATE TABLE IF NOT EXISTS user ("`
- `"id INT NOT NULL AUTO_INCREMENT,"`
- `"username VARCHAR(100) NOT NULL UNIQUE,"`
- `"password VARCHAR(255) NOT NULL,"`
- `"role VARCHAR(50),"`
- `"store_id VARCHAR(50),"`
- `"warehouse_id VARCHAR(50),"`
- `"PRIMARY KEY (id))"`
- `"User table created."`
- `"INSERT INTO user (username, password, role, store_id, warehouse_id) "`
- `"VALUES (?, ?, ?, ?, ?)"`
- `"SELECT password FROM user WHERE username=?"`
- `"password"`
- `"UPDATE user SET password = ? WHERE username = ?"`
- `"SELECT * FROM user WHERE username=?"`
- `"id"`
- `"username"`
- `"role"`
- `"store_id"`
- `"warehouse_id"`
- `"SELECT * FROM user"`
- `"UPDATE user SET password = ?, role = ?, store_id = ?, warehouse_id = ? WHERE username = ?"`
- `"DELETE FROM user WHERE id = ?"`
- `"SELECT u.id, u.username, u.password, u.role, u.store_id, u.warehouse_id, "`
- `"s.shop_name, w.warehouse_name, "`
- `"COALESCE(cs.city_name, cw.city_name) as city_name, "`
- `"COALESCE(cos.country_name, cow.country_name) as country_name "`
- `"FROM user u "`
- `"LEFT JOIN shop s ON u.store_id = s.shop_id "`
- `"LEFT JOIN warehouse w ON u.warehouse_id = w.warehouse_id "`
- `"LEFT JOIN city cs ON s.city_id = cs.city_id "`
- `"LEFT JOIN country cos ON cs.country_id = cos.country_id "`
- `"LEFT JOIN city cw ON w.city_id = cw.city_id "`
- `"LEFT JOIN country cow ON cw.country_id = cow.country_id"`
- `"shop_name"`
- `"warehouse_name"`
- `"city_name"`
- `"country_name"`

## com/freshchain/db/WarehouseDB.java
- Unique literals: 20
- Centralized: 0
- Raw: 20

### Raw
- `"com.mysql.jdbc.Driver"`
- `"JDBC Driver not found"`
- `"CREATE TABLE IF NOT EXISTS warehouse ("`
- `"warehouse_id CHAR(5) NOT NULL PRIMARY KEY,"`
- `"warehouse_name VARCHAR(100) NOT NULL,"`
- `"city_id CHAR(5) NOT NULL,"`
- `"is_central TINYINT(1),"`
- `"FOREIGN KEY (city_id) REFERENCES city(city_id)"`
- `" ON DELETE CASCADE ON UPDATE CASCADE"`
- `") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"`
- `"INSERT INTO warehouse (warehouse_id, warehouse_name, city_id, is_central) VALUES (?, ?, ?, ?)"`
- `"SELECT * FROM warehouse"`
- `"warehouse_id"`
- `"warehouse_name"`
- `"city_id"`
- `"is_central"`
- `"SELECT * FROM warehouse WHERE city_id = ?"`
- `"SELECT city_id FROM warehouse WHERE warehouse_id = ?"`
- `"UPDATE warehouse SET warehouse_name = ?, city_id = ?, is_central = ? WHERE warehouse_id = ?"`
- `"DELETE FROM warehouse WHERE warehouse_id = ?"`

## com/freshchain/delivery/api/DeliveryApiServlet.java
- Unique literals: 3
- Centralized: 0
- Raw: 3

### Raw
- `"DeliveryApiServlet"`
- `"/api/v1/delivery/*"`
- `"{\"module\":\"delivery\",\"status\":\"ready\"}"`

## com/freshchain/delivery/service/DeliveryWorkflowService.java
- Unique literals: 5
- Centralized: 0
- Raw: 5

### Raw
- `"Reservation"`
- `"Borrow"`
- `"Delivering"`
- `"Delivered"`
- `"reservation"`

## com/freshchain/delivery/web/DeliveryServlet.java
- Unique literals: 12
- Centralized: 0
- Raw: 12

### Raw
- `"/Delivery"`
- `"start"`
- `"finish"`
- `"type"`
- `"referenceId"`
- `"?delivery=fail"`
- `"delivery"`
- `"?"`
- `"="`
- `"success"`
- `"fail"`
- `"view"`

## com/freshchain/delivery/web/WarehouseDeliveryServlet.java
- Unique literals: 7
- Centralized: 1
- Raw: 6

### Centralized
- `"/WarehouseDelivery"` -> `WebRoutes`

### Raw
- `"borrowRequests"`
- `"type"`
- `"id"`
- `"?delivery="`
- `"success"`
- `"fail"`

## com/freshchain/inventory/api/InventoryApiServlet.java
- Unique literals: 3
- Centralized: 0
- Raw: 3

### Raw
- `"InventoryApiServlet"`
- `"/api/v1/inventory/*"`
- `"{\"module\":\"inventory\",\"status\":\"ready\"}"`

## com/freshchain/inventory/service/InventoryFruitService.java
- Unique literals: 2
- Centralized: 0
- Raw: 2

### Raw
- `"F"`
- `"%03d"`

## com/freshchain/inventory/service/InventoryWarehouseService.java
- Unique literals: 1
- Centralized: 0
- Raw: 1

### Raw
- `"all"`

## com/freshchain/inventory/web/AdminFruitServlet.java
- Unique literals: 28
- Centralized: 1
- Raw: 27

### Centralized
- `"countryId"` -> `DomainKeys`

### Raw
- `"AdminFruitServlet"`
- `"/adminFruit"`
- `"selectCountry"`
- `"edit"`
- `"delete"`
- `"filter"`
- `"Unsupported action."`
- `"filterCountryId"`
- `"sourceCountryId"`
- `"citiesInCountry"`
- `"selectedCountryId"`
- `"id"`
- `"Use POST for delete."`
- `"searchQuery"`
- `"sourceCityId"`
- `"isEdit"`
- `""`
- `"countryMap"`
- `"cityMap"`
- `"cityCountryMap"`
- `"totalFilteredFruits"`
- `"adminFruit"`
- `"?filterCountryId="`
- `"UTF-8"`
- `"&"`
- `"?"`
- `"searchQuery="`

## com/freshchain/inventory/web/FruitLocationServlet.java
- Unique literals: 3
- Centralized: 1
- Raw: 2

### Centralized
- `"fruitLocation.jsp"` -> `WebRoutes`

### Raw
- `"/fruitLocation"`
- `"fruitLocations"`

## com/freshchain/inventory/web/OtherShopStockServlet.java
- Unique literals: 6
- Centralized: 2
- Raw: 4

### Centralized
- `"/viewOtherShopStocks"` -> `WebRoutes`
- `"cityId"` -> `DomainKeys`

### Raw
- `"stockList"`
- `"groupedByShop"`
- `"totalShops"`
- `"totalItems"`

## com/freshchain/inventory/web/StockServlet.java
- Unique literals: 8
- Centralized: 1
- Raw: 7

### Centralized
- `"/stock"` -> `WebRoutes`

### Raw
- `"edit"`
- `"stocks"`
- `"delete"`
- `"stockId"`
- `"quantity"`
- `"isEdit"`
- `"editStock"`

## com/freshchain/inventory/web/WarehouseServlet.java
- Unique literals: 8
- Centralized: 0
- Raw: 8

### Raw
- `"checkin"`
- `"stockId"`
- `"locationType"`
- `"locationId"`
- `"quantity"`
- `"allStock"`
- `"needsByCountry"`
- `"stockByCountry"`

## com/freshchain/reporting/api/ReportingApiServlet.java
- Unique literals: 3
- Centralized: 0
- Raw: 3

### Raw
- `"ReportingApiServlet"`
- `"/api/v1/reporting/*"`
- `"{\"module\":\"reporting\",\"status\":\"ready\"}"`

## com/freshchain/reporting/service/ConsumptionReportService.java
- Unique literals: 6
- Centralized: 0
- Raw: 6

### Raw
- `"Spring"`
- `"Summer"`
- `"Fall"`
- `"Winter"`
- `"shop"`
- `"all"`

## com/freshchain/reporting/service/ReserveNeedsReportService.java
- Unique literals: 1
- Centralized: 0
- Raw: 1

### Raw
- `"shop"`

## com/freshchain/reporting/web/HandleConsumptionReportServlet.java
- Unique literals: 15
- Centralized: 0
- Raw: 15

### Raw
- `"HandleConsumptionReportServlet"`
- `"/consumptionReport"`
- `"downloadCsv"`
- `"filterType"`
- `"filterValue"`
- `"season"`
- `"consumptionRecords"`
- `"seasonalConsumption"`
- `"skuForecast"`
- `"consumption_report.csv"`
- `"text/csv"`
- `"Delivery ID,Fruit ID,From Location,To Location,Delivered At,Status"`
- `","`
- `"Delivered"`
- `"Delivering"`

## com/freshchain/reporting/web/ReserveReportServlet.java
- Unique literals: 3
- Centralized: 0
- Raw: 3

### Raw
- `"ReserveReportServlet"`
- `"filterType"`
- `"filterValue"`

## com/freshchain/requests/api/RequestsApiServlet.java
- Unique literals: 3
- Centralized: 0
- Raw: 3

### Raw
- `"RequestsApiServlet"`
- `"/api/v1/requests/*"`
- `"{\"module\":\"requests\",\"status\":\"ready\"}"`

## com/freshchain/requests/service/BorrowRequestService.java
- Unique literals: 2
- Centralized: 0
- Raw: 2

### Raw
- `"B%04d"`
- `"Unable to generate unique borrow ID after 10000 attempts"`

## com/freshchain/requests/web/CreateBorrowRequestServlet.java
- Unique literals: 7
- Centralized: 0
- Raw: 7

### Raw
- `"/createBorrowRequest"`
- `"fromShopId"`
- `"quantity"`
- `"?borrowRequest="`
- `"success"`
- `"fail"`
- `"Unable to create borrow request"`

## com/freshchain/requests/web/ProcessBorrowRequestServlet.java
- Unique literals: 3
- Centralized: 1
- Raw: 2

### Centralized
- `"requestId"` -> `DomainKeys`

### Raw
- `"/processBorrowRequest"`
- `"approve"`

## com/freshchain/requests/web/ReserveServlet.java
- Unique literals: 9
- Centralized: 3
- Raw: 6

### Centralized
- `"reservationId"` -> `DomainKeys`
- `"Reservation created"` -> `AppMessages`
- `"Failed to create reservation."` -> `AppMessages`

### Raw
- `"add"`
- `"quantity"`
- `"reserveDate"`
- `"status"`
- `"yyyy-MM-dd"`
- `"Error: "`

## com/freshchain/requests/web/ViewAllBorrowRequestsServlet.java
- Unique literals: 1
- Centralized: 1
- Raw: 0

### Centralized
- `"/viewAllBorrowRequests"` -> `WebRoutes`

## com/freshchain/security/CsrfTokenFilter.java
- Unique literals: 9
- Centralized: 1
- Raw: 8

### Centralized
- `"/login"` -> `WebRoutes`

### Raw
- `"/*"`
- `"csrfToken"`
- `"Invalid CSRF token."`
- `"POST"`
- `"PUT"`
- `"PATCH"`
- `"DELETE"`
- `"authenticate"`

## com/freshchain/security/PasswordHasher.java
- Unique literals: 3
- Centralized: 0
- Raw: 3

### Raw
- `"$2a$"`
- `"$2b$"`
- `"$2y$"`

## com/freshchain/security/SecurityGuards.java
- Unique literals: 1
- Centralized: 0
- Raw: 1

### Raw
- `"Insufficient privileges"`

## com/freshchain/security/SecurityHeadersFilter.java
- Unique literals: 17
- Centralized: 0
- Raw: 17

### Raw
- `"/*"`
- `"X-Content-Type-Options"`
- `"nosniff"`
- `"X-Frame-Options"`
- `"DENY"`
- `"Referrer-Policy"`
- `"strict-origin-when-cross-origin"`
- `"X-XSS-Protection"`
- `"0"`
- `"Content-Security-Policy"`
- `"default-src 'self'; "`
- `"script-src 'self' https://cdn.jsdelivr.net https://ajax.googleapis.com https://cdnjs.cloudflare.com 'unsafe-inline'; "`
- `"style-src 'self' https://cdn.jsdelivr.net https://cdnjs.cloudflare.com 'unsafe-inline'; "`
- `"img-src 'self' data: https:; font-src 'self' https://cdnjs.cloudflare.com https://cdn.jsdelivr.net; "`
- `"connect-src 'self'; frame-ancestors 'none'; base-uri 'self'; form-action 'self'"`
- `"Strict-Transport-Security"`
- `"max-age=31536000; includeSubDomains"`

## com/freshchain/shared/config/DbConnectionConfig.java
- Unique literals: 3
- Centralized: 0
- Raw: 3

### Raw
- `"dbUrl"`
- `"dbUser"`
- `"dbPassword"`

## com/freshchain/shared/errors/AuthorizationException.java
- Unique literals: 1
- Centralized: 0
- Raw: 1

### Raw
- `"auth.forbidden"`

## com/freshchain/shared/errors/DomainValidationException.java
- Unique literals: 1
- Centralized: 0
- Raw: 1

### Raw
- `"domain.validation"`

## com/freshchain/shared/errors/NotFoundException.java
- Unique literals: 1
- Centralized: 0
- Raw: 1

### Raw
- `"resource.not_found"`

## com/freshchain/shared/persistence/EntityManagerProvider.java
- Unique literals: 1
- Centralized: 0
- Raw: 1

### Raw
- `"FreshChainPU"`

## com/freshchain/shared/web/ActionDispatcher.java
- Unique literals: 2
- Centralized: 0
- Raw: 2

### Raw
- `"Unsupported action."`
- `"Action execution failed"`

## com/freshchain/shared/web/ApiServletSupport.java
- Unique literals: 2
- Centralized: 0
- Raw: 2

### Raw
- `"application/json"`
- `"UTF-8"`

## com/freshchain/shared/web/AppMessages.java
- Unique literals: 5
- Centralized: 5
- Raw: 0

### Centralized
- `"Reservation created"` -> `AppMessages`
- `"Failed to create reservation."` -> `AppMessages`
- `"Unexpected server error"` -> `AppMessages`
- `"Unsupported action"` -> `AppMessages`
- `"Invalid quantity"` -> `AppMessages`

## com/freshchain/shared/web/DomainKeys.java
- Unique literals: 21
- Centralized: 21
- Raw: 0

### Centralized
- `"user"` -> `DomainKeys`
- `"shopId"` -> `DomainKeys`
- `"action"` -> `DomainKeys`
- `"countryId"` -> `DomainKeys`
- `"cityId"` -> `DomainKeys`
- `"reservationId"` -> `DomainKeys`
- `"requestId"` -> `DomainKeys`
- `"fruitId"` -> `DomainKeys`
- `"fruitName"` -> `DomainKeys`
- `"error"` -> `DomainKeys`
- `"message"` -> `DomainKeys`
- `"step"` -> `DomainKeys`
- `"reservations"` -> `DomainKeys`
- `"reserveNeeds"` -> `DomainKeys`
- `"aggregatedNeeds"` -> `DomainKeys`
- `"sentRequests"` -> `DomainKeys`
- `"receivedRequests"` -> `DomainKeys`
- `"currentShopId"` -> `DomainKeys`
- `"fruits"` -> `DomainKeys`
- `"editFruit"` -> `DomainKeys`
- `"totalFruits"` -> `DomainKeys`

## com/freshchain/shared/web/DomainTypes.java
- Unique literals: 11
- Centralized: 11
- Raw: 0

### Centralized
- `"Admin"` -> `DomainTypes`
- `"StoreStaff"` -> `DomainTypes`
- `"WarehouseStaff"` -> `DomainTypes`
- `"reserve"` -> `DomainTypes`
- `"borrow"` -> `DomainTypes`
- `"Shop"` -> `DomainTypes`
- `"Warehouse"` -> `DomainTypes`
- `"country"` -> `DomainTypes`
- `"city"` -> `DomainTypes`
- `"location"` -> `DomainTypes`
- `"cityDetails"` -> `DomainTypes`

## com/freshchain/shared/web/DomainValidation.java
- Unique literals: 2
- Centralized: 0
- Raw: 2

### Raw
- `"Missing required field: "`
- `"Invalid value for field: "`

## com/freshchain/shared/web/IdHelper.java
- Unique literals: 3
- Centralized: 0
- Raw: 3

### Raw
- `"[A-Za-z0-9_-]{1,64}"`
- `"Missing required field: "`
- `"Invalid format for field: "`

## com/freshchain/shared/web/ProblemResponseWriter.java
- Unique literals: 13
- Centralized: 0
- Raw: 13

### Raw
- `"application/problem+json"`
- `"UTF-8"`
- `"{\"type\":\"about:blank\",\"title\":\""`
- `"\",\"status\":"`
- `",\"detail\":\""`
- `"\",\"instance\":\""`
- `"\"}"`
- `"Unauthorized"`
- `"Authentication required."`
- `"\\"`
- `"\\\\"`
- `"\""`
- `"\\\""`

## com/freshchain/shared/web/ResponseHelper.java
- Unique literals: 5
- Centralized: 0
- Raw: 5

### Raw
- `"application/json"`
- `"UTF-8"`
- `"Content-Disposition"`
- `"attachment; filename=\""`
- `"\""`

## com/freshchain/shared/web/SpaEntryServlet.java
- Unique literals: 4
- Centralized: 0
- Raw: 4

### Raw
- `"SpaEntryServlet"`
- `"/app"`
- `"/app/*"`
- `"/app/index.html"`

## com/freshchain/shared/web/WebInput.java
- Unique literals: 5
- Centralized: 0
- Raw: 5

### Raw
- `"Missing required parameter: "`
- `"Invalid integer parameter: "`
- `"Missing required integer parameter: "`
- `" must be positive"`
- `"Missing required session value: "`

## com/freshchain/shared/web/WebRoutes.java
- Unique literals: 37
- Centralized: 37
- Raw: 0

### Centralized
- `"/auth/login.jsp"` -> `WebRoutes`
- `"/store/storeStock.jsp"` -> `WebRoutes`
- `"/warehouse/WarehouseStaffMain.jsp"` -> `WebRoutes`
- `"/delivery/ViewDeliveries.jsp"` -> `WebRoutes`
- `"/delivery/WarehouseDelivery.jsp"` -> `WebRoutes`
- `"/reports/reserveNeeds.jsp"` -> `WebRoutes`
- `"/reports/consumptionReport.jsp"` -> `WebRoutes`
- `"/requests/viewReservation.jsp"` -> `WebRoutes`
- `"/requests/createReservation.jsp"` -> `WebRoutes`
- `"/requests/manageBorrowRequests.jsp"` -> `WebRoutes`
- `"/admin/addCity.jsp"` -> `WebRoutes`
- `"/admin/editCity.jsp"` -> `WebRoutes`
- `"/admin/cityManagement.jsp"` -> `WebRoutes`
- `"/admin/addCountry.jsp"` -> `WebRoutes`
- `"/admin/editCountry.jsp"` -> `WebRoutes`
- `"/admin/countryManagement.jsp"` -> `WebRoutes`
- `"/admin/userManagement.jsp"` -> `WebRoutes`
- `"/admin/addUser.jsp"` -> `WebRoutes`
- `"/admin/editUser.jsp"` -> `WebRoutes`
- `"/admin/adminFruit.jsp"` -> `WebRoutes`
- `"/store/shopManagement.jsp"` -> `WebRoutes`
- `"/store/addShop.jsp"` -> `WebRoutes`
- `"/store/editShop.jsp"` -> `WebRoutes`
- `"/store/viewOtherShopStocks.jsp"` -> `WebRoutes`
- `"/warehouse/warehouseManagement.jsp"` -> `WebRoutes`
- `"/warehouse/addWarehouse.jsp"` -> `WebRoutes`
- `"/warehouse/editWarehouse.jsp"` -> `WebRoutes`
- `"fruitLocation.jsp"` -> `WebRoutes`
- `"/stock"` -> `WebRoutes`
- `"/city"` -> `WebRoutes`
- `"/country"` -> `WebRoutes`
- `"/user"` -> `WebRoutes`
- `"/shop"` -> `WebRoutes`
- `"/WarehouseDelivery"` -> `WebRoutes`
- `"/viewOtherShopStocks"` -> `WebRoutes`
- `"/viewAllBorrowRequests"` -> `WebRoutes`
- `"/login"` -> `WebRoutes`

## com/freshchain/shared/web/WebServletSupport.java
- Unique literals: 1
- Centralized: 1
- Raw: 0

### Centralized
- `"Unexpected server error"` -> `AppMessages`

## com/freshchain/tag/StoreDashboardTag.java
- Unique literals: 8
- Centralized: 0
- Raw: 8

### Raw
- `"<div class='dashboard'>"`
- `"<a href='requests/requests/createReservation.jsp' class='link-button'>➕ Create Reservation</a><br>"`
- `"<a href='requests/requests/viewReservation.jsp' class='link-button'>📄 View My Reservations</a><br>"`
- `"<a href='fruitLocation.jsp' class='link-button'>🍉 View Fruit Locations</a><br>"`
- `"<a href='store/viewOtherShopStocks.jsp' class='link-button'>🔄 Borrow Fruits from Nearby Shops</a><br>"`
- `"<a href='stock' class='link-button'>📦 Manage Store Stock</a><br>"`
- `"<a href='viewAllBorrowRequests' class='link-button'>🛠️ Manage Borrow Requests</a>"`
- `"</div>"`

## com/freshchain/test/CreateBorrowRequestsTable.java
- Unique literals: 13
- Centralized: 0
- Raw: 13

### Raw
- `"jdbc:mysql://localhost:3306/itp4511_db"`
- `"root"`
- `""`
- `"CREATE TABLE IF NOT EXISTS borrow_requests ("`
- `"request_id   VARCHAR(50) PRIMARY KEY,"`
- `"from_shop_id VARCHAR(20) NOT NULL,"`
- `"to_shop_id   VARCHAR(20) NOT NULL,"`
- `"fruit_id     VARCHAR(20) NOT NULL,"`
- `"quantity     INT NOT NULL,"`
- `"status       VARCHAR(10) NOT NULL DEFAULT 'Pending',"`
- `"created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP"`
- `");"`
- `"✅ borrow_requests table created successfully."`

## com/freshchain/test/TestAddBorrowRequest.java
- Unique literals: 8
- Centralized: 0
- Raw: 8

### Raw
- `"jdbc:mysql://localhost:3306/itp4511_db"`
- `"root"`
- `""`
- `"S001"`
- `"S004"`
- `"F001"`
- `"✅ Borrow request successfully added."`
- `"❌ Failed to add borrow request."`

## com/freshchain/test/TestAddStock.java
- Unique literals: 14
- Centralized: 0
- Raw: 14

### Raw
- `"jdbc:mysql://localhost:3306/ITP4511_db"`
- `"root"`
- `""`
- `"S001"`
- `"L001"`
- `"F001"`
- `"S002"`
- `"L002"`
- `"F002"`
- `"S003"`
- `"L003"`
- `"F003"`
- `"Sample stock records inserted successfully."`
- `"Failed to insert stock records."`

## com/freshchain/test/TestCreateAll.java
- Unique literals: 28
- Centralized: 0
- Raw: 28

### Raw
- `"jdbc:mysql://localhost:3306/ITP4511_db"`
- `"root"`
- `""`
- `"C001"`
- `"USA"`
- `"C002"`
- `"Brazil"`
- `"CT001"`
- `"New York"`
- `"CT002"`
- `"Los Angeles"`
- `"CT003"`
- `"São Paulo"`
- `"L001"`
- `"Downtown Market"`
- `"L002"`
- `"Central Warehouse"`
- `"L003"`
- `"Fruit Plaza"`
- `"F001"`
- `"Apple"`
- `"F002"`
- `"Banana"`
- `"F003"`
- `"Mango"`
- `"S001"`
- `"S002"`
- `"S003"`

## com/freshchain/test/TestCreateT.java
- Unique literals: 14
- Centralized: 0
- Raw: 14

### Raw
- `"jdbc:mysql://localhost:3306/ITP4511_db"`
- `"root"`
- `""`
- `"admin"`
- `"admin123"`
- `"storeStaff"`
- `"store123"`
- `"S001"`
- `"warehouseStaff"`
- `"warehouse123"`
- `"W001"`
- `"User admin added: "`
- `"User storeStaff added: "`
- `"User warehouseStaff added: "`

## com/freshchain/test/TestNeeds.java
- Unique literals: 7
- Centralized: 0
- Raw: 7

### Raw
- `"jdbc:mysql://localhost:3306/itp4511_db"`
- `"root"`
- `""`
- `"L001"`
- `"All stock: "`
- `"Needs by country: "`
- `"Stock by country: "`

