/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.freshchain.db;

/**
 * @author denys
 */

import com.freshchain.bean.ReserveBean;

import java.sql.*;
import java.util.ArrayList;

public class ReserveDB {
    private String dburl;
    private String dbUser;
    private String dbPassword;

    public ReserveDB(String dburl, String dbUser, String dbPassword) {
        this.dburl = dburl;
        this.dbUser = dbUser;
        this.dbPassword = dbPassword;
    }

    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(dburl, dbUser, dbPassword);
        } catch (ClassNotFoundException e) {
            throw new SQLException("JDBC Driver not found", e);
        }
    }

    public void createReserveTable() {
        String sql = "CREATE TABLE IF NOT EXISTS reserve ("
                + "reservation_id CHAR(5) PRIMARY KEY,"
                + "fruit_id CHAR(5) NOT NULL,"
                + "shop_id CHAR(5) NOT NULL,"
                + "quantity INT NOT NULL,"
                + "reserve_date DATE NOT NULL,"
                + "status VARCHAR(20),"
                + "FOREIGN KEY (fruit_id) REFERENCES fruit(fruit_id),"
                + "FOREIGN KEY (shop_id) REFERENCES shop(shop_id)"
                + ")";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean addReservation(ReserveBean reserve) {
        String sql = "INSERT INTO reserve (reservation_id, fruit_id, shop_id, quantity, reserve_date, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reserve.getReservationId());
            ps.setString(2, reserve.getFruitId());
            ps.setString(3, reserve.getShopId());
            ps.setInt(4, Integer.parseInt(reserve.getQuantity()));
            ps.setDate(5, new java.sql.Date(reserve.getReserveDate().getTime()));
            ps.setString(6, reserve.getStatus());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public ArrayList<ReserveBean> getReservationsByShopId(String shopId) {
        ArrayList<ReserveBean> list = new ArrayList<>();
        String sql = "SELECT * FROM reserve WHERE shop_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, shopId);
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

    public ArrayList<ReserveBean> getReservationsByCity(String cityName) {
        ArrayList<ReserveBean> list = new ArrayList<>();
        String sql = "SELECT r.* FROM reserve r JOIN shop s ON r.shop_id = s.shop_id JOIN city c ON s.city_id = c.city_id WHERE c.city_name = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cityName);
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

    public ArrayList<ReserveBean> getReservationsByCountry(String countryName) {
        ArrayList<ReserveBean> list = new ArrayList<>();
        String sql = "SELECT r.* FROM reserve r JOIN shop s ON r.shop_id = s.shop_id JOIN city c ON s.city_id = c.city_id JOIN country co ON c.country_id = co.country_id WHERE co.country_name = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, countryName);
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

    public ArrayList<ReserveBean> getAllReservations() {
        ArrayList<ReserveBean> list = new ArrayList<>();
        String sql = "SELECT * FROM reserve";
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

    public boolean cancelReservation(String reservationId, String shopId) {
        String sql = "UPDATE reserve SET status = 'Cancelled' WHERE reservation_id = ? AND shop_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reservationId);
            ps.setString(2, shopId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
