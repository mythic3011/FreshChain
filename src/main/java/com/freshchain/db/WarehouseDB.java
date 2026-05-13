package com.freshchain.db;

/**
 * @author denys
 */

import com.freshchain.bean.WarehouseBean;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;

public class WarehouseDB {
    private String dburl;
    private String dbUser;
    private String dbPassword;

    public WarehouseDB(String dburl, String dbUser, String dbPassword) {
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

    public void createWarehouseTable() {
        String sql = "CREATE TABLE IF NOT EXISTS warehouse ("
                + "warehouse_id CHAR(5) NOT NULL PRIMARY KEY,"
                + "warehouse_name VARCHAR(100) NOT NULL,"
                + "city_id CHAR(5) NOT NULL,"
                + "is_central TINYINT(1),"
                + "FOREIGN KEY (city_id) REFERENCES city(city_id)"
                + " ON DELETE CASCADE ON UPDATE CASCADE"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean addWarehouse(WarehouseBean warehouse) {
        String sql = "INSERT INTO warehouse (warehouse_id, warehouse_name, city_id, is_central) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, warehouse.getWarehouseId());
            ps.setString(2, warehouse.getWarehouseName());
            ps.setString(3, warehouse.getCityId());
            ps.setBoolean(4, warehouse.isCentral());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public ArrayList<WarehouseBean> getAllWarehouses() {
        ArrayList<WarehouseBean> list = new ArrayList<>();
        String sql = "SELECT * FROM warehouse";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                WarehouseBean warehouse = new WarehouseBean();
                warehouse.setWarehouseId(rs.getString("warehouse_id"));
                warehouse.setWarehouseName(rs.getString("warehouse_name"));
                warehouse.setCityId(rs.getString("city_id"));
                warehouse.setCentral(rs.getBoolean("is_central"));
                list.add(warehouse);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public ArrayList<WarehouseBean> getWarehousesByCityId(String cityId) {
        ArrayList<WarehouseBean> list = new ArrayList<>();
        String sql = "SELECT * FROM warehouse WHERE city_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cityId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                WarehouseBean warehouse = new WarehouseBean();
                warehouse.setWarehouseId(rs.getString("warehouse_id"));
                warehouse.setWarehouseName(rs.getString("warehouse_name"));
                warehouse.setCityId(rs.getString("city_id"));
                warehouse.setCentral(rs.getBoolean("is_central"));
                list.add(warehouse);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public String getCityIdByWarehouseId(String warehouseId) {
        String sql = "SELECT city_id FROM warehouse WHERE warehouse_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, warehouseId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("city_id");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateWarehouse(WarehouseBean warehouse) {
        String sql = "UPDATE warehouse SET warehouse_name = ?, city_id = ?, is_central = ? WHERE warehouse_id = ?";
        try {
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, warehouse.getWarehouseName());
            pstmt.setString(2, warehouse.getCityId());
            pstmt.setBoolean(3, warehouse.isCentral());
            pstmt.setString(4, warehouse.getWarehouseId());
            int count = pstmt.executeUpdate();
            return count > 0;
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteWarehouse(String warehouseId) {
        String sql = "DELETE FROM warehouse WHERE warehouse_id = ?";
        try {
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, warehouseId);
            int count = pstmt.executeUpdate();
            return count > 0;
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
        return false;
    }
}
