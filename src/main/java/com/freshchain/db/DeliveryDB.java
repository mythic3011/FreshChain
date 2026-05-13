package com.freshchain.db;

import com.freshchain.bean.DeliveryBean;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DeliveryDB {
    private String url, username, password;
    private static final String MYSQL_DRIVER = "com.mysql.cj.jdbc.Driver";

    static {
        try {
            Class.forName(MYSQL_DRIVER);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("JDBC Driver not found: " + MYSQL_DRIVER, e);
        }
    }

    public DeliveryDB(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    public boolean createDelivery(String type, String referenceId, String fruitId, String fromLocation, String toLocation) {
        String sql = "INSERT INTO delivery (delivery_id, type, reference_id, fruit_id, from_location, to_location, delivered_at) " + "VALUES (?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
        try (Connection conn = getConnection()) {
            String deliveryId = "D" + (System.currentTimeMillis() % 99999);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, deliveryId);
                ps.setString(2, type);
                ps.setString(3, referenceId);
                ps.setString(4, fruitId);
                ps.setString(5, fromLocation);
                ps.setString(6, toLocation);

                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<DeliveryBean> getAllDeliveries() {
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

    public boolean deleteDelivery(String deliveryId) {
        String sql = "DELETE FROM delivery WHERE delivery_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, deliveryId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean markDeliveryAsDelivered(String type, String referenceId) {
        String sql = "UPDATE delivery SET delivered_time = NOW() WHERE type = ? AND reference_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, type);
            ps.setString(2, referenceId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

}
