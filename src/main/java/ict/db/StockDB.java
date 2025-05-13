/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ict.db;

/**
 * @author denys
 */

import ict.bean.BorrowRequestBean;
import ict.bean.CountryFruitNeedBean;
import ict.bean.CountryFruitStockBean;
import ict.bean.StockBean;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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
        String sql = "CREATE TABLE IF NOT EXISTS stock ("
                + "stock_id CHAR(5) NOT NULL PRIMARY KEY,"
                + "location_type VARCHAR(20) NOT NULL,"
                + "location_id CHAR(5) NOT NULL,"
                + "fruit_id CHAR(5) NOT NULL,"
                + "quantity INT NOT NULL,"
                + "FOREIGN KEY (fruit_id) REFERENCES fruit(fruit_id))";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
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
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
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
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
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
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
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
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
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
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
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

        String sql = "SELECT st.stock_id, st.location_type, st.location_id, st.fruit_id, st.quantity " +
                "FROM stock st " +
                "JOIN shop s ON st.location_id = s.shop_id " +
                "WHERE st.location_type = 'Shop' " +
                "AND s.city_id = ? " +
                "AND s.shop_id != ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cityId);
            stmt.setString(2, excludeShopId);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                StockBean stock = new StockBean();
                stock.setStockId(rs.getString("stock_id"));
                stock.setLocationType("Shop");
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

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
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
        String sql =
                "SELECT co.country_id, co.country_name, f.fruit_id, f.fruit_name, SUM(s.quantity) AS total_quantity " +
                        "FROM stock s " +
                        "LEFT JOIN shop sh ON s.location_id = sh.shop_id AND s.location_type = 'Shop' " +
                        "LEFT JOIN warehouse w ON s.location_id = w.warehouse_id AND s.location_type = 'Warehouse' " +
                        "LEFT JOIN city c ON c.city_id = COALESCE(sh.city_id, w.city_id) " +
                        "LEFT JOIN country co ON co.country_id = c.country_id " +
                        "JOIN fruit f ON s.fruit_id = f.fruit_id " +
                        "GROUP BY co.country_id, f.fruit_id";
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

        String sql =
                "SELECT co.country_id, co.country_name, f.fruit_id, f.fruit_name, SUM(x.quantity) AS total_need " +
                        "FROM ( " +
                        "SELECT r.fruit_id, s.city_id, r.quantity " +
                        "FROM reserve r " +
                        "JOIN shop s ON r.shop_id = s.shop_id " +
                        "WHERE r.status = 'Pending' " +
                        "UNION ALL " +
                        "SELECT b.fruit_id, s.city_id, b.quantity " +
                        "FROM borrow_requests b " +
                        "JOIN shop s ON b.to_shop_id = s.shop_id " +
                        "WHERE b.status = 'Pending' " +
                        ") x " +
                        "JOIN city c ON c.city_id = x.city_id " +
                        "JOIN country co ON co.country_id = c.country_id " +
                        "JOIN fruit f ON f.fruit_id = x.fruit_id " +
                        "GROUP BY co.country_id, f.fruit_id";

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
}
