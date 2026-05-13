/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.freshchain.db;

/**
 * @author denys
 */

import com.freshchain.bean.ShopBean;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;

public class ShopDB {
    private String dburl;
    private String dbUser;
    private String dbPassword;

    public ShopDB(String dburl, String dbUser, String dbPassword) {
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

    public void createShopTable() {
        String sql = "CREATE TABLE IF NOT EXISTS shop ("
                + "shop_id CHAR(5) NOT NULL PRIMARY KEY,"
                + "shop_name VARCHAR(100) NOT NULL,"
                + "city_id CHAR(5) NOT NULL,"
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

    public boolean addShop(ShopBean shop) {
        String sql = "INSERT INTO shop (shop_id, shop_name, city_id) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, shop.getShopId());
            ps.setString(2, shop.getShopName());
            ps.setString(3, shop.getCityId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public ArrayList<ShopBean> getAllShops() {
        ArrayList<ShopBean> list = new ArrayList<>();
        String sql = "SELECT * FROM shop";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                ShopBean shop = new ShopBean();
                shop.setShopId(rs.getString("shop_id"));
                shop.setShopName(rs.getString("shop_name"));
                shop.setCityId(rs.getString("city_id"));
                list.add(shop);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public String getCityIdByShopId(String shopId) {
        String sql = "SELECT city_id FROM shop WHERE shop_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, shopId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("city_id");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public ArrayList<ShopBean> getShopsByCityId(String cityId) {
        ArrayList<ShopBean> list = new ArrayList<>();
        String sql = "SELECT * FROM shop WHERE city_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cityId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ShopBean shop = new ShopBean();
                shop.setShopId(rs.getString("shop_id"));
                shop.setShopName(rs.getString("shop_name"));
                shop.setCityId(rs.getString("city_id"));
                list.add(shop);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateShop(ShopBean shop) {
        String sql = "UPDATE shop SET shop_name = ?, city_id = ? WHERE shop_id = ?";
        try {
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, shop.getShopName());
            pstmt.setString(2, shop.getCityId());
            pstmt.setString(3, shop.getShopId());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
        return false;
    }    public boolean deleteShop(String shopId) {
        String sql = "DELETE FROM shop WHERE shop_id = ?";
        try {
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, shopId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public ShopBean getShopById(String shopId) {
        String sql = "SELECT * FROM shop WHERE shop_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, shopId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                ShopBean shop = new ShopBean();
                shop.setShopId(rs.getString("shop_id"));
                shop.setShopName(rs.getString("shop_name"));
                shop.setCityId(rs.getString("city_id"));
                return shop;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
