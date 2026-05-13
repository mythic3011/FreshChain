/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.freshchain.db;

import com.freshchain.shared.web.DomainTypes;
/**
 * @author denys
 */

import com.freshchain.bean.*;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StockDB {
    private String dburl;
    private String dbUser;
    private String dbPassword;

    public StockDB(String dburl, String dbUser, String dbPassword) {
        this.dburl = dburl;
        this.dbUser = dbUser;
        this.dbPassword = dbPassword;
    }

    private Connection getConnection() throws SQLException, IOException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(dburl, dbUser, dbPassword);
        } catch (ClassNotFoundException e) {
            throw new IOException("JDBC Driver not found", e);
        }
    }

    public void createStockTable() {
        String sql = "CREATE TABLE IF NOT EXISTS stock (" + "stock_id CHAR(5) NOT NULL PRIMARY KEY," + "location_type VARCHAR(20) NOT NULL," + "location_id CHAR(5) NOT NULL," + "fruit_id CHAR(5) NOT NULL," + "quantity INT NOT NULL," + "FOREIGN KEY (fruit_id) REFERENCES fruit(fruit_id))";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String calculateStockLevel(int quantity) {
        if (quantity < 100) return "Low";
        else if (quantity < 500) return "Medium";
        else return "High";
    }

    public boolean addStock(StockBean stock) {
        stock.setLevel(calculateStockLevel(stock.getQuantity()));
        String sql = "INSERT INTO stock (stock_id, location_type, location_id, fruit_id, quantity) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, stock.getStockId());
            ps.setString(2, stock.getLocationType());
            ps.setString(3, stock.getLocationId());
            ps.setString(4, stock.getFruitId());
            ps.setInt(5, stock.getQuantity());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateStock(StockBean stock) {
        stock.setLevel(calculateStockLevel(stock.getQuantity()));
        String sql = "UPDATE stock SET quantity = ? WHERE stock_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stock.getQuantity());
            ps.setString(2, stock.getStockId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteStock(String stockId) {
        String sql = "DELETE FROM stock WHERE stock_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, stockId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public ArrayList<StockBean> getStocksByLocation(String locationId) {
        ArrayList<StockBean> stocks = new ArrayList<>();
        String sql = locationId.equals("all") ? "SELECT * FROM stock" : "SELECT * FROM stock WHERE location_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!locationId.equals("all")) {
                ps.setString(1, locationId);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                StockBean stock = new StockBean();
                stock.setStockId(rs.getString("stock_id"));
                stock.setLocationType(rs.getString("location_type"));
                stock.setLocationId(rs.getString("location_id"));
                stock.setFruitId(rs.getString("fruit_id"));
                stock.setQuantity(rs.getInt("quantity"));
                stock.setLevel(calculateStockLevel(stock.getQuantity()));
                stocks.add(stock);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return stocks;
    }

    public StockBean getStockById(String stockId) {
        String sql = "SELECT * FROM stock WHERE stock_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, stockId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                StockBean stock = new StockBean();
                stock.setStockId(rs.getString("stock_id"));
                stock.setLocationType(rs.getString("location_type"));
                stock.setLocationId(rs.getString("location_id"));
                stock.setFruitId(rs.getString("fruit_id"));
                stock.setQuantity(rs.getInt("quantity"));
                stock.setLevel(calculateStockLevel(stock.getQuantity()));
                return stock;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public ArrayList<StockBean> getStocksFromOtherShopsInCity(String cityId, String excludeShopId) {
        ArrayList<StockBean> stockList = new ArrayList<>();

        String sql = "SELECT st.stock_id, st.location_type, st.location_id, st.fruit_id, st.quantity " + "FROM stock st " + "JOIN shop s ON st.location_id = s.shop_id " + "WHERE st.location_type = 'Shop' " + "AND s.city_id = ? " + "AND s.shop_id != ?";

        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cityId);
            stmt.setString(2, excludeShopId);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                StockBean stock = new StockBean();
                stock.setStockId(rs.getString("stock_id"));
                stock.setLocationType(DomainTypes.Location.SHOP);
                stock.setLocationId(rs.getString("location_id"));
                stock.setFruitId(rs.getString("fruit_id"));
                stock.setQuantity(rs.getInt("quantity"));
                stock.setLevel(calculateStockLevel(stock.getQuantity()));
                stockList.add(stock);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return stockList;
    }

    /**
     * @return
     */
    public List<BorrowRequestBean> getAllBorrowRequests() {
        List<BorrowRequestBean> list = new ArrayList<>();
        String sql = "SELECT * FROM borrow_requests ORDER BY created_at DESC";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                BorrowRequestBean req = new BorrowRequestBean();
                req.setRequestId(rs.getString("request_id"));
                req.setFromShopId(rs.getString("from_shop_id"));
                req.setToShopId(rs.getString("to_shop_id"));
                req.setFruitId(rs.getString("fruit_id"));
                req.setQuantity(rs.getInt("quantity"));
                req.setStatus(rs.getString("status"));
                req.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(req);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public List<BorrowRequestBean> getBorrowRequestsByShopId(String shopId) {
        List<BorrowRequestBean> list = new ArrayList<>();
        String sql = "SELECT * FROM borrow_requests WHERE from_shop_id = ? OR to_shop_id = ? ORDER BY created_at DESC";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, shopId);
            ps.setString(2, shopId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                BorrowRequestBean req = new BorrowRequestBean();
                req.setRequestId(rs.getString("request_id"));
                req.setFromShopId(rs.getString("from_shop_id"));
                req.setToShopId(rs.getString("to_shop_id"));
                req.setFruitId(rs.getString("fruit_id"));
                req.setQuantity(rs.getInt("quantity"));
                req.setStatus(rs.getString("status"));
                req.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(req);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean processBorrowRequest(String requestId, String currentShopId, boolean approve) {
        String sql = "SELECT * FROM borrow_requests WHERE request_id = ?";
        String toShopId = null;

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, requestId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                toShopId = rs.getString("to_shop_id");
                if (!toShopId.equals(currentShopId)) {
                    return false; // not authorized
                }
            } else {
                return false; // not found
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        String updateSql = "UPDATE borrow_requests SET status = ? WHERE request_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(updateSql)) {
            ps.setString(1, approve ? "Approved" : "Rejected");
            ps.setString(2, requestId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean cancelBorrowRequest(String requestId, String shopId) {
        String sql = "UPDATE borrow_requests SET status = 'Cancelled' " +
                "WHERE request_id = ? AND (from_shop_id = ? OR to_shop_id = ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, requestId);
            ps.setString(2, shopId);
            ps.setString(3, shopId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    public boolean createBorrowRequest(BorrowRequestBean req) {
        String sql = "INSERT INTO borrow_requests (request_id, from_shop_id, to_shop_id, fruit_id, quantity, status) VALUES (?, ?, ?, ?, ?, 'Pending')";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, req.getRequestId());
            ps.setString(2, req.getFromShopId());
            ps.setString(3, req.getToShopId());
            ps.setString(4, req.getFruitId());
            ps.setInt(5, req.getQuantity());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    public List<CountryFruitStockBean> getTotalStockByCountry() {
        List<CountryFruitStockBean> list = new ArrayList<>();
        String sql = "SELECT co.country_id, co.country_name, f.fruit_id, f.fruit_name, SUM(s.quantity) AS total_quantity " + "FROM stock s " + "LEFT JOIN shop sh ON s.location_id = sh.shop_id AND s.location_type = 'Shop' " + "LEFT JOIN warehouse w ON s.location_id = w.warehouse_id AND s.location_type = 'Warehouse' " + "LEFT JOIN city c ON c.city_id = COALESCE(sh.city_id, w.city_id) " + "LEFT JOIN country co ON co.country_id = c.country_id " + "JOIN fruit f ON s.fruit_id = f.fruit_id " + "GROUP BY co.country_id, f.fruit_id";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                CountryFruitStockBean stock = new CountryFruitStockBean();
                stock.setCountryId(rs.getString("country_id"));
                stock.setCountryName(rs.getString("country_name"));
                stock.setFruitId(rs.getString("fruit_id"));
                stock.setFruitName(rs.getString("fruit_name"));
                stock.setQuantity(rs.getInt("total_quantity"));
                stock.setLevel(calculateStockLevel(stock.getQuantity()));
                list.add(stock);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<CountryFruitNeedBean> getTotalNeedsByCountry() {
        List<CountryFruitNeedBean> list = new ArrayList<>();

        String sql = "SELECT co.country_id, co.country_name, f.fruit_id, f.fruit_name, SUM(x.quantity) AS total_need " + "FROM ( " + "SELECT r.fruit_id, s.city_id, r.quantity " + "FROM reserve r " + "JOIN shop s ON r.shop_id = s.shop_id " + "WHERE r.status = 'Pending' " + "UNION ALL " + "SELECT b.fruit_id, s.city_id, b.quantity " + "FROM borrow_requests b " + "JOIN shop s ON b.to_shop_id = s.shop_id " + "WHERE b.status = 'Pending' " + ") x " + "JOIN city c ON c.city_id = x.city_id " + "JOIN country co ON co.country_id = c.country_id " + "JOIN fruit f ON f.fruit_id = x.fruit_id " + "GROUP BY co.country_id, f.fruit_id";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                CountryFruitNeedBean bean = new CountryFruitNeedBean();
                bean.setCountryId(rs.getString("country_id"));
                bean.setCountryName(rs.getString("country_name"));
                bean.setFruitId(rs.getString("fruit_id"));
                bean.setFruitName(rs.getString("fruit_name"));
                bean.setQuantity(rs.getInt("total_need"));
                list.add(bean);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean insertDelivery(DeliveryBean delivery) {
        String sql = "INSERT INTO delivery (delivery_id, type, reference_id, fruit_id, from_location, to_location, delivered_at) " + "VALUES (?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, delivery.getDeliveryId());
            ps.setString(2, delivery.getType());
            ps.setString(3, delivery.getReferenceId());
            ps.setString(4, delivery.getFruitId());
            ps.setString(5, delivery.getFromLocation());
            ps.setString(6, delivery.getToLocation());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<DeliveryBean> getAllDeliveries() throws SQLException, IOException {
        List<DeliveryBean> list = new ArrayList<>();
        String sql = "SELECT * FROM delivery";

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                DeliveryBean bean = new DeliveryBean();
                bean.setDeliveryId(rs.getString("delivery_id"));
                bean.setType(rs.getString("type"));
                bean.setReferenceId(rs.getString("reference_id"));
                bean.setFruitId(rs.getString("fruit_id"));
                bean.setFromLocation(rs.getString("from_location"));
                bean.setToLocation(rs.getString("to_location"));
                bean.setDeliveredAt(rs.getTimestamp("delivered_at"));
                bean.setDeliveredTime(rs.getTimestamp("delivered_time"));
                list.add(bean);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean markReservationDelivered(String reservationId) {
        String sql = "UPDATE reserve SET status = 'Delivered' WHERE reservation_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reservationId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean markBorrowDelivered(String requestId) {
        String sql = "UPDATE borrow_requests SET status = 'Delivered' WHERE request_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, requestId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<ReserveBean> getAllPendingReservations() {
        List<ReserveBean> list = new ArrayList<>();
        String sql = "SELECT * FROM reserve WHERE status = 'Pending'";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ReserveBean reserve = new ReserveBean();
                reserve.setReservationId(rs.getString("reservation_id"));
                reserve.setFruitId(rs.getString("fruit_id"));
                reserve.setShopId(rs.getString("shop_id"));
                reserve.setQuantity(String.valueOf(rs.getInt("quantity")));
                reserve.setReserveDate(rs.getDate("reserve_date"));
                reserve.setStatus(rs.getString("status"));
                list.add(reserve);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<BorrowRequestBean> getAllApprovedBorrowRequests() {
        List<BorrowRequestBean> list = new ArrayList<>();
        String sql = "SELECT * FROM borrow_requests WHERE status = 'Approved'";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                BorrowRequestBean req = new BorrowRequestBean();
                req.setRequestId(rs.getString("request_id"));
                req.setFromShopId(rs.getString("from_shop_id"));
                req.setToShopId(rs.getString("to_shop_id"));
                req.setFruitId(rs.getString("fruit_id"));
                req.setQuantity(rs.getInt("quantity"));
                req.setStatus(rs.getString("status"));
                req.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(req);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean completeReservation(String reservationId) throws SQLException, IOException {
        String sql = "UPDATE reservation SET status = 'Delivered' WHERE reservation_id = ?";
        return executeStatusUpdate(sql, reservationId);
    }

    public boolean completeBorrow(String requestId) throws SQLException, IOException {
        String sql = "UPDATE borrow_request SET status = 'Delivered' WHERE request_id = ?";
        return executeStatusUpdate(sql, requestId);
    }

    private boolean executeStatusUpdate(String sql, String id) throws SQLException, IOException {
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateReservationStatus(String reservationId, String status) {
        String sql = "UPDATE reserve SET status = ? WHERE reservation_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, reservationId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateBorrowStatus(String requestId, String status) {
        String sql = "UPDATE borrow_requests SET status = ? WHERE request_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, requestId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public String getShopIdByReservationId(String reservationId) {
        String sql = "SELECT shop_id FROM reserve WHERE reservation_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reservationId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("shop_id");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public String[] getShopsByBorrowRequestId(String requestId) {
        String sql = "SELECT from_shop_id, to_shop_id FROM borrow_requests WHERE request_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, requestId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new String[]{rs.getString("from_shop_id"), rs.getString("to_shop_id")};
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getReservationStatus(String reservationId) {
        String sql = "SELECT status FROM reserve WHERE reservation_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reservationId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("status");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getBorrowStatus(String requestId) {
        String sql = "SELECT status FROM borrow_requests WHERE request_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, requestId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("status");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getFruitIdByReservationId(String reservationId) {
        String sql = "SELECT fruit_id FROM reserve WHERE reservation_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reservationId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("fruit_id");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getFruitIdByBorrowRequestId(String requestId) {
        String sql = "SELECT fruit_id FROM borrow_requests WHERE request_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, requestId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("fruit_id");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateStockQuantity(String locationType, String locationId, String fruitId, int delta) throws SQLException, SQLException, SQLException {
        String selectSql = "SELECT quantity FROM stock WHERE location_type = ? AND location_id = ? AND fruit_id = ?";
        String updateSql = "UPDATE stock SET quantity = ? WHERE location_type = ? AND location_id = ? AND fruit_id = ?";

        try (Connection conn = getConnection(); PreparedStatement select = conn.prepareStatement(selectSql)) {

            select.setString(1, locationType);
            select.setString(2, locationId);
            select.setString(3, fruitId);
            ResultSet rs = select.executeQuery();

            if (rs.next()) {
                int current = rs.getInt("quantity");
                int newQty = current + delta;

                System.out.println("Updating stock: " + locationType + " | " + locationId + " | " + fruitId);
                System.out.println("Current Qty: " + current + ", Delta: " + delta + ", New Qty: " + newQty);

                if (newQty < 0) {
                    return false;
                }

                try (PreparedStatement update = conn.prepareStatement(updateSql)) {
                    update.setInt(1, newQty);
                    update.setString(2, locationType);
                    update.setString(3, locationId);
                    update.setString(4, fruitId);
                    return update.executeUpdate() > 0;
                }
            } else {
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }


    public int getQuantityByReservationId(String reservationId) {
        String sql = "SELECT quantity FROM reserve WHERE reservation_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reservationId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("quantity");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }


    public int getQuantityByBorrowRequestId(String requestId) {
        String sql = "SELECT quantity FROM borrow_requests WHERE request_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, requestId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("quantity");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public String getCentralWarehouseByFruitId(String fruitId) throws SQLException, IOException {
        String sql = "SELECT w.warehouse_id " + "FROM fruit f " + "JOIN city c ON f.source_city_id = c.city_id " + "JOIN country co ON c.country_id = co.country_id " + "JOIN city wc ON wc.country_id = co.country_id " + "JOIN warehouse w ON w.city_id = wc.city_id " + "WHERE f.fruit_id = ? " + "AND w.is_central = 1 " + "LIMIT 1";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fruitId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("warehouse_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean checkBorrowIdExists(String requestId) throws SQLException, IOException {
        boolean exists = false;
        String sql = "SELECT request_id FROM borrow_requests WHERE request_id = ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, requestId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                exists = true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return exists;
    }
}
